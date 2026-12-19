package com.klaudjoshkurta.qlabs.feature.martini.model

data class Cocktail(
    val name: String,
    val ingredients: List<String>,
    val preparation: String,
    val garnish: String,
    val description: String
)
