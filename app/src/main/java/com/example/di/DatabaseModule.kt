package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.db.quran.DuaDao
import com.example.data.local.db.quran.QuranDao
import com.example.data.local.db.quran.QuranDatabase
import com.example.data.local.db.user.UserDao
import com.example.data.local.db.user.UserDataDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideQuranDatabase(@ApplicationContext context: Context): QuranDatabase {
        return Room.databaseBuilder(
            context,
            QuranDatabase::class.java,
            "noor_quran.db",
        )
            .createFromAsset("noor_quran.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    @Singleton
    fun provideUserDataDatabase(@ApplicationContext context: Context): UserDataDatabase {
        return Room.databaseBuilder(
            context,
            UserDataDatabase::class.java,
            "noor_user.db",
        ).build()
    }

    @Provides
    fun provideQuranDao(db: QuranDatabase): QuranDao = db.quranDao()

    @Provides
    fun provideDuaDao(db: QuranDatabase): DuaDao = db.duaDao()

    @Provides
    fun provideUserDao(db: UserDataDatabase): UserDao = db.userDao()
}
