package com.klaudjoshkurta.qlabs.feature.martini

import com.klaudjoshkurta.qlabs.feature.martini.model.Cocktail
import org.junit.Assert.assertEquals
import org.junit.Test

class CocktailRepositoryTest {

    @Test
    fun testCocktailModelCreation() {
        val cocktail = Cocktail(
            name = "Vesper Martini",
            ingredients = listOf("Gin", "Vodka", "Lillet"),
            preparation = "Shaken, not stirred.",
            garnish = "Lemon peel",
            description = "Classic Bond cocktail."
        )
        assertEquals("Vesper Martini", cocktail.name)
        assertEquals("Shaken, not stirred.", cocktail.preparation)
        assertEquals(3, cocktail.ingredients.size)
    }
}
