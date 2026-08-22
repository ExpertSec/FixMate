package com.electrofix.data

import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer belum di-provide — pastikan ElectroFixApp membungkus NavGraph dengan CompositionLocalProvider(LocalAppContainer provides appContainer)")
}
