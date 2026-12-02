package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String) {
    EN("en"),
    TA("ta");

    companion object {
        fun fromRaw(raw: String?): AppLanguage =
            entries.firstOrNull { it.code == raw } ?: EN
    }
}

enum class SellingMode(val code: String) {
    SINGLE("SINGLE"),
    BAG("BAG"),
    LOAD("LOAD");

    companion object {
        fun fromRaw(raw: String?): SellingMode =
            entries.firstOrNull { it.code == raw } ?: SINGLE
    }
}

enum class ListingCategory(
    val id: String,
    val en: String,
    val ta: String,
    val descEn: String,
    val descTa: String
) {
    ALL(
        id = "All",
        en = "All",
        ta = "அனைத்தும்",
        descEn = "All country poultry, loads & bags",
        descTa = "அனைத்து நாட்டுக்கோழி, லோட் & பேக்குகள்"
    ),
    HENS_LOAD_BAG(
        id = "Hens Load & Bag",
        en = "Hens Load & Bag",
        ta = "லோட் & பேக்",
        descEn = "Mesh bag packs & mini-truck hens loads",
        descTa = "கோழி பேக் & வண்டி லோட் விற்பனை"
    ),
    NATTU_KOZHI(
        id = "Nattu Kozhi",
        en = "Nattu Kozhi",
        ta = "நாட்டுக்கோழி",
        descEn = "Siruvidai & Peruvidai hens",
        descTa = "சிறுவிடை & பெருவிடை கோழிகள்"
    ),
    SEVAL_ASEEL(
        id = "Seval / Aseel",
        en = "Seval / Aseel",
        ta = "சேவல்",
        descEn = "Pure Aseel & Kattu Seval",
        descTa = "அசல் அசீல் & கட்டு சேவல்கள்"
    ),
    CHICKS(
        id = "Chicks",
        en = "Chicks",
        ta = "குஞ்சுகள்",
        descEn = "1-day to 1-month vaccinated chicks",
        descTa = "தடுப்பூசி போட்ட கோழி குஞ்சுகள்"
    ),
    COUNTRY_EGGS(
        id = "Country Eggs",
        en = "Country Eggs",
        ta = "நாட்டு முட்டை",
        descEn = "Fertile & organic brown eggs",
        descTa = "அடை & சத்தான நாட்டு முட்டைகள்"
    ),
    BULK_FARM_LOT(
        id = "Bulk Farm Lot",
        en = "Bulk Farm Lot",
        ta = "மொத்த விற்பனை",
        descEn = "50+ birds wholesale farm lots",
        descTa = "50+ கோழிகள் மொத்த பண்ணை லாட்"
    );

    companion object {
        val sellableCategories: List<ListingCategory>
            get() = entries.filter { it != ALL }

        fun fromId(id: String?): ListingCategory =
            entries.firstOrNull { it.id == id } ?: NATTU_KOZHI
    }
}

@Keep
@IgnoreExtraProperties
data class PoultryListing(
    @DocumentId val id: String = "",
    val userId: String = "",
    val farmName: String = "",
    val villageTown: String = "",
    val district: String = "Tirunelveli",
    val title: String = "",
    val category: String = ListingCategory.NATTU_KOZHI.id,
    val sellingMode: String = SellingMode.SINGLE.code,
    val breed: String = "",
    val weightText: String = "",
    val ageText: String = "",
    val qtyAvailable: Int = 1,
    val priceInr: Int = 0,
    val priceUnit: String = "/ bird",
    val birdsPerBag: Int = 0,
    val bagWeightKg: Double = 0.0,
    val bagType: String = "",
    val birdsPerLoad: Int = 0,
    val loadWeightKg: Double = 0.0,
    val loadVehicleType: String = "",
    val transportIncluded: Boolean = false,
    val vaccineInfo: String = "",
    val feedType: String = "",
    val description: String = "",
    val photoKeys: List<String> = emptyList(),
    val distanceKm: Double = 0.0,
    val verifiedFarm: Boolean = false,
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedMode: SellingMode
        get() = SellingMode.fromRaw(sellingMode)
}

@Keep
@IgnoreExtraProperties
data class FarmerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val farmName: String = "",
    val villageTown: String = "",
    val phone: String = "",
    val preferredLang: String = AppLanguage.EN.code,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedListing(
    @DocumentId val id: String = "",
    val listingId: String = "",
    @ServerTimestamp val savedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookingRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val listingId: String = "",
    val listingTitle: String = "",
    val farmName: String = "",
    val sellingMode: String = SellingMode.SINGLE.code,
    val quantity: Int = 1,
    val totalBirds: Int = 1,
    val totalWeightKg: Double = 0.0,
    val totalPriceInr: Int = 0,
    val bookingUnit: String = "Bird",
    val pickupOrDelivery: String = "FARM_PICKUP",
    val status: String = "CONFIRMED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
