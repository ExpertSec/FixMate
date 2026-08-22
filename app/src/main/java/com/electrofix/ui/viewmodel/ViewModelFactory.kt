package com.electrofix.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.Composable
import com.electrofix.data.AppContainer

/** Factory generik supaya ViewModel bisa menerima AppContainer di constructor tanpa Hilt. */
class GenericViewModelFactory<VM : ViewModel>(private val creator: () -> VM) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
}

@Composable
inline fun <reified VM : ViewModel> rememberViewModel(noinline creator: () -> VM): VM {
    return viewModel(factory = GenericViewModelFactory(creator))
}
