package com.example.cocktailbar

import com.sakleaw2.cocktailbar.Model.Cocktail
// Конвертация между Cocktail и CocktailEntity
fun Cocktail.toEntity(): Cocktail {
    return Cocktail(
        id = this.id,
        name = this.name,
        instructions = this.instructions,
        imageUrl = this.imageUrl
    )
}
//adasdadadada
fun Cocktail.toCocktail(): Cocktail {
    return Cocktail(
        id = this.id,
        name = this.name,
        instructions = this.instructions,
        imageUrl = this.imageUrl
    )
}