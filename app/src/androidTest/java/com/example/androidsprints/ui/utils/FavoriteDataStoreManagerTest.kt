package com.example.androidsprints.ui.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavoriteDataStoreManagerTest {

    private lateinit var manager: FavoriteDataStoreManager

    @Before
    fun setup() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.dataStore.edit { it.clear() }          // чистим ДО, а не только после
        manager = FavoriteDataStoreManager(context)
    }

    @After
    fun tearDown() = runTest {
        ApplicationProvider.getApplicationContext<Context>().dataStore.edit { it.clear() }
    }

    @Test
    fun addFavoriteSavesRecipeId() = runTest {
        manager.addFavorite(recipeId = 42)

        assertTrue(manager.isFavorite(42))
        assertTrue("42" in manager.getFavoriteIdsFlow().first())
    }

    @Test
    fun removeFavoriteDeletesRecipeId() = runTest {
        manager.addFavorite(recipeId = 42)
        manager.removeFavorite(recipeId = 42)

        assertFalse(manager.isFavorite(42))
    }

    @Test
    fun favoritesFlowEmitsUpdatesReactively() = runTest {
        manager.getFavoriteIdsFlow().test {
            assertTrue(awaitItem().isEmpty())   // DataStore отдаёт текущее значение первым

            manager.addFavorite(recipeId = 42)
            assertEquals(setOf("42"), awaitItem())

            manager.removeFavorite(recipeId = 42)
            assertTrue(awaitItem().isEmpty())

            cancelAndIgnoreRemainingEvents()
        }
    }
}