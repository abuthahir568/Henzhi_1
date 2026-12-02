package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ListingCategory
import com.example.model.LocalizedCopy
import com.example.model.PoultryListing
import com.example.model.SeedCatalog
import com.example.model.SellingMode
import com.example.ui.components.PoultryPhoto
import com.example.ui.theme.BagSoftTeal
import com.example.ui.theme.BagTeal
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorSoftRed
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SellListingScreen(
    currentUserId: String,
    defaultFarmName: String,
    defaultVillage: String,
    copy: LocalizedCopy,
    onClose: () -> Unit,
    onPublish: (PoultryListing, onComplete: (Boolean) -> Unit) -> Unit
) {
    val photos = remember { mutableStateListOf<String>() }
    var sampleCounter by remember { mutableIntStateOf(0) }

    var sellingMode by remember { mutableStateOf(SellingMode.BAG) }
    var category by remember { mutableStateOf(ListingCategory.HENS_LOAD_BAG) }
    var title by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("Siruvidai") }
    var weightText by remember { mutableStateOf("18 kg / bag") }
    var ageText by remember { mutableStateOf("7 Months") }
    var qtyText by remember { mutableStateOf("10") }
    var priceText by remember { mutableStateOf("6500") }
    var priceUnit by remember { mutableStateOf("/ bag") }

    // Bag selling fields
    var birdsPerBagText by remember { mutableStateOf("10") }
    var bagWeightKgText by remember { mutableStateOf("18") }
    var bagType by remember { mutableStateOf("Breathable Mesh Bag") }

    // Hens Load selling fields
    var birdsPerLoadText by remember { mutableStateOf("120") }
    var loadWeightKgText by remember { mutableStateOf("210") }
    var loadVehicleType by remember { mutableStateOf("Tata Ace Mini Truck") }
    var transportIncluded by remember { mutableStateOf(true) }

    var farmName by remember { mutableStateOf(defaultFarmName) }
    var villageTown by remember { mutableStateOf(defaultVillage) }
    var district by remember { mutableStateOf("Tirunelveli") }
    var notes by remember { mutableStateOf("") }

    var validationError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    var categoryExpanded by remember { mutableStateOf(false) }
    var unitExpanded by remember { mutableStateOf(false) }
    var bagTypeExpanded by remember { mutableStateOf(false) }
    var vehicleExpanded by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (up to 15 photos)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 15)
    ) { uris ->
        uris.forEach { uri ->
            if (photos.size < 15) {
                photos.add(uri.toString())
            }
        }
    }

    BackHandler(onBack = onClose)

    fun switchMode(newMode: SellingMode) {
        sellingMode = newMode
        when (newMode) {
            SellingMode.SINGLE -> {
                if (category == ListingCategory.HENS_LOAD_BAG) {
                    category = ListingCategory.NATTU_KOZHI
                }
                priceUnit = "/ bird"
                weightText = "1.8 kg"
                if (priceText == "6500" || priceText == "72000") priceText = "680"
                if (qtyText == "10" || qtyText == "2") qtyText = "20"
            }
            SellingMode.BAG -> {
                category = ListingCategory.HENS_LOAD_BAG
                priceUnit = "/ bag"
                weightText = "${bagWeightKgText.ifBlank { "18" }} kg / bag"
                if (priceText == "680" || priceText == "72000") priceText = "6500"
                if (qtyText == "20" || qtyText == "2") qtyText = "10"
            }
            SellingMode.LOAD -> {
                category = ListingCategory.HENS_LOAD_BAG
                priceUnit = "/ load"
                weightText = "${loadWeightKgText.ifBlank { "210" }} kg load"
                if (priceText == "680" || priceText == "6500") priceText = "72000"
                if (qtyText == "20" || qtyText == "10") qtyText = "2"
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = CanvasBg
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Green Header
            Surface(color = FarmGreen, shadowElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Surface(shape = RoundedCornerShape(10.dp), color = Color.White.copy(alpha = 0.18f)) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                    modifier = Modifier.padding(6.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = copy.sellScreenTitle,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = copy.sellScreenSub,
                                fontSize = 10.sp,
                                color = FarmLightGreen
                            )
                        }
                    }

                    Surface(shape = CircleShape, color = Color.White) {
                        Text(
                            text = "${photos.size} / 15",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FarmGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 15-Photo Picker Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = copy.uploadPhotosTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Slate900
                                )
                                Text(
                                    text = copy.uploadPhotosSub,
                                    fontSize = 10.sp,
                                    color = Slate500
                                )
                            }
                            Surface(
                                onClick = {
                                    if (photos.size < 15) {
                                        val sampleList = SeedCatalog.sampleDrawableKeys
                                        photos.add(sampleList[sampleCounter % sampleList.size])
                                        sampleCounter += 1
                                    }
                                },
                                modifier = Modifier.testTag("add_sample_photo_btn"),
                                shape = RoundedCornerShape(10.dp),
                                color = FarmMintSurface,
                                border = BorderStroke(1.dp, FarmLightGreen)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = FarmGreen,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "+ Sample",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FarmGreen
                                    )
                                }
                            }
                        }

                        FlowRow(
                            maxItemsInEachRow = 4,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = {
                                    if (photos.size < 15) {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .size(76.dp)
                                    .testTag("pick_photos_btn"),
                                shape = RoundedCornerShape(12.dp),
                                color = FarmMintSurface,
                                border = BorderStroke(1.5.dp, FarmGreen.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = FarmGreen, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(copy.addPhoto, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = FarmGreen)
                                }
                            }

                            photos.forEachIndexed { idx, key ->
                                Box(modifier = Modifier.size(76.dp)) {
                                    PoultryPhoto(
                                        photoKey = key,
                                        contentDescription = "Selected photo ${idx + 1}",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    if (idx == 0) {
                                        Surface(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(4.dp),
                                            shape = RoundedCornerShape(4.dp),
                                            color = FarmGreen
                                        ) {
                                            Text(
                                                text = "COVER",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = { photos.removeAt(idx) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(3.dp)
                                            .size(20.dp),
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.7f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Filled.Close,
                                                contentDescription = "Remove photo",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Selling Format Selector (Single vs Bag Selling vs Hens Load)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = copy.sellingModeHeading,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Slate900
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SellingModeOption(
                                title = copy.modeSingle,
                                selected = sellingMode == SellingMode.SINGLE,
                                accent = FarmGreen,
                                icon = {
                                    Icon(Icons.Filled.Pets, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                onClick = { switchMode(SellingMode.SINGLE) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sell_mode_single")
                            )
                            SellingModeOption(
                                title = copy.modeBag,
                                selected = sellingMode == SellingMode.BAG,
                                accent = BagTeal,
                                icon = {
                                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                onClick = { switchMode(SellingMode.BAG) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sell_mode_bag")
                            )
                            SellingModeOption(
                                title = copy.modeLoad,
                                selected = sellingMode == SellingMode.LOAD,
                                accent = LoadBlue,
                                icon = {
                                    Icon(Icons.Filled.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                onClick = { switchMode(SellingMode.LOAD) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sell_mode_load")
                            )
                        }

                        // Conditional Bag Selling Configuration
                        if (sellingMode == SellingMode.BAG) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BagSoftTeal.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, BagTeal.copy(alpha = 0.3f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = birdsPerBagText,
                                            onValueChange = { birdsPerBagText = it.filter { c -> c.isDigit() } },
                                            label = { Text(copy.lblBirdsPerBag, fontSize = 11.sp) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = bagWeightKgText,
                                            onValueChange = {
                                                bagWeightKgText = it
                                                weightText = "${it.ifBlank { "18" }} kg / bag"
                                            },
                                            label = { Text(copy.lblBagWeightKg, fontSize = 11.sp) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    ExposedDropdownMenuBox(
                                        expanded = bagTypeExpanded,
                                        onExpandedChange = { bagTypeExpanded = !bagTypeExpanded }
                                    ) {
                                        OutlinedTextField(
                                            value = bagType,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text(copy.lblBagType, fontSize = 11.sp) },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bagTypeExpanded) },
                                            modifier = Modifier
                                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                                .fillMaxWidth()
                                        )
                                        ExposedDropdownMenu(
                                            expanded = bagTypeExpanded,
                                            onDismissRequest = { bagTypeExpanded = false }
                                        ) {
                                            listOf("Breathable Mesh Bag", "Ventilated Crate Bag", "Woven Poultry Sack").forEach { option ->
                                                DropdownMenuItem(
                                                    text = { Text(option) },
                                                    onClick = {
                                                        bagType = option
                                                        bagTypeExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Conditional Hens Load Configuration
                        if (sellingMode == SellingMode.LOAD) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = LoadSoftBlue.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, LoadBlue.copy(alpha = 0.3f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = birdsPerLoadText,
                                            onValueChange = { birdsPerLoadText = it.filter { c -> c.isDigit() } },
                                            label = { Text(copy.lblBirdsPerLoad, fontSize = 11.sp) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = loadWeightKgText,
                                            onValueChange = {
                                                loadWeightKgText = it
                                                weightText = "${it.ifBlank { "210" }} kg load"
                                            },
                                            label = { Text(copy.lblLoadWeightKg, fontSize = 11.sp) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    ExposedDropdownMenuBox(
                                        expanded = vehicleExpanded,
                                        onExpandedChange = { vehicleExpanded = !vehicleExpanded }
                                    ) {
                                        OutlinedTextField(
                                            value = loadVehicleType,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text(copy.lblLoadVehicle, fontSize = 11.sp) },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = vehicleExpanded) },
                                            modifier = Modifier
                                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                                .fillMaxWidth()
                                        )
                                        ExposedDropdownMenu(
                                            expanded = vehicleExpanded,
                                            onDismissRequest = { vehicleExpanded = false }
                                        ) {
                                            listOf(
                                                "Tata Ace Mini Truck",
                                                "Bolero Pickup Load",
                                                "Mini Auto Load",
                                                "Eicher Tempo"
                                            ).forEach { vehicle ->
                                                DropdownMenuItem(
                                                    text = { Text(vehicle) },
                                                    onClick = {
                                                        loadVehicleType = vehicle
                                                        vehicleExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = copy.lblTransportIncluded,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Slate900
                                        )
                                        Switch(
                                            checked = transportIncluded,
                                            onCheckedChange = { transportIncluded = it },
                                            colors = SwitchDefaults.colors(checkedTrackColor = LoadBlue)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bird & Pricing Details Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = copy.birdDetailsHeading,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Slate900
                        )

                        ExposedDropdownMenuBox(
                            expanded = categoryExpanded,
                            onExpandedChange = { categoryExpanded = !categoryExpanded }
                        ) {
                            OutlinedTextField(
                                value = category.en,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(copy.lblCategory) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = categoryExpanded,
                                onDismissRequest = { categoryExpanded = false }
                            ) {
                                ListingCategory.sellableCategories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text("${cat.en} (${cat.ta})") },
                                        onClick = {
                                            category = cat
                                            categoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text(copy.lblTitle) },
                            placeholder = {
                                Text(
                                    when (sellingMode) {
                                        SellingMode.BAG -> "e.g., 10-Hen Siruvidai Mesh Bag (18 kg)"
                                        SellingMode.LOAD -> "e.g., Tata Ace Full Load - 120 Country Hens"
                                        SellingMode.SINGLE -> "e.g., Pure Siruvidai Country Hens"
                                    }
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sell_title_input")
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = breed,
                                onValueChange = { breed = it },
                                label = { Text(copy.lblBreed, fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { weightText = it },
                                label = { Text(copy.lblWeight, fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { ageText = it },
                                label = { Text(copy.lblAge, fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = qtyText,
                                onValueChange = { qtyText = it.filter { c -> c.isDigit() } },
                                label = {
                                    Text(
                                        when (sellingMode) {
                                            SellingMode.BAG -> copy.lblQtyBags
                                            SellingMode.LOAD -> copy.lblQtyLoads
                                            SellingMode.SINGLE -> copy.lblQty
                                        },
                                        fontSize = 11.sp
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = priceText,
                                onValueChange = { priceText = it.filter { c -> c.isDigit() } },
                                label = { Text(copy.lblPrice, fontSize = 11.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )

                            ExposedDropdownMenuBox(
                                expanded = unitExpanded,
                                onExpandedChange = { unitExpanded = !unitExpanded },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = priceUnit,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(copy.lblUnit, fontSize = 11.sp) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = unitExpanded,
                                    onDismissRequest = { unitExpanded = false }
                                ) {
                                    listOf("/ bird", "/ kg", "/ bag", "/ load", "/ egg", "/ chick", "/ lot").forEach { u ->
                                        DropdownMenuItem(
                                            text = { Text(u) },
                                            onClick = {
                                                priceUnit = u
                                                unitExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Location & Farm Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = copy.sellerContactHeading,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Slate900
                        )

                        OutlinedTextField(
                            value = farmName,
                            onValueChange = { farmName = it },
                            label = { Text(copy.lblFarmName) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = villageTown,
                                onValueChange = { villageTown = it },
                                label = { Text(copy.lblLocation, fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = district,
                                onValueChange = { district = it },
                                label = { Text(copy.lblDistrict, fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text(copy.lblNotes) },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (validationError != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ErrorSoftRed,
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = validationError.orEmpty(),
                            color = ErrorRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val qtyVal = qtyText.toIntOrNull() ?: 0
                        val priceVal = priceText.toIntOrNull() ?: 0
                        val birdsBag = birdsPerBagText.toIntOrNull() ?: 0
                        val bagKg = bagWeightKgText.toDoubleOrNull() ?: 0.0
                        val birdsLoad = birdsPerLoadText.toIntOrNull() ?: 0
                        val loadKg = loadWeightKgText.toDoubleOrNull() ?: 0.0

                        when {
                            title.trim().length < 3 -> validationError = "Please enter a title (at least 3 characters)."
                            breed.trim().length < 2 -> validationError = "Please enter the breed name."
                            qtyVal < 1 -> validationError = "Available quantity must be at least 1."
                            priceVal < 1 -> validationError = "Please enter a valid price in ₹."
                            sellingMode == SellingMode.BAG && birdsBag < 1 -> validationError = "Enter birds per bag (e.g. 5 or 10)."
                            sellingMode == SellingMode.LOAD && birdsLoad < 1 -> validationError = "Enter total birds per load (e.g. 100)."
                            else -> {
                                validationError = null
                                isSubmitting = true
                                val finalPhotos = photos.ifEmpty {
                                    listOf(
                                        when (sellingMode) {
                                            SellingMode.BAG, SellingMode.LOAD -> "drawable:img_hen_load_bag"
                                            SellingMode.SINGLE -> "drawable:img_hen_siruvidai"
                                        }
                                    )
                                }
                                val newListing = PoultryListing(
                                    userId = currentUserId,
                                    farmName = farmName.trim(),
                                    villageTown = villageTown.trim(),
                                    district = district.trim().ifBlank { "Tirunelveli" },
                                    title = title.trim(),
                                    category = category.id,
                                    sellingMode = sellingMode.code,
                                    breed = breed.trim(),
                                    weightText = weightText.trim(),
                                    ageText = ageText.trim().ifBlank { "6 Months" },
                                    qtyAvailable = qtyVal,
                                    priceInr = priceVal,
                                    priceUnit = priceUnit,
                                    birdsPerBag = if (sellingMode == SellingMode.BAG) birdsBag else 0,
                                    bagWeightKg = if (sellingMode == SellingMode.BAG) bagKg else 0.0,
                                    bagType = if (sellingMode == SellingMode.BAG) bagType else "",
                                    birdsPerLoad = if (sellingMode == SellingMode.LOAD) birdsLoad else 0,
                                    loadWeightKg = if (sellingMode == SellingMode.LOAD) loadKg else 0.0,
                                    loadVehicleType = if (sellingMode == SellingMode.LOAD) loadVehicleType else "",
                                    transportIncluded = if (sellingMode == SellingMode.SINGLE) false else transportIncluded,
                                    vaccineInfo = "RDV & Lasota Done",
                                    feedType = "Free-Range & Grains",
                                    description = notes.trim().ifBlank { "Healthy direct farm batch ready for inspection & pickup." },
                                    photoKeys = finalPhotos.toList(),
                                    distanceKm = 2.5,
                                    verifiedFarm = true,
                                    status = "ACTIVE"
                                )
                                onPublish(newListing) {
                                    isSubmitting = false
                                }
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("publish_listing_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoosterOrange)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSubmitting) "Publishing..." else copy.publishPostBtn,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SellingModeOption(
    title: String,
    selected: Boolean,
    accent: Color,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent else Slate100,
        border = BorderStroke(1.5.dp, if (selected) accent else CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier.background(Color.Transparent)
            ) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides if (selected) Color.White else Slate600
                ) {
                    icon()
                }
            }
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) Color.White else Slate600,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
