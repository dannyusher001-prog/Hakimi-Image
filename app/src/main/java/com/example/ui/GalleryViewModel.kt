package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.PersonEntity
import com.example.data.PhotoEntity
import com.example.data.PhotoRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    SMART, CLEANER, PROFILE
}

enum class ScanState {
    IDLE, SCANNING, RESULT
}

class GalleryViewModel(
    application: Application,
    private val repository: PhotoRepository
) : AndroidViewModel(application) {

    // --- Navigation & App Configuration ---
    private val _currentTab = MutableStateFlow(AppTab.SMART)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _language = MutableStateFlow("zh") // "zh" (Chinese) or "en" (English)
    val language: StateFlow<String> = _language.asStateFlow()

    // --- Module 1: AI Smart States ---
    private val _selectedCategory = MutableStateFlow("全部") // "全部", "风景", "动物", "人物"
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _isFaceClusterMode = MutableStateFlow(false)
    val isFaceClusterMode: StateFlow<Boolean> = _isFaceClusterMode.asStateFlow()

    private val _selectedPerson = MutableStateFlow<PersonEntity?>(null)
    val selectedPerson: StateFlow<PersonEntity?> = _selectedPerson.asStateFlow()

    val persons: StateFlow<List<PersonEntity>> = repository.allPersons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val photos: StateFlow<List<PhotoEntity>> = repository.allPhotos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Module 2: Similar Image Finder States ---
    private val _scanState = MutableStateFlow(ScanState.IDLE)
    val scanState: StateFlow<ScanState> = _scanState.asStateFlow()

    private val _scanProgress = MutableStateFlow(0f)
    val scanProgress: StateFlow<Float> = _scanProgress.asStateFlow()

    private val _scannedFilesCount = MutableStateFlow(0)
    val scannedFilesCount: StateFlow<Int> = _scannedFilesCount.asStateFlow()

    private val _similarFoundCount = MutableStateFlow(0)
    val similarFoundCount: StateFlow<Int> = _similarFoundCount.asStateFlow()

    private val _currentScanningPath = MutableStateFlow("")
    val currentScanningPath: StateFlow<String> = _currentScanningPath.asStateFlow()

    private val _previewPhoto = MutableStateFlow<PhotoEntity?>(null)
    val previewPhoto: StateFlow<PhotoEntity?> = _previewPhoto.asStateFlow()

    // --- Seed on Init ---
    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    // --- Operations ---
    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun toggleLanguage() {
        _language.value = if (_language.value == "zh") "en" else "zh"
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
        _selectedPerson.value = null // Clear person detail view when changing category
    }

    fun setFaceClusterMode(enabled: Boolean) {
        _isFaceClusterMode.value = enabled
        _selectedPerson.value = null
    }

    fun selectPerson(person: PersonEntity?) {
        _selectedPerson.value = person
    }

    fun startScan() {
        viewModelScope.launch {
            _scanState.value = ScanState.SCANNING
            _scanProgress.value = 0f
            _scannedFilesCount.value = 0
            _similarFoundCount.value = 0
            _currentScanningPath.value = "/sdcard/DCIM/Camera/"

            val scanPaths = listOf(
                "DCIM/Camera/IMG_Fuji_Mountain.jpg",
                "DCIM/Camera/IMG_Swiss_Alps.jpg",
                "DCIM/Camera/IMG_Sunset_Coast_A.jpg",
                "DCIM/Camera/IMG_Sunset_Coast_B.jpg",
                "DCIM/Camera/IMG_Golden_Retriever.jpg",
                "DCIM/Camera/IMG_Sleeping_Cat_A.jpg",
                "DCIM/Camera/IMG_Sleeping_Cat_B.jpg",
                "DCIM/Camera/IMG_Alice_Smile.jpg",
                "DCIM/Camera/IMG_Alice_Profile_A.jpg",
                "DCIM/Camera/IMG_Alice_Profile_B.jpg",
                "DCIM/Camera/IMG_Bob_Classic.jpg",
                "DCIM/Camera/IMG_Bob_Work.jpg",
                "DCIM/Camera/IMG_Charlie_Cafe.jpg",
                "Pictures/Screenshots/SCR_20260714_01.png",
                "Pictures/Screenshots/SCR_20260715_02.png",
                "Download/WeChat/IMG_Wechat_Share_92.jpg",
                "Download/Save/IMG_Meme_Dog.jpg"
            )

            // Simulate folder and file scanning preview animations
            val totalSteps = 40
            for (step in 1..totalSteps) {
                delay(90) // wait ~90ms per step -> total ~3.6 seconds scan
                val progress = step.toFloat() / totalSteps
                _scanProgress.value = progress

                // File counter ticks up
                _scannedFilesCount.value = (progress * 1284).toInt()

                // Simulating match counts ticking up as we find similar files
                if (step == 10) {
                    _similarFoundCount.value = 2
                } else if (step == 22) {
                    _similarFoundCount.value = 4
                } else if (step == 35) {
                    _similarFoundCount.value = 6
                }

                // Random file paths being actively scanned
                val pathIdx = (step % scanPaths.size)
                _currentScanningPath.value = "/sdcard/${scanPaths[pathIdx]}"
            }

            // Completed scan
            _scanProgress.value = 1.0f
            _scannedFilesCount.value = 1284
            _similarFoundCount.value = 6
            delay(400)
            _scanState.value = ScanState.RESULT
        }
    }

    fun cancelScan() {
        _scanState.value = ScanState.IDLE
        _scanProgress.value = 0f
        _scannedFilesCount.value = 0
        _similarFoundCount.value = 0
    }

    fun deletePhoto(photo: PhotoEntity) {
        viewModelScope.launch {
            repository.deletePhotoById(photo.id)
            // If the photo was a preview, clear it
            if (_previewPhoto.value?.id == photo.id) {
                _previewPhoto.value = null
            }
        }
    }

    fun batchDeleteSimilar(similarGroups: Map<Int, List<PhotoEntity>>) {
        viewModelScope.launch {
            val idsToDelete = mutableListOf<Int>()
            for (group in similarGroups.values) {
                if (group.size > 1) {
                    // Keep the first photo (the original) and delete all other duplicates in the group
                    val duplicates = group.drop(1)
                    idsToDelete.addAll(duplicates.map { it.id })
                }
            }
            if (idsToDelete.isNotEmpty()) {
                repository.deletePhotosByIds(idsToDelete)
            }
        }
    }

    fun showPreview(photo: PhotoEntity?) {
        _previewPhoto.value = photo
    }

    fun resetDatabase() {
        viewModelScope.launch {
            repository.resetDatabase()
            _scanState.value = ScanState.IDLE
            _scanProgress.value = 0f
            _scannedFilesCount.value = 0
            _similarFoundCount.value = 0
            _selectedCategory.value = "全部"
            _selectedPerson.value = null
            _isFaceClusterMode.value = false
        }
    }
}

class GalleryViewModelFactory(
    private val application: Application,
    private val repository: PhotoRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GalleryViewModel::class.java)) {
            return GalleryViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
