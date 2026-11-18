package com.nutricent.app.data.repositories

data class SyncResult(
    val foodSynced: Int = 0,
    val weightSynced: Int = 0,
    val profileSynced: Boolean = false,
    val failed: Int = 0
) {
    val isSuccessful: Boolean
        get() = failed == 0
}