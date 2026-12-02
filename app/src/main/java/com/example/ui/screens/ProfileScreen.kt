package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookingRecord
import com.example.model.FarmerProfile
import com.example.model.LocalizedCopy
import com.example.model.PoultryListing
import com.example.model.SellingMode
import com.example.model.UiState
import com.example.ui.components.PoultryPhoto
import com.example.ui.components.formatInr
import com.example.ui.theme.BagSoftTeal
import com.example.ui.theme.BagTeal
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.FarmGreen
import com.example.ui.theme.FarmLightGreen
import com.example.ui.theme.FarmMintSurface
import com.example.ui.theme.LoadBlue
import com.example.ui.theme.LoadSoftBlue
import com.example.ui.theme.RoosterOrange
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900

@Composable
fun ProfileScreen(
    profile: FarmerProfile?,
    defaultFarmName: String,
    defaultVillage: String,
    defaultPhone: String,
    myListingsState: UiState<List<PoultryListing>>,
    bookingsState: UiState<List<BookingRecord>>,
    savedCount: Int,
    copy: LocalizedCopy,
    onOpenSell: () -> Unit,
    onOpenListing: (String) -> Unit,
    onMarkSold: (String) -> Unit,
    onDeleteListing: (String) -> Unit,
    onUpdateBookingStatus: (String, String) -> Unit,
    onSaveProfile: (String, String, String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditDialog by remember { mutableStateOf(false) }

    val farmName = profile?.farmName?.ifBlank { null } ?: defaultFarmName
    val village = profile?.villageTown?.ifBlank { null } ?: defaultVillage
    val phone = profile?.phone?.ifBlank { null } ?: defaultPhone

    val myListings = (myListingsState as? UiState.Success)?.data ?: emptyList()
    val bookings = (bookingsState as? UiState.Success)?.data ?: emptyList()

    val initials = remember(farmName) {
        farmName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
            .ifBlank { "HF" }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = copy.farmerProfile,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate900
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onOpenSell,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoosterOrange),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(copy.newPost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = copy.signOutLabel,
                            tint = Slate600
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Identity & Stats Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(FarmGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = farmName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Slate900,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = null,
                                        tint = FarmGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "$village • +91 $phone",
                                    fontSize = 12.sp,
                                    color = Slate500
                                )
                            }
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.testTag("edit_profile_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit farm profile",
                                    tint = FarmGreen
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Slate100
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProfileStatBox(
                                value = "${myListings.size}",
                                label = copy.activeAds,
                                accent = FarmGreen,
                                modifier = Modifier.weight(1f)
                            )
                            ProfileStatBox(
                                value = "${bookings.size}",
                                label = copy.myBookings,
                                accent = LoadBlue,
                                modifier = Modifier.weight(1f)
                            )
                            ProfileStatBox(
                                value = "$savedCount",
                                label = copy.savedCountLabel,
                                accent = RoosterOrange,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // My Farm Listings Section
            item {
                Text(
                    text = copy.myListings.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate600,
                    letterSpacing = 0.6.sp
                )
            }

            if (myListings.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Post birds, mesh bags, or full hens loads to reach nearby buyers.",
                                fontSize = 12.sp,
                                color = Slate500,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = onOpenSell) {
                                Text("+ ${copy.sellBtnShort}", color = RoosterOrange, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            } else {
                items(myListings, key = { it.id }) { listing ->
                    MyListingRow(
                        listing = listing,
                        copy = copy,
                        onOpen = { onOpenListing(listing.id) },
                        onMarkSold = { onMarkSold(listing.id) },
                        onDelete = { onDeleteListing(listing.id) }
                    )
                }
            }

            // My Reservations / Bookings Section
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = copy.myReservations.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate600,
                    letterSpacing = 0.6.sp
                )
            }

            if (bookings.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No active bookings yet. Open any bird, bag, or hens load listing to reserve.",
                            fontSize = 12.sp,
                            color = Slate500,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(bookings, key = { it.id }) { booking ->
                    BookingCardRow(
                        booking = booking,
                        onComplete = { onUpdateBookingStatus(booking.id, "COMPLETED") },
                        onCancel = { onUpdateBookingStatus(booking.id, "CANCELLED") }
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            initialFarmName = farmName,
            initialVillage = village,
            initialPhone = phone,
            onDismiss = { showEditDialog = false },
            onSave = { f, v, p ->
                showEditDialog = false
                onSaveProfile(f, v, p)
            }
        )
    }
}

@Composable
private fun ProfileStatBox(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Slate100
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Slate500,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MyListingRow(
    listing: PoultryListing,
    copy: LocalizedCopy,
    onOpen: () -> Unit,
    onMarkSold: () -> Unit,
    onDelete: () -> Unit
) {
    val isSold = listing.status == "SOLD"
    val mode = listing.resolvedMode
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PoultryPhoto(
                photoKey = listing.photoKeys.firstOrNull().orEmpty(),
                contentDescription = listing.title,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (mode == SellingMode.BAG || mode == SellingMode.LOAD) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = if (mode == SellingMode.LOAD) LoadSoftBlue else BagSoftTeal
                        ) {
                            Text(
                                text = if (mode == SellingMode.LOAD) "LOAD" else "BAG",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (mode == SellingMode.LOAD) LoadBlue else BagTeal,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (isSold) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = Slate100
                        ) {
                            Text(
                                text = copy.soldBadge,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Slate600,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = listing.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatInr(listing.priceInr)} ${listing.priceUnit} • ${listing.qtyAvailable} avail",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FarmGreen
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                if (!isSold) {
                    TextButton(onClick = onMarkSold, contentPadding = PaddingValues(horizontal = 6.dp)) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = copy.markSold,
                            tint = FarmGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(copy.markSold, fontSize = 11.sp, color = FarmGreen, fontWeight = FontWeight.Bold)
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Filled.DeleteOutline,
                        contentDescription = copy.deletePost,
                        tint = ErrorRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingCardRow(
    booking: BookingRecord,
    onComplete: () -> Unit,
    onCancel: () -> Unit
) {
    val mode = SellingMode.fromRaw(booking.sellingMode)
    val isConfirmed = booking.status == "CONFIRMED"
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (mode == SellingMode.LOAD || mode == SellingMode.BAG) {
                        Icon(
                            imageVector = if (mode == SellingMode.LOAD) Icons.Filled.LocalShipping else Icons.Filled.ShoppingBag,
                            contentDescription = null,
                            tint = if (mode == SellingMode.LOAD) LoadBlue else BagTeal,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = "${booking.quantity} ${booking.bookingUnit} • ${booking.totalBirds} Birds",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Slate900
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (booking.status) {
                        "CONFIRMED" -> FarmMintSurface
                        "COMPLETED" -> LoadSoftBlue
                        else -> Slate100
                    }
                ) {
                    Text(
                        text = booking.status,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = when (booking.status) {
                            "CONFIRMED" -> FarmGreen
                            "COMPLETED" -> LoadBlue
                            else -> Slate600
                        },
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = booking.listingTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${booking.farmName} • ${if (booking.pickupOrDelivery == "FARM_DELIVERY") "Load Delivery" else "Farm Pickup"}",
                    fontSize = 11.sp,
                    color = Slate500,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatInr(booking.totalPriceInr),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FarmGreen
                )
            }

            if (isConfirmed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Text("Cancel", fontSize = 11.sp, color = Slate600, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onComplete,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FarmGreen)
                    ) {
                        Text("Mark Received", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    initialFarmName: String,
    initialVillage: String,
    initialPhone: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var farmName by remember { mutableStateOf(initialFarmName) }
    var village by remember { mutableStateOf(initialVillage) }
    var phone by remember { mutableStateOf(initialPhone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Farm Profile", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = farmName,
                    onValueChange = { farmName = it },
                    label = { Text("Farm Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = { Text("Village / Town") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(12) },
                    label = { Text("Mobile Number") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(farmName, village, phone) },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreen)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
