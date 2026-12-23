package com.example.data

import android.util.Log
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it !is CancellationException } ?: exception

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("RoseVerseStorage", "Storage Error: $jsonString")
    return jsonString
}

fun friendlyFirestoreMessage(error: Throwable, fallback: String): String {
    val msg = error.message.orEmpty()
    val lower = msg.lowercase()
    return when {
        "api" in lower || "key" in lower || "secret" in lower || "token" in lower ||
            "http" in lower || "401" in lower || "403" in lower || "429" in lower ||
            "500" in lower || "503" in lower || "app check" in lower ||
            "recaptcha" in lower || "quota" in lower || "firebase" in lower ||
            "exception" in lower || "permission_denied" in lower || "unavailable" in lower -> "Something went wrong"
        msg.isNotBlank() && msg.length < 120 -> msg
        else -> fallback.ifBlank { "Something went wrong" }
    }
}

fun sanitizeUserError(error: Throwable?): String {
    if (error == null) return "Something went wrong"
    return friendlyFirestoreMessage(error, "Something went wrong")
}
