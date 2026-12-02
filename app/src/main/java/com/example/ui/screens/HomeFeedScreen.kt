package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.ListingCategory
import com.example.model.LocalizedCopy
import com.example.model.PoultryListing
import com.example.model.SellingMode
import com.example.ui.components.HenzhiEmblemLogo
import com.example.ui.components.ListingProductCard
import com.example.ui.theme.BagTeal
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardBorder
import com.example.ui.theme.FarmDarkGreen
import com.example.ui.theme.FarmGreen
import com.example.ui.theme.FarmLightGreen
import com.example.ui.theme.FarmMintSurface
import com.example.ui.theme.LoadBlue
import com.example.ui.theme.RoosterOrange
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900

@Composable
fun HomeFeedScreen(
    listings: List<PoultryListing>,
    savedIds: Set<String>,
    language: AppLanguage,
    copy: LocalizedCopy,
    selectedCategory: ListingCategory,
    selectedMode: SellingMode?,
    maxRadiusKm: Double,
    searchQuery: String,
    villageLocation: String,
    onToggleLanguage: () -> Unit,
    onSelectCategory: (ListingCategory) -> Unit,
    onSelectMode: (SellingMode?) -> Unit,
    onRadiusChange: (Double) -> Unit,
    onSearchChange: (String) -> Unit,
    onResetFilters: () -> Unit,
    onOpenSell: () -> Unit,
    onOpenListing: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var radiusMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        // Sticky Header
        Surface(
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top Brand & Bilingual Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clickable(onClick = onResetFilters)
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HenzhiEmblemLogo(modifier = Modifier.size(38.dp))
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Henzhi",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Slate900
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = FarmLightGreen
                                ) {
                                    Text(
                                        text = "TN FARM",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FarmGreen,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = copy.tagline,
                                fontSize = 10.sp,
                                color = Slate500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleLanguage,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("language_toggle_btn"),
                        shape = CircleShape,
                        color = FarmMintSurface,
                        border = BorderStroke(1.dp, FarmLightGreen)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Translate,
                                contentDescription = "Toggle Language",
                                tint = FarmGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "தமிழ் / EN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FarmGreen
                            )
                        }
                    }
                }

                // Location & Radius Selector Row
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Slate100,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = RoosterOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$villageLocation, Tirunelveli",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Slate900,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box {
                            Surface(
                                onClick = { radiusMenuExpanded = true },
                                modifier = Modifier.testTag("radius_dropdown_btn"),
                                shape = RoundedCornerShape(8.dp),
                                color = FarmMintSurface,
                                border = BorderStroke(1.dp, FarmLightGreen)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (maxRadiusKm >= 999.0) "All TN" else "${maxRadiusKm.toInt()} km",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FarmGreen
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ExpandMore,
                                        contentDescription = "Select distance radius",
                                        tint = FarmGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = radiusMenuExpanded,
                                onDismissRequest = { radiusMenuExpanded = false }
                            ) {
                                listOf(
                                    10.0 to "10 km",
                                    25.0 to "25 km",
                                    50.0 to "50 km",
                                    999.0 to "All TN"
                                ).forEach { (km, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label, fontWeight = FontWeight.Bold) },
                                        onClick = {
                                            radiusMenuExpanded = false
                                            onRadiusChange(km)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Search Bar
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CanvasBg,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = Slate400,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = copy.searchPlaceholder,
                                    fontSize = 12.sp,
                                    color = Slate400,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchChange,
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 12.sp,
                                    color = Slate900,
                                    fontWeight = FontWeight.Medium
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = Slate400,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onSearchChange("") }
                            )
                        }
                    }
                }
            }
        }

        // Category Horizontal Chips
        Surface(
            color = Color.White,
            border = BorderStroke(0.5.dp, CardBorder)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ListingCategory.entries.forEach { cat ->
                        val active = selectedCategory == cat
                        val label = if (language == AppLanguage.TA) cat.ta else cat.en
                        Surface(
                            onClick = { onSelectCategory(cat) },
                            modifier = Modifier.testTag("cat_chip_${cat.name}"),
                            shape = CircleShape,
                            color = if (active) FarmGreen else CanvasBg,
                            border = BorderStroke(1.dp, if (active) FarmGreen else CardBorder)
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else Slate600,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Quick Selling Format Pills: All Types / Single / Bag Selling / Hens Load
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ModeFilterChip(
                        label = copy.filterAllModes,
                        selected = selectedMode == null,
                        accentColor = Slate900,
                        onClick = { onSelectMode(null) }
                    )
                    ModeFilterChip(
                        label = copy.modeBag,
                        selected = selectedMode == SellingMode.BAG,
                        accentColor = BagTeal,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.ShoppingBag,
                                contentDescription = null,
                                tint = if (selectedMode == SellingMode.BAG) Color.White else BagTeal,
                                modifier = Modifier.size(13.dp)
                            )
                        },
                        onClick = { onSelectMode(SellingMode.BAG) }
                    )
                    ModeFilterChip(
                        label = copy.modeLoad,
                        selected = selectedMode == SellingMode.LOAD,
                        accentColor = LoadBlue,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.LocalShipping,
                                contentDescription = null,
                                tint = if (selectedMode == SellingMode.LOAD) Color.White else LoadBlue,
                                modifier = Modifier.size(13.dp)
                            )
                        },
                        onClick = { onSelectMode(SellingMode.LOAD) }
                    )
                    ModeFilterChip(
                        label = copy.modeSingle,
                        selected = selectedMode == SellingMode.SINGLE,
                        accentColor = FarmGreen,
                        onClick = { onSelectMode(SellingMode.SINGLE) }
                    )
                }
            }
        }

        // Scrollable Marketplace Feed Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 165.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Trust Hero Banner
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(FarmGreen, FarmDarkGreen)
                            )
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = copy.zeroBrokerage,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = copy.heroTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = copy.heroSub,
                                fontSize = 11.sp,
                                color = FarmLightGreen
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = onOpenSell,
                            modifier = Modifier.testTag("banner_sell_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoosterOrange,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = copy.sellBtnShort,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Section Heading
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = copy.freshListings.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Slate600,
                        letterSpacing = 0.6.sp
                    )
                    Surface(
                        shape = CircleShape,
                        color = FarmMintSurface,
                        border = BorderStroke(1.dp, FarmLightGreen)
                    ) {
                        Text(
                            text = "${listings.size} ${copy.listingsCountSuffix}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FarmGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (listings.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = FarmGreen,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = copy.noBirdsTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate900
                            )
                            Text(
                                text = copy.noBirdsSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                            Button(
                                onClick = onResetFilters,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FarmGreen)
                            ) {
                                Text(copy.showAllBtn, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(listings, key = { it.id }) { listing ->
                    ListingProductCard(
                        listing = listing,
                        isSaved = savedIds.contains(listing.id),
                        copy = copy,
                        onCardClick = { onOpenListing(listing.id) },
                        onToggleSave = { onToggleSave(listing.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeFilterChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    leadingIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accentColor else accentColor.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, if (selected) accentColor else accentColor.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            }
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) Color.White else accentColor
            )
        }
    }
}
