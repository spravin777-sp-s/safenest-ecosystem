package com.safenest.parent.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FieldValue
import com.safenest.parent.constants.FirebaseConstants
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.remote.FirebaseManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
  private val firebase: FirebaseManager,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
  val authState = _authState.asStateFlow()

  init {
    firebase.auth.addAuthStateListener { auth ->
      if (auth.currentUser != null) {
        viewModelScope.launch {
          checkSetupComplete(auth.currentUser!!.uid)
        }
      } else {
        _authState.value = AuthState.Unauthenticated
      }
    }
  }

  private suspend fun checkSetupComplete(uid: String) {
    try {
      val parent = firebase.firestore.collection(FirebaseConstants.Collections.PARENTS).document(uid).get().await()
      
      // Update/verify parent's FCM token in Firestore on app launch
      if (parent.exists()) {
        try {
          val fcmToken = com.google.firebase.messaging.FirebaseMessaging.getInstance().token.await()
          firebase.firestore.collection(FirebaseConstants.Collections.PARENTS).document(uid)
            .update("fcmToken", fcmToken).await()
        } catch (fcmEx: Exception) {
          com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance().recordException(fcmEx)
        }
      }

      val childId = dataStore.getActiveChildIdOrNull()
      if (!parent.exists() || childId == null) {
        _authState.value = AuthState.NeedsSetup
      } else {
        _authState.value = AuthState.Authenticated(uid, childId)
      }
    } catch (e: Exception) {
      _authState.value = AuthState.NeedsSetup
    }
  }

  fun login(email: String, password: String) {
    viewModelScope.launch {
      _authState.value = AuthState.Loading
      try {
        val result = firebase.auth.signInWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid
        if (uid != null) {
          val fcmToken = com.google.firebase.messaging.FirebaseMessaging.getInstance().token.await()
          firebase.firestore.collection(FirebaseConstants.Collections.PARENTS).document(uid)
            .update("fcmToken", fcmToken).await()
        }
        // Auth listener fires automatically
      } catch (e: Exception) {
        _authState.value = AuthState.Error(e.message ?: "Login failed")
      }
    }
  }

  fun signup(name: String, email: String, password: String) {
    viewModelScope.launch {
      _authState.value = AuthState.Loading
      try {
        val result = firebase.auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid!!

        // Create parent document
        val fcmToken = com.google.firebase.messaging.FirebaseMessaging.getInstance().token.await()
        firebase.firestore.collection(FirebaseConstants.Collections.PARENTS).document(uid).set(mapOf(
          "authId" to uid,
          "email" to email,
          "displayName" to name,
          "fcmToken" to fcmToken,
          "createdAt" to FieldValue.serverTimestamp()
        )).await()

        _authState.value = AuthState.NeedsSetup
      } catch (e: Exception) {
        _authState.value = AuthState.Error(e.message ?: "Signup failed")
      }
    }
  }

  fun logout() {
    firebase.auth.signOut()
    viewModelScope.launch { dataStore.clearAll() }
  }
}

sealed class AuthState {
  object Loading : AuthState()
  object Unauthenticated : AuthState()
  object NeedsSetup : AuthState()
  data class Authenticated(val uid: String, val childId: String) : AuthState()
  data class Error(val message: String) : AuthState()
}