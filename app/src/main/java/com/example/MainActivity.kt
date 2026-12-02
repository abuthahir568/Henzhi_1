package com.example

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.HenzhiRepository
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.model.AppLanguage
import com.example.model.HenzhiStrings
import com.example.model.SeedCatalog
import com.example.model.UiState
import com.example.ui.HenzhiViewModel
import com.example.ui.MainTab
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.ListingDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SellListingScreen
import com.example.ui.theme.CardBorder
import com.example.ui.theme.FarmGreen
import com.example.ui.theme.FarmLightGreen
import com.example.ui.theme.FarmMintSurface
import com.example.ui.theme.HenzhiTheme
import com.example.ui.theme.RoosterOrange
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate900
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private var launchSoundPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            playHenLaunchSound()
        }
        setContent {
            AppNavigation()
        }
    }

    private fun playHenLaunchSound() {
        runCatching {
            launchSoundPlayer?.release()
            val player = MediaPlayer.create(this, R.raw.hen_normal_sound) ?: return
            player.setOnCompletionListener { mp ->
                mp.release()
                if (launchSoundPlayer === mp) {
                    launchSoundPlayer = null
                }
            }
            player.setOnErrorListener { mp, _, _ ->
                mp.release()
                if (launchSoundPlayer === mp) {
                    launchSoundPlayer = null
                }
                true
            }
            launchSoundPlayer = player
            player.start()
        }
    }

    override fun onDestroy() {
        runCatching { launchSoundPlayer?.release() }
        launchSoundPlayer = null
        super.onDestroy()
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        HenzhiTheme {
            AuthScreen(
                onAuthSuccess = { /* AuthStateListener updates currentUser reactively */ }
            )
        }
    } else {
        key(user.uid) {
            val viewModel: HenzhiViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        HenzhiViewModel(
                            repository = HenzhiRepository(db, auth),
                            currentUserId = user.uid,
                            userDisplayName = user.displayName ?: "Murugan Poultry Farm"
                        )
                    }
                }
            )
            HenzhiMarketplaceApp(viewModel = viewModel)
        }
    }
}

@Composable
private fun HenzhiMarketplaceApp(viewModel: HenzhiViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val language by viewModel.language.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedSellingMode.collectAsStateWithLifecycle()
    val maxRadiusKm by viewModel.maxRadiusKm.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val allListingsState by viewModel.allListingsState.collectAsStateWithLifecycle()
    val filteredListings by viewModel.filteredListings.collectAsStateWithLifecycle()
    val savedIds by viewModel.savedIdsState.collectAsStateWithLifecycle()
    val myListingsState by viewModel.myListingsState.collectAsStateWithLifecycle()
    val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
    val profile by viewModel.profileState.collectAsStateWithLifecycle()
    val selectedListingId by viewModel.selectedListingId.collectAsStateWithLifecycle()
    val isSellOpen by viewModel.isSellSheetOpen.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val copy = HenzhiStrings.forLang(language)
    val allListings = (allListingsState as? UiState.Success)?.data ?: SeedCatalog.curatedListings
    val savedListings = remember(allListings, savedIds) {
        allListings.filter { savedIds.contains(it.id) }
    }
    val selectedListing = remember(allListings, selectedListingId) {
        selectedListingId?.let { id -> allListings.firstOrNull { it.id == id } }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2400)
            viewModel.clearToast()
        }
    }

    HenzhiTheme(isTamil = language == AppLanguage.TA) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    if (!useRail && selectedListing == null && !isSellOpen) {
                        HenzhiBottomBar(
                            activeTab = activeTab,
                            hasSaved = savedIds.isNotEmpty(),
                            copy = copy,
                            onSelectTab = viewModel::selectTab,
                            onOpenSell = viewModel::openSellSheet
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && selectedListing == null && !isSellOpen) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = Color.White,
                            header = {
                                FloatingActionButton(
                                    onClick = viewModel::openSellSheet,
                                    containerColor = RoosterOrange,
                                    contentColor = Color.White
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = copy.navSell)
                                }
                            }
                        ) {
                            NavigationRailItem(
                                selected = activeTab == MainTab.HOME,
                                onClick = { viewModel.selectTab(MainTab.HOME) },
                                icon = { Icon(Icons.Filled.Home, contentDescription = copy.navHome) },
                                label = { Text(copy.navHome) }
                            )
                            NavigationRailItem(
                                selected = activeTab == MainTab.CATEGORIES,
                                onClick = { viewModel.selectTab(MainTab.CATEGORIES) },
                                icon = { Icon(Icons.Filled.GridView, contentDescription = copy.navCategories) },
                                label = { Text(copy.navCategories) }
                            )
                            NavigationRailItem(
                                selected = activeTab == MainTab.SAVED,
                                onClick = { viewModel.selectTab(MainTab.SAVED) },
                                icon = { Icon(Icons.Filled.Favorite, contentDescription = copy.navSaved) },
                                label = { Text(copy.navSaved) }
                            )
                            NavigationRailItem(
                                selected = activeTab == MainTab.PROFILE,
                                onClick = { viewModel.selectTab(MainTab.PROFILE) },
                                icon = { Icon(Icons.Filled.Person, contentDescription = copy.navProfile) },
                                label = { Text(copy.navProfile) }
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (activeTab) {
                            MainTab.HOME -> HomeFeedScreen(
                                listings = filteredListings,
                                savedIds = savedIds,
                                language = language,
                                copy = copy,
                                selectedCategory = selectedCategory,
                                selectedMode = selectedMode,
                                maxRadiusKm = maxRadiusKm,
                                searchQuery = searchQuery,
                                villageLocation = viewModel.defaultVillage(),
                                onToggleLanguage = viewModel::toggleLanguage,
                                onSelectCategory = { viewModel.selectCategory(it, navigateHome = false) },
                                onSelectMode = viewModel::selectSellingModeFilter,
                                onRadiusChange = viewModel::setMaxRadiusKm,
                                onSearchChange = viewModel::setSearchQuery,
                                onResetFilters = viewModel::resetFilters,
                                onOpenSell = viewModel::openSellSheet,
                                onOpenListing = viewModel::openListingDetail,
                                onToggleSave = viewModel::toggleSaved
                            )

                            MainTab.CATEGORIES -> CategoriesScreen(
                                allListings = allListings,
                                language = language,
                                copy = copy,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onSelectCategory = { viewModel.selectCategory(it, navigateHome = true) }
                            )

                            MainTab.SAVED -> SavedScreen(
                                savedListings = savedListings,
                                copy = copy,
                                onOpenListing = viewModel::openListingDetail,
                                onToggleSave = viewModel::toggleSaved,
                                onExploreMarket = { viewModel.selectTab(MainTab.HOME) }
                            )

                            MainTab.PROFILE -> ProfileScreen(
                                profile = profile,
                                defaultFarmName = viewModel.defaultFarmName(),
                                defaultVillage = viewModel.defaultVillage(),
                                defaultPhone = viewModel.defaultPhone(),
                                myListingsState = myListingsState,
                                bookingsState = bookingsState,
                                savedCount = savedIds.size,
                                copy = copy,
                                onOpenSell = viewModel::openSellSheet,
                                onOpenListing = viewModel::openListingDetail,
                                onMarkSold = viewModel::markListingSold,
                                onDeleteListing = viewModel::deleteListing,
                                onUpdateBookingStatus = viewModel::updateBookingStatus,
                                onSaveProfile = viewModel::saveFarmerProfile,
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                }
                            )
                        }
                    }
                }
            }

            // Slide-over Detail Screen
            AnimatedVisibility(
                visible = selectedListing != null,
                enter = slideInVertically { it / 6 },
                exit = slideOutVertically { it }
            ) {
                selectedListing?.let { listing ->
                    ListingDetailScreen(
                        listing = listing,
                        isSaved = savedIds.contains(listing.id),
                        fallbackPhone = viewModel.defaultPhone(),
                        copy = copy,
                        onClose = viewModel::closeListingDetail,
                        onToggleSave = { viewModel.toggleSaved(listing.id) },
                        onConfirmBooking = { qty, delivery, onDone ->
                            viewModel.confirmBooking(listing, qty, delivery, onDone)
                        }
                    )
                }
            }

            // Slide-over "+ Sell" Screen
            AnimatedVisibility(
                visible = isSellOpen,
                enter = slideInVertically { it / 4 },
                exit = slideOutVertically { it }
            ) {
                SellListingScreen(
                    currentUserId = viewModel.currentUserId,
                    defaultFarmName = viewModel.defaultFarmName(),
                    defaultVillage = viewModel.defaultVillage(),
                    copy = copy,
                    onClose = viewModel::closeSellSheet,
                    onPublish = { listing, onDone ->
                        viewModel.publishListing(listing, onDone)
                    }
                )
            }

            // Toast Pill
            if (toastMessage != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 48.dp, start = 24.dp, end = 24.dp),
                    shape = CircleShape,
                    color = Slate900,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = FarmLightGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = toastMessage.orEmpty(),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HenzhiBottomBar(
    activeTab: MainTab,
    hasSaved: Boolean,
    copy: com.example.model.LocalizedCopy,
    onSelectTab: (MainTab) -> Unit,
    onOpenSell: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp,
        border = BorderStroke(0.5.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationBarItem(
                selected = activeTab == MainTab.HOME,
                onClick = { onSelectTab(MainTab.HOME) },
                icon = {
                    Icon(
                        if (activeTab == MainTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                        contentDescription = copy.navHome
                    )
                },
                label = { Text(copy.navHome, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = FarmGreen,
                    selectedTextColor = FarmGreen,
                    indicatorColor = FarmMintSurface,
                    unselectedIconColor = Slate400,
                    unselectedTextColor = Slate400
                )
            )
            NavigationBarItem(
                selected = activeTab == MainTab.CATEGORIES,
                onClick = { onSelectTab(MainTab.CATEGORIES) },
                icon = {
                    Icon(
                        if (activeTab == MainTab.CATEGORIES) Icons.Filled.GridView else Icons.Outlined.GridView,
                        contentDescription = copy.navCategories
                    )
                },
                label = { Text(copy.navCategories, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = FarmGreen,
                    selectedTextColor = FarmGreen,
                    indicatorColor = FarmMintSurface,
                    unselectedIconColor = Slate400,
                    unselectedTextColor = Slate400
                )
            )

            // Prominent Centered "+ Sell" Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    onClick = onOpenSell,
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("bottom_sell_btn"),
                    shape = RoundedCornerShape(14.dp),
                    color = RoosterOrange,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = copy.navSell,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = copy.navSell,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }

            NavigationBarItem(
                selected = activeTab == MainTab.SAVED,
                onClick = { onSelectTab(MainTab.SAVED) },
                icon = {
                    Box {
                        Icon(
                            if (activeTab == MainTab.SAVED) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = copy.navSaved
                        )
                        if (hasSaved) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(7.dp),
                                shape = CircleShape,
                                color = RoosterOrange
                            ) {}
                        }
                    }
                },
                label = { Text(copy.navSaved, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = FarmGreen,
                    selectedTextColor = FarmGreen,
                    indicatorColor = FarmMintSurface,
                    unselectedIconColor = Slate400,
                    unselectedTextColor = Slate400
                )
            )
            NavigationBarItem(
                selected = activeTab == MainTab.PROFILE,
                onClick = { onSelectTab(MainTab.PROFILE) },
                icon = {
                    Icon(
                        if (activeTab == MainTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                        contentDescription = copy.navProfile
                    )
                },
                label = { Text(copy.navProfile, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = FarmGreen,
                    selectedTextColor = FarmGreen,
                    indicatorColor = FarmMintSurface,
                    unselectedIconColor = Slate400,
                    unselectedTextColor = Slate400
                )
            )
        }
    }
}
