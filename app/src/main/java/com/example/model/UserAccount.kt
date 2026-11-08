package com.example.model

data class UserAccount(
    val userId: String,
    val email: String,
    val username: String,
    val isCloudSynced: Boolean = true,
    val authProvider: String = "Email",
    val registeredTimestamp: Long = System.currentTimeMillis(),
    val lastBackupTimestamp: Long = System.currentTimeMillis()
) {
    // Backward compatibility accessor
    val driverTag: String get() = username
}

