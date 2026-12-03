package com.example.androidsprints.recipeapp.data.model

import com.example.androidsprints.data.model.CategoryDto
import com.example.androidsprints.features.categories.presentation.model.toUiModel
import com.example.androidsprints.recipeapp.fixtures.CategoryTestFixtures.createCategoryDto
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryDtoTest {
    @Test
    fun `converts DTO to UI model`() {
        val dto = createCategoryDto()
        val result = dto.toUiModel()
        assertEquals("Завтраки", result.title)
    }

    @Test
    fun `mapper maps empty title correctly`() {
        val dto = createCategoryDto(title = "")
        val result = dto.toUiModel()
        assertEquals("", result.title)
    }

    @Test
    fun `mapper preserves very long description`() {
        val head = "BEGIN"
        val tail = "END"
        val longDescription = head + "x".repeat(10_000) + tail
        val dto = createCategoryDto(description = longDescription)
        val result = dto.toUiModel()
        assertEquals(longDescription, result.description)
    }
}