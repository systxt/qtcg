package com.example.data

import android.content.Context
import io.appwrite.Client
import io.appwrite.services.Account
import io.appwrite.services.Databases

object AppwriteClientProvider {
    val endpoint: String get() = AppwriteClient.endpoint
    val projectId: String get() = AppwriteClient.projectId
    val databaseId: String get() = AppwriteClient.databaseId
    val profilesCollectionId: String get() = AppwriteClient.profilesCollectionId
    val cardsCollectionId: String get() = AppwriteClient.cardsCollectionId

    val isConfigured: Boolean
        get() = AppwriteClient.isConfigured

    fun getClient(context: Context): Client = AppwriteClient.init(context).client

    fun getAccount(context: Context): Account = AppwriteClient.init(context).account

    fun getDatabases(context: Context): Databases = AppwriteClient.init(context).databases
}
