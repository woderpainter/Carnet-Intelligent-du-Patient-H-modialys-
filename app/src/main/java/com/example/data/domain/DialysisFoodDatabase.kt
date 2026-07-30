package com.example.data.domain

enum class FoodSafetyLevel {
    ALLOWED,   // 🟢 Autorisé / Bon pour la dialyse
    MODERATE,  // 🟠 À consommer avec modération (quantité limitée)
    FORBIDDEN  // 🔴 Interdit / Danger Potassium ou Phosphore ou Sel élevé
}

data class DialysisFoodItem(
    val id: String,
    val name: String,
    val category: String, // "Fruits", "Légumes", "Viandes & Poissons", "Produits Laitiers", "Féculents", "Boissons & Douceurs", "Condiments"
    val potassiumMg100g: Int,
    val phosphorusMg100g: Int,
    val sodiumMg100g: Int,
    val proteinG100g: Double = 0.0,
    val fluidMl100g: Int = 0,
    val safetyLevel: FoodSafetyLevel,
    val advice: String
)

object DialysisFoodDatabase {

    fun evaluateFoodSafety(potassium100g: Int, phosphorus100g: Int, sodium100g: Int): FoodSafetyLevel {
        return when {
            potassium100g >= 350 || phosphorus100g >= 250 || sodium100g >= 1500 -> FoodSafetyLevel.FORBIDDEN
            potassium100g >= 200 || phosphorus100g >= 120 || sodium100g >= 400 -> FoodSafetyLevel.MODERATE
            else -> FoodSafetyLevel.ALLOWED
        }
    }

    val foodItems: List<DialysisFoodItem> = listOf(
        // FRUITS
        DialysisFoodItem(
            id = "f1",
            name = "Pomme",
            category = "Fruits",
            potassiumMg100g = 110,
            phosphorusMg100g = 11,
            sodiumMg100g = 1,
            proteinG100g = 0.3,
            safetyLevel = FoodSafetyLevel.ALLOWED,
            advice = "🟢 Faible en potassium et en phosphore. Parfait fruit quotidien pour la dialyse."
        ),
        DialysisFoodItem(
            id = "f2",
            name = "Poire",
            category = "Fruits",
            potassiumMg100g = 120,
            phosphorusMg100g = 12,
            sodiumMg100g = 1,
            proteinG100g = 0.4,
            safetyLevel = FoodSafetyLevel.ALLOWED,
            advice = "🟢 Excellente alternative aux fruits riches en potassium."
        ),
        DialysisFoodItem(
            id = "f3",
            name = "Banane",
            category = "Fruits",
            potassiumMg100g = 360,
            phosphorusMg100g = 26,
            sodiumMg100g = 1,
            proteinG100g = 1.1,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "🔴 TRÈS RICHE EN POTASSIUM (360mg/100g). À éviter impérativement en dialyse ! Risque d'hyperkalémie."
        ),
        DialysisFoodItem(
            id = "f4",
            name = "Orange / Jus d'Orange",
            category = "Fruits",
            potassiumMg100g = 200,
            phosphorusMg100g = 18,
            sodiumMg100g = 1,
            fluidMl100g = 100,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "🔴 Le jus concentre le potassium (jusqu'à 350mg) et compte comme du liquide. Préférer croquer une pomme."
        ),
        DialysisFoodItem(
            id = "f5",
            name = "Fraises",
            category = "Fruits",
            potassiumMg100g = 150,
            phosphorusMg100g = 24,
            sodiumMg100g = 1,
            proteinG100g = 0.7,
            safetyLevel = FoodSafetyLevel.ALLOWED,
            advice = "🟢 Riche en antioxydants, teneur modérée en potassium en portion normale (100g)."
        ),
        DialysisFoodItem(
            id = "f6",
            name = "Fruits secs (Dattes, Abricots, Raisins)",
            category = "Fruits",
            potassiumMg100g = 800,
            phosphorusMg100g = 120,
            sodiumMg100g = 10,
            proteinG100g = 2.5,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "🔴 DANGER POTASSIUM MASSIF (800mg/100g). Éviter totalement les fruits séchés ou déshydratés."
        ),

        // LÉGUMES
        DialysisFoodItem(
            id = "l1",
            name = "Concombre épluché",
            category = "Légumes",
            potassiumMg100g = 140,
            phosphorusMg100g = 20,
            sodiumMg100g = 2,
            proteinG100g = 0.6,
            safetyLevel = FoodSafetyLevel.ALLOWED,
            advice = "🟢 Faible en potassium. Très rafraîchissant et bien toléré."
        ),
        DialysisFoodItem(
            id = "l2",
            name = "Carottes cuites",
            category = "Légumes",
            potassiumMg100g = 230,
            phosphorusMg100g = 30,
            sodiumMg100g = 50,
            proteinG100g = 0.9,
            safetyLevel = FoodSafetyLevel.ALLOWED,
            advice = "🟢 Cuire dans l'eau et jeter l'eau de cuisson pour réduire le potassium de 30%."
        ),
        DialysisFoodItem(
            id = "l3",
            name = "Tomate crue",
            category = "Légumes",
            potassiumMg100g = 290,
            phosphorusMg100g = 24,
            sodiumMg100g = 5,
            proteinG100g = 0.9,
            safetyLevel = FoodSafetyLevel.MODERATE,
            advice = "🟠 Contient du potassium. Limiter à 1/2 tomate sans graines ou la consommer pelée et cuite."
        ),
        DialysisFoodItem(
            id = "l4",
            name = "Pommes de terre (brutes / frites)",
            category = "Légumes",
            potassiumMg100g = 410,
            phosphorusMg100g = 55,
            sodiumMg100g = 10,
            proteinG100g = 2.0,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "🔴 TRÈS RICHE EN POTASSIUM. Frites/chips interdites. Si bouillies : éplucher, dés de 1cm, tremper 4h, puis double cuisson à l'eau."
        ),
        DialysisFoodItem(
            id = "l5",
            name = "Épinards / Blettes",
            category = "Légumes",
            potassiumMg100g = 560,
            phosphorusMg100g = 50,
            sodiumMg100g = 80,
            proteinG100g = 2.9,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "🔴 Teneur excessive en potassium (560mg/100g). Légumes feuilles très déconseillés."
        ),
        DialysisFoodItem(
            id = "l6",
            name = "Courgette cuite à l'eau",
            category = "Légumes",
            potassiumMg100g = 180,
            phosphorusMg100g = 30,
            sodiumMg100g = 3,
            proteinG100g = 1.2,
            safetyLevel = FoodSafetyLevel.ALLOWED,
            advice = "🟢 Bien toléré après ébullition dans un grand volume d'eau."
        ),

        // VIANDES & POISSONS
        DialysisFoodItem(
            id = "v1",
            name = "Poulet (Blanc cuit)",
            category = "Viandes & Poissons",
            potassiumMg100g = 240,
            phosphorusMg100g = 210,
            sodiumMg100g = 75,
            proteinG100g = 29.0,
            safetyLevel = FoodSafetyLevel.ALLOWED,
            advice = "🟢 Protéine indispensable pour éviter la dénutrition en dialyse. Prendre votre chélateur de phosphore au repas."
        ),
        DialysisFoodItem(
            id = "v2",
            name = "Bœuf haché 5%",
            category = "Viandes & Poissons",
            potassiumMg100g = 290,
            phosphorusMg100g = 200,
            sodiumMg100g = 70,
            proteinG100g = 26.0,
            safetyLevel = FoodSafetyLevel.ALLOWED,
            advice = "🟢 Excellent apport en fer et protéines de haute valeur biologique."
        ),
        DialysisFoodItem(
            id = "v3",
            name = "Poisson blanc (Cabillaud / Églefin)",
            category = "Viandes & Poissons",
            potassiumMg100g = 320,
            phosphorusMg100g = 200,
            sodiumMg100g = 80,
            proteinG100g = 23.0,
            safetyLevel = FoodSafetyLevel.ALLOWED,
            advice = "🟢 Protéines maigres fortement recommandées en hémodialyse."
        ),
        DialysisFoodItem(
            id = "v4",
            name = "Œuf entier (cuit)",
            category = "Viandes & Poissons",
            potassiumMg100g = 130,
            phosphorusMg100g = 180,
            sodiumMg100g = 140,
            proteinG100g = 13.0,
            safetyLevel = FoodSafetyLevel.ALLOWED,
            advice = "🟢 Le blanc d'œuf est la meilleure protéine 'pure' (0 phosphore !). Le jaune contient du phosphore."
        ),
        DialysisFoodItem(
            id = "v5",
            name = "Charcuterie (Jambon, Saucisson)",
            category = "Viandes & Poissons",
            potassiumMg100g = 300,
            phosphorusMg100g = 250,
            sodiumMg100g = 1800,
            proteinG100g = 18.0,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "🔴 TRÈS RICHE EN SEL (Sodium > 1800mg) et nitrites/phosphates. Provoque une soif incontrôlable et une prise de poids."
        ),

        // PRODUITS LAITIERS
        DialysisFoodItem(
            id = "p1",
            name = "Lait (Entier / Demi-écrémé)",
            category = "Produits Laitiers",
            potassiumMg100g = 150,
            phosphorusMg100g = 95,
            sodiumMg100g = 50,
            proteinG100g = 3.3,
            fluidMl100g = 100,
            safetyLevel = FoodSafetyLevel.MODERATE,
            advice = "🟠 Limiter à 1 verre (125ml/jour). Compte aussi comme un apport en eau !"
        ),
        DialysisFoodItem(
            id = "p2",
            name = "Yaourt nature",
            category = "Produits Laitiers",
            potassiumMg100g = 180,
            phosphorusMg100g = 130,
            sodiumMg100g = 55,
            proteinG100g = 4.0,
            fluidMl100g = 120,
            safetyLevel = FoodSafetyLevel.MODERATE,
            advice = "🟠 1 yaourt = 120ml de liquide à déduire de votre restriction d'eau !"
        ),
        DialysisFoodItem(
            id = "p3",
            name = "Fromage Fondu (Vache qui rit, Kiri, Tranches burger)",
            category = "Produits Laitiers",
            potassiumMg100g = 120,
            phosphorusMg100g = 650,
            sodiumMg100g = 1200,
            proteinG100g = 10.0,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "🔴 DANGER PHOSPHATES ASSIMILABLES (E339, E452). Absorbe à 100% dans le sang, fragilise les os !"
        ),
        DialysisFoodItem(
            id = "p4",
            name = "Comté / Emmental",
            category = "Produits Laitiers",
            potassiumMg100g = 100,
            phosphorusMg100g = 600,
            sodiumMg100g = 600,
            proteinG100g = 28.0,
            safetyLevel = FoodSafetyLevel.MODERATE,
            advice = "🟠 Riche en phosphore mais très protéiné. Consommer de petites portions avec un chélateur de phosphore."
        ),

        // FÉCULENTS & CÉRÉALES
        DialysisFoodItem(
            id = "c1",
            name = "Riz blanc cuit",
            category = "Féculents",
            potassiumMg100g = 35,
            phosphorusMg100g = 40,
            sodiumMg100g = 2,
            proteinG100g = 2.7,
            safetyLevel = FoodSafetyLevel.ALLOWED,
            advice = "🟢 FÉCULENT IDÉAL EN DIALYSE. Quasiment sans potassium ni phosphore."
        ),
        DialysisFoodItem(
            id = "c2",
            name = "Pâtes alimentaires cuites",
            category = "Féculents",
            potassiumMg100g = 40,
            phosphorusMg100g = 45,
            sodiumMg100g = 2,
            proteinG100g = 5.0,
            safetyLevel = FoodSafetyLevel.ALLOWED,
            advice = "🟢 Excellent apport d'énergie sans surcharger les reins."
        ),
        DialysisFoodItem(
            id = "c3",
            name = "Pain blanc (Baguette)",
            category = "Féculents",
            potassiumMg100g = 120,
            phosphorusMg100g = 90,
            sodiumMg100g = 550,
            proteinG100g = 8.5,
            safetyLevel = FoodSafetyLevel.MODERATE,
            advice = "🟠 Attention au sel du pain (550mg/100g). Éviter le pain complet très riche en phosphore."
        ),
        DialysisFoodItem(
            id = "c4",
            name = "Lentilles / Pois chiches (cuits)",
            category = "Féculents",
            potassiumMg100g = 370,
            phosphorusMg100g = 180,
            sodiumMg100g = 10,
            proteinG100g = 9.0,
            safetyLevel = FoodSafetyLevel.MODERATE,
            advice = "🟠 Rincer abondamment si en conserve. Cuire dans beaucoup d'eau. Portion limitée à 50g."
        ),

        // BOISSONS & DOUCEURS
        DialysisFoodItem(
            id = "b1",
            name = "Chocolat noir / Nutella",
            category = "Boissons & Douceurs",
            potassiumMg100g = 700,
            phosphorusMg100g = 280,
            sodiumMg100g = 15,
            proteinG100g = 6.0,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "🔴 ALIMENT TRÈS DANGEREUX EN DIALYSE. Explosion de potassium et phosphore. À bannir !"
        ),
        DialysisFoodItem(
            id = "b2",
            name = "Amandes / Noix / Noisettes",
            category = "Boissons & Douceurs",
            potassiumMg100g = 700,
            phosphorusMg100g = 480,
            sodiumMg100g = 2,
            proteinG100g = 21.0,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "🔴 Très riche en phosphore organique et potassium. Risque de démangeaisons (prurit) sévères."
        ),
        DialysisFoodItem(
            id = "b3",
            name = "Coca-Cola / Sodas foncés",
            category = "Boissons & Douceurs",
            potassiumMg100g = 10,
            phosphorusMg100g = 50,
            sodiumMg100g = 10,
            fluidMl100g = 100,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "🔴 Acide phosphorique inorganique absorbed à 100% par l'intestin ! À interdire."
        ),

        // CONDIMENTS & SEL
        DialysisFoodItem(
            id = "cd1",
            name = "Sel de régime (KCl - Chlorure de potassium)",
            category = "Condiments",
            potassiumMg100g = 50000,
            phosphorusMg100g = 0,
            sodiumMg100g = 0,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "⚠️ DANGER DE MORT IMMÉDIATE POUR UN DIALYSÉ. C'est du potassium pur. À PROSCRIRE ABSOLUMENT !"
        ),
        DialysisFoodItem(
            id = "cd2",
            name = "Sel de cuisine (NaCl)",
            category = "Condiments",
            potassiumMg100g = 0,
            phosphorusMg100g = 0,
            sodiumMg100g = 38700,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "🔴 Provoque une soif intense et une prise d'eau inter-dialytique excessive. Remplacer par des herbes aromatiques."
        ),
        DialysisFoodItem(
            id = "cd3",
            name = "Sauce Soja",
            category = "Condiments",
            potassiumMg100g = 400,
            phosphorusMg100g = 200,
            sodiumMg100g = 5600,
            safetyLevel = FoodSafetyLevel.FORBIDDEN,
            advice = "🔴 Bombe de sel (5,6g pour 100g) et potassium élevé. À proscrire."
        )
    )

    fun searchFood(query: String): List<DialysisFoodItem> {
        if (query.isBlank()) return foodItems
        val q = query.trim().lowercase()
        return foodItems.filter {
            it.name.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.advice.lowercase().contains(q)
        }
    }
}
