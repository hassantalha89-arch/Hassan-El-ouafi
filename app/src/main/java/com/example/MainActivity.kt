package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AtelierPreferences
import com.example.data.LousinRepository
import com.example.data.local.LousinDatabase
import com.example.ui.LousinViewModel
import com.example.ui.SnackbarActionType
import com.example.ui.screens.AtelierOrdersScreen
import com.example.ui.screens.BagScreen
import com.example.ui.screens.BoutiqueScreen
import com.example.ui.screens.PerfumeDetailScreen
import com.example.ui.screens.PerfumeFinderScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.LousinTheme
import com.example.util.configureAppCheck
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val ROUTE_BOUTIQUE = "boutique"
const val ROUTE_WISHLIST = "wishlist"
const val ROUTE_BAG = "bag"
const val ROUTE_ATELIER = "atelier"
const val ROUTE_DETAIL = "perfume/{perfumeId}"
const val ROUTE_PERFUME_FINDER = "perfume_finder"

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val db = LousinDatabase.getInstance(applicationContext)
        val prefs = AtelierPreferences(applicationContext)
        val repository = LousinRepository(
            cartDao = db.cartDao(),
            wishlistDao = db.wishlistDao(),
            orderDao = db.orderDao(),
            atelierPreferences = prefs
        )

        setContent {
            val viewModel: LousinViewModel = viewModel(
                factory = LousinViewModel.Factory(repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                LousinTheme(darkTheme = uiState.isDarkTheme) {
                    var showAtelierIntro by rememberSaveable { mutableStateOf(true) }
                    LaunchedEffect(Unit) {
                        delay(1250)
                        showAtelierIntro = false
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        LousinAppShell(viewModel = viewModel)

                        AnimatedVisibility(
                            visible = showAtelierIntro,
                            exit = fadeOut()
                        ) {
                            LousinAtelierIntroOverlay()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LousinAtelierIntroOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF2B2016),
                        Color(0xFF120E0B)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Surface(
                shape = CircleShape,
                border = BorderStroke(1.5.dp, Color(0xFFDAB162)),
                modifier = Modifier.size(96.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_lousin_logo),
                    contentDescription = "LOUSIN",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "LOUSIN",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = CormorantFontFamily,
                    letterSpacing = 8.sp,
                    fontSize = 40.sp
                ),
                color = Color(0xFFF6EFE6)
            )
            Text(
                text = "MAISON DE HAUTE PARFUMERIE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = CormorantFontFamily,
                    letterSpacing = 3.sp
                ),
                color = Color(0xFFDAB162)
            )
            Text(
                text = "حي الأحباس · مراكش",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFB7A99A)
            )
        }
    }
}

@Composable
private fun LousinAppShell(viewModel: LousinViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    fun navigateToTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = event.actionType?.label
            )
            if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                when (event.actionType) {
                    SnackbarActionType.VIEW_CART -> navigateToTopLevel(ROUTE_BAG)
                    SnackbarActionType.VIEW_WISHLIST -> navigateToTopLevel(ROUTE_WISHLIST)
                    null -> Unit
                }
            }
        }
    }

    val showMessage: (String) -> Unit = { msg ->
        coroutineScope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navItems = remember {
        listOf(
            NavDestinationItem(
                route = ROUTE_BOUTIQUE,
                labelRes = R.string.nav_boutique,
                selectedIcon = Icons.Filled.Storefront,
                unselectedIcon = Icons.Outlined.Storefront
            ),
            NavDestinationItem(
                route = ROUTE_WISHLIST,
                labelRes = R.string.nav_wishlist,
                selectedIcon = Icons.Filled.Favorite,
                unselectedIcon = Icons.Outlined.FavoriteBorder
            ),
            NavDestinationItem(
                route = ROUTE_BAG,
                labelRes = R.string.nav_bag,
                selectedIcon = Icons.Filled.ShoppingBag,
                unselectedIcon = Icons.Outlined.ShoppingBag
            ),
            NavDestinationItem(
                route = ROUTE_ATELIER,
                labelRes = R.string.nav_atelier,
                selectedIcon = Icons.Rounded.ReceiptLong,
                unselectedIcon = Icons.Outlined.ReceiptLong
            )
        )
    }

    val isTopLevelRoute = currentRoute in setOf(
        ROUTE_BOUTIQUE,
        ROUTE_WISHLIST,
        ROUTE_BAG,
        ROUTE_ATELIER
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding()
                )
            },
            bottomBar = {
                if (isTopLevelRoute && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTopLevel(item.route) },
                                icon = {
                                    val badgeCount = when (item.route) {
                                        ROUTE_BAG -> uiState.cartCount
                                        ROUTE_WISHLIST -> uiState.wishlistIds.size
                                        else -> 0
                                    }
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge { Text("$badgeCount") }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopLevel(item.route) },
                                icon = {
                                    val badgeCount = if (item.route == ROUTE_BAG) uiState.cartCount else 0
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge { Text("$badgeCount") }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(item.labelRes)) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_BOUTIQUE
                    ) {
                        composable(ROUTE_BOUTIQUE) {
                            BoutiqueScreen(
                                uiState = uiState,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onSelectCategory = viewModel::selectCategory,
                                onSelectFamily = viewModel::selectFamily,
                                onSelectAgeGroup = viewModel::selectAgeGroup,
                                onResetFilters = viewModel::resetFilters,
                                onSelectSort = viewModel::selectSortOption,
                                onToggleTheme = viewModel::toggleDarkTheme,
                                onPerfumeClick = { perfume ->
                                    navController.navigate("perfume/${perfume.id}")
                                },
                                onToggleWishlist = viewModel::toggleWishlist,
                                onQuickAdd = { perfume -> viewModel.addToCart(perfume) },
                                onMatchQuiz = viewModel::matchPerfumeForQuiz,
                                onShowMessage = showMessage,
                                onOpenLoyalty = { navigateToTopLevel(ROUTE_ATELIER) },
                                onOpenAiFinder = { navController.navigate(ROUTE_PERFUME_FINDER) }
                            )
                        }

                        composable(ROUTE_WISHLIST) {
                            WishlistScreen(
                                uiState = uiState,
                                onPerfumeClick = { perfume ->
                                    navController.navigate("perfume/${perfume.id}")
                                },
                                onToggleWishlist = viewModel::toggleWishlist,
                                onQuickAdd = { perfume -> viewModel.addToCart(perfume) },
                                onAddAllToBag = viewModel::addAllWishlistToCart,
                                onClearWishlist = viewModel::clearWishlist,
                                onExploreBoutique = { navigateToTopLevel(ROUTE_BOUTIQUE) },
                                onShowMessage = showMessage
                            )
                        }

                        composable(ROUTE_BAG) {
                            BagScreen(
                                uiState = uiState,
                                onUpdateQuantity = viewModel::updateCartQuantity,
                                onToggleGiftWrap = viewModel::toggleCartItemGiftWrap,
                                onRemoveItem = viewModel::removeCartItem,
                                onClearCart = viewModel::clearCart,
                                onPromoInputChange = viewModel::updatePromoCodeInput,
                                onApplyPromo = viewModel::applyPromoCode,
                                onClearPromo = viewModel::clearPromoCode,
                                onToggleLoyaltyDiscount = viewModel::toggleLoyaltyDiscount,
                                onPlaceOrder = viewModel::placeOrder,
                                onDismissOrderSuccess = viewModel::dismissLastPlacedOrder,
                                onExploreBoutique = { navigateToTopLevel(ROUTE_BOUTIQUE) },
                                onViewOrders = { navigateToTopLevel(ROUTE_ATELIER) },
                                onShowMessage = showMessage
                            )
                        }

                        composable(ROUTE_ATELIER) {
                            AtelierOrdersScreen(
                                uiState = uiState,
                                onToggleDarkTheme = viewModel::toggleDarkTheme,
                                onShowMessage = showMessage
                            )
                        }

                        composable(
                            route = ROUTE_DETAIL,
                            arguments = listOf(navArgument("perfumeId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val perfumeId = backStackEntry.arguments?.getString("perfumeId").orEmpty()
                            val perfume = viewModel.getPerfumeById(perfumeId)
                            if (perfume != null) {
                                PerfumeDetailScreen(
                                    perfume = perfume,
                                    isWishlisted = perfume.id in uiState.wishlistIds,
                                    cartCount = uiState.cartCount,
                                    onBack = { navController.popBackStack() },
                                    onOpenBag = { navigateToTopLevel(ROUTE_BAG) },
                                    onToggleWishlist = { viewModel.toggleWishlist(perfume) },
                                    onAddToBag = { size, qty, giftWrap, engraving ->
                                        viewModel.addToCart(perfume, size, qty, giftWrap, engraving)
                                    },
                                    onShowMessage = showMessage
                                )
                            }
                        }

                        composable(ROUTE_PERFUME_FINDER) {
                            PerfumeFinderScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onToggleProfile = viewModel::toggleQuizScentProfile,
                                onSelectOccasion = viewModel::selectQuizOccasion,
                                onSelectAgeGroup = viewModel::selectQuizAgeGroup,
                                onSelectIntensity = viewModel::selectQuizIntensity,
                                onPersonalNoteChange = viewModel::updateQuizPersonalNote,
                                onSubmitQuiz = viewModel::submitPerfumeFinderQuiz,
                                onResetFinder = viewModel::resetPerfumeFinder,
                                onViewPerfume = { perfume ->
                                    navController.navigate("perfume/${perfume.id}")
                                },
                                onAddToBag = { perfume -> viewModel.addToCart(perfume) },
                                onToggleWishlist = viewModel::toggleWishlist,
                                onShowMessage = showMessage
                            )
                        }
                    }
                }
            }
        }
    }
}
