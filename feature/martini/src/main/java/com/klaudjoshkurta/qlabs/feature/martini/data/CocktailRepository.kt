package com.klaudjoshkurta.qlabs.feature.martini.data

import android.content.Context
import com.klaudjoshkurta.qlabs.feature.martini.model.Cocktail
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONArray
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CocktailRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun getCocktails(): List<Cocktail> {
        return try {
            val inputStream = context.assets.open("cocktails.json")
            val size = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
            val jsonString = String(buffer, Charsets.UTF_8)
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<Cocktail>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val name = obj.getString("name")
                val ingredientsArray = obj.getJSONArray("ingredients")
                val ingredients = mutableListOf<String>()
                for (j in 0 until ingredientsArray.length()) {
                    ingredients.add(ingredientsArray.getString(j))
                }
                val preparation = obj.getString("preparation")
                val garnish = obj.getString("garnish")
                val description = obj.getString("description")
                list.add(Cocktail(name, ingredients, preparation, garnish, description))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }
}
