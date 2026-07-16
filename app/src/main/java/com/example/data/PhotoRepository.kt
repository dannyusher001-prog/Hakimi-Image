package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class PhotoRepository(private val photoDao: PhotoDao) {

    val allPersons: Flow<List<PersonEntity>> = photoDao.getAllPersons()
    val allPhotos: Flow<List<PhotoEntity>> = photoDao.getAllPhotos()

    fun getPhotosByCategory(category: String): Flow<List<PhotoEntity>> =
        photoDao.getPhotosByCategory(category)

    fun getPhotosByPersonId(personId: Int): Flow<List<PhotoEntity>> =
        photoDao.getPhotosByPersonId(personId)

    suspend fun insertPerson(person: PersonEntity): Long =
        photoDao.insertPerson(person)

    suspend fun insertPhoto(photo: PhotoEntity): Long =
        photoDao.insertPhoto(photo)

    suspend fun deletePhotoById(id: Int) =
        photoDao.deletePhotoById(id)

    suspend fun deletePhotosByIds(ids: List<Int>) =
        photoDao.deletePhotosByIds(ids)

    suspend fun resetDatabase() {
        photoDao.deleteAllPhotos()
        photoDao.deleteAllPersons()
        seedInitialData()
    }

    suspend fun seedInitialDataIfEmpty() {
        val personsList = photoDao.getAllPersons().first()
        val photosList = photoDao.getAllPhotos().first()
        if (personsList.isEmpty() && photosList.isEmpty()) {
            seedInitialData()
        }
    }

    private suspend fun seedInitialData() {
        // 1. Seed Person Snapshot Profiles (人物快照)
        val aliceId = photoDao.insertPerson(
            PersonEntity(
                name = "Alice (艾丽丝)",
                avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=200&auto=format&fit=crop&q=80"
            )
        ).toInt()

        val bobId = photoDao.insertPerson(
            PersonEntity(
                name = "Bob (鲍勃)",
                avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=200&auto=format&fit=crop&q=80"
            )
        ).toInt()

        val charlieId = photoDao.insertPerson(
            PersonEntity(
                name = "Charlie (查理)",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200&auto=format&fit=crop&q=80"
            )
        ).toInt()

        // 2. Seed Photos (相册照片)

        // --- Landscape Category (风景) ---
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?w=600&auto=format&fit=crop&q=80",
                category = "风景",
                fileSize = 1940000,
                fileName = "IMG_Fuji_Mountain.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Fuji_Mountain.jpg"
            )
        )
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=600&auto=format&fit=crop&q=80",
                category = "风景",
                fileSize = 2560000,
                fileName = "IMG_Swiss_Alps.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Swiss_Alps.jpg"
            )
        )
        // Similar Group 1 (Coastal sunsets)
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=600&auto=format&fit=crop&q=80",
                category = "风景",
                isSimilar = true,
                similarityGroupId = 1,
                fileSize = 2050000,
                fileName = "IMG_Sunset_Coast_A.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Sunset_Coast_A.jpg"
            )
        )
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1519046904884-53103b34b206?w=600&auto=format&fit=crop&q=80",
                category = "风景",
                isSimilar = true,
                similarityGroupId = 1,
                fileSize = 2080000,
                fileName = "IMG_Sunset_Coast_B.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Sunset_Coast_B.jpg"
            )
        )

        // --- Animals Category (动物) ---
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1552053831-71594a27632d?w=600&auto=format&fit=crop&q=80",
                category = "动物",
                fileSize = 1480000,
                fileName = "IMG_Golden_Retriever.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Golden_Retriever.jpg"
            )
        )
        // Similar Group 2 (Cute sleeping cats)
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=600&auto=format&fit=crop&q=80",
                category = "动物",
                isSimilar = true,
                similarityGroupId = 2,
                fileSize = 1120000,
                fileName = "IMG_Sleeping_Cat_A.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Sleeping_Cat_A.jpg"
            )
        )
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1533738363-b7f9aef128ce?w=600&auto=format&fit=crop&q=80",
                category = "动物",
                isSimilar = true,
                similarityGroupId = 2,
                fileSize = 1150000,
                fileName = "IMG_Sleeping_Cat_B.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Sleeping_Cat_B.jpg"
            )
        )

        // --- Person Category (人物) ---
        // Alice Photos
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=600&auto=format&fit=crop&q=80",
                category = "人物",
                personId = aliceId,
                fileSize = 2100000,
                fileName = "IMG_Alice_Smile.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Alice_Smile.jpg"
            )
        )
        // Similar Group 3 (Alice portrait duplicates)
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=600&auto=format&fit=crop&q=80",
                category = "人物",
                personId = aliceId,
                isSimilar = true,
                similarityGroupId = 3,
                fileSize = 2240000,
                fileName = "IMG_Alice_Profile_A.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Alice_Profile_A.jpg"
            )
        )
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=600&auto=format&fit=crop&q=80",
                category = "人物",
                personId = aliceId,
                isSimilar = true,
                similarityGroupId = 3,
                fileSize = 2270000,
                fileName = "IMG_Alice_Profile_B.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Alice_Profile_B.jpg"
            )
        )

        // Bob Photos
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=600&auto=format&fit=crop&q=80",
                category = "人物",
                personId = bobId,
                fileSize = 2500000,
                fileName = "IMG_Bob_Classic.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Bob_Classic.jpg"
            )
        )
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=600&auto=format&fit=crop&q=80",
                category = "人物",
                personId = bobId,
                fileSize = 2650000,
                fileName = "IMG_Bob_Work.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Bob_Work.jpg"
            )
        )

        // Charlie Photo
        photoDao.insertPhoto(
            PhotoEntity(
                url = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=600&auto=format&fit=crop&q=80",
                category = "人物",
                personId = charlieId,
                fileSize = 2020000,
                fileName = "IMG_Charlie_Cafe.jpg",
                filePath = "/sdcard/DCIM/Camera/IMG_Charlie_Cafe.jpg"
            )
        )
    }
}
