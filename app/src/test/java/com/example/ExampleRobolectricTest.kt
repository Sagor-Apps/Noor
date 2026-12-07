package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.db.quran.QuranDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name and pre-populated quran database load correctly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Noor", context.getString(R.string.app_name))

        val db = Room.databaseBuilder(context, QuranDatabase::class.java, "test_noor_quran.db")
            .createFromAsset("noor_quran.db")
            .allowMainThreadQueries()
            .build()
        try {
            val surahs = db.quranDao().observeAllSurahs().first()
            assertEquals(114, surahs.size)
            assertEquals("আল-ফাতিহা", surahs.first().nameBangla)

            val fatihaAyahs = db.quranDao().getAyahsBySurah(1)
            assertEquals(7, fatihaAyahs.size)

            val duas = db.duaDao().observeAllDuas().first()
            assertTrue("Should contain authentic duas", duas.size >= 30)
        } finally {
            db.close()
        }
    }

    @Test
    fun `main activity launches and navigates all bottom tabs and sub-screens without crashing`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_next_prayer_card").assertExists()

        // Open Prayer Times detail screen from Hero card, then return
        composeRule.onNodeWithTag("home_next_prayer_card").performClick()
        composeRule.waitForIdle()
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        // Scroll home_list to Quick Tiles (item index 3) and test Qibla & Tasbih
        composeRule.onNodeWithTag("home_list").performScrollToIndex(3)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quick_tile_1").performClick()
        composeRule.waitForIdle()
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        // Scroll home_list to Continue Reading card (item index 4) -> SurahReaderScreen
        composeRule.onNodeWithTag("home_list").performScrollToIndex(4)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_continue_reading_card").performClick()
        composeRule.waitForIdle()
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        // Open Quran Memorizer from Home card and test Surah, Juz, Ayah tabs + Surah Studio
        composeRule.onNodeWithTag("home_memorizer_card").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("memorizer_surah_1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("memorizer_tab_JUZ").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("memorizer_juz_1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("memorizer_tab_AYAH").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("memorizer_tab_SURAH").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("memorizer_surah_1").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("memorizer_recall_toggle").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("memorizer_recall_toggle").performScrollTo().performClick()
        composeRule.onNodeWithTag("memorizer_mark_memorized").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("memorizer_studio_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("memorizer_back_button").performClick()
        composeRule.waitForIdle()

        // Remaining bottom tabs
        composeRule.onNodeWithTag("nav_quran").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quran_memorizer_card").assertExists()

        composeRule.onNodeWithTag("nav_calendar").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tools").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tools_grid").performScrollToIndex(9)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tool_card_tracker").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tracker_list").performScrollToIndex(2)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tracker_prayer_FAJR").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tracker_history_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tracker_history_close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tracker_back_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.waitForIdle()
    }
}
