package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.LocalizedCopy
import com.example.model.PoultryListing
import com.example.model.SeedCatalog
import com.example.model.SellingMode
import com.example.ui.components.PoultryPhoto
import com.example.ui.components.formatInr
import com.example.ui.theme.BagSoftTeal
import com.example.ui.theme.BagTeal
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardBorder
import com.example.ui.theme.FarmDarkGreen
import com.example.ui.theme.FarmGreen
import com.example.ui.theme.FarmLightGreen
import com.example.ui.theme.FarmMintSurface
import com.example.ui.theme.LoadBlue
import com.example.ui.theme.LoadSoftBlue
import com.example.ui.theme.RoosterBorderOrange
import com.example.ui.theme.RoosterOrange
import com.example.ui.theme.RoosterSoftOrange
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailScreen(
    listing: PoultryListing,
    isSaved: Boolean,
    fallbackPhone: String,
    copy: LocalizedCopy,
    onClose: () -> Unit,
    onToggleSave: () -> Unit,
    onConfirmBooking: (quantity: Int, pickupOrDelivery: String, onDone: (Boolean) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val photos = remember(listing.photoKeys) {
        listing.photoKeys.ifEmpty { listOf("drawable:img_hen_siruvidai") }.take(15)
    }
    var currentPhotoIndex by remember(listing.id) { mutableIntStateOf(0) }
    var showLightbox by remember { mutableStateOf(false) }
    var showBookingSheet by remember { mutableStateOf(false) }

    val mode = listing.resolvedMode
    val sellerPhone = remember(listing.id, fallbackPhone) {
        SeedCatalog.phoneFor(listing.id, fallbackPhone)
    }

    BackHandler {
        when {
            showLightbox -> showLightbox = false
            showBookingSheet -> showBookingSheet = false
            else -> onClose()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = CanvasBg
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Header Bar
            Surface(
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("detail_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Slate900
                        )
                    }
                    Text(
                        text = listing.breed,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Slate900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row {
                        IconButton(
                            onClick = {
                                val shareText = "${listing.title} - ${formatInr(listing.priceInr)} ${listing.priceUnit} (${listing.villageTown}) on Henzhi"
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share listing"))
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Share", tint = Slate600)
                        }
                        IconButton(
                            onClick = onToggleSave,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("detail_wishlist_btn")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Save listing",
                                tint = if (isSaved) RoosterOrange else Slate500
                            )
                        }
                    }
                }
            }

            // Scrollable Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Multi-photo Gallery Viewer (up to 15 photos)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .background(Color(0xFF090D16))
                ) {
                    PoultryPhoto(
                        photoKey = photos.getOrElse(currentPhotoIndex) { photos.first() },
                        contentDescription = listing.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { showLightbox = true }
                    )

                    if (photos.size > 1) {
                        IconButton(
                            onClick = {
                                currentPhotoIndex = (currentPhotoIndex - 1 + photos.size) % photos.size
                            },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(8.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.55f)) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous photo",
                                    tint = Color.White,
                                    modifier = Modifier.padding(6.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                currentPhotoIndex = (currentPhotoIndex + 1) % photos.size
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(8.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.55f)) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next photo",
                                    tint = Color.White,
                                    modifier = Modifier.padding(6.dp)
                                )
                            }
                        }
                    }

                    // Photo Counter Badge
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.72f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Filled.CameraAlt,
                                contentDescription = null,
                                tint = FarmLightGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${currentPhotoIndex + 1} / ${photos.size}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Tap to Zoom Pill
                    Surface(
                        onClick = { showLightbox = true },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .testTag("tap_to_zoom_btn"),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.94f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.ZoomIn,
                                contentDescription = null,
                                tint = FarmGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = copy.tapToZoom,
                                color = Slate900,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Thumbnail Strip (up to 15 photos)
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F172A))
                        .padding(vertical = 8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(photos) { idx, photoKey ->
                        val active = idx == currentPhotoIndex
                        PoultryPhoto(
                            photoKey = photoKey,
                            contentDescription = "Photo ${idx + 1}",
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (active) 2.5.dp else 1.dp,
                                    color = if (active) RoosterOrange else Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { currentPhotoIndex = idx }
                        )
                    }
                }

                // Title & Price Card
                Surface(color = Color.White) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = FarmMintSurface,
                                border = BorderStroke(1.dp, FarmLightGreen)
                            ) {
                                Text(
                                    text = listing.category.uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = FarmGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = RoosterOrange,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${listing.distanceKm} km • ${listing.villageTown}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Slate500
                                )
                            }
                        }

                        Text(
                            text = listing.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Slate900
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = formatInr(listing.priceInr),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = FarmGreen
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = listing.priceUnit,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Slate500,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = RoosterSoftOrange,
                                border = BorderStroke(1.dp, RoosterBorderOrange)
                            ) {
                                Text(
                                    text = copy.farmGatePrice,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoosterOrange,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Dedicated Hens Load & Bag Breakdown Card
                if (mode == SellingMode.BAG || mode == SellingMode.LOAD) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val isLoad = mode == SellingMode.LOAD
                    Surface(color = Color.White) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isLoad) LoadSoftBlue else BagSoftTeal
                                ) {
                                    Icon(
                                        imageVector = if (isLoad) Icons.Filled.LocalShipping else Icons.Filled.ShoppingBag,
                                        contentDescription = null,
                                        tint = if (isLoad) LoadBlue else BagTeal,
                                        modifier = Modifier
                                            .padding(7.dp)
                                            .size(18.dp)
                                    )
                                }
                                Text(
                                    text = copy.loadBagSpecs.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isLoad) LoadBlue else BagTeal,
                                    letterSpacing = 0.6.sp
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SpecBox(
                                    label = if (isLoad) copy.specBirdsPerLoad else copy.specBirdsPerBag,
                                    value = if (isLoad) "${listing.birdsPerLoad} Birds" else "${listing.birdsPerBag} Birds",
                                    accent = if (isLoad) LoadBlue else BagTeal,
                                    modifier = Modifier.weight(1f)
                                )
                                SpecBox(
                                    label = if (isLoad) copy.specLoadWeight else copy.specBagWeight,
                                    value = if (isLoad) "${listing.loadWeightKg} kg" else "${listing.bagWeightKg} kg",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SpecBox(
                                    label = if (isLoad) copy.specVehicle else copy.specBagType,
                                    value = if (isLoad) listing.loadVehicleType.ifBlank { "Mini Truck" } else listing.bagType.ifBlank { "Mesh Bag" },
                                    modifier = Modifier.weight(1f)
                                )
                                SpecBox(
                                    label = copy.specTransport,
                                    value = if (listing.transportIncluded) copy.transportYes else copy.transportPickup,
                                    accent = if (listing.transportIncluded) FarmGreen else Slate600,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Poultry Specifications Grid
                Surface(color = Color.White) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = copy.birdSpecs.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Slate500,
                            letterSpacing = 0.6.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpecBox(copy.specBreed, listing.breed, modifier = Modifier.weight(1f))
                            SpecBox(copy.specWeight, listing.weightText, modifier = Modifier.weight(1f))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpecBox(copy.specAge, listing.ageText, modifier = Modifier.weight(1f))
                            val stockUnit = when (mode) {
                                SellingMode.BAG -> "Bags Ready"
                                SellingMode.LOAD -> "Loads Ready"
                                SellingMode.SINGLE -> "Ready"
                            }
                            SpecBox(
                                copy.specStock,
                                "${listing.qtyAvailable} $stockUnit",
                                accent = FarmGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpecBox(
                                copy.specVaccine,
                                listing.vaccineInfo.ifBlank { "Vaccinated" },
                                modifier = Modifier.weight(1f)
                            )
                            SpecBox(
                                copy.specFeed,
                                listing.feedType.ifBlank { "Free-Range" },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (listing.description.isNotBlank()) {
                            HorizontalDivider(color = Slate100, modifier = Modifier.padding(top = 4.dp))
                            Text(
                                text = copy.farmerNotes,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Slate900
                            )
                            Text(
                                text = listing.description,
                                fontSize = 12.sp,
                                color = Slate600,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Seller Farm Card
                Surface(color = Color.White) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(FarmGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = listing.farmName.take(2).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = listing.farmName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Slate900,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (listing.verifiedFarm) {
                                        Icon(
                                            Icons.Filled.Verified,
                                            contentDescription = null,
                                            tint = FarmGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${listing.villageTown}, ${listing.district}",
                                    fontSize = 11.sp,
                                    color = Slate500
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = FarmMintSurface
                        ) {
                            Text(
                                text = "Direct Farm",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FarmGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Sticky Bottom Action Bar (WhatsApp, Call, Book Now)
            Surface(
                color = Color.White,
                shadowElevation = 8.dp,
                border = BorderStroke(0.5.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val msg = Uri.encode("Hello ${listing.farmName}, I saw '${listing.title}' on Henzhi (${formatInr(listing.priceInr)} ${listing.priceUnit}). Is it available?")
                            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91$sellerPhone?text=$msg"))
                            runCatching { context.startActivity(waIntent) }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("whatsapp_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FarmDarkGreen),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(copy.whatsappBtn, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91$sellerPhone"))
                            runCatching { context.startActivity(dialIntent) }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("call_seller_btn"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, FarmGreen),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, tint = FarmGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(copy.callBtn, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = FarmGreen, maxLines = 1)
                    }

                    Button(
                        onClick = { showBookingSheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("book_now_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoosterOrange),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text(copy.bookBtn, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                }
            }
        }
    }

    if (showLightbox) {
        PhotoLightboxDialog(
            photos = photos,
            initialIndex = currentPhotoIndex,
            hint = copy.zoomHint,
            onDismiss = { showLightbox = false }
        )
    }

    if (showBookingSheet) {
        var qty by remember(listing.id) { mutableIntStateOf(if (mode == SellingMode.SINGLE) 2.coerceAtMost(listing.qtyAvailable) else 1) }
        var deliveryMode by remember(listing.id) {
            mutableStateOf(if (listing.transportIncluded) "FARM_DELIVERY" else "FARM_PICKUP")
        }
        var isSubmitting by remember { mutableStateOf(false) }

        val totalBirds = when (mode) {
            SellingMode.BAG -> qty * listing.birdsPerBag.coerceAtLeast(1)
            SellingMode.LOAD -> qty * listing.birdsPerLoad.coerceAtLeast(1)
            SellingMode.SINGLE -> qty
        }
        val totalWeight = when (mode) {
            SellingMode.BAG -> qty * listing.bagWeightKg
            SellingMode.LOAD -> qty * listing.loadWeightKg
            SellingMode.SINGLE -> {
                val parsed = Regex("""(\d+(\.\d+)?)""").find(listing.weightText)?.value?.toDoubleOrNull() ?: 1.5
                if (listing.weightText.contains("g", ignoreCase = true) && !listing.weightText.contains("kg", ignoreCase = true)) {
                    qty * (parsed / 1000.0)
                } else {
                    qty * parsed
                }
            }
        }
        val totalAmount = qty * listing.priceInr

        ModalBottomSheet(
            onDismissRequest = { showBookingSheet = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = copy.bookModalTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate900
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = FarmMintSurface,
                    border = BorderStroke(1.dp, FarmLightGreen)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PoultryPhoto(
                            photoKey = photos.first(),
                            contentDescription = listing.title,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = listing.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Slate900,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatInr(listing.priceInr)} ${listing.priceUnit}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FarmGreen
                            )
                        }
                    }
                }

                // Quantity Stepper
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Slate100,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = copy.selectQty,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = { if (qty > 1) qty -= 1 },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, CardBorder)
                                ) {
                                    Icon(
                                        Icons.Filled.Remove,
                                        contentDescription = "Decrease quantity",
                                        modifier = Modifier.padding(6.dp)
                                    )
                                }
                            }
                            Text(
                                text = "$qty",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Slate900
                            )
                            IconButton(
                                onClick = { if (qty < listing.qtyAvailable) qty += 1 },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, CardBorder)
                                ) {
                                    Icon(
                                        Icons.Filled.Add,
                                        contentDescription = "Increase quantity",
                                        modifier = Modifier.padding(6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Pickup vs Delivery Toggle
                if (listing.transportIncluded || mode == SellingMode.LOAD || mode == SellingMode.BAG) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isPickup = deliveryMode == "FARM_PICKUP"
                        Surface(
                            onClick = { deliveryMode = "FARM_PICKUP" },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isPickup) FarmGreen else Slate100,
                            border = BorderStroke(1.dp, if (isPickup) FarmGreen else CardBorder)
                        ) {
                            Text(
                                text = copy.farmPickupOpt,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPickup) Color.White else Slate600,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                            )
                        }
                        Surface(
                            onClick = { deliveryMode = "FARM_DELIVERY" },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (!isPickup) LoadBlue else Slate100,
                            border = BorderStroke(1.dp, if (!isPickup) LoadBlue else CardBorder)
                        ) {
                            Text(
                                text = copy.farmDeliveryOpt,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!isPickup) Color.White else Slate600,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                            )
                        }
                    }
                }

                // Live Totals Summary
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(copy.estBirdsTotal, fontSize = 12.sp, color = Slate500)
                        Text("$totalBirds Birds", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate900)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(copy.estWeightTotal, fontSize = 12.sp, color = Slate500)
                        Text(String.format(Locale.US, "%.1f kg", totalWeight), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate900)
                    }
                    HorizontalDivider(color = Slate100, modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(copy.estTotal, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Slate600)
                        Text(
                            text = formatInr(totalAmount),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FarmGreen
                        )
                    }
                }

                Button(
                    onClick = {
                        isSubmitting = true
                        onConfirmBooking(qty, deliveryMode) { ok ->
                            isSubmitting = false
                            if (ok) showBookingSheet = false
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_booking_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FarmGreen)
                ) {
                    Text(
                        text = if (isSubmitting) "Booking..." else copy.confirmBookBtn,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SpecBox(
    label: String,
    value: String,
    accent: Color = Slate900,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = CanvasBg,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Slate400,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PhotoLightboxDialog(
    photos: List<String>,
    initialIndex: Int,
    hint: String,
    onDismiss: () -> Unit
) {
    var index by remember { mutableIntStateOf(initialIndex) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(index) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val nextScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = nextScale
                            if (nextScale > 1f) {
                                offsetX += pan.x
                                offsetY += pan.y
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                PoultryPhoto(
                    photoKey = photos.getOrElse(index) { photos.first() },
                    contentDescription = "Zoomed photo ${index + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offsetX
                            translationY = offsetY
                        }
                )
            }

            // Top Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.18f)) {
                        Text(
                            text = "${index + 1} / ${photos.size}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.18f)) {
                        Text(
                            text = String.format(Locale.US, "%.1fx", scale),
                            color = FarmLightGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Close lightbox",
                            tint = Color.White,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }

            if (photos.size > 1) {
                IconButton(
                    onClick = {
                        index = (index - 1 + photos.size) % photos.size
                        scale = 1f; offsetX = 0f; offsetY = 0f
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(8.dp)
                ) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous",
                            tint = Color.White,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        index = (index + 1) % photos.size
                        scale = 1f; offsetX = 0f; offsetY = 0f
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(8.dp)
                ) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }

            // Bottom Zoom Controls
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = hint,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(
                            onClick = {
                                scale = (scale - 0.5f).coerceAtLeast(1f)
                                if (scale == 1f) { offsetX = 0f; offsetY = 0f }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Filled.ZoomOut, contentDescription = "Zoom out", tint = Color.White)
                        }
                        Surface(
                            onClick = { scale = 1f; offsetX = 0f; offsetY = 0f },
                            shape = CircleShape,
                            color = FarmGreen
                        ) {
                            Text(
                                text = "1x Reset",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(
                            onClick = { scale = (scale + 0.5f).coerceAtMost(4f) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom in", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
