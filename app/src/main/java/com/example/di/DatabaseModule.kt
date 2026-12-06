package com.example.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `memorized_ayahs` (
                    `surah_number` INTEGER NOT NULL,
                    `ayah_number` INTEGER NOT NULL,
                    `status` INTEGER NOT NULL,
                    `repetitions` INTEGER NOT NULL,
                    `updated_at` INTEGER NOT NULL,
                    PRIMARY KEY(`surah_number`, `ayah_number`)
                )
                """.trimIndent()
            )
        }
    }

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
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    @Provides
    fun provideQuranDao(db: QuranDatabase): QuranDao = db.quranDao()

    @Provides
    fun provideDuaDao(db: QuranDatabase): DuaDao = db.duaDao()

    @Provides
    fun provideUserDao(db: UserDataDatabase): UserDao = db.userDao()
}
