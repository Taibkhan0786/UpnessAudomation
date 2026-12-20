package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class Business(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val type: String = "other",
    val city: String = "",
    val website: String = "",
    val language: String = "Hinglish",
    val description: String = "",
    val bookingEnabled: Boolean = true,
    val autopilotEnabled: Boolean = false,
    val whatsappNumber: String = "",
    val whatsappStatus: String = "Not configured",
    val instagramHandle: String = "",
    val instagramFollowers: Long = 0L,
    val facebookPage: String = "",
    val facebookFollowers: Long = 0L,
    val aiSummary: String = "",
    val aiTone: String = "",
    val aiAudience: List<String> = emptyList(),
    val aiServices: List<String> = emptyList(),
    val aiUsp: List<String> = emptyList(),
    val aiContentPillars: List<String> = emptyList(),
    val aiLeadSources: List<String> = emptyList(),
    val aiChannels: List<String> = emptyList(),
    val aiKpis: List<String> = emptyList(),
    val setupPayments: String = "",
    val setupOrders: String = "",
    val setupFollowers: String = "",
    val setupReviews: String = "",
    val growthGoal: String = "",
    val growthReviewPlan: String = "",
    val growthRules: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Lead(
    @DocumentId val id: String = "",
    val userId: String = "",
    val businessId: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val source: String = "",
    val notes: String = "",
    val status: String = "new",
    val aiScore: Long? = null,
    val aiReason: String = "",
    val aiFollowup: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Appointment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val businessId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val service: String = "",
    val staff: String = "",
    val dateLabel: String = "",
    val slotTime: String = "",
    val status: String = "booked",
    val source: String = "app",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val businessId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val items: String = "",
    val amount: Double = 0.0,
    val status: String = "pending",
    val paymentStatus: String = "unpaid",
    val paymentLink: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Prescription(
    @DocumentId val id: String = "",
    val userId: String = "",
    val businessId: String = "",
    val patientName: String = "",
    val patientPhone: String = "",
    val age: Long? = null,
    val gender: String = "",
    val diagnosis: String = "",
    val medicinesText: String = "",
    val advice: String = "",
    val followupDate: String = "",
    val doctor: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Note(
    @DocumentId val id: String = "",
    val userId: String = "",
    val businessId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val body: String = "",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContentItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val businessId: String = "",
    val title: String = "",
    val platform: String = "Instagram Reels",
    val durationSec: Long = 30L,
    val hook: String = "",
    val cta: String = "",
    val postCaption: String = "",
    val status: String = "draft",
    val hashtags: List<String> = emptyList(),
    val scenesText: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ResearchReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val businessId: String = "",
    val topic: String = "",
    val trendsText: List<String> = emptyList(),
    val ideasText: List<String> = emptyList(),
    val keywords: List<String> = emptyList(),
    val competitorAngles: List<String> = emptyList(),
    val bestTimes: List<String> = emptyList(),
    val offers: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AudienceSnapshot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val businessId: String = "",
    val platform: String = "instagram",
    val followers: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AutopilotRun(
    @DocumentId val id: String = "",
    val userId: String = "",
    val businessId: String = "",
    val status: String = "completed",
    val stepsText: List<String> = emptyList(),
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// AI response models
data class BusinessAnalysisResult(
    val summary: String,
    val tone: String,
    val audience: List<String>,
    val services: List<String>,
    val usp: List<String>,
    val contentPillars: List<String>,
    val leadSources: List<String>,
    val channels: List<String>,
    val kpis: List<String>,
    val setupPayments: String,
    val setupOrders: String,
    val setupFollowers: String,
    val setupReviews: String
)

data class ResearchResult(
    val topic: String,
    val trendsText: List<String>,
    val ideasText: List<String>,
    val keywords: List<String>,
    val competitorAngles: List<String>,
    val bestTimes: List<String>,
    val offers: List<String>
)

data class GeneratedScript(
    val title: String,
    val platform: String,
    val durationSec: Long,
    val hook: String,
    val cta: String,
    val postCaption: String,
    val hashtags: List<String>,
    val scenesText: List<String>
)

data class LeadScoreResult(
    val score: Long,
    val reason: String,
    val followup: String
)

data class GrowthPlanResult(
    val goal: String,
    val reviewPlan: String,
    val rules: List<String>,
    val dailyTasks: List<String>
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data class Working(val label: String) : AiTaskState
    data class Done(val message: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}
