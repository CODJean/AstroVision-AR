package com.astrovision.ar.astro

/**
 * Curated J2000 catalog of bright navigation stars, deep-sky Messier targets,
 * and constellation stick-figure connections.
 */
object CelestialCatalog {

    val STARS: List<StarCatalogEntry> = listOf(
        // Osa Menor / Polaris
        StarCatalogEntry("polaris", "Polaris", 2.5303, 89.2641, 1.98, 0xFFFFF7D6, "Osa Menor", "433 años luz", "Estrella Polar: señala casi exactamente el Polo Norte Celeste."),
        // Orión
        StarCatalogEntry("betelgeuse", "Betelgeuse", 5.9195, 7.4071, 0.50, 0xFFFF9E64, "Orión", "548 años luz", "Supergigante roja en el hombro de Orión."),
        StarCatalogEntry("rigel", "Rigel", 5.2423, -8.2016, 0.13, 0xFF93C5FD, "Orión", "863 años luz", "Supergigante azul, la estrella más brillante de Orión."),
        StarCatalogEntry("bellatrix", "Bellatrix", 5.4189, 6.3497, 1.64, 0xFFBAE6FD, "Orión", "250 años luz", "Estrella gigante azul-blanca en el hombro oeste de Orión."),
        StarCatalogEntry("saiph", "Saiph", 5.7959, -9.6696, 2.09, 0xFFBAE6FD, "Orión", "650 años luz", "Estrella azulada en la rodilla sureste de Orión."),
        StarCatalogEntry("alnitak", "Alnitak", 5.6793, -1.9426, 1.77, 0xFFBFDBFE, "Orión", "1.260 años luz", "Cinturón de Orión (extremo este)."),
        StarCatalogEntry("alnilam", "Alnilam", 5.6036, -1.2019, 1.69, 0xFFDBEAFE, "Orión", "2.000 años luz", "Estrella central del Cinturón de Orión."),
        StarCatalogEntry("mintaka", "Mintaka", 5.5334, -0.2991, 2.23, 0xFFBFDBFE, "Orión", "1.200 años luz", "Cinturón de Orión (extremo oeste), muy cerca del ecuador celeste."),

        // Can Mayor / Can Menor
        StarCatalogEntry("sirius", "Sirio", 6.7525, -16.7161, -1.46, 0xFFE0F2FE, "Can Mayor", "8,6 años luz", "La estrella más brillante del cielo nocturno."),
        StarCatalogEntry("procyon", "Proción", 7.6550, 5.2250, 0.34, 0xFFFEF3C7, "Can Menor", "11,5 años luz", "Estrella blanco-amarilla del Triángulo de Invierno."),

        // Tauro / Auriga
        StarCatalogEntry("aldebaran", "Aldebarán", 4.5987, 16.5093, 0.85, 0xFFFDBA74, "Tauro", "65 años luz", "El ojo rojo de la constelación de Tauro."),
        StarCatalogEntry("elnath", "Elnath", 5.4382, 28.6075, 1.65, 0xFFBAE6FD, "Tauro", "134 años luz", "Punta del cuerno norte de Tauro."),
        StarCatalogEntry("zeta_tau", "Tianguan", 5.6274, 21.1425, 3.00, 0xFFCBD5E1, "Tauro", "440 años luz", "Punta del cuerno sur de Tauro."),
        StarCatalogEntry("capella", "Capella", 5.2782, 45.9980, 0.08, 0xFFFEF08A, "Auriga", "42,9 años luz", "Sexta estrella más brillante del cielo."),

        // Géminis
        StarCatalogEntry("castor", "Cástor", 7.5767, 31.8883, 1.58, 0xFFE0F2FE, "Géminis", "51 años luz", "Sistema estelar séxtuple en Géminis."),
        StarCatalogEntry("pollux", "Pólux", 7.7553, 28.0262, 1.14, 0xFFFED7AA, "Géminis", "34 años luz", "Gigante naranja más brillante de Géminis."),
        StarCatalogEntry("alhena", "Alhena", 6.6285, 16.3993, 1.93, 0xFFF1F5F9, "Géminis", "109 años luz", "Base de los pies de Géminis."),

        // Osa Mayor
        StarCatalogEntry("dubhe", "Dubhe", 11.0621, 61.7510, 1.79, 0xFFFED7AA, "Osa Mayor", "123 años luz", "Apunta directamente hacia Polaris junto con Merak."),
        StarCatalogEntry("merak", "Merak", 11.0307, 56.3824, 2.37, 0xFFE2E8F0, "Osa Mayor", "79,7 años luz", "Estrella guía del cazo de la Osa Mayor."),
        StarCatalogEntry("phecda", "Phecda", 11.8972, 53.6948, 2.44, 0xFFE2E8F0, "Osa Mayor", "83 años luz", "Esquina inferior del cazo de la Osa Mayor."),
        StarCatalogEntry("megrez", "Megrez", 12.2570, 57.0326, 3.31, 0xFFE2E8F0, "Osa Mayor", "81 años luz", "Unión del mango con el cazo de la Osa Mayor."),
        StarCatalogEntry("alioth", "Alioth", 12.9005, 55.9598, 1.77, 0xFFF8FAFC, "Osa Mayor", "82,6 años luz", "La estrella más brillante de la Osa Mayor."),
        StarCatalogEntry("mizar", "Mizar", 13.3987, 54.9254, 2.04, 0xFFF8FAFC, "Osa Mayor", "83 años luz", "Famosa estrella doble visual junto a Alcor."),
        StarCatalogEntry("alkaid", "Alkaid", 13.7923, 49.3133, 1.86, 0xFF93C5FD, "Osa Mayor", "104 años luz", "Punta del mango de la Osa Mayor."),

        // Casiopea
        StarCatalogEntry("caph", "Caph", 0.1529, 59.1498, 2.27, 0xFFFEF9C3, "Casiopea", "55 años luz", "Extremo oeste de la W de Casiopea."),
        StarCatalogEntry("schedar", "Schedar", 0.6751, 56.5373, 2.23, 0xFFFDBA74, "Casiopea", "228 años luz", "Gigante naranja en Casiopea."),
        StarCatalogEntry("gamma_cas", "Navi", 0.9451, 60.7167, 2.47, 0xFFBAE6FD, "Casiopea", "550 años luz", "Vértice central de la W de Casiopea."),
        StarCatalogEntry("ruchbah", "Ruchbah", 1.4303, 60.2353, 2.68, 0xFFE2E8F0, "Casiopea", "99 años luz", "Estrella blanca en Casiopea."),
        StarCatalogEntry("segin", "Segin", 1.9066, 63.6701, 3.38, 0xFFBFDBFE, "Casiopea", "410 años luz", "Extremo este de la W de Casiopea."),

        // Triángulo de Verano (Vega, Altair, Deneb)
        StarCatalogEntry("vega", "Vega", 18.6156, 38.7837, 0.03, 0xFFCFE8FF, "Lira", "25 años luz", "Estrella azul-blanca muy brillante del Triángulo de Verano."),
        StarCatalogEntry("altair", "Altair", 19.8464, 8.8683, 0.77, 0xFFF8FAFC, "Águila", "16,7 años luz", "Rápida rotadora del Triángulo de Verano."),
        StarCatalogEntry("deneb", "Deneb", 20.6905, 45.2803, 1.25, 0xFFDBEAFE, "Cisne", "2.600 años luz", "Supergigante en la cola del Cisne."),
        StarCatalogEntry("sadr", "Sadr", 20.3705, 40.2567, 2.20, 0xFFFEF3C7, "Cisne", "1.800 años luz", "Centro de la Cruz del Norte."),
        StarCatalogEntry("albireo", "Albireo", 19.5120, 27.9597, 3.08, 0xFFFDE68A, "Cisne", "430 años luz", "Cabeza del Cisne, hermosa estrella doble oro/azul."),

        // Leo / Boyero / Virgo
        StarCatalogEntry("regulus", "Régulo", 10.1395, 11.9672, 1.35, 0xFFBFDBFE, "Leo", "79 años luz", "Corazón del León, muy cerca de la eclíptica."),
        StarCatalogEntry("denebola", "Denébola", 11.8177, 14.5721, 2.13, 0xFFF8FAFC, "Leo", "36 años luz", "Cola del León."),
        StarCatalogEntry("algieba", "Algieba", 10.3329, 19.8415, 2.08, 0xFFFED7AA, "Leo", "130 años luz", "Melena de Leo."),
        StarCatalogEntry("arcturus", "Arturo", 14.2610, 19.1824, -0.05, 0xFFFDBA74, "Boyero", "36,7 años luz", "Gigante naranja, la estrella más brillante del hemisferio norte."),
        StarCatalogEntry("spica", "Espiga", 13.4199, -11.1613, 0.97, 0xFF93C5FD, "Virgo", "250 años luz", "Estrella binaria azul brillante en Virgo."),

        // Escorpio / Hemisferio Sur
        StarCatalogEntry("antares", "Antares", 16.4901, -26.4320, 0.96, 0xFFFB7185, "Escorpio", "550 años luz", "Supergigante roja, 'rival de Marte'."),
        StarCatalogEntry("shaula", "Shaula", 17.5601, -37.1038, 1.63, 0xFFBAE6FD, "Escorpio", "570 años luz", "Aguijón de Escorpio."),
        StarCatalogEntry("sargas", "Sargas", 17.6219, -42.9978, 1.87, 0xFFFEF08A, "Escorpio", "300 años luz", "Curva de la cola de Escorpio."),
        StarCatalogEntry("acrux", "Acrux", 12.4433, -63.0991, 0.76, 0xFF93C5FD, "Cruz del Sur", "320 años luz", "Estrella más brillante de la Cruz del Sur."),
        StarCatalogEntry("mimosa", "Mimosa", 12.7953, -59.6888, 1.25, 0xFFBAE6FD, "Cruz del Sur", "280 años luz", "Brazo este de la Cruz del Sur."),
        StarCatalogEntry("gacrux", "Gacrux", 12.5194, -57.1132, 1.63, 0xFFFCA5A5, "Cruz del Sur", "88 años luz", "Tope norte de la Cruz del Sur."),
        StarCatalogEntry("imai", "Imai", 12.2525, -58.7489, 2.75, 0xFFDBEAFE, "Cruz del Sur", "345 años luz", "Brazo oeste de la Cruz del Sur."),
        StarCatalogEntry("alpha_cen", "Alfa Centauri", 14.6601, -60.8340, -0.27, 0xFFFEF08A, "Centauro", "4,37 años luz", "El sistema estelar más cercano al Sol."),
        StarCatalogEntry("canopus", "Canopo", 6.3992, -52.6957, -0.74, 0xFFFEF9C3, "Carina", "310 años luz", "Segunda estrella más brillante de todo el cielo."),
        StarCatalogEntry("fomalhaut", "Fomalhaut", 22.9608, -29.6222, 1.16, 0xFFE0F2FE, "Pez Austral", "25 años luz", "Estrella otoñal solitaria con anillo de escombros.")
    )

    val DEEP_SKY: List<DeepSkyEntry> = listOf(
        DeepSkyEntry("m31", "M31 · Andrómeda", "Galaxia espiral", 0.7123, 41.2688, 3.4, 0xFFC4B5FD, "Andrómeda", "2,54 millones años luz", "La galaxia espiral más cercana a la Vía Láctea, visible a simple vista en cielos oscuros."),
        DeepSkyEntry("m42", "M42 · Nebulosa de Orión", "Nebulosa difusa", 5.5881, -5.3911, 4.0, 0xFFF472B6, "Orión", "1.344 años luz", "Vivero estelar brillante justo bajo el Cinturón de Orión."),
        DeepSkyEntry("m45", "M45 · Las Pléyades", "Cúmulo abierto", 3.7900, 24.1167, 1.6, 0xFF7DD3FC, "Tauro", "444 años luz", "Las 'Siete Hermanas', un espectacular cúmulo de estrellas azules jóvenes."),
        DeepSkyEntry("m8", "M8 · Nebulosa Laguna", "Nebulosa de emisión", 18.0630, -24.3867, 6.0, 0xFFFB7185, "Sagitario", "4.100 años luz", "Nube interestelar rojiza cerca del centro galáctico."),
        DeepSkyEntry("m13", "M13 · Cúmulo Hércules", "Cúmulo globular", 16.6949, 36.4613, 5.8, 0xFFFDE68A, "Hércules", "22.200 años luz", "Esfera compacta de cientos de miles de estrellas antiguas.")
    )

    val CONSTELLATION_LINES: List<ConstellationLine> = listOf(
        // Orión
        ConstellationLine("Orión", "betelgeuse", "bellatrix"),
        ConstellationLine("Orión", "betelgeuse", "alnitak"),
        ConstellationLine("Orión", "bellatrix", "mintaka"),
        ConstellationLine("Orión", "alnitak", "alnilam"),
        ConstellationLine("Orión", "alnilam", "mintaka"),
        ConstellationLine("Orión", "alnitak", "saiph"),
        ConstellationLine("Orión", "mintaka", "rigel"),
        ConstellationLine("Orión", "saiph", "rigel"),
        // Osa Mayor
        ConstellationLine("Osa Mayor", "dubhe", "merak"),
        ConstellationLine("Osa Mayor", "merak", "phecda"),
        ConstellationLine("Osa Mayor", "phecda", "megrez"),
        ConstellationLine("Osa Mayor", "megrez", "dubhe"),
        ConstellationLine("Osa Mayor", "megrez", "alioth"),
        ConstellationLine("Osa Mayor", "alioth", "mizar"),
        ConstellationLine("Osa Mayor", "mizar", "alkaid"),
        // Casiopea
        ConstellationLine("Casiopea", "caph", "schedar"),
        ConstellationLine("Casiopea", "schedar", "gamma_cas"),
        ConstellationLine("Casiopea", "gamma_cas", "ruchbah"),
        ConstellationLine("Casiopea", "ruchbah", "segin"),
        // Cruz del Sur
        ConstellationLine("Cruz del Sur", "gacrux", "acrux"),
        ConstellationLine("Cruz del Sur", "imai", "mimosa"),
        // Tauro
        ConstellationLine("Tauro", "aldebaran", "elnath"),
        ConstellationLine("Tauro", "aldebaran", "zeta_tau"),
        // Géminis
        ConstellationLine("Géminis", "castor", "pollux"),
        ConstellationLine("Géminis", "pollux", "alhena"),
        // Leo
        ConstellationLine("Leo", "regulus", "algieba"),
        ConstellationLine("Leo", "algieba", "denebola"),
        ConstellationLine("Leo", "regulus", "denebola"),
        // Cisne
        ConstellationLine("Cisne", "deneb", "sadr"),
        ConstellationLine("Cisne", "sadr", "albireo"),
        // Escorpio
        ConstellationLine("Escorpio", "antares", "sargas"),
        ConstellationLine("Escorpio", "sargas", "shaula")
    )
}
