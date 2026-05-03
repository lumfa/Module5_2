package com.example.module5_2

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class GalleryViewModel(private val context: Context) : ViewModel() {

    private val repository = PhotoRepository(context)

    private val _photos = MutableStateFlow<List<File>>(emptyList())
    val photos: StateFlow<List<File>> = _photos

    private val _bitmaps = MutableStateFlow<Map<String, Bitmap?>>(emptyMap())
    val bitmaps: StateFlow<Map<String, Bitmap?>> = _bitmaps

    init {
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch {
            val photoList = repository.loadAllPhotos()
            _photos.value = photoList
            photoList.forEach { file ->
                loadBitmapForFile(file)
            }
        }
    }

    private fun loadBitmapForFile(file: File) {
        viewModelScope.launch {
            val bitmap = repository.loadPhotoBitmap(file)
            _bitmaps.value = _bitmaps.value.toMutableMap().apply {
                put(file.absolutePath, bitmap)
            }
        }
    }

    fun addPhoto(file: File) {
        viewModelScope.launch {
            _photos.value = listOf(file) + _photos.value
            loadBitmapForFile(file)
        }
    }
}