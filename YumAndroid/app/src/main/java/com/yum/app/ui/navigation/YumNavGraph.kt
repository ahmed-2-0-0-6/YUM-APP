package com.yum.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yum.app.ui.screens.account.AccountScreen
import com.yum.app.ui.screens.auth.AuthScreen
import com.yum.app.ui.screens.auth.AuthViewModel
import com.yum.app.ui.screens.cart.CartScreen
import com.yum.app.ui.screens.checkout.CheckoutScreen
import com.yum.app.ui.screens.checkout.CheckoutViewModel
import com.yum.app.ui.screens.collection.CollectionScreen
import com.yum.app.ui.screens.collection.CollectionViewModel
import com.yum.app.ui.screens.home.HomeScreen
import com.yum.app.ui.screens.home.HomeViewModel
import com.yum.app.ui.screens.ordersuccess.OrderSuccessScreen
import com.yum.app.ui.screens.product.ProductDetailScreen
import com.yum.app.ui.screens.product.ProductDetailViewModel
import com.yum.app.ui.screens.search.SearchScreen

object Routes {
    const val HOME = "home"
    const val COLLECTION = "collection/{id}/{title}"
    const val PRODUCT = "product/{slug}"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val ORDER_SUCCESS = "order_success/{orderId}"
    const val AUTH = "auth"
    const val ACCOUNT = "account"
    const val SEARCH = "search"

    fun collection(id: String, title: String) = "collection/$id/${java.net.URLEncoder.encode(title, "UTF-8")}"
    fun product(slug: String) = "product/$slug"
    fun orderSuccess(orderId: String?) = "order_success/${orderId ?: "none"}"
}

@Composable
fun YumNavGraph(navController: NavHostController = rememberNavController()) {
    val homeViewModel: HomeViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = homeViewModel,
                onCollectionClick = { navController.navigate(Routes.collection(it.id, it.title)) },
                onProductClick = { navController.navigate(Routes.product(it)) },
                onCartClick = { navController.navigate(Routes.CART) },
                onSearchClick = { navController.navigate(Routes.SEARCH) },
                onMenuClick = { navController.navigate(Routes.ACCOUNT) },
            )
        }

        composable(
            route = Routes.COLLECTION,
            arguments = listOf(
                navArgument("id") { type = NavType.StringType },
                navArgument("title") { type = NavType.StringType },
            ),
        ) { entry ->
            val id = entry.arguments?.getString("id").orEmpty()
            val title = java.net.URLDecoder.decode(entry.arguments?.getString("title").orEmpty(), "UTF-8")
            val vm: CollectionViewModel = viewModel()
            CollectionScreen(
                collectionId = id,
                title = title,
                description = null,
                viewModel = vm,
                onProductClick = { navController.navigate(Routes.product(it)) },
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.PRODUCT,
            arguments = listOf(navArgument("slug") { type = NavType.StringType }),
        ) { entry ->
            val slug = entry.arguments?.getString("slug").orEmpty()
            val vm: ProductDetailViewModel = viewModel()
            ProductDetailScreen(
                slug = slug,
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onGoToCart = { navController.navigate(Routes.CART) },
            )
        }

        composable(Routes.CART) {
            CartScreen(
                onBack = { navController.popBackStack() },
                onCheckout = { navController.navigate(Routes.CHECKOUT) },
            )
        }

        composable(Routes.CHECKOUT) {
            val vm: CheckoutViewModel = viewModel()
            CheckoutScreen(
                viewModel = vm,
                onOrderPlaced = { orderId -> navController.navigate(Routes.orderSuccess(orderId)) { popUpTo(Routes.HOME) } },
            )
        }

        composable(
            route = Routes.ORDER_SUCCESS,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType }),
        ) { entry ->
            val orderId = entry.arguments?.getString("orderId")?.takeIf { it != "none" }
            OrderSuccessScreen(orderId = orderId, onContinueShopping = { navController.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true } } })
        }

        composable(Routes.AUTH) {
            val vm: AuthViewModel = viewModel()
            AuthScreen(viewModel = vm, onAuthenticated = { navController.popBackStack() })
        }

        composable(Routes.ACCOUNT) {
            AccountScreen(onSignOut = { navController.navigate(Routes.HOME) })
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                onBack = { navController.popBackStack() },
                onProductClick = { navController.navigate(Routes.product(it)) },
            )
        }
    }
}
