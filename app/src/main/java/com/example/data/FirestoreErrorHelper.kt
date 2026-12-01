package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
    CREATE, UPDATE, DELETE, LIST, GET, WRITE
}

/**
 * Structured Firestore error logger & exception handler per Firebase Android guidelines.
 * Logs machine-readable diagnostic context (auth state, operation, path) without leaking secrets.
 */
fun handleFirestoreError(
    exception: Exception,
    operationType: OperationType,
    path: String?
): Nothing {
    val user = runCatching { Firebase.auth.currentUser }.getOrNull()
    val providerArray = JSONArray().apply {
        user?.providerData?.forEach { info ->
            put(
                JSONObject().apply {
                    put("providerId", info.providerId)
                    put("displayName", info.displayName ?: JSONObject.NULL)
                }
            )
        }
    }
    val errJson = JSONObject().apply {
        put("error", exception.message ?: exception.javaClass.simpleName)
        put("operationType", operationType.name.lowercase())
        put("path", path ?: JSONObject.NULL)
        put(
            "authInfo",
            JSONObject().apply {
                put("userId", user?.uid ?: JSONObject.NULL)
                put("email", user?.email ?: JSONObject.NULL)
                put("emailVerified", user?.isEmailVerified ?: false)
                put("isAnonymous", user?.isAnonymous ?: false)
                put("providerInfo", providerArray)
            }
        )
    }
    runCatching { Log.e("FirestoreError", "Firestore Error: $errJson") }
    throw RuntimeException(errJson.toString(), exception)
}
