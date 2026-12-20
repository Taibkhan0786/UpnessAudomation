package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "UpnessAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand",
    "resource exhausted", "resource_exhausted", "quota",
    "rate limit", "too many requests", "deadline exceeded"
)

class UpnessAiService {

    private fun jsonModelPair(schema: Schema, maxTokens: Int = 4096): Pair<GenerativeModel, GenerativeModel> {
        fun build(name: String, level: ThinkingLevel) = Firebase.ai.generativeModel(
            modelName = name,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )
        return build(PRIMARY_MODEL, ThinkingLevel.LOW) to build(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val analysisSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string("2-3 sentences explaining what the business sells and who it serves"),
            "tone" to Schema.string("Brand voice in 3-6 words"),
            "audience" to Schema.array(Schema.string(), "3-4 customer segments"),
            "services" to Schema.array(Schema.string(), "Main services or products"),
            "usp" to Schema.array(Schema.string(), "3 unique selling points"),
            "contentPillars" to Schema.array(Schema.string(), "4-5 content themes"),
            "leadSources" to Schema.array(Schema.string(), "4 realistic lead sources"),
            "channels" to Schema.array(Schema.string(), "Best social and marketing channels"),
            "kpis" to Schema.array(Schema.string(), "4 numbers the owner should track weekly"),
            "setupPayments" to Schema.string("Recommended payment handling workflow"),
            "setupOrders" to Schema.string("Recommended order/booking workflow"),
            "setupFollowers" to Schema.string("Follower growth approach"),
            "setupReviews" to Schema.string("Google review and reputation approach")
        )
    )

    private val researchSchema = Schema.obj(
        properties = mapOf(
            "trends" to Schema.array(Schema.string(), "4 current trends written as 'Title — why it matters'"),
            "ideas" to Schema.array(Schema.string(), "6 specific content ideas written as 'Title (format): angle'"),
            "keywords" to Schema.array(Schema.string(), "8 local search keywords customers use"),
            "competitorAngles" to Schema.array(Schema.string(), "3 competitor gaps to exploit"),
            "bestTimes" to Schema.array(Schema.string(), "3 best posting time windows"),
            "offers" to Schema.array(Schema.string(), "3 practical offer ideas")
        )
    )

    private val scriptsSchema = Schema.obj(
        properties = mapOf(
            "scripts" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(),
                        "platform" to Schema.string("Instagram Reels or YouTube Shorts"),
                        "durationSec" to Schema.integer("20 to 45 seconds"),
                        "hook" to Schema.string("First 2 seconds scroll-stopping line"),
                        "cta" to Schema.string("Clear call to action"),
                        "postCaption" to Schema.string("Social media caption"),
                        "hashtags" to Schema.array(Schema.string(), "6-8 relevant hashtags"),
                        "scenes" to Schema.array(Schema.string(), "4-5 scenes formatted as 'Visual | Voiceover | On-screen text'")
                    )
                ),
                "Generated short-form video scripts"
            )
        )
    )

    private val leadScoreSchema = Schema.obj(
        properties = mapOf(
            "score" to Schema.integer("Likelihood to buy from 0 to 100"),
            "reason" to Schema.string("One crisp sentence explaining the score"),
            "followup" to Schema.string("Short friendly WhatsApp follow-up message under 60 words with one clear next step")
        )
    )

    private val growthPlanSchema = Schema.obj(
        properties = mapOf(
            "goal" to Schema.string("Clear 7-day follower and engagement goal"),
            "reviewPlan" to Schema.string("How to get more Google reviews this week"),
            "rules" to Schema.array(Schema.string(), "5 daily engagement rules"),
            "days" to Schema.array(Schema.string(), "7 entries formatted as 'Mon: task 1; task 2; task 3'")
        )
    )

    private val analysisModels by lazy { jsonModelPair(analysisSchema, 4096) }
    private val researchModels by lazy { jsonModelPair(researchSchema, 4096) }
    private val scriptModels by lazy { jsonModelPair(scriptsSchema, 6144) }
    private val leadModels by lazy { jsonModelPair(leadScoreSchema, 4096) }
    private val growthModels by lazy { jsonModelPair(growthPlanSchema, 4096) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val m = e.message.orEmpty().lowercase()
            if ("app check" in m || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(m)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(m) || TRANSIENT_PHRASES.any { it in m }
        }
        return false
    }

    private suspend fun streamJsonWithFallback(
        pair: Pair<GenerativeModel, GenerativeModel>,
        prompt: String
    ): String {
        suspend fun runOnce(model: GenerativeModel): String {
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) sb.append(delta)
            }
            return sb.toString()
        }

        val raw = try {
            withTimeout(PRIMARY_TIMEOUT_MS) { runOnce(pair.first) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to $FALLBACK_MODEL", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { runOnce(pair.second) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back to $FALLBACK_MODEL", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { runOnce(pair.second) }
        }

        if (raw.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }
        return raw
    }

    private fun contextBlock(name: String, type: String, city: String, website: String, language: String, desc: String): String {
        val preset = BusinessPresets.byKey(type)
        return """
            BUSINESS:
            Name: $name
            Type: ${preset.label}
            City: ${city.ifBlank { "India" }}
            Website: ${website.ifBlank { "-" }}
            Content Language: ${language.ifBlank { "Hinglish" }}
            Owner Description: ${desc.ifBlank { "-" }}
        """.trimIndent()
    }

    private fun JSONObject.strList(key: String): List<String> {
        val arr = optJSONArray(key) ?: JSONArray()
        return (0 until arr.length()).mapNotNull { i ->
            arr.optString(i).takeIf { it.isNotBlank() }
        }
    }

    suspend fun analyzeBusiness(
        name: String,
        type: String,
        city: String,
        website: String,
        language: String,
        description: String
    ): BusinessAnalysisResult {
        val prompt = """
            ${contextBlock(name, type, city, website, language, description)}
            Analyze this local business and design its complete marketing and operations automation setup.
            Keep advice practical, concise, and tailored to ${BusinessPresets.byKey(type).label}.
        """.trimIndent()
        val json = JSONObject(streamJsonWithFallback(analysisModels, prompt))
        return BusinessAnalysisResult(
            summary = json.optString("summary"),
            tone = json.optString("tone"),
            audience = json.strList("audience"),
            services = json.strList("services"),
            usp = json.strList("usp"),
            contentPillars = json.strList("contentPillars"),
            leadSources = json.strList("leadSources"),
            channels = json.strList("channels"),
            kpis = json.strList("kpis"),
            setupPayments = json.optString("setupPayments"),
            setupOrders = json.optString("setupOrders"),
            setupFollowers = json.optString("setupFollowers"),
            setupReviews = json.optString("setupReviews")
        )
    }

    suspend fun generateResearch(business: Business, topic: String): ResearchResult {
        val focus = topic.ifBlank { "what content and offers will attract customers this week" }
        val prompt = """
            ${contextBlock(business.name, business.type, business.city, business.website, business.language, business.description)}
            Known summary: ${business.aiSummary}
            FOCUS TOPIC: $focus
            Perform actionable local content & marketing research in ${business.language.ifBlank { "Hinglish" }}.
            Include 4 trends, 6 specific reel/post ideas, 8 local search keywords, 3 competitor gaps, 3 best posting times, and 3 offer ideas.
        """.trimIndent()
        val json = JSONObject(streamJsonWithFallback(researchModels, prompt))
        return ResearchResult(
            topic = focus,
            trendsText = json.strList("trends"),
            ideasText = json.strList("ideas"),
            keywords = json.strList("keywords"),
            competitorAngles = json.strList("competitorAngles"),
            bestTimes = json.strList("bestTimes"),
            offers = json.strList("offers")
        )
    }

    suspend fun generateScripts(
        business: Business,
        idea: String,
        count: Int,
        latestResearch: ResearchReport?
    ): List<GeneratedScript> {
        val safeCount = count.coerceIn(1, 3)
        val researchHint = latestResearch?.ideasText?.take(4)?.joinToString("; ").orEmpty()
        val prompt = """
            ${contextBlock(business.name, business.type, business.city, business.website, business.language, business.description)}
            RECENT RESEARCH IDEAS: ${researchHint.ifBlank { "Pick the best evergreen local ideas" }}
            TOPIC / IDEA: ${idea.ifBlank { "Pick high-converting topics for this business" }}
            Write exactly $safeCount short-form vertical video scripts (Reels / YouTube Shorts, 20-40 sec) in ${business.language.ifBlank { "Hinglish" }}.
            Each script should be filmable with just a smartphone and have 4-5 scenes formatted as "Visual | Voiceover | On-screen text".
        """.trimIndent()
        val json = JSONObject(streamJsonWithFallback(scriptModels, prompt))
        val arr = json.optJSONArray("scripts") ?: JSONArray()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            GeneratedScript(
                title = o.optString("title", "Reel Script ${i + 1}"),
                platform = o.optString("platform", "Instagram Reels"),
                durationSec = o.optLong("durationSec", 30L).coerceIn(10L, 180L),
                hook = o.optString("hook"),
                cta = o.optString("cta"),
                postCaption = o.optString("postCaption"),
                hashtags = o.strList("hashtags"),
                scenesText = o.strList("scenes")
            )
        }
    }

    suspend fun scoreLead(business: Business, lead: Lead): LeadScoreResult {
        val prompt = """
            ${contextBlock(business.name, business.type, business.city, business.website, business.language, business.description)}
            LEAD DETAILS:
            Name: ${lead.name}
            Phone: ${lead.phone}
            Email: ${lead.email}
            Source: ${lead.source}
            Status: ${lead.status}
            Notes: ${lead.notes}
            Score this lead 0-100 for likelihood to buy and write a friendly WhatsApp follow-up message in ${business.language.ifBlank { "Hinglish" }} (max 60 words, one clear next step).
        """.trimIndent()
        val json = JSONObject(streamJsonWithFallback(leadModels, prompt))
        return LeadScoreResult(
            score = json.optLong("score", 50L).coerceIn(0L, 100L),
            reason = json.optString("reason"),
            followup = json.optString("followup")
        )
    }

    suspend fun generateGrowthPlan(business: Business): GrowthPlanResult {
        val prompt = """
            ${contextBlock(business.name, business.type, business.city, business.website, business.language, business.description)}
            Instagram: ${business.instagramHandle} (${business.instagramFollowers} followers)
            Facebook: ${business.facebookPage} (${business.facebookFollowers} followers)
            Create a practical 7-day follower, engagement, and Google review growth plan in ${business.language.ifBlank { "Hinglish" }}.
        """.trimIndent()
        val json = JSONObject(streamJsonWithFallback(growthModels, prompt))
        return GrowthPlanResult(
            goal = json.optString("goal"),
            reviewPlan = json.optString("reviewPlan"),
            rules = json.strList("rules"),
            dailyTasks = json.strList("days")
        )
    }
}
