package com.example.mygallery.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MediaEntity::class, AlbumEntity::class],
    version = 1
)
abstract class GalleryDatabase : RoomDatabase() {

    abstract fun dao(): GalleryDao

    companion object {
        @Volatile
        private var INSTANCE: GalleryDatabase? = null

        fun getDatabase(context: Context): GalleryDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    GalleryDatabase::class.java,
                    "gallery_db"
                ).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
