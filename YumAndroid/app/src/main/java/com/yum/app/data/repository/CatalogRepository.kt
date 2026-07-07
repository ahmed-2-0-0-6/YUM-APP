package com.yum.app.data.repository

import com.yum.app.data.SupabaseClientProvider
import com.yum.app.data.models.Collection
import com.yum.app.data.models.Product
import io.github.jan_tennert.supabase.postgrest.from
import io.github.jan_tennert.supabase.postgrest.query.Columns
import io.github.jan_tennert.supabase.postgrest.query.Order
import io.github.jan_tennert.supabase.realtime.PostgresAction
import io.github.jan_tennert.supabase.realtime.postgresChangeFlow
import io.github.jan_tennert.supabase.realtime.realtime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * This is the piece that makes the catalog "live": it opens a Supabase Realtime channel on
 * `products` and `collections`. Whenever an admin adds/edits/removes a row in the Supabase
 * dashboard (or the web app's admin panel), Postgres emits a change event over the channel,
 * this repository refetches, and every screen observing [products] / [collections] updates
 * automatically — no app release needed.
 */
class CatalogRepository(private val scope: CoroutineScope) {

    private val client = SupabaseClientProvider.client

    private val _collections = MutableStateFlow<List<Collection>>(emptyList())
    val collections: StateFlow<List<Collection>> = _collections.asStateFlow()

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val productSelect = Columns.raw(
        "id, collection_id, slug, title, description, fabric, images, price, " +
            "compare_at_price, currency, is_published, " +
            "product_variants(id, product_id, name, size, color, price, stock, sort_order)"
    )

    init {
        refreshCollections()
        refreshProducts()
        subscribeToRealtimeChanges()
    }

    private fun subscribeToRealtimeChanges() {
        val channel = client.realtime.channel("yum-catalog-live")

        // Any INSERT/UPDATE/DELETE on `products` re-fetches the published catalog.
        scope.launch {
            channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                table = "products"
            }.collect { refreshProducts() }
        }
        // Same for `collections` — new categories show up without an app update.
        scope.launch {
            channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                table = "collections"
            }.collect { refreshCollections() }
        }
        scope.launch {
            channel.subscribe()
        }
    }

    fun refreshCollections() {
        scope.launch {
            runCatching {
                client.from("collections")
                    .select()
                    .decodeList<Collection>()
                    .sortedBy { it.sortOrder }
            }.onSuccess { _collections.value = it }
        }
    }

    fun refreshProducts() {
        scope.launch {
            runCatching {
                client.from("products") {
                    filter { eq("is_published", true) }
                    order("created_at", Order.DESCENDING)
                }.select(productSelect).decodeList<Product>()
            }.onSuccess { _products.value = it }
        }
    }

    suspend fun productsForCollection(collectionId: String): List<Product> = runCatching {
        client.from("products") {
            filter {
                eq("is_published", true)
                eq("collection_id", collectionId)
            }
            order("created_at", Order.DESCENDING)
        }.select(productSelect).decodeList<Product>()
    }.getOrDefault(emptyList())

    suspend fun productBySlug(slug: String): Product? = runCatching {
        client.from("products") {
            filter {
                eq("slug", slug)
                eq("is_published", true)
            }
        }.select(productSelect).decodeSingleOrNull<Product>()
    }.getOrNull()

    suspend fun search(query: String): List<Product> = runCatching {
        client.from("products") {
            filter {
                ilike("title", "%$query%")
                eq("is_published", true)
            }
        }.select(productSelect).decodeList<Product>()
    }.getOrDefault(emptyList())
}
