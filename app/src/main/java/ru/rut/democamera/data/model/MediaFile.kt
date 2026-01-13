package ru.rut.democamera.data.model

import android.net.Uri

data class MediaFile(val uri: Uri,
                     val isVideo: Boolean,
                     val date: Long,
                     val id: Long)