package com.anlarsinsoftware.deliverytrackingapp.data.model

import com.anlarsinsoftware.deliverytrackingapp.domain.model.PendingMediaUpload
import org.json.JSONArray
import org.json.JSONObject

object PendingUploadJsonAdapter {

    fun toJson(uploads: List<PendingMediaUpload>): String {
        val jsonArray = JSONArray()
        uploads.forEach { upload ->
            jsonArray.put(
                JSONObject()
                    .put("uploadId", upload.uploadId)
                    .put("routeId", upload.routeId)
                    .put("stopId", upload.stopId)
                    .put("localFilePath", upload.localFilePath)
                    .put("storagePath", upload.storagePath)
                    .put("createdAtMillis", upload.createdAtMillis)
            )
        }
        return jsonArray.toString()
    }

    fun fromJson(value: String): List<PendingMediaUpload> {
        if (value.isBlank()) return emptyList()
        val jsonArray = JSONArray(value)
        return buildList {
            for (index in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(index)
                add(
                    PendingMediaUpload(
                        uploadId = item.getString("uploadId"),
                        routeId = item.getString("routeId"),
                        stopId = item.getString("stopId"),
                        localFilePath = item.getString("localFilePath"),
                        storagePath = item.getString("storagePath"),
                        createdAtMillis = item.getLong("createdAtMillis")
                    )
                )
            }
        }
    }
}
