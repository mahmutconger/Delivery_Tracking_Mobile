package com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.pending

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.anlarsinsoftware.deliverytrackingapp.data.model.PendingUploadJsonAdapter
import com.anlarsinsoftware.deliverytrackingapp.domain.model.PendingMediaUpload
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.first

private val Context.pendingUploadDataStore by preferencesDataStore(name = "pending_uploads")

class DataStorePendingUploadLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) : PendingUploadLocalDataSource {

    override suspend fun getAll(): List<PendingMediaUpload> {
        val json = context.pendingUploadDataStore.data.first()[PENDING_UPLOADS_KEY].orEmpty()
        return PendingUploadJsonAdapter.fromJson(json)
    }

    override suspend fun getById(uploadId: String): PendingMediaUpload? {
        return getAll().firstOrNull { it.uploadId == uploadId }
    }

    override suspend fun add(upload: PendingMediaUpload) {
        val current = getAll().filterNot { it.uploadId == upload.uploadId } + upload
        context.pendingUploadDataStore.edit { preferences ->
            preferences[PENDING_UPLOADS_KEY] = PendingUploadJsonAdapter.toJson(current)
        }
    }

    override suspend fun remove(uploadId: String) {
        val current = getAll().filterNot { it.uploadId == uploadId }
        context.pendingUploadDataStore.edit { preferences ->
            preferences[PENDING_UPLOADS_KEY] = PendingUploadJsonAdapter.toJson(current)
        }
    }

    private companion object {
        val PENDING_UPLOADS_KEY = stringPreferencesKey("pending_uploads_json")
    }
}
