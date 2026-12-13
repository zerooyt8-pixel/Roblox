package com.example.firebase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException

enum class OperationType {
  CREATE,
  UPDATE,
  DELETE,
  GET,
  LIST,
  WRITE,
}

fun handleFirestoreError(
  error: Exception,
  operationType: OperationType,
  path: String?,
): String {
  val auth = runCatching { FirebaseAuth.getInstance() }.getOrNull()
  val user = auth?.currentUser
  val firestoreEx = generateSequence(error as Throwable) { it.cause }
    .filterIsInstance<FirebaseFirestoreException>()
    .firstOrNull()
  val errPayload = """
    {
      "error": "${error.message?.replace("\"", "\\\"") ?: "Unknown"}",
      "code": "${firestoreEx?.code?.name ?: error::class.java.simpleName}",
      "operationType": "${operationType.name.lowercase()}",
      "path": "${path ?: ""}",
      "uid": "${user?.uid ?: "none"}",
      "emailVerified": ${user?.isEmailVerified ?: false}
    }
  """.trimIndent()
  Log.e("FirestoreError", errPayload, error)
  return when (firestoreEx?.code) {
    FirebaseFirestoreException.Code.PERMISSION_DENIED ->
      "Access denied by security policy. Check your sign-in or license key status."
    FirebaseFirestoreException.Code.UNAVAILABLE ->
      "Network unavailable. Please check your internet connection and retry."
    else -> error.localizedMessage ?: "Firestore operation failed."
  }
}
