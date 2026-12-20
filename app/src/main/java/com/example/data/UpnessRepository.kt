package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class UpnessRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun userRoot(uid: String) = db.collection("users").document(uid)

    private inline fun <reified T> observeCollection(
        uid: String,
        collectionName: String,
        businessId: String? = null
    ): Flow<List<T>> = flow {
        val currentUid = requireUserId()
        if (currentUid != uid) {
            throw IllegalStateException("Authenticated user mismatch.")
        }
        val path = "users/$uid/$collectionName"
        val baseRef = userRoot(uid).collection(collectionName)
        val query: Query = if (businessId != null) {
            baseRef.whereEqualTo("businessId", businessId)
        } else {
            baseRef
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        T::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBusinesses(uid: String): Flow<List<Business>> =
        observeCollection(uid, "businesses", null)

    fun observeLeads(uid: String, businessId: String): Flow<List<Lead>> =
        observeCollection(uid, "leads", businessId)

    fun observeAppointments(uid: String, businessId: String): Flow<List<Appointment>> =
        observeCollection(uid, "appointments", businessId)

    fun observeOrders(uid: String, businessId: String): Flow<List<Order>> =
        observeCollection(uid, "orders", businessId)

    fun observePrescriptions(uid: String, businessId: String): Flow<List<Prescription>> =
        observeCollection(uid, "prescriptions", businessId)

    fun observeNotes(uid: String, businessId: String): Flow<List<Note>> =
        observeCollection(uid, "notes", businessId)

    fun observeContent(uid: String, businessId: String): Flow<List<ContentItem>> =
        observeCollection(uid, "content", businessId)

    fun observeResearch(uid: String, businessId: String): Flow<List<ResearchReport>> =
        observeCollection(uid, "research", businessId)

    fun observeAudience(uid: String, businessId: String): Flow<List<AudienceSnapshot>> =
        observeCollection(uid, "audience", businessId)

    fun observeAutopilotRuns(uid: String, businessId: String): Flow<List<AutopilotRun>> =
        observeCollection(uid, "autopilotRuns", businessId)

    private suspend fun <T> runWrite(
        op: OperationType,
        path: String,
        block: suspend (uid: String) -> T
    ): Result<T> = try {
        val uid = requireUserId()
        Result.success(block(uid))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }

    private fun clip(s: String, max: Int): String = s.trim().take(max)

    private fun clipList(list: List<String>, maxItems: Int, maxLen: Int = 180): List<String> =
        list.map { it.trim().take(maxLen) }.filter { it.isNotEmpty() }.take(maxItems)

    // --- Businesses ---
    suspend fun createBusiness(
        name: String,
        type: String,
        city: String,
        website: String,
        language: String,
        description: String,
        analysis: BusinessAnalysisResult?
    ): Result<String> = runWrite(OperationType.CREATE, "users/self/businesses") { uid ->
        val safeName = clip(name, 120)
        require(safeName.isNotEmpty()) { "Business name is required." }
        val preset = BusinessPresets.byKey(type)
        val docRef = userRoot(uid).collection("businesses").document()
        val payload = mapOf(
            "userId" to uid,
            "name" to safeName,
            "type" to preset.key,
            "city" to clip(city, 80),
            "website" to clip(website, 300),
            "language" to clip(language.ifBlank { "Hinglish" }, 40),
            "description" to clip(description, 1500),
            "bookingEnabled" to preset.isBookingType,
            "autopilotEnabled" to false,
            "whatsappNumber" to "",
            "whatsappStatus" to "Not configured",
            "instagramHandle" to "",
            "instagramFollowers" to 0L,
            "facebookPage" to "",
            "facebookFollowers" to 0L,
            "aiSummary" to clip(analysis?.summary ?: "", 2000),
            "aiTone" to clip(analysis?.tone ?: "", 240),
            "aiAudience" to clipList(analysis?.audience ?: emptyList(), 16),
            "aiServices" to clipList(analysis?.services ?: emptyList(), 24),
            "aiUsp" to clipList(analysis?.usp ?: emptyList(), 16),
            "aiContentPillars" to clipList(analysis?.contentPillars ?: preset.pillars, 16),
            "aiLeadSources" to clipList(analysis?.leadSources ?: preset.leadSources, 16),
            "aiChannels" to clipList(analysis?.channels ?: preset.channels, 16),
            "aiKpis" to clipList(analysis?.kpis ?: emptyList(), 16),
            "setupPayments" to clip(analysis?.setupPayments ?: preset.paymentsHint, 400),
            "setupOrders" to clip(analysis?.setupOrders ?: "${preset.ordersLabel} tracked in Upness.ai", 400),
            "setupFollowers" to clip(analysis?.setupFollowers ?: "Daily short videos + WhatsApp broadcasts", 400),
            "setupReviews" to clip(analysis?.setupReviews ?: "Request a Google review after every happy visit", 400),
            "growthGoal" to "",
            "growthReviewPlan" to "",
            "growthRules" to emptyList<String>(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        docRef.id
    }

    suspend fun updateBusiness(businessId: String, updates: Map<String, Any?>): Result<Unit> =
        runWrite(OperationType.UPDATE, "users/self/businesses/$businessId") { uid ->
            require(businessId.isNotBlank()) { "Business ID required" }
            val clean = updates.filterValues { it != null }.toMutableMap()
            clean["updatedAt"] = FieldValue.serverTimestamp()
            userRoot(uid).collection("businesses").document(businessId).update(clean).await()
        }

    suspend fun applyBusinessAnalysis(businessId: String, a: BusinessAnalysisResult): Result<Unit> =
        updateBusiness(
            businessId,
            mapOf(
                "aiSummary" to clip(a.summary, 2000),
                "aiTone" to clip(a.tone, 240),
                "aiAudience" to clipList(a.audience, 16),
                "aiServices" to clipList(a.services, 24),
                "aiUsp" to clipList(a.usp, 16),
                "aiContentPillars" to clipList(a.contentPillars, 16),
                "aiLeadSources" to clipList(a.leadSources, 16),
                "aiChannels" to clipList(a.channels, 16),
                "aiKpis" to clipList(a.kpis, 16),
                "setupPayments" to clip(a.setupPayments, 400),
                "setupOrders" to clip(a.setupOrders, 400),
                "setupFollowers" to clip(a.setupFollowers, 400),
                "setupReviews" to clip(a.setupReviews, 400)
            )
        )

    suspend fun deleteBusiness(businessId: String): Result<Unit> =
        runWrite(OperationType.DELETE, "users/self/businesses/$businessId") { uid ->
            userRoot(uid).collection("businesses").document(businessId).delete().await()
        }

    // --- Leads ---
    suspend fun addLead(
        businessId: String,
        name: String,
        phone: String,
        email: String,
        source: String,
        notes: String
    ): Result<String> = runWrite(OperationType.CREATE, "users/self/leads") { uid ->
        val safeName = clip(name, 120)
        require(safeName.isNotEmpty()) { "Lead name is required." }
        val docRef = userRoot(uid).collection("leads").document()
        docRef.set(
            mapOf(
                "userId" to uid,
                "businessId" to businessId,
                "name" to safeName,
                "phone" to clip(phone, 30),
                "email" to clip(email, 120),
                "source" to clip(source, 80),
                "notes" to clip(notes, 1000),
                "status" to "new",
                "aiReason" to "",
                "aiFollowup" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        docRef.id
    }

    suspend fun updateLeadStatus(leadId: String, status: String): Result<Unit> =
        runWrite(OperationType.UPDATE, "users/self/leads/$leadId") { uid ->
            userRoot(uid).collection("leads").document(leadId)
                .update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }

    suspend fun updateLeadAiScore(leadId: String, score: LeadScoreResult): Result<Unit> =
        runWrite(OperationType.UPDATE, "users/self/leads/$leadId") { uid ->
            userRoot(uid).collection("leads").document(leadId)
                .update(
                    mapOf(
                        "aiScore" to score.score.coerceIn(0L, 100L),
                        "aiReason" to clip(score.reason, 500),
                        "aiFollowup" to clip(score.followup, 1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        }

    suspend fun deleteLead(leadId: String): Result<Unit> =
        runWrite(OperationType.DELETE, "users/self/leads/$leadId") { uid ->
            userRoot(uid).collection("leads").document(leadId).delete().await()
        }

    // --- Appointments ---
    suspend fun addAppointment(
        businessId: String,
        customerName: String,
        customerPhone: String,
        service: String,
        staff: String,
        dateLabel: String,
        slotTime: String,
        notes: String
    ): Result<String> = runWrite(OperationType.CREATE, "users/self/appointments") { uid ->
        val safeName = clip(customerName, 120)
        require(safeName.isNotEmpty()) { "Customer name is required." }
        val docRef = userRoot(uid).collection("appointments").document()
        docRef.set(
            mapOf(
                "userId" to uid,
                "businessId" to businessId,
                "customerName" to safeName,
                "customerPhone" to clip(customerPhone, 30),
                "service" to clip(service, 160),
                "staff" to clip(staff, 100),
                "dateLabel" to clip(dateLabel, 40),
                "slotTime" to clip(slotTime, 20),
                "status" to "booked",
                "source" to "app",
                "notes" to clip(notes, 600),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        docRef.id
    }

    suspend fun updateAppointmentStatus(appointmentId: String, status: String): Result<Unit> =
        runWrite(OperationType.UPDATE, "users/self/appointments/$appointmentId") { uid ->
            userRoot(uid).collection("appointments").document(appointmentId)
                .update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }

    suspend fun deleteAppointment(appointmentId: String): Result<Unit> =
        runWrite(OperationType.DELETE, "users/self/appointments/$appointmentId") { uid ->
            userRoot(uid).collection("appointments").document(appointmentId).delete().await()
        }

    // --- Orders ---
    suspend fun addOrder(
        businessId: String,
        customerName: String,
        customerPhone: String,
        items: String,
        amount: Double,
        paymentLink: String
    ): Result<String> = runWrite(OperationType.CREATE, "users/self/orders") { uid ->
        val safeName = clip(customerName, 120)
        val safeItems = clip(items, 400)
        require(safeName.isNotEmpty() && safeItems.isNotEmpty()) { "Customer and items are required." }
        val docRef = userRoot(uid).collection("orders").document()
        docRef.set(
            mapOf(
                "userId" to uid,
                "businessId" to businessId,
                "customerName" to safeName,
                "customerPhone" to clip(customerPhone, 30),
                "items" to safeItems,
                "amount" to amount.coerceIn(0.0, 100_000_000.0),
                "status" to "pending",
                "paymentStatus" to "unpaid",
                "paymentLink" to clip(paymentLink, 300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        docRef.id
    }

    suspend fun updateOrder(
        orderId: String,
        status: String? = null,
        paymentStatus: String? = null,
        paymentLink: String? = null
    ): Result<Unit> = runWrite(OperationType.UPDATE, "users/self/orders/$orderId") { uid ->
        val map = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
        if (status != null) map["status"] = status
        if (paymentStatus != null) map["paymentStatus"] = paymentStatus
        if (paymentLink != null) map["paymentLink"] = clip(paymentLink, 300)
        userRoot(uid).collection("orders").document(orderId).update(map).await()
    }

    suspend fun deleteOrder(orderId: String): Result<Unit> =
        runWrite(OperationType.DELETE, "users/self/orders/$orderId") { uid ->
            userRoot(uid).collection("orders").document(orderId).delete().await()
        }

    // --- Prescriptions ---
    suspend fun addPrescription(
        businessId: String,
        patientName: String,
        patientPhone: String,
        age: Long?,
        gender: String,
        diagnosis: String,
        medicinesText: String,
        advice: String,
        followupDate: String,
        doctor: String
    ): Result<String> = runWrite(OperationType.CREATE, "users/self/prescriptions") { uid ->
        val safeName = clip(patientName, 120)
        require(safeName.isNotEmpty()) { "Patient name is required." }
        val docRef = userRoot(uid).collection("prescriptions").document()
        val payload = mutableMapOf<String, Any?>(
            "userId" to uid,
            "businessId" to businessId,
            "patientName" to safeName,
            "patientPhone" to clip(patientPhone, 30),
            "age" to age?.coerceIn(0L, 150L),
            "gender" to clip(gender, 30),
            "diagnosis" to clip(diagnosis, 500),
            "medicinesText" to clip(medicinesText, 2000),
            "advice" to clip(advice, 1000),
            "followupDate" to clip(followupDate, 40),
            "doctor" to clip(doctor, 120),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        docRef.set(payload).await()
        docRef.id
    }

    suspend fun deletePrescription(prescriptionId: String): Result<Unit> =
        runWrite(OperationType.DELETE, "users/self/prescriptions/$prescriptionId") { uid ->
            userRoot(uid).collection("prescriptions").document(prescriptionId).delete().await()
        }

    // --- Notes ---
    suspend fun addNote(
        businessId: String,
        customerName: String,
        customerPhone: String,
        body: String,
        pinned: Boolean = false
    ): Result<String> = runWrite(OperationType.CREATE, "users/self/notes") { uid ->
        val safeBody = clip(body, 2000)
        require(safeBody.isNotEmpty()) { "Note text cannot be empty." }
        val docRef = userRoot(uid).collection("notes").document()
        docRef.set(
            mapOf(
                "userId" to uid,
                "businessId" to businessId,
                "customerName" to clip(customerName, 120),
                "customerPhone" to clip(customerPhone, 30),
                "body" to safeBody,
                "pinned" to pinned,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        docRef.id
    }

    suspend fun toggleNotePin(noteId: String, pinned: Boolean): Result<Unit> =
        runWrite(OperationType.UPDATE, "users/self/notes/$noteId") { uid ->
            userRoot(uid).collection("notes").document(noteId)
                .update(mapOf("pinned" to pinned, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }

    suspend fun deleteNote(noteId: String): Result<Unit> =
        runWrite(OperationType.DELETE, "users/self/notes/$noteId") { uid ->
            userRoot(uid).collection("notes").document(noteId).delete().await()
        }

    // --- Content (Reels / Shorts scripts) ---
    suspend fun addContentItem(businessId: String, script: GeneratedScript): Result<String> =
        runWrite(OperationType.CREATE, "users/self/content") { uid ->
            val docRef = userRoot(uid).collection("content").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "businessId" to businessId,
                    "title" to clip(script.title.ifBlank { "Short video script" }, 200),
                    "platform" to clip(script.platform, 60),
                    "durationSec" to script.durationSec.coerceIn(0L, 600L),
                    "hook" to clip(script.hook, 400),
                    "cta" to clip(script.cta, 300),
                    "postCaption" to clip(script.postCaption, 1200),
                    "status" to "draft",
                    "hashtags" to clipList(script.hashtags, 20, 60),
                    "scenesText" to clipList(script.scenesText, 12, 450),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            docRef.id
        }

    suspend fun updateContentStatus(contentId: String, status: String): Result<Unit> =
        runWrite(OperationType.UPDATE, "users/self/content/$contentId") { uid ->
            userRoot(uid).collection("content").document(contentId)
                .update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }

    suspend fun deleteContent(contentId: String): Result<Unit> =
        runWrite(OperationType.DELETE, "users/self/content/$contentId") { uid ->
            userRoot(uid).collection("content").document(contentId).delete().await()
        }

    // --- Research ---
    suspend fun addResearch(businessId: String, r: ResearchResult): Result<String> =
        runWrite(OperationType.CREATE, "users/self/research") { uid ->
            val docRef = userRoot(uid).collection("research").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "businessId" to businessId,
                    "topic" to clip(r.topic.ifBlank { "Weekly growth research" }, 200),
                    "trendsText" to clipList(r.trendsText, 12, 320),
                    "ideasText" to clipList(r.ideasText, 16, 320),
                    "keywords" to clipList(r.keywords, 24, 120),
                    "competitorAngles" to clipList(r.competitorAngles, 12, 240),
                    "bestTimes" to clipList(r.bestTimes, 12, 100),
                    "offers" to clipList(r.offers, 12, 240),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            docRef.id
        }

    suspend fun deleteResearch(researchId: String): Result<Unit> =
        runWrite(OperationType.DELETE, "users/self/research/$researchId") { uid ->
            userRoot(uid).collection("research").document(researchId).delete().await()
        }

    // --- Audience ---
    suspend fun addAudienceSnapshot(
        businessId: String,
        platform: String,
        followers: Long
    ): Result<String> = runWrite(OperationType.CREATE, "users/self/audience") { uid ->
        val safePlatform = platform.lowercase().takeIf {
            it in setOf("instagram", "facebook", "youtube", "whatsapp", "google")
        } ?: "instagram"
        val docRef = userRoot(uid).collection("audience").document()
        docRef.set(
            mapOf(
                "userId" to uid,
                "businessId" to businessId,
                "platform" to safePlatform,
                "followers" to followers.coerceIn(0L, 100_000_000L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        docRef.id
    }

    // --- Autopilot Runs ---
    suspend fun addAutopilotRun(
        businessId: String,
        status: String,
        stepsText: List<String>,
        summary: String
    ): Result<String> = runWrite(OperationType.CREATE, "users/self/autopilotRuns") { uid ->
        val safeStatus = status.takeIf { it in setOf("completed", "partial", "failed") } ?: "completed"
        val docRef = userRoot(uid).collection("autopilotRuns").document()
        docRef.set(
            mapOf(
                "userId" to uid,
                "businessId" to businessId,
                "status" to safeStatus,
                "stepsText" to clipList(stepsText, 16, 240),
                "summary" to clip(summary, 600),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        docRef.id
    }
}
