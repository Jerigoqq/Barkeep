package com.example.data.local

import com.example.data.model.AlcoholCategory

object PopularBrandsCatalog {

    val initialBrands: List<BrandEntity> by lazy {
        val now = System.currentTimeMillis()
        buildList {
            // WHISKY
            val whisky = listOf(
                "Johnnie Walker Red Label",
                "Johnnie Walker Black Label",
                "Johnnie Walker Double Black",
                "Johnnie Walker Blue Label",
                "Chivas Regal 12",
                "Chivas Regal 18",
                "Ballantine's",
                "Black Dog",
                "Royal Stag",
                "Blenders Pride",
                "Imperial Blue",
                "100 Pipers",
                "Jameson",
                "Jack Daniel's",
                "Jim Beam",
                "The Glenlivet",
                "Glenfiddich",
                "Monkey Shoulder",
                "Amrut",
                "Paul John"
            )
            whisky.forEach {
                add(BrandEntity(name = it, category = AlcoholCategory.WHISKY.name, defaultSizeMl = 750, createdAt = now))
            }

            // VODKA
            val vodka = listOf(
                "Smirnoff",
                "Absolut",
                "Grey Goose",
                "Belvedere",
                "Finlandia",
                "Magic Moments",
                "Romanov",
                "White Mischief"
            )
            vodka.forEach {
                add(BrandEntity(name = it, category = AlcoholCategory.VODKA.name, defaultSizeMl = 750, createdAt = now))
            }

            // RUM
            val rum = listOf(
                "Bacardi",
                "Old Monk",
                "Captain Morgan",
                "Havana Club",
                "Malibu",
                "Contessa"
            )
            rum.forEach {
                add(BrandEntity(name = it, category = AlcoholCategory.RUM.name, defaultSizeMl = 750, createdAt = now))
            }

            // GIN
            val gin = listOf(
                "Bombay Sapphire",
                "Tanqueray",
                "Gordon's",
                "Beefeater",
                "Greater Than",
                "Hapusa"
            )
            gin.forEach {
                add(BrandEntity(name = it, category = AlcoholCategory.GIN.name, defaultSizeMl = 750, createdAt = now))
            }

            // TEQUILA
            val tequila = listOf(
                "Jose Cuervo",
                "Patrón",
                "Don Julio",
                "Olmeca"
            )
            tequila.forEach {
                add(BrandEntity(name = it, category = AlcoholCategory.TEQUILA.name, defaultSizeMl = 750, createdAt = now))
            }

            // WINE & SPARKLING
            val wine = listOf(
                "Sula",
                "Fratelli",
                "Grover Zampa",
                "Jacob's Creek",
                "Yellow Tail",
                "Martini",
                "Moët & Chandon"
            )
            wine.forEach {
                add(BrandEntity(name = it, category = AlcoholCategory.WINE_SPARKLING.name, defaultSizeMl = 750, createdAt = now))
            }

            // BEER
            val beer = listOf(
                "Kingfisher",
                "Budweiser",
                "Heineken",
                "Carlsberg",
                "Tuborg",
                "Corona",
                "Bira 91",
                "Hoegaarden"
            )
            beer.forEach {
                add(BrandEntity(name = it, category = AlcoholCategory.BEER.name, defaultSizeMl = 500, createdAt = now))
            }
        }
    }
}
