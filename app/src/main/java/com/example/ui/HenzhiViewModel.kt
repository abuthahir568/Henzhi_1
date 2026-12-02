package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HenzhiRepository
import com.example.model.AppLanguage
import com.example.model.BookingRecord
import com.example.model.FarmerProfile
import com.example.model.ListingCategory
import com.example.model.PoultryListing
import com.example.model.SeedCatalog
import com.example.model.SellingMode
import com.example.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    HOME, CATEGORIES, SAVED, PROFILE
}

class HenzhiViewModel(
    private val repository: HenzhiRepository,
    val currentUserId: String,
    private val userDisplayName: String
) : ViewModel() {

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _activeTab = MutableStateFlow(MainTab.HOME)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ListingCategory.ALL)
    val selectedCategory: StateFlow<ListingCategory> = _selectedCategory.asStateFlow()

    private val _selectedSellingMode = MutableStateFlow<SellingMode?>(null)
    val selectedSellingMode: StateFlow<SellingMode?> = _selectedSellingMode.asStateFlow()

    private val _maxRadiusKm = MutableStateFlow(25.0)
    val maxRadiusKm: StateFlow<Double> = _maxRadiusKm.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedListingId = MutableStateFlow<String?>(null)
    val selectedListingId: StateFlow<String?> = _selectedListingId.asStateFlow()

    private val _isSellSheetOpen = MutableStateFlow(false)
    val isSellSheetOpen: StateFlow<Boolean> = _isSellSheetOpen.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val profileState: StateFlow<FarmerProfile?> = repository.observeProfile(currentUserId)
        .catch { error ->
            unwrapOrRethrow(error, "profile")
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = null
        )

    val savedIdsState: StateFlow<Set<String>> = repository.observeSavedIds(currentUserId)
        .catch { error ->
            unwrapOrRethrow(error, "saved")
            emit(emptySet())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptySet()
        )

    val bookingsState: StateFlow<UiState<List<BookingRecord>>> = repository.observeBookings(currentUserId)
        .map<List<BookingRecord>, UiState<List<BookingRecord>>> { bookings ->
            UiState.Success(bookings.sortedByDescending { it.createdAt?.seconds ?: 0L })
        }
        .catch { error ->
            val root = unwrapOrRethrow(error, "bookings")
            emit(UiState.Error(root.message ?: "Failed to load bookings"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val myListingsState: StateFlow<UiState<List<PoultryListing>>> = repository.observeMyListings(currentUserId)
        .map<List<PoultryListing>, UiState<List<PoultryListing>>> { items ->
            UiState.Success(items.sortedByDescending { it.createdAt?.seconds ?: 0L })
        }
        .catch { error ->
            val root = unwrapOrRethrow(error, "my_listings")
            emit(UiState.Error(root.message ?: "Failed to load your listings"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val allListingsState: StateFlow<UiState<List<PoultryListing>>> = repository.observeActiveListings()
        .map<List<PoultryListing>, UiState<List<PoultryListing>>> { remote ->
            val sortedRemote = remote.sortedByDescending { it.createdAt?.seconds ?: 0L }
            UiState.Success(sortedRemote + SeedCatalog.curatedListings)
        }
        .catch { error ->
            val root = unwrapOrRethrow(error, "active_listings")
            Log.w(TAG, "Falling back to curated catalog after error: ${root.message}")
            emit(UiState.Success(SeedCatalog.curatedListings))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val filteredListings: StateFlow<List<PoultryListing>> = combine(
        allListingsState,
        selectedCategory,
        selectedSellingMode,
        maxRadiusKm,
        searchQuery
    ) { state, category, modeFilter, radiusKm, query ->
        val source = (state as? UiState.Success)?.data ?: SeedCatalog.curatedListings
        val q = query.trim().lowercase()
        source.filter { item ->
            val matchCategory = category == ListingCategory.ALL || item.category == category.id
            val matchMode = modeFilter == null || item.resolvedMode == modeFilter
            val matchRadius = radiusKm >= 999.0 || item.distanceKm <= radiusKm
            val matchQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.breed.lowercase().contains(q) ||
                item.villageTown.lowercase().contains(q) ||
                item.district.lowercase().contains(q) ||
                item.category.lowercase().contains(q) ||
                item.loadVehicleType.lowercase().contains(q) ||
                item.bagType.lowercase().contains(q)
            matchCategory && matchMode && matchRadius && matchQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = SeedCatalog.curatedListings
    )

    init {
        viewModelScope.launch {
            profileState.collect { profile ->
                if (profile != null) {
                    _language.value = AppLanguage.fromRaw(profile.preferredLang)
                }
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.EN) AppLanguage.TA else AppLanguage.EN
        _language.value = next
        showToast(if (next == AppLanguage.TA) "தமிழ் மொழி மாற்றப்பட்டது" else "Switched to English")
        val existing = profileState.value
        if (existing != null) {
            viewModelScope.launch {
                repository.upsertProfile(
                    farmName = existing.farmName,
                    villageTown = existing.villageTown,
                    phone = existing.phone,
                    preferredLang = next,
                    existingProfile = existing
                )
            }
        }
    }

    fun selectCategory(category: ListingCategory, navigateHome: Boolean = false) {
        _selectedCategory.value = category
        if (navigateHome) {
            _activeTab.value = MainTab.HOME
        }
    }

    fun selectSellingModeFilter(mode: SellingMode?) {
        _selectedSellingMode.value = mode
    }

    fun setMaxRadiusKm(radiusKm: Double) {
        _maxRadiusKm.value = radiusKm
        val msg = if (radiusKm >= 999.0) {
            if (_language.value == AppLanguage.TA) "தமிழ்நாடு முழுவதும் காட்டுகிறது" else "Showing all Tamil Nadu"
        } else {
            if (_language.value == AppLanguage.TA) "${radiusKm.toInt()} கி.மீ சுற்றளவு" else "Showing farms within ${radiusKm.toInt()} km"
        }
        showToast(msg)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun resetFilters() {
        _selectedCategory.value = ListingCategory.ALL
        _selectedSellingMode.value = null
        _maxRadiusKm.value = 999.0
        _searchQuery.value = ""
    }

    fun openListingDetail(listingId: String) {
        _selectedListingId.value = listingId
    }

    fun closeListingDetail() {
        _selectedListingId.value = null
    }

    fun openSellSheet() {
        _isSellSheetOpen.value = true
    }

    fun closeSellSheet() {
        _isSellSheetOpen.value = false
    }

    fun toggleSaved(listingId: String) {
        val currentlySaved = savedIdsState.value.contains(listingId)
        viewModelScope.launch {
            val result = repository.toggleSaved(listingId, currentlySaved)
            result.onSuccess {
                val msg = if (currentlySaved) {
                    if (_language.value == AppLanguage.TA) "சேமிப்பிலிருந்து நீக்கப்பட்டது" else "Removed from Saved"
                } else {
                    if (_language.value == AppLanguage.TA) "சேமிக்கப்பட்டது" else "Saved to shortlist"
                }
                showToast(msg)
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to update saved list")
            }
        }
    }

    fun publishListing(
        listing: PoultryListing,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.createListing(listing)
            result.onSuccess {
                _isSellSheetOpen.value = false
                _activeTab.value = MainTab.HOME
                _selectedCategory.value = ListingCategory.ALL
                _selectedSellingMode.value = null
                _maxRadiusKm.value = 999.0
                showToast(
                    if (_language.value == AppLanguage.TA)
                        "உங்கள் பதிவு வெற்றிகரமாக வெளியிடப்பட்டது!"
                    else
                        "Listing published live!"
                )
                onComplete(true)
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Could not publish listing")
                onComplete(false)
            }
        }
    }

    fun markListingSold(listingId: String) {
        viewModelScope.launch {
            repository.markListingSold(listingId)
                .onSuccess { showToast("Marked as Sold") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to update listing") }
        }
    }

    fun deleteListing(listingId: String) {
        viewModelScope.launch {
            repository.deleteListing(listingId)
                .onSuccess { showToast("Listing deleted") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to delete listing") }
        }
    }

    fun confirmBooking(
        listing: PoultryListing,
        quantity: Int,
        pickupOrDelivery: String,
        onComplete: (Boolean) -> Unit
    ) {
        val mode = listing.resolvedMode
        val totalBirds = when (mode) {
            SellingMode.BAG -> quantity * listing.birdsPerBag.coerceAtLeast(1)
            SellingMode.LOAD -> quantity * listing.birdsPerLoad.coerceAtLeast(1)
            SellingMode.SINGLE -> quantity
        }
        val totalWeightKg = when (mode) {
            SellingMode.BAG -> quantity * listing.bagWeightKg
            SellingMode.LOAD -> quantity * listing.loadWeightKg
            SellingMode.SINGLE -> {
                val parsed = Regex("""(\d+(\.\d+)?)""").find(listing.weightText)?.value?.toDoubleOrNull() ?: 1.5
                if (listing.weightText.contains("g", ignoreCase = true) && !listing.weightText.contains("kg", ignoreCase = true)) {
                    quantity * (parsed / 1000.0)
                } else {
                    quantity * parsed
                }
            }
        }
        val bookingUnit = when (mode) {
            SellingMode.BAG -> if (quantity == 1) "Bag" else "Bags"
            SellingMode.LOAD -> if (quantity == 1) "Load" else "Loads"
            SellingMode.SINGLE -> listing.priceUnit.removePrefix("/ ").replaceFirstChar { it.uppercase() }
        }
        val totalPriceInr = quantity * listing.priceInr

        val record = BookingRecord(
            userId = currentUserId,
            listingId = listing.id,
            listingTitle = listing.title,
            farmName = listing.farmName,
            sellingMode = mode.code,
            quantity = quantity,
            totalBirds = totalBirds,
            totalWeightKg = totalWeightKg,
            totalPriceInr = totalPriceInr,
            bookingUnit = bookingUnit,
            pickupOrDelivery = pickupOrDelivery,
            status = "CONFIRMED"
        )

        viewModelScope.launch {
            repository.createBooking(record)
                .onSuccess {
                    showToast(
                        if (_language.value == AppLanguage.TA)
                            "முன்பதிவு உறுதி செய்யப்பட்டது!"
                        else
                            "Farm booking confirmed!"
                    )
                    onComplete(true)
                }
                .onFailure { err ->
                    showToast(err.localizedMessage ?: "Booking failed")
                    onComplete(false)
                }
        }
    }

    fun updateBookingStatus(bookingId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateBookingStatus(bookingId, newStatus)
                .onSuccess { showToast("Booking marked $newStatus") }
                .onFailure { showToast(it.localizedMessage ?: "Could not update booking") }
        }
    }

    fun saveFarmerProfile(farmName: String, villageTown: String, phone: String) {
        viewModelScope.launch {
            repository.upsertProfile(
                farmName = farmName,
                villageTown = villageTown,
                phone = phone,
                preferredLang = _language.value,
                existingProfile = profileState.value
            ).onSuccess {
                showToast(if (_language.value == AppLanguage.TA) "பண்ணை விவரம் சேமிக்கப்பட்டது" else "Farm profile saved")
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to save profile")
            }
        }
    }

    fun defaultFarmName(): String =
        profileState.value?.farmName?.ifBlank { null }
            ?: userDisplayName.ifBlank { "Murugan Poultry Farm" }

    fun defaultVillage(): String =
        profileState.value?.villageTown?.ifBlank { null } ?: "Thisaiyanvilai"

    fun defaultPhone(): String =
        profileState.value?.phone?.ifBlank { null } ?: "9842155670"

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun unwrapOrRethrow(error: Throwable, streamName: String): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $streamName", rootError)
        return rootError
    }

    private companion object {
        const val TAG = "HenzhiVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
