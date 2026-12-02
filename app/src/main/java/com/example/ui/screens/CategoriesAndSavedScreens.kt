package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.ListingCategory
import com.example.model.LocalizedCopy
import com.example.model.PoultryListing
import com.example.ui.components.ListingProductCard
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardBorder
import com.example.ui.theme.FarmGreen
import com.example.ui.theme.FarmLightGreen
import com.example.ui.theme.FarmMintSurface
import com.example.ui.theme.LoadBlue
import com.example.ui.theme.LoadSoftBlue
import com.example.ui.theme.RoosterOrange
import com.example.ui.theme.RoosterSoftOrange
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900

@Composable
fun CategoriesScreen(
    allListings: List<PoultryListing>,
    language: AppLanguage,
    copy: LocalizedCopy,
    onToggleLanguage: () -> Unit,
    onSelectCategory: (ListingCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = copy.browseCats,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Slate900
                    )
                    Text(
                        text = copy.browseCatsSub,
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }
                Surface(
                    onClick = onToggleLanguage,
                    shape = CircleShape,
                    color = FarmMintSurface,
                    border = BorderStroke(1.dp, FarmLightGreen)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = "Toggle Language",
                            tint = FarmGreen,
                            modifier = Modifier.size(13.dp)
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
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(ListingCategory.entries) { category ->
                val count = if (category == ListingCategory.ALL) {
                    allListings.size
                } else {
                    allListings.count { it.category == category.id }
                }
                val isLoadBag = category == ListingCategory.HENS_LOAD_BAG
                val icon: ImageVector = when (category) {
                    ListingCategory.ALL -> Icons.Filled.AutoAwesome
                    ListingCategory.HENS_LOAD_BAG -> Icons.Filled.LocalShipping
                    ListingCategory.NATTU_KOZHI -> Icons.Filled.Pets
                    ListingCategory.SEVAL_ASEEL -> Icons.Filled.Whatshot
                    ListingCategory.CHICKS -> Icons.Filled.Egg
                    ListingCategory.COUNTRY_EGGS -> Icons.Filled.ShoppingBag
                    ListingCategory.BULK_FARM_LOT -> Icons.Filled.Agriculture
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectCategory(category) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isLoadBag) LoadSoftBlue.copy(alpha = 0.45f) else Color.White
                    ),
                    border = BorderStroke(
                        width = if (isLoadBag) 1.5.dp else 1.dp,
                        color = if (isLoadBag) LoadBlue.copy(alpha = 0.4f) else CardBorder
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isLoadBag) LoadBlue else FarmMintSurface
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isLoadBag) Color.White else FarmGreen,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(22.dp)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (isLoadBag) LoadBlue.copy(alpha = 0.14f) else FarmMintSurface
                            ) {
                                Text(
                                    text = "$count",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isLoadBag) LoadBlue else FarmGreen,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = if (language == AppLanguage.TA) category.ta else category.en,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Slate900
                        )
                        Text(
                            text = if (language == AppLanguage.TA) category.descTa else category.descEn,
                            fontSize = 11.sp,
                            color = Slate500,
                            lineHeight = 15.sp,
                            minLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SavedScreen(
    savedListings: List<PoultryListing>,
    copy: LocalizedCopy,
    onOpenListing: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onExploreMarket: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = copy.savedBirds,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Slate900
                    )
                    Text(
                        text = copy.savedSubtitle,
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = FarmMintSurface,
                    border = BorderStroke(1.dp, FarmLightGreen)
                ) {
                    Text(
                        text = "${savedListings.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FarmGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (savedListings.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = RoosterSoftOrange
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = RoosterOrange,
                        modifier = Modifier
                            .padding(18.dp)
                            .size(34.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = copy.noSavedTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = Slate900
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = copy.noSavedSub,
                    fontSize = 12.sp,
                    color = Slate500
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onExploreMarket,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FarmGreen)
                ) {
                    Text(copy.exploreMarket, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 165.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(savedListings, key = { it.id }) { listing ->
                    ListingProductCard(
                        listing = listing,
                        isSaved = true,
                        copy = copy,
                        onCardClick = { onOpenListing(listing.id) },
                        onToggleSave = { onToggleSave(listing.id) }
                    )
                }
            }
        }
    }
}
