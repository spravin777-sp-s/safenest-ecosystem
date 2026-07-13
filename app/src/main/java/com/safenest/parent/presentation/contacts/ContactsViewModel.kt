package com.safenest.parent.presentation.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.parent.data.local.ParentDataStore
import com.safenest.parent.data.models.Contact
import com.safenest.parent.data.remote.FirestoreDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactsViewModel @Inject constructor(
  private val firestoreDataSource: FirestoreDataSource,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val _childId = MutableStateFlow("")
  private val childId: String get() = _childId.value

  private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
  val contacts = _contacts.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading = _isLoading.asStateFlow()

  init {
    viewModelScope.launch {
      _childId.value = dataStore.getActiveChildId()
      loadContacts()
    }
  }

  private fun loadContacts() {
    viewModelScope.launch {
      _isLoading.value = true
      try {
        val results = firestoreDataSource.getContacts(childId)
        _contacts.value = results
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      } finally {
        _isLoading.value = false
      }
    }
  }

  fun blockContact(contactId: String) {
    viewModelScope.launch {
      try {
        firestoreDataSource.blockContact(childId, contactId)
        loadContacts()
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }
}
