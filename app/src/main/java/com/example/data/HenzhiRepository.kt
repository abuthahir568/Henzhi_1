package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AppLanguage
import com.example.model.BookingRecord
import com.example.model.FarmerProfile
import com.example.model.ListingCategory
import com.example.model.PoultryListing
import com.example.model.SavedListing
import com.example.model.SellingMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class HenzhiRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeActiveListings(): Flow<List<PoultryListing>> = flow {
        val uid = requireUserId()
        val path = "listings"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", "ACTIVE")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PoultryListing::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeMyListings(userId: String): Flow<List<PoultryListing>> = flow {
        val uid = requireUserId()
        require(uid == userId) { "User mismatch while observing listings." }
        val path = "listings"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PoultryListing::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeSavedIds(userId: String): Flow<Set<String>> = flow {
        val uid = requireUserId()
        require(uid == userId) { "User mismatch while observing saved items." }
        val path = "users/$uid/saved"
        emitAll(
            db.collection("users").document(uid).collection("saved")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedListing::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).mapNotNull { saved -> saved.listingId.ifBlank { saved.id }.takeIf { it.isNotBlank() } }
                        .toSet()
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeBookings(userId: String): Flow<List<BookingRecord>> = flow {
        val uid = requireUserId()
        require(uid == userId) { "User mismatch while observing bookings." }
        val path = "users/$uid/bookings"
        emitAll(
            db.collection("users").document(uid).collection("bookings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BookingRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeProfile(userId: String): Flow<FarmerProfile?> = flow {
        val uid = requireUserId()
        require(uid == userId) { "User mismatch while observing profile." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            FarmerProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    suspend fun createListing(listing: PoultryListing): Result<String> {
        var docPath = "listings"
        return try {
            val uid = requireUserId()
            val cleanTitle = listing.title.trim().take(120)
            val cleanFarm = listing.farmName.trim().take(80)
            val cleanVillage = listing.villageTown.trim().take(80)
            val cleanDistrict = listing.district.trim().ifBlank { "Tirunelveli" }.take(60)
            val cleanBreed = listing.breed.trim().take(60)
            val cleanWeight = listing.weightText.trim().take(30)
            val cleanAge = listing.ageText.trim().take(30)
            val cleanPhotos = listing.photoKeys.take(15).map { it.take(500) }
                .ifEmpty { listOf("drawable:img_hen_siruvidai") }

            require(cleanTitle.length >= 3) { "Title must be at least 3 characters." }
            require(cleanFarm.length >= 2) { "Farm name must be at least 2 characters." }
            require(cleanVillage.length >= 2) { "Village/Town must be at least 2 characters." }
            require(cleanBreed.length >= 2) { "Breed must be at least 2 characters." }
            require(cleanWeight.isNotEmpty()) { "Weight is required." }
            require(cleanAge.isNotEmpty()) { "Age is required." }
            require(listing.qtyAvailable in 1..100000) { "Quantity must be between 1 and 100,000." }
            require(listing.priceInr in 1..10000000) { "Price must be at least ₹1." }

            val validCategory = ListingCategory.fromId(listing.category).id
            val validMode = SellingMode.fromRaw(listing.sellingMode).code
            val validUnit = listing.priceUnit.takeIf {
                it in setOf("/ bird", "/ kg", "/ bag", "/ load", "/ egg", "/ chick", "/ lot")
            } ?: "/ bird"

            val docRef = db.collection("listings").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "farmName" to cleanFarm,
                "villageTown" to cleanVillage,
                "district" to cleanDistrict,
                "title" to cleanTitle,
                "category" to validCategory,
                "sellingMode" to validMode,
                "breed" to cleanBreed,
                "weightText" to cleanWeight,
                "ageText" to cleanAge,
                "qtyAvailable" to listing.qtyAvailable,
                "priceInr" to listing.priceInr,
                "priceUnit" to validUnit,
                "birdsPerBag" to listing.birdsPerBag.coerceIn(0, 500),
                "bagWeightKg" to listing.bagWeightKg.coerceIn(0.0, 200.0),
                "bagType" to listing.bagType.trim().take(50),
                "birdsPerLoad" to listing.birdsPerLoad.coerceIn(0, 10000),
                "loadWeightKg" to listing.loadWeightKg.coerceIn(0.0, 20000.0),
                "loadVehicleType" to listing.loadVehicleType.trim().take(50),
                "transportIncluded" to listing.transportIncluded,
                "vaccineInfo" to listing.vaccineInfo.trim().take(80),
                "feedType" to listing.feedType.trim().take(80),
                "description" to listing.description.trim().take(600),
                "photoKeys" to cleanPhotos,
                "distanceKm" to listing.distanceKm.coerceIn(0.0, 2000.0),
                "verifiedFarm" to listing.verifiedFarm,
                "status" to "ACTIVE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markListingSold(listingId: String): Result<Unit> {
        val docPath = "listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank()) { "Listing ID cannot be blank" }
            db.document(docPath)
                .update(
                    mapOf(
                        "status" to "SOLD",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteListing(listingId: String): Result<Unit> {
        val docPath = "listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank()) { "Listing ID cannot be blank" }
            db.document(docPath).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleSaved(listingId: String, currentlySaved: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/saved/$listingId"
        return try {
            val uid = requireUserId()
            require(listingId.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) { "Invalid listing ID" }
            val docRef = db.collection("users").document(uid).collection("saved").document(listingId)
            docPath = docRef.path
            if (currentlySaved) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "listingId" to listingId,
                        "savedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createBooking(booking: BookingRecord): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/bookings"
        return try {
            val uid = requireUserId()
            require(booking.listingId.isNotBlank()) { "Listing ID is required" }
            require(booking.quantity in 1..10000) { "Quantity must be between 1 and 10,000" }
            require(booking.totalBirds in 1..100000) { "Total birds must be positive" }
            require(booking.totalPriceInr in 1..50000000) { "Total price must be positive" }

            val docRef = db.collection("users").document(uid).collection("bookings").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "listingId" to booking.listingId.take(128),
                "listingTitle" to booking.listingTitle.trim().take(120),
                "farmName" to booking.farmName.trim().take(80),
                "sellingMode" to SellingMode.fromRaw(booking.sellingMode).code,
                "quantity" to booking.quantity,
                "totalBirds" to booking.totalBirds,
                "totalWeightKg" to booking.totalWeightKg.coerceIn(0.0, 50000.0),
                "totalPriceInr" to booking.totalPriceInr,
                "bookingUnit" to booking.bookingUnit.trim().take(20),
                "pickupOrDelivery" to if (booking.pickupOrDelivery == "FARM_DELIVERY") "FARM_DELIVERY" else "FARM_PICKUP",
                "status" to "CONFIRMED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBookingStatus(bookingId: String, newStatus: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(newStatus in setOf("COMPLETED", "CANCELLED")) { "Invalid target booking status" }
            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertProfile(
        farmName: String,
        villageTown: String,
        phone: String,
        preferredLang: AppLanguage,
        existingProfile: FarmerProfile?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val cleanFarm = farmName.trim().ifBlank { "My Poultry Farm" }.take(80)
            val cleanVillage = villageTown.trim().ifBlank { "Thisaiyanvilai" }.take(80)
            val cleanPhone = phone.trim().take(20)

            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            if (existingProfile == null) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "farmName" to cleanFarm,
                        "villageTown" to cleanVillage,
                        "phone" to cleanPhone,
                        "preferredLang" to preferredLang.code,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "farmName" to cleanFarm,
                        "villageTown" to cleanVillage,
                        "phone" to cleanPhone,
                        "preferredLang" to preferredLang.code,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
