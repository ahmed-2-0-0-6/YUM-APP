package com.yum.app.ui.screens.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yum.app.data.models.Product
import com.yum.app.data.repository.CatalogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CollectionViewModel : ViewModel() {
    private val repository = CatalogRepository(viewModelScope)

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    fun load(collectionId: String) {
        viewModelScope.launch {
            _products.value = repository.productsForCollection(collectionId)
        }
        // Also observe the live "all products" flow so edits/new items in this
        // collection reflect immediately without re-navigating.
        viewModelScope.launch {
            repository.products.collect { all ->
                _products.value = all.filter { it.collectionId == collectionId }
            }
        }
    }
}
