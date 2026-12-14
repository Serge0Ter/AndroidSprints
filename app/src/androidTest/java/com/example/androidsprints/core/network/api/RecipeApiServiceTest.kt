package com.example.androidsprints.core.network.api

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidsprints.data.model.CategoryDto
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Retrofit

@RunWith(AndroidJUnit4::class)
class RecipeApiServiceTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: RecipeApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        // тот же Json, что в ApiClient — иначе тест проверяет не production-конфиг
        val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }

        apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))   // метод возвращает HttpUrl со слешем на конце
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(RecipeApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun getCategoriesParsesJsonIntoCategoryDto() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(
                    """
                    [
                      {"id":1,"title":"Завтраки","description":"Лёгкие","imageUrl":"breakfast.jpg"},
                      {"id":2,"title":"Обеды","description":"Основные","imageUrl":"lunch.jpg"}
                    ]
                    """.trimIndent()
                )
        )

        val categories = apiService.getCategories()

        assertEquals(2, categories.size)
        assertEquals(
            CategoryDto(
                id = 1,
                title = "Завтраки",
                description = "Лёгкие",
                imageUrl = "breakfast.jpg"
            ),
            categories[0]
        )

        val request = mockWebServer.takeRequest()
        assertEquals("/category", request.path)
        assertEquals("GET", request.method)
    }
}