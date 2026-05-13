package com.example.namahomestay

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeStayRepository {

    private val db = FirebaseFirestore.getInstance()

    suspend fun saveHomeStay(homeStay: HomeStay): String {
        val docRef = if (homeStay.id.isEmpty()) {
            db.collection("homestays").document()
        } else {
            db.collection("homestays").document(homeStay.id)
        }

        val finalHomeStay = homeStay.copy(id = docRef.id)
        docRef.set(finalHomeStay).await()

        return docRef.id

    }


    fun listenHostHomeStays(
        hostUid: String,
        onResult: (List<HomeStay>) -> Unit
    ) {
        db.collection("homestays")
            .whereEqualTo("hostUid", hostUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                val list = snapshot?.documents?.mapNotNull {
                    it.toObject(HomeStay::class.java)
                } ?: emptyList()

                onResult(list)
            }
    }

    suspend fun saveDailyMenu(menu: DailyMenu) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val docId = "${menu.homeStayId}_$today"

        db.collection("homestays")
            .document(menu.homeStayId)
            .collection("menus")
            .document(docId)
            .set(menu.copy(date = today))
            .await()
    }

    fun listenLatestMenu(
        homeStayId: String,
        onResult: (DailyMenu?) -> Unit
    ) {
        db.collection("homestays")
            .document(homeStayId)
            .collection("menus")
            .orderBy("date", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                val menu = snapshot?.documents?.firstOrNull()
                    ?.toObject(DailyMenu::class.java)

                onResult(menu)
            }
    }

    fun listenHomeStays(onResult: (List<HomeStay>) -> Unit) {
        db.collection("homestays")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                val list = snapshot?.documents?.mapNotNull {
                    it.toObject(HomeStay::class.java)
                } ?: emptyList()

                onResult(list)
            }
    }

    suspend fun sendInquiry(inquiry: Inquiry): String {
        val docRef = db.collection("inquiries").document()
        val finalInquiry = inquiry.copy(id = docRef.id)
        docRef.set(finalInquiry).await()
        return docRef.id
    }

    fun listenHostInquiries(
        hostUid: String,
        onResult: (List<Inquiry>) -> Unit
    ) {
        db.collection("inquiries")
            .whereEqualTo("hostUid", hostUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                val list = snapshot?.documents?.mapNotNull {
                    it.toObject(Inquiry::class.java)
                }?.sortedByDescending {
                    it.timestamp
                } ?: emptyList()

                onResult(list)
            }
    }

    suspend fun updateInquiryStatus(
        inquiryId: String,
        status: String
    ) {
        db.collection("inquiries")
            .document(inquiryId)
            .update("status", status)
            .await()
    }

    suspend fun saveLocalSpot(spot: LocalSpot): String {
        val docRef = db.collection("localSpots").document()
        val finalSpot = spot.copy(id = docRef.id)
        docRef.set(finalSpot).await()
        return docRef.id
    }

    fun listenHostLocalSpots(
        hostUid: String,
        onResult: (List<LocalSpot>) -> Unit
    ) {
        db.collection("localSpots")
            .whereEqualTo("hostUid", hostUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                val list = snapshot?.documents?.mapNotNull {
                    it.toObject(LocalSpot::class.java)
                }?.sortedByDescending {
                    it.timestamp
                } ?: emptyList()

                onResult(list)
            }
    }

    fun listenSpotsForHomeStay(
        homeStayId: String,
        onResult: (List<LocalSpot>) -> Unit
    ) {
        db.collection("localSpots")
            .whereEqualTo("homeStayId", homeStayId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                val list = snapshot?.documents?.mapNotNull {
                    it.toObject(LocalSpot::class.java)
                } ?: emptyList()

                onResult(list)
            }
    }
}