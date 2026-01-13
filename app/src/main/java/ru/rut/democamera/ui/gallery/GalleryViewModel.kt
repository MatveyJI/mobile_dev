package ru.rut.democamera.ui.gallery

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.rut.democamera.data.model.MediaFile
import ru.rut.democamera.data.repository.GalleryRepository

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GalleryRepository(application.applicationContext)
    private val _mediaList = MutableLiveData<List<MediaFile>>()
    val mediaList: LiveData<List<MediaFile>> = _mediaList

    init {
        loadMedia()
    }

    fun loadMedia() {
        viewModelScope.launch {
            val files = repository.getMediaFiles()
            _mediaList.postValue(files)
        }
    }
}