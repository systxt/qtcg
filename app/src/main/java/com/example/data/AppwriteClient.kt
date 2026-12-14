package com.example.data

import android.content.Context
import com.example.BuildConfig
import io.appwrite.Client
import io.appwrite.services.Account
import io.appwrite.services.Databases

object AppwriteClient {
    val endpoint: String
        get() = BuildConfig.APPWRITE_ENDPOINT.trim().ifBlank { "https://cloud.appwrite.io/v1" }

    val projectId: String
        get() = BuildConfig.APPWRITE_PROJECT_ID.trim()

    val databaseId: String
        get() = BuildConfig.APPWRITE_DATABASE_ID.trim()

    val profilesCollectionId: String
        get() = BuildConfig.APPWRITE_PROFILES_COLLECTION_ID.trim()

    val cardsCollectionId: String
        get() = BuildConfig.APPWRITE_CARDS_COLLECTION_ID.trim()

    val isProjectConfigured: Boolean
        get() = endpoint.isNotBlank() &&
            projectId.isNotBlank() &&
            projectId != "YOUR_APPWRITE_PROJECT_ID"

    val isConfigured: Boolean
        get() = isProjectConfigured &&
            databaseId.isNotBlank() &&
            profilesCollectionId.isNotBlank() &&
            cardsCollectionId.isNotBlank()

    @Volatile
    private var _client: Client? = null

    @Volatile
    private var _account: Account? = null

    @Volatile
    private var _databases: Databases? = null

    val client: Client
        get() = _client ?: error("AppwriteClient.init(context) must be called before accessing client")

    val account: Account
        get() = _account ?: error("AppwriteClient.init(context) must be called before accessing account")

    val databases: Databases
        get() = _databases ?: error("AppwriteClient.init(context) must be called before accessing databases")

    fun init(context: Context): AppwriteClient {
        if (_client == null) {
            synchronized(this) {
                if (_client == null) {
                    val createdClient = Client(context.applicationContext)
                        .setEndpoint(endpoint)
                        .setProject(projectId)
                    _client = createdClient
                    _account = Account(createdClient)
                    _databases = Databases(createdClient)
                }
            }
        }
        return this
    }

    suspend fun ping(): Result<String> {
        val activeClient = _client
            ?: return Result.failure(IllegalStateException("AppwriteClient not initialized"))
        return try {
            Result.success(activeClient.ping())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
