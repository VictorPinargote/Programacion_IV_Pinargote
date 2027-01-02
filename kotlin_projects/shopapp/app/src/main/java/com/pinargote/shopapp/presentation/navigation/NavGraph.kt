package com.pinargote.shopapp.presentation.navigation

import com.pinargote.shopapp.presentation.ui.admin.users.SendNotificationScreen
import com.pinargote.shopapp.presentation.ui.auth.ResetPasswordConfirmScreen
import com.pinargote.shopapp.presentation.ui.auth.ForgotPasswordScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.pinargote.shopapp.presentation.components.LoadingScreen
import com.pinargote.shopapp.presentation.ui.admin.AdminScaffold
import com.pinargote.shopapp.presentation.ui.admin.categories.CategoriesAdminScreen
import com.pinargote.shopapp.presentation.ui.admin.products.ProductsAdminScreen
import com.pinargote.shopapp.presentation.ui.admin.orders.OrderAdminDetailScreen
import com.pinargote.shopapp.presentation.ui.admin.orders.OrdersAdminScreen
import com.pinargote.shopapp.presentation.ui.admin.users.UsersAdminScreen
import com.pinargote.shopapp.presentation.ui.admin.dashboard.DashboardScreen
import com.pinargote.shopapp.presentation.ui.auth.LoginScreen
import com.pinargote.shopapp.presentation.ui.auth.RegisterScreen
import com.pinargote.shopapp.presentation.ui.client.orders.OrderDetailScreen
import com.pinargote.shopapp.presentation.ui.client.orders.OrdersScreen
import com.pinargote.shopapp.presentation.ui.client.profile.ProfileScreen
import com.pinargote.shopapp.presentation.ui.uipublic.catalog.CatalogScreen
import com.pinargote.shopapp.presentation.ui.uipublic.cart.CartBottomSheet
import com.pinargote.shopapp.presentation.ui.uipublic.home.HomeScreen
import com.pinargote.shopapp.presentation.ui.uipublic.product.ProductDetailScreen
import com.pinargote.shopapp.presentation.viewmodel.AuthViewModel
import com.pinargote.shopapp.presentation.viewmodel.CartViewModel
import com.pinargote.shopapp.presentation.viewmodel.OrdersAdminViewModel
import com.pinargote.shopapp.theme.Surface

@Composable
fun NavGraph(
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel = hiltViewModel(),
) {
    val isCheckingSession by authViewModel.isCheckingSession.collectAsState()

    if (isCheckingSession) {
        LoadingScreen("Iniciando ShopApp...")
        return
    }

    // Extraemos el contenido en un composable separado para que remember
    // y LaunchedEffect no queden condicionados por el early-return anterior.
    NavGraphContent(
        authViewModel = authViewModel,
        cartViewModel = cartViewModel,
    )
}

@Composable
private fun NavGraphContent(
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel,
) {
    val navController = rememberNavController()
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val isStaff by authViewModel.isStaff.collectAsState()
    val cartCount by cartViewModel.totalItems.collectAsState()

    var showCart by remember { mutableStateOf(false) }
    var confirmedOrderId by remember { mutableStateOf<Int?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    // startDestination se fija UNA SOLA VEZ según el estado inicial de la sesión.
    // Si cambiara dinámicamente, NavHost recrearía el grafo y causaría el parpadeo.
    val startDestination = remember {
        when {
            !isAuthenticated -> Screen.Login.route
            isStaff -> Screen.AdminDashboard.route
            else -> Screen.Home.route
        }
    }

    // Cambios de auth POSTERIORES a la composición inicial se manejan aquí,
    // dentro de un efecto, nunca en el cuerpo de un composable.
    LaunchedEffect(isAuthenticated) {
        if (!isAuthenticated) {
            showCart = false
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    LaunchedEffect(confirmedOrderId) {
        confirmedOrderId?.let {
            snackbarHostState.showSnackbar("Pedido #$it confirmado")
            confirmedOrderId = null
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Catalog.route,
        Screen.Orders.route,
        Screen.Profile.route,
    )

    Scaffold(
        containerColor = Surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    navController = navController,
                    cartCount = cartCount,
                    onCartClick = { showCart = true },
                )
            }
        },
    ) { innerPadding ->
        if (showCart) {
            CartBottomSheet(
                cartViewModel = cartViewModel,
                isAuthenticated = isAuthenticated,
                onDismiss = { showCart = false },
                onLoginRequired = {
                    showCart = false
                    navController.navigate(Screen.Login.route)
                },
                onOrderSuccess = { orderId ->
                    confirmedOrderId = orderId
                    showCart = false
                },
            )
        }

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
        ) {

            // ── LOGIN ───────────────────────────────
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { staff ->
                        val dest = if (staff) Screen.AdminDashboard.route else Screen.Home.route
                        navController.navigate(dest) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onForgotPassword = { navController.navigate(Screen.ForgotPassword.route) },
                    viewModel = authViewModel,
                )
            }

            // ── REGISTER ────────────────────────────
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = { staff ->
                        val dest = if (staff) Screen.AdminDashboard.route else Screen.Home.route
                        navController.navigate(dest) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() },
                    viewModel = authViewModel,
                )
            }

            // ── RECUPERAR CONTRASEÑA ───────────────
            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    onBack = { navController.popBackStack() },
                    onGoToConfirm = { navController.navigate(Screen.ResetPasswordConfirm.route) },
                )
            }

            composable(Screen.ResetPasswordConfirm.route) {
                ResetPasswordConfirmScreen(
                    onBack = { navController.popBackStack() },
                    onResetSuccess = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                )
            }

            // ── HOME ───────────────────────────────
            composable(Screen.Home.route) {
                HomeScreen(
                    onProductClick = { id -> navController.navigate("product/$id") },
                    onCatalogClick = { navController.navigate(Screen.Catalog.route) },
                )
            }

            // ── CATALOGO ───────────────────────────
            composable(Screen.Catalog.route) {
                CatalogScreen(
                    onProductClick = { id -> navController.navigate("product/$id") },
                )
            }

            // ── DETALLE PRODUCTO ───────────────────
            composable(
                route = "product/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: return@composable
                ProductDetailScreen(
                    productId = id,
                    onBack = { navController.popBackStack() },
                    cartViewModel = cartViewModel,
                )
            }

            // ── PEDIDOS (requiere sesión) ──────────
            composable(Screen.Orders.route) {
                if (!isAuthenticated) {
                    LaunchedEffect(Unit) {
                        navController.navigate(Screen.Login.route) { popUpTo(Screen.Home.route) }
                    }
                } else {
                    OrdersScreen(
                        onOrderClick = { id -> navController.navigate(Screen.OrderDetail().createRoute(id)) },
                    )
                }
            }

            // ── DETALLE PEDIDO ─────────────────────
            composable(
                route = Screen.OrderDetail().route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: return@composable
                OrderDetailScreen(orderId = id, onBack = { navController.popBackStack() })
            }

            // ── PERFIL (requiere sesión) ───────────
            composable(Screen.Profile.route) {
                if (!isAuthenticated) {
                    LaunchedEffect(Unit) {
                        navController.navigate(Screen.Login.route) { popUpTo(Screen.Home.route) }
                    }
                } else {
                    ProfileScreen(
                        authViewModel = authViewModel,
                        onSendNotification = { navController.navigate(Screen.SendNotification.route) },
                    )
                }
            }

            // ── NOTIFICACIONES (solo staff) ────────
            composable(Screen.SendNotification.route) {
                if (!isStaff) {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                } else {
                    SendNotificationScreen(onBack = { navController.popBackStack() })
                }
            }

            // ── ADMIN (solo staff) ─────────────────
            composable(Screen.AdminDashboard.route) {
                AdminPage(navController, authViewModel, Screen.AdminDashboard.route, "Dashboard") {
                    DashboardScreen(onNavigate = { route -> navController.navigate(route) { launchSingleTop = true } })
                }
            }

            composable(Screen.AdminCategories.route) {
                AdminPage(navController, authViewModel, Screen.AdminCategories.route, "Categorías") {
                    CategoriesAdminScreen()
                }
            }

            composable(Screen.AdminProducts.route) {
                AdminPage(navController, authViewModel, Screen.AdminProducts.route, "Productos") {
                    ProductsAdminScreen()
                }
            }

            composable(Screen.AdminOrders.route) {
                AdminPage(navController, authViewModel, Screen.AdminOrders.route, "Pedidos") {
                    OrdersAdminScreen(
                        onOrderDetail = { id -> navController.navigate(Screen.AdminOrderDetail().createRoute(id)) },
                    )
                }
            }

            composable(
                route = Screen.AdminOrderDetail().route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: return@composable
                // Se comparte el ViewModel de la lista para que el cambio de estado se vea al volver.
                val listEntry = remember(entry) { navController.getBackStackEntry(Screen.AdminOrders.route) }
                val ordersViewModel: OrdersAdminViewModel = hiltViewModel(listEntry)
                AdminPage(navController, authViewModel, Screen.AdminOrders.route, "Pedido #$id") {
                    OrderAdminDetailScreen(
                        orderId = id,
                        onBack = { navController.popBackStack() },
                        onStatusChange = ordersViewModel::changeStatus,
                    )
                }
            }

            composable(Screen.AdminUsers.route) {
                AdminPage(navController, authViewModel, Screen.AdminUsers.route, "Usuarios") {
                    UsersAdminScreen()
                }
            }
        }
    }
}

/**
 * Envoltorio común de las pantallas de administración: comprueba que el usuario
 * sea staff y, si lo es, dibuja el menú lateral con el contenido de la sección.
 */
@Composable
private fun AdminPage(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    route: String,
    title: String,
    content: @Composable () -> Unit,
) {
    val isStaff by authViewModel.isStaff.collectAsState()
    val user by authViewModel.currentUser.collectAsState()

    if (!isStaff) {
        LaunchedEffect(Unit) {
            // Al cerrar sesión, NavGraphContent ya redirige a Login.
            if (authViewModel.isAuthenticated.value) {
                navController.navigate(Screen.Home.route) { popUpTo(0) }
            }
        }
        return
    }

    AdminScaffold(
        currentRoute = route,
        user = user,
        title = title,
        onNavClick = { destination -> navController.navigate(destination) { launchSingleTop = true } },
        onStoreClick = { navController.navigate(Screen.Home.route) },
        onLogout = { authViewModel.logout() },
    ) { padding ->
        Box(Modifier.padding(padding)) { content() }
    }
}
