package com.example.viewmodel

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.BookingEntity
import com.example.data.remote.FirebaseCloudRepository
import com.example.model.CloudBookingDoc
import com.example.model.FavouriteWorkerDoc
import com.example.model.SavedAddressDoc
import com.example.model.UserProfileDoc
import com.example.model.WorkerProfile
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface CloudUiState<out T> {
    data object SignedOut : CloudUiState<Nothing>
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth -> trySend(auth.currentUser) }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class AuthCloudViewModel(
    private val cloudRepository: FirebaseCloudRepository
) : ViewModel() {

    private val auth: FirebaseAuth = Firebase.auth

    val currentUser: StateFlow<FirebaseUser?> = auth.authStateFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), auth.currentUser)

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    private var autoSignInAttempted = false

    @OptIn(ExperimentalCoroutinesApi::class)
    val userProfileState: StateFlow<CloudUiState<UserProfileDoc?>> = currentUser
        .flatMapLatest { user ->
            if (user == null || user.uid.isBlank()) {
                flowOf(CloudUiState.SignedOut)
            } else {
                cloudRepository.observeUserProfile(user.uid)
                    .map<UserProfileDoc?, CloudUiState<UserProfileDoc?>> { CloudUiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val root = firestoreError ?: error
                        emit(CloudUiState.Error(root.message ?: "Failed to load profile"))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.SignedOut)

    @OptIn(ExperimentalCoroutinesApi::class)
    val savedAddressesState: StateFlow<CloudUiState<List<SavedAddressDoc>>> = currentUser
        .flatMapLatest { user ->
            if (user == null || user.uid.isBlank()) {
                flowOf(CloudUiState.SignedOut)
            } else {
                cloudRepository.observeSavedAddresses(user.uid)
                    .map<List<SavedAddressDoc>, CloudUiState<List<SavedAddressDoc>>> { CloudUiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val root = firestoreError ?: error
                        emit(CloudUiState.Error(root.message ?: "Failed to load saved addresses"))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.SignedOut)

    @OptIn(ExperimentalCoroutinesApi::class)
    val cloudFavouritesState: StateFlow<CloudUiState<List<FavouriteWorkerDoc>>> = currentUser
        .flatMapLatest { user ->
            if (user == null || user.uid.isBlank()) {
                flowOf(CloudUiState.SignedOut)
            } else {
                cloudRepository.observeCloudFavourites(user.uid)
                    .map<List<FavouriteWorkerDoc>, CloudUiState<List<FavouriteWorkerDoc>>> { CloudUiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val root = firestoreError ?: error
                        emit(CloudUiState.Error(root.message ?: "Failed to load cloud favourites"))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.SignedOut)

    @OptIn(ExperimentalCoroutinesApi::class)
    val cloudBookingsState: StateFlow<CloudUiState<List<CloudBookingDoc>>> = currentUser
        .flatMapLatest { user ->
            if (user == null || user.uid.isBlank()) {
                flowOf(CloudUiState.SignedOut)
            } else {
                cloudRepository.observeCloudBookings(user.uid)
                    .map<List<CloudBookingDoc>, CloudUiState<List<CloudBookingDoc>>> { CloudUiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val root = firestoreError ?: error
                        emit(CloudUiState.Error(root.message ?: "Failed to load cloud bookings"))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.SignedOut)

    // Silent auto-sign-in if user previously authorized, never blocking guest launch
    fun attemptSilentAutoSignIn(context: Context) {
        if (autoSignInAttempted || auth.currentUser != null) return
        autoSignInAttempted = true
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            return
        }
        val credentialManager = CredentialManager.create(context)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        viewModelScope.launch {
            try {
                val cred = credentialManager.getCredential(context, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                }
            } catch (_: Exception) {
                // Guest mode continues silently
            }
        }
    }

    fun signInWithGoogle(context: Context, onSuccess: () -> Unit = {}) {
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            _authMessage.value = "Google Sign-In configuration missing: default_web_client_id not found"
            return
        }
        val credentialManager = CredentialManager.create(context)
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        viewModelScope.launch {
            _authLoading.value = true
            _authMessage.value = null
            try {
                val activity = context as? Activity
                    ?: throw IllegalStateException("Activity context required for Google Sign-In.")
                val cred = credentialManager.getCredential(activity, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    val result = auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                    val user = result.user
                    if (user != null) {
                        cloudRepository.ensureOrUpdateProfile(
                            displayName = user.displayName ?: "Kera Customer",
                            email = user.email ?: "customer@keralocal.app",
                            phone = user.phoneNumber,
                            defaultLocality = "Edappally",
                            defaultDistrict = "Ernakulam",
                            accessibilityMode = false
                        )
                    }
                    _authLoading.value = false
                    _authMessage.value = "Signed in as ${user?.displayName ?: user?.email ?: "Customer"}"
                    onSuccess()
                } else {
                    _authLoading.value = false
                    _authMessage.value = "Unexpected credential type returned."
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
                _authLoading.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Google Sign-In failed", e)
                _authLoading.value = false
                _authMessage.value = e.localizedMessage ?: "Sign in failed"
            }
        }
    }

    fun signOut(context: Context) {
        val credentialManager = CredentialManager.create(context)
        viewModelScope.launch {
            withContext(NonCancellable) {
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w("Auth", "Failed to clear credential state: ${e.message}")
                } finally {
                    auth.signOut()
                    _authMessage.value = "Signed out. Guest browsing remains available."
                }
            }
        }
    }

    fun saveProfile(displayName: String, phone: String, locality: String, district: String, accessibility: Boolean) {
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            val res = cloudRepository.ensureOrUpdateProfile(
                displayName = displayName,
                email = user.email ?: "customer@keralocal.app",
                phone = phone,
                defaultLocality = locality,
                defaultDistrict = district,
                accessibilityMode = accessibility
            )
            _authMessage.value = if (res.isSuccess) "Cloud profile updated." else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun addAddress(address: SavedAddressDoc) {
        viewModelScope.launch {
            val res = cloudRepository.addSavedAddress(address)
            _authMessage.value = if (res.isSuccess) "Address saved to cloud." else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            cloudRepository.deleteSavedAddress(addressId)
        }
    }

    fun syncLocalDataToCloud(favourites: List<WorkerProfile>, bookings: List<BookingEntity>) {
        if (auth.currentUser == null) return
        viewModelScope.launch {
            favourites.forEach { cloudRepository.syncFavourite(it, add = true) }
            bookings.forEach { cloudRepository.syncBookingToCloud(it) }
            _authMessage.value = "Synced ${favourites.size} favourites and ${bookings.size} bookings to your Google account."
        }
    }

    fun clearAuthMessage() {
        _authMessage.value = null
    }
}
