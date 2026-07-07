package com.yum.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yum.app.data.repository.CatalogRepository

class HomeViewModel : ViewModel() {
    val repository = CatalogRepository(viewModelScope)
    val collections = repository.collections
    val products = repository.products
}
