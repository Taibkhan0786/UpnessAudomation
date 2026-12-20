package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiTaskState
import com.example.data.Appointment
import com.example.data.AudienceSnapshot
import com.example.data.AutopilotRun
import com.example.data.Business
import com.example.data.BusinessPresets
import com.example.data.ContentItem
import com.example.data.Lead
import com.example.data.Note
import com.example.data.Order
import com.example.data.Prescription
import com.example.data.ResearchReport
import com.example.data.UiState
import com.example.data.UpnessAiService
import com.example.data.UpnessRepository
import com.example.data.friendlyErrorMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "UpnessViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class UpnessViewModel(
    private val uid: String,
    private val repo: UpnessRepository,
    private val ai: UpnessAiService = UpnessAiService()
) : ViewModel() {

    private val _selectedBusinessId = MutableStateFlow<String?>(null)
    val selectedBusinessId: StateFlow<String?> = _selectedBusinessId.asStateFlow()

    private val _aiTaskState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val aiTaskState: StateFlow<AiTaskState> = _aiTaskState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isCreatingBusiness = MutableStateFlow(false)
    val isCreatingBusiness: StateFlow<Boolean> = _isCreatingBusiness.asStateFlow()

    // Prefill helpers when jumping from Playbook / Research to Marketing or Research
    private val _prefillIdea = MutableStateFlow("")
    val prefillIdea: StateFlow<String> = _prefillIdea.asStateFlow()

    private val _prefillTopic = MutableStateFlow("")
    val prefillTopic: StateFlow<String> = _prefillTopic.asStateFlow()

    val businessesState: StateFlow<UiState<List<Business>>> =
        repo.observeBusinesses(uid)
            .map<List<Business>, UiState<List<Business>>> { list ->
                val sorted = list.sortedBy { it.name.lowercase() }
                if (_selectedBusinessId.value == null || sorted.none { it.id == _selectedBusinessId.value }) {
                    _selectedBusinessId.value = sorted.firstOrNull()?.id
                }
                UiState.Success(sorted)
            }
            .unwrapFirestoreErrors("Failed to load businesses")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private fun <T> activeBizFlow(loader: (String) -> Flow<List<T>>): StateFlow<List<T>> =
        _selectedBusinessId
            .flatMapLatest { bizId ->
                if (bizId.isNullOrBlank()) flowOf(emptyList()) else loader(bizId)
            }
            .catch { error ->
                val fs = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fs == null && error is CancellationException) throw error
                Log.e(TAG, "Stream error", fs ?: error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val leads: StateFlow<List<Lead>> = activeBizFlow { repo.observeLeads(uid, it) }
    val appointments: StateFlow<List<Appointment>> = activeBizFlow { repo.observeAppointments(uid, it) }
    val orders: StateFlow<List<Order>> = activeBizFlow { repo.observeOrders(uid, it) }
    val prescriptions: StateFlow<List<Prescription>> = activeBizFlow { repo.observePrescriptions(uid, it) }
    val notes: StateFlow<List<Note>> = activeBizFlow { repo.observeNotes(uid, it) }
    val contentItems: StateFlow<List<ContentItem>> = activeBizFlow { repo.observeContent(uid, it) }
    val researchReports: StateFlow<List<ResearchReport>> = activeBizFlow { repo.observeResearch(uid, it) }
    val audienceSnapshots: StateFlow<List<AudienceSnapshot>> = activeBizFlow { repo.observeAudience(uid, it) }
    val autopilotRuns: StateFlow<List<AutopilotRun>> = activeBizFlow { repo.observeAutopilotRuns(uid, it) }

    private fun <T> Flow<UiState<T>>.unwrapFirestoreErrors(fallback: String): Flow<UiState<T>> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            emit(UiState.Error(friendlyErrorMessage(root, fallback)))
        }

    fun selectBusiness(businessId: String) {
        _selectedBusinessId.value = businessId
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearAiState() {
        _aiTaskState.value = AiTaskState.Idle
    }

    fun setPrefillIdea(idea: String) {
        _prefillIdea.value = idea
    }

    fun setPrefillTopic(topic: String) {
        _prefillTopic.value = topic
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun currentBusiness(): Business? {
        val id = _selectedBusinessId.value ?: return null
        return (businessesState.value as? UiState.Success)?.data?.firstOrNull { it.id == id }
    }

    // --- Onboarding / Business Management ---
    fun createBusinessWithAi(
        name: String,
        type: String,
        city: String,
        website: String,
        language: String,
        description: String,
        runAi: Boolean = true,
        onCreated: () -> Unit = {}
    ) {
        viewModelScope.launch {
            if (name.isBlank()) {
                showToast("Please enter your business name.")
                return@launch
            }
            _isCreatingBusiness.value = true
            _aiTaskState.value = if (runAi) {
                AiTaskState.Working("AI is analyzing your business & configuring workspace...")
            } else AiTaskState.Idle

            var analysisError: String? = null
            val analysis = if (runAi) {
                try {
                    ai.analyzeBusiness(name.trim(), type, city.trim(), website.trim(), language.trim(), description.trim())
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "AI analysis failed during onboarding", e)
                    analysisError = e.localizedMessage ?: "AI analysis unavailable right now."
                    null
                }
            } else null

            val result = repo.createBusiness(name, type, city, website, language, description, analysis)
            _isCreatingBusiness.value = false
            result.onSuccess { newId ->
                _selectedBusinessId.value = newId
                if (analysisError != null) {
                    _aiTaskState.value = AiTaskState.Error("Business created! AI analysis could not finish: $analysisError")
                } else if (runAi) {
                    _aiTaskState.value = AiTaskState.Done("Workspace ready with AI analysis!")
                }
                showToast("Workspace created for ${name.trim()}!")
                onCreated()
            }.onFailure { e ->
                _aiTaskState.value = AiTaskState.Error(friendlyErrorMessage(e, "Failed to create business."))
                showToast(friendlyErrorMessage(e, "Failed to create business."))
            }
        }
    }

    fun reanalyzeCurrentBusiness() {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            _aiTaskState.value = AiTaskState.Working("Re-analyzing ${biz.name} with Gemini AI...")
            try {
                val res = ai.analyzeBusiness(biz.name, biz.type, biz.city, biz.website, biz.language, biz.description)
                repo.applyBusinessAnalysis(biz.id, res)
                    .onSuccess {
                        _aiTaskState.value = AiTaskState.Done("AI business profile updated!")
                        showToast("AI analysis updated!")
                    }
                    .onFailure { e ->
                        _aiTaskState.value = AiTaskState.Error(friendlyErrorMessage(e, "Could not save analysis."))
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Re-analyze failed", e)
                _aiTaskState.value = AiTaskState.Error(e.localizedMessage ?: "AI analysis failed.")
            }
        }
    }

    fun updateBusinessSettings(
        name: String,
        type: String,
        city: String,
        website: String,
        language: String,
        description: String,
        bookingEnabled: Boolean
    ) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            repo.updateBusiness(
                biz.id,
                mapOf(
                    "name" to name.trim().take(120),
                    "type" to BusinessPresets.byKey(type).key,
                    "city" to city.trim().take(80),
                    "website" to website.trim().take(300),
                    "language" to language.trim().ifBlank { "Hinglish" }.take(40),
                    "description" to description.trim().take(1500),
                    "bookingEnabled" to bookingEnabled
                )
            ).onSuccess { showToast("Settings saved!") }
                .onFailure { showToast(friendlyErrorMessage(it, "Could not save settings.")) }
        }
    }

    fun updateSocialHandles(
        whatsappNumber: String,
        instagramHandle: String,
        instagramFollowers: Long,
        facebookPage: String,
        facebookFollowers: Long
    ) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            repo.updateBusiness(
                biz.id,
                mapOf(
                    "whatsappNumber" to whatsappNumber.trim().take(30),
                    "whatsappStatus" to if (whatsappNumber.isNotBlank()) "Connected (Direct)" else "Not configured",
                    "instagramHandle" to instagramHandle.trim().removePrefix("@").take(80),
                    "instagramFollowers" to instagramFollowers.coerceAtLeast(0L),
                    "facebookPage" to facebookPage.trim().take(200),
                    "facebookFollowers" to facebookFollowers.coerceAtLeast(0L)
                )
            ).onSuccess { showToast("Social & WhatsApp saved!") }
                .onFailure { showToast(friendlyErrorMessage(it, "Save failed.")) }
        }
    }

    fun toggleAutopilot(enabled: Boolean) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            repo.updateBusiness(biz.id, mapOf("autopilotEnabled" to enabled))
                .onSuccess { showToast(if (enabled) "Autopilot enabled!" else "Autopilot paused") }
                .onFailure { showToast(friendlyErrorMessage(it, "Failed to update autopilot.")) }
        }
    }

    fun deleteCurrentBusiness(onDeleted: () -> Unit) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            repo.deleteBusiness(biz.id)
                .onSuccess {
                    _selectedBusinessId.value = null
                    showToast("Business removed")
                    onDeleted()
                }
                .onFailure { showToast(friendlyErrorMessage(it, "Could not delete business.")) }
        }
    }

    // --- Leads ---
    fun addLead(name: String, phone: String, email: String, source: String, notes: String) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            repo.addLead(biz.id, name, phone, email, source, notes)
                .onSuccess { showToast("Lead added!") }
                .onFailure { showToast(friendlyErrorMessage(it, "Failed to add lead.")) }
        }
    }

    fun updateLeadStatus(leadId: String, status: String) {
        viewModelScope.launch {
            repo.updateLeadStatus(leadId, status)
                .onFailure { showToast(friendlyErrorMessage(it, "Failed to update lead.")) }
        }
    }

    fun scoreLeadWithAi(lead: Lead) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            _aiTaskState.value = AiTaskState.Working("Scoring ${lead.name} & drafting WhatsApp follow-up...")
            try {
                val res = ai.scoreLead(biz, lead)
                repo.updateLeadAiScore(lead.id, res)
                    .onSuccess {
                        _aiTaskState.value = AiTaskState.Done("Score: ${res.score}/100 for ${lead.name}")
                        showToast("AI score ready: ${res.score}/100")
                    }
                    .onFailure { _aiTaskState.value = AiTaskState.Error(friendlyErrorMessage(it, "Save failed.")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lead scoring failed", e)
                _aiTaskState.value = AiTaskState.Error(e.localizedMessage ?: "AI lead scoring failed.")
            }
        }
    }

    fun deleteLead(leadId: String) {
        viewModelScope.launch {
            repo.deleteLead(leadId).onSuccess { showToast("Lead deleted") }
        }
    }

    // --- Appointments ---
    fun addAppointment(
        customerName: String,
        customerPhone: String,
        service: String,
        staff: String,
        dateLabel: String,
        slotTime: String,
        notes: String
    ) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            repo.addAppointment(biz.id, customerName, customerPhone, service, staff, dateLabel, slotTime, notes)
                .onSuccess { showToast("Appointment booked for $slotTime!") }
                .onFailure { showToast(friendlyErrorMessage(it, "Booking failed.")) }
        }
    }

    fun updateAppointmentStatus(id: String, status: String) {
        viewModelScope.launch {
            repo.updateAppointmentStatus(id, status)
                .onFailure { showToast(friendlyErrorMessage(it, "Update failed.")) }
        }
    }

    fun deleteAppointment(id: String) {
        viewModelScope.launch {
            repo.deleteAppointment(id).onSuccess { showToast("Appointment deleted") }
        }
    }

    // --- Orders ---
    fun addOrder(customerName: String, customerPhone: String, items: String, amount: Double, paymentLink: String) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            repo.addOrder(biz.id, customerName, customerPhone, items, amount, paymentLink)
                .onSuccess { showToast("Order saved!") }
                .onFailure { showToast(friendlyErrorMessage(it, "Failed to save order.")) }
        }
    }

    fun updateOrderStatus(orderId: String, status: String? = null, paymentStatus: String? = null) {
        viewModelScope.launch {
            repo.updateOrder(orderId, status = status, paymentStatus = paymentStatus)
                .onFailure { showToast(friendlyErrorMessage(it, "Update failed.")) }
        }
    }

    fun deleteOrder(orderId: String) {
        viewModelScope.launch {
            repo.deleteOrder(orderId).onSuccess { showToast("Order deleted") }
        }
    }

    // --- Prescriptions ---
    fun addPrescription(
        patientName: String,
        patientPhone: String,
        age: Long?,
        gender: String,
        diagnosis: String,
        medicinesText: String,
        advice: String,
        followupDate: String,
        doctor: String
    ) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            repo.addPrescription(
                biz.id, patientName, patientPhone, age, gender,
                diagnosis, medicinesText, advice, followupDate, doctor
            ).onSuccess { showToast("Prescription saved!") }
                .onFailure { showToast(friendlyErrorMessage(it, "Save failed.")) }
        }
    }

    fun deletePrescription(id: String) {
        viewModelScope.launch {
            repo.deletePrescription(id).onSuccess { showToast("Prescription deleted") }
        }
    }

    // --- Notes ---
    fun addNote(customerName: String, customerPhone: String, body: String) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            repo.addNote(biz.id, customerName, customerPhone, body)
                .onSuccess { showToast("Note saved!") }
                .onFailure { showToast(friendlyErrorMessage(it, "Could not save note.")) }
        }
    }

    fun toggleNotePin(note: Note) {
        viewModelScope.launch {
            repo.toggleNotePin(note.id, !note.pinned)
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repo.deleteNote(noteId).onSuccess { showToast("Note deleted") }
        }
    }

    // --- Marketing / Reel Scripts ---
    fun generateScripts(idea: String, count: Int) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            _aiTaskState.value = AiTaskState.Working("Writing $count short video script(s)...")
            try {
                val latestResearch = researchReports.value.maxByOrNull { it.createdAt?.seconds ?: 0L }
                val scripts = ai.generateScripts(biz, idea, count, latestResearch)
                var saved = 0
                scripts.forEach { s ->
                    repo.addContentItem(biz.id, s).onSuccess { saved++ }
                }
                _aiTaskState.value = AiTaskState.Done("Created $saved script(s)!")
                showToast("Generated $saved new Reel script(s)!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Script generation failed", e)
                _aiTaskState.value = AiTaskState.Error(e.localizedMessage ?: "Script generation failed.")
            }
        }
    }

    fun updateContentStatus(id: String, status: String) {
        viewModelScope.launch {
            repo.updateContentStatus(id, status)
        }
    }

    fun deleteContent(id: String) {
        viewModelScope.launch {
            repo.deleteContent(id).onSuccess { showToast("Script deleted") }
        }
    }

    // --- Research ---
    fun runResearch(topic: String) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            _aiTaskState.value = AiTaskState.Working("AI is researching trends & ideas...")
            try {
                val report = ai.generateResearch(biz, topic)
                repo.addResearch(biz.id, report)
                    .onSuccess {
                        _aiTaskState.value = AiTaskState.Done("Research report saved!")
                        showToast("Research ready!")
                    }
                    .onFailure { _aiTaskState.value = AiTaskState.Error(friendlyErrorMessage(it, "Save failed.")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Research failed", e)
                _aiTaskState.value = AiTaskState.Error(e.localizedMessage ?: "Research failed.")
            }
        }
    }

    fun deleteResearch(id: String) {
        viewModelScope.launch {
            repo.deleteResearch(id).onSuccess { showToast("Report deleted") }
        }
    }

    // --- Audience & Growth Plan ---
    fun logFollowers(platform: String, count: Long) {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            repo.addAudienceSnapshot(biz.id, platform, count)
                .onSuccess {
                    if (platform.equals("instagram", true)) {
                        repo.updateBusiness(biz.id, mapOf("instagramFollowers" to count))
                    } else if (platform.equals("facebook", true)) {
                        repo.updateBusiness(biz.id, mapOf("facebookFollowers" to count))
                    }
                    showToast("Follower count logged!")
                }
                .onFailure { showToast(friendlyErrorMessage(it, "Save failed.")) }
        }
    }

    fun generateGrowthPlan() {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            _aiTaskState.value = AiTaskState.Working("Building your 7-day AI growth plan...")
            try {
                val plan = ai.generateGrowthPlan(biz)
                repo.updateBusiness(
                    biz.id,
                    mapOf(
                        "growthGoal" to plan.goal.take(400),
                        "growthReviewPlan" to plan.reviewPlan.take(600),
                        "growthRules" to (plan.rules + plan.dailyTasks).take(16)
                    )
                ).onSuccess {
                    _aiTaskState.value = AiTaskState.Done("7-day growth plan ready!")
                    showToast("Growth plan updated!")
                }.onFailure {
                    _aiTaskState.value = AiTaskState.Error(friendlyErrorMessage(it, "Failed to save plan."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Growth plan failed", e)
                _aiTaskState.value = AiTaskState.Error(e.localizedMessage ?: "Growth plan failed.")
            }
        }
    }

    // --- Autopilot (1-tap full pipeline!) ---
    fun runAutopilotNow() {
        val biz = currentBusiness() ?: return
        viewModelScope.launch {
            _aiTaskState.value = AiTaskState.Working("Running full AI autopilot cycle...")
            val steps = mutableListOf<String>()
            var ok = true
            try {
                val research = ai.generateResearch(biz, "this week's top offers & reel hooks")
                repo.addResearch(biz.id, research)
                steps.add("✓ Market research generated (${research.ideasText.size} ideas)")

                val idea = research.ideasText.firstOrNull() ?: BusinessPresets.byKey(biz.type).ideas.firstOrNull().orEmpty()
                val scripts = ai.generateScripts(
                    biz,
                    idea,
                    1,
                    ResearchReport(topic = research.topic, ideasText = research.ideasText)
                )
                scripts.forEach { repo.addContentItem(biz.id, it) }
                steps.add("✓ Short video script created (${scripts.firstOrNull()?.title ?: "Reel"})")

                val unscored = leads.value.filter { it.aiScore == null }.take(2)
                if (unscored.isNotEmpty()) {
                    unscored.forEach { l ->
                        val scored = ai.scoreLead(biz, l)
                        repo.updateLeadAiScore(l.id, scored)
                    }
                    steps.add("✓ Scored ${unscored.size} new lead(s) & drafted WhatsApp replies")
                } else {
                    steps.add("• All leads already scored")
                }

                val summary = "Autopilot completed ${steps.size} step(s) for ${biz.name}."
                repo.addAutopilotRun(biz.id, "completed", steps, summary)
                _aiTaskState.value = AiTaskState.Done(summary)
                showToast("Autopilot finished!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ok = false
                Log.e(TAG, "Autopilot failed", e)
                steps.add("✕ Error: ${e.localizedMessage ?: "AI request failed"}")
                repo.addAutopilotRun(
                    biz.id,
                    if (steps.size > 1) "partial" else "failed",
                    steps,
                    "Autopilot stopped: ${e.localizedMessage ?: "error"}"
                )
                _aiTaskState.value = AiTaskState.Error(e.localizedMessage ?: "Autopilot failed.")
            }
            if (ok) {
                repo.updateBusiness(biz.id, mapOf("autopilotEnabled" to true))
            }
        }
    }
}
