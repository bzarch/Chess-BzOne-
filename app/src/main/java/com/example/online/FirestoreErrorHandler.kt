package com.example.online

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONObject

enum class OperationType {
    CREATE, UPDATE, DELETE, LIST, GET, WRITE
}

fun handleFirestoreError(
    error: Exception,
    operationType: OperationType,
    path: String?
) {
    val auth = runCatching { FirebaseAuth.getInstance() }.getOrNull()
    val user = auth?.currentUser
    val payload = JSONObject().apply {
        put("error", error.message ?: error.toString())
        put("operationType", operationType.name)
        put("path", path ?: JSONObject.NULL)
        put("authInfo", JSONObject().apply {
            put("userId", user?.uid ?: JSONObject.NULL)
            put("email", user?.email ?: JSONObject.NULL)
            put("emailVerified", user?.isEmailVerified ?: false)
        })
    }
    Log.e("FirestoreError", payload.toString(), error)
}
