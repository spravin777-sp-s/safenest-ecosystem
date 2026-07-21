package com.safenest.parent.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage
import javax.inject.Inject
import javax.inject.Singleton

import com.safenest.parent.constants.FirebaseConstants

@Singleton
class FirebaseManager @Inject constructor() {
  val auth: FirebaseAuth = FirebaseAuth.getInstance()
  val firestore: FirebaseFirestore = FirebaseFirestore.getInstance().apply {
    try {
      firestoreSettings = firestoreSettings {
        isPersistenceEnabled = true
        cacheSizeBytes = 50L * 1024 * 1024  // 50 MB cache
      }
    } catch (e: IllegalStateException) {
      // Ignored if already started
    }
  }
  val realtimeDb: FirebaseDatabase = FirebaseDatabase.getInstance("https://familyguardian-44881-default-rtdb.asia-southeast1.firebasedatabase.app").apply {
    setPersistenceEnabled(true)
    setPersistenceCacheSizeBytes(5L * 1024 * 1024)  // 5 MB
  }
  val storage: FirebaseStorage = FirebaseStorage.getInstance()
  val messaging: FirebaseMessaging = FirebaseMessaging.getInstance()

  fun childRef(childId: String) =
    firestore.collection(FirebaseConstants.Collections.CHILDREN).document(childId.ifBlank { "placeholder_no_child_paired" })

  fun childCollection(childId: String, collection: String) =
    firestore.collection(FirebaseConstants.Collections.CHILDREN).document(childId.ifBlank { "placeholder_no_child_paired" })
      .collection(collection)

  fun statusRef(childId: String) =
    realtimeDb.getReference(FirebaseConstants.RealtimeDb.STATUS).child(childId.ifBlank { "placeholder_no_child_paired" })
}