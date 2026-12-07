package com.seuapp.manutencao.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.seuapp.manutencao.data.local.dao.ManutencaoDao
import com.seuapp.manutencao.data.local.entity.ManutencaoEntity

@Database(entities = [ManutencaoEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun manutencaoDao(): ManutencaoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "manutencao_veicular.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}