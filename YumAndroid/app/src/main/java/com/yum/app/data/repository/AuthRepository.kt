package com.yum.app.data.repository

import com.yum.app.data.SupabaseClientProvider
import io.github.jan_tennert.supabase.gotrue.auth
import io.github.jan_tennert.supabase.gotrue.providers.builtin.Email
import io.github.jan_tennert.supabase.gotrue.status.SessionStatus
import io.github.jan_tennert.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.StateFlow

class AuthRepository {
    private val client = SupabaseClientProvider.client

    val sessionStatus: StateFlow<SessionStatus> get() = client.auth.sessionStatus

    val currentUserId: String? get() = client.auth.currentUserOrNull()?.id
    val currentUserEmail: String? get() = client.auth.currentUserOrNull()?.email

    suspend fun signUp(email: String, password: String): Result<Unit> = runCatching {
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signOut(): Result<Unit> = runCatching { client.auth.signOut() }

    /** RLS-safe admin check via the `has_role` RPC described in the spec (§7). */
    suspend fun isAdmin(): Boolean = runCatching {
        val uid = currentUserId ?: return false
        client.postgrest.rpc(
            "has_role",
            mapOf("_user_id" to uid, "_role" to "admin")
        ).decodeAs<Boolean>()
    }.getOrDefault(false)
}
