package ru.rut.democamera.ui.utils

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ru.rut.democamera.ui.gallery.GalleryViewModel
import ru.rut.democamera.ui.viewer.MediaViewerViewModel

class ViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(GalleryViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                GalleryViewModel(application) as T
            }
            modelClass.isAssignableFrom(MediaViewerViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                MediaViewerViewModel(application) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}