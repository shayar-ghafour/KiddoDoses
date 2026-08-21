package com.gibrsoz.kiddodose.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.gibrsoz.kiddodose.ui.main.MainScreen
import com.gibrsoz.kiddodose.ui.settings.SettingsScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
sealed class AppRoute : NavKey {
    @Serializable data object Main : AppRoute()
    @Serializable data object Settings : AppRoute()
}

// Nav3 serializes the back stack with a PolymorphicSerializer(NavKey::class); every concrete
// route must be registered, keyed by its runtime serial name.
private val routeSerializersModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(AppRoute.Main::class)
        subclass(AppRoute.Settings::class)
    }
}

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(
        configuration = SavedStateConfiguration { serializersModule = routeSerializersModule },
        AppRoute.Main
    )

    NavDisplay(backStack = backStack) { key ->
        when (key) {
            is AppRoute.Main -> NavEntry(key) {
                MainScreen(onOpenSettings = { backStack.add(AppRoute.Settings) })
            }
            is AppRoute.Settings -> NavEntry(key) {
                SettingsScreen(onBack = { if (backStack.size > 1) backStack.removeLast() })
            }
            else -> error("Unsupported route: $key")
        }
    }
}