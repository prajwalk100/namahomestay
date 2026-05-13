package com.example.namahomestay

data class VerificationChecklist(
    val cleanliness: Boolean = false,
    val drinkingWater: Boolean = false,
    val cleanToilet: Boolean = false,
    val lighting: Boolean = false,
    val ventilation: Boolean = false,
    val foodSafety: Boolean = false
) {
    fun isVerified(): Boolean {
        return cleanliness &&
                drinkingWater &&
                cleanToilet &&
                lighting &&
                ventilation &&
                foodSafety
    }
}

data class HomeStay(
    val id: String = "",
    val hostUid: String = "",
    val propertyName: String = "",
    val village: String = "",
    val district: String = "",
    val dailyRate: String = "",
    val imageUrl: String = "",
    val verificationChecklist: VerificationChecklist = VerificationChecklist()
)

data class DailyMenu(
    val homeStayId: String = "",
    val date: String = "",
    val description: String = "",
    val menuType: String = "Both"
)
data class Inquiry(
    val id: String = "",
    val homeStayId: String = "",
    val hostUid: String = "",
    val travellerName: String = "",
    val travellerPhone: String = "",
    val message: String = "",
    val status: String = "Pending",
    val timestamp: Long = System.currentTimeMillis()
)
data class LocalSpot(
    val id: String = "",
    val homeStayId: String = "",
    val hostUid: String = "",
    val name: String = "",
    val category: String = "",
    val distance: String = "",
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis()
)