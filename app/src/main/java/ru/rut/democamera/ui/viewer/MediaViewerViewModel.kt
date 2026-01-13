package ru.rut.democamera.ui.viewer

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.rut.democamera.data.repository.GalleryRepository

class MediaViewerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GalleryRepository(application.applicationContext)
    private val _deleteState = MutableLiveData<DeleteState>()
    val deleteState: LiveData<DeleteState> = _deleteState

    fun deleteFile(uri: Uri) {
        viewModelScope.launch {
            try {
                repository.deleteMedia(uri)
                _deleteState.value = DeleteState.Success
            } catch (e: SecurityException) {
                _deleteState.value = DeleteState.PermissionRequired(e)
            } catch (e: Exception) {
                _deleteState.value = DeleteState.Error(e.message ?: "Unknown error")
            }
        }
    }

    sealed class DeleteState {
        object Success : DeleteState()
        data class PermissionRequired(val exception: SecurityException) : DeleteState()
        data class Error(val message: String) : DeleteState()
    }
}