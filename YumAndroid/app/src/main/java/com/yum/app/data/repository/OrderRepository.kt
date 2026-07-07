package com.yum.app.data.repository

import com.yum.app.data.SupabaseClientProvider
import com.yum.app.data.models.Order
import io.github.jan_tennert.supabase.postgrest.from
import io.github.jan_tennert.supabase.postgrest.query.Order as SortOrder

class OrderRepository {
    private val client = SupabaseClientProvider.client

    /** Guest checkout is allowed by RLS — user_id may be null (spec §4 / §7). */
    suspend fun placeOrder(order: Order): Result<Order> = runCatching {
        client.from("orders").insert(order) { select() }.decodeSingle<Order>()
    }

    /** RLS auto-restricts to the signed-in user's own rows; admins see all. */
    suspend fun myOrders(): List<Order> = runCatching {
        client.from("orders") {
            order("created_at", SortOrder.DESCENDING)
        }.select().decodeList<Order>()
    }.getOrDefault(emptyList())
}
