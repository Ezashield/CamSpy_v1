package com.example.camspy

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

object ApiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    fun heartbeat(baseUrl: String, info: JSONObject): JSONObject? {
        val body = info.toString().toRequestBody("application/json".toMediaType())
        val req = Request.Builder().url("$baseUrl/heartbeat").post(body).build()
        return try {
            client.newCall(req).execute().use { r ->
                JSONObject(r.body?.string() ?: return null)
            }
        } catch (e: Exception) { null }
    }

    fun uploadPhoto(baseUrl: String, deviceId: String, photo: File, ts: Long): Boolean {
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("device_id", deviceId)
            .addFormDataPart("ts", ts.toString())
            .addFormDataPart("type", "camera")
            .addFormDataPart("photo", photo.name, photo.asRequestBody("image/jpeg".toMediaType()))
            .build()
        val req = Request.Builder().url("$baseUrl/upload").post(body).build()
        return try { client.newCall(req).execute().use { it.isSuccessful } } catch (e: Exception) { false }
    }

    fun uploadApps(baseUrl: String, deviceId: String, apps: List<Pair<String, String>>) {
        val arr = JSONArray()
        apps.forEach { arr.put(JSONObject().apply { put("name", it.first); put("pkg", it.second) }) }
        val body = JSONObject().apply { put("device_id", deviceId); put("apps", arr) }
            .toString().toRequestBody("application/json".toMediaType())
        val req = Request.Builder().url("$baseUrl/apps").post(body).build()
        try { client.newCall(req).execute().close() } catch (_: Exception) {}
    }

    fun commandResult(baseUrl: String, id: Int, result: String, status: String = "done") {
        val body = JSONObject().apply { put("result", result); put("status", status) }
            .toString().toRequestBody("application/json".toMediaType())
        val req = Request.Builder().url("$baseUrl/command-result/$id").post(body).build()
        try { client.newCall(req).execute().close() } catch (_: Exception) {}
    }
}
