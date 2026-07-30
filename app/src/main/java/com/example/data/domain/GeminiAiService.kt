package com.example.data.domain

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class FoodAiAnalysisResult(
    val foodName: String,
    val portionGrams: Int,
    val potassiumMg: Int,
    val phosphorusMg: Int,
    val sodiumMg: Int,
    val fluidMl: Int = 0,
    val proteinG: Double = 0.0,
    val safetyLevel: FoodSafetyLevel,
    val advice: String,
    val isAiGenerated: Boolean = true
)

data class DialysisRecipeSuggestion(
    val title: String,
    val description: String,
    val prepTime: String,
    val cookingTime: String,
    val potassiumMg: Int,
    val phosphorusMg: Int,
    val sodiumMg: Int,
    val fluidMl: Int,
    val proteinG: Double,
    val ingredients: List<String>,
    val instructions: List<String>,
    val dialysisTip: String
)

object GeminiAiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private const val SYSTEM_PROMPT_FR = """
Tu es le Dr. Néphro-IA, un assistant virtuel expert en néphrologie et hémodialyse chronique.
Ta mission est d'informer, de rassurer et d'éduquer les patients hémodialysés et leurs proches.
Règles de réponses :
1. Sois très bienveillant, clair, simple et pédagogique (adapté aux personnes âgées ou anxieuses).
2. Rappelle TOUJOURS qu'en cas de symptôme grave (absence de thrill sur la fistule, dyspnée sévère, douleur thoracique, fièvre > 38.5°C), le patient doit appeler immédiatement son centre de dialyse ou le SAMU (15).
3. Donne des conseils précis sur le potassium, le phosphore, la restriction hydrique (boissons, potages, glaçons) et le poids sec.
4. Structuré avec de petits paragraphes ou puces très lisibles.
"""

    suspend fun analyzeFoodWithGemini(
        foodName: String,
        portionGrams: Int = 100,
        languageCode: String = "fr"
    ): FoodAiAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

                val langInstruction = when (languageCode) {
                    "ar" -> "Réponds en ARABE (العربية) pour la valeur du champ 'advice'."
                    "en" -> "Write the text in the 'advice' field in ENGLISH."
                    else -> "Écris le champ 'advice' en FRANÇAIS."
                }

                val prompt = """
Tu es un néphrologue et diététicien spécialiste de l'hémodialyse.
Analyse l'aliment suivant donné par le patient : "$foodName", portion de $portionGrams grammes.
Estime la composition exacte pour cette portion de $portionGrams g :
1. Potassium (mg)
2. Phosphore (mg)
3. Sodium (mg)
4. Liquide / Eau apporté (ml)
5. Protéines (g)
6. Sécurité dialyse : "AUTORISÉ", "MODÉRÉ", ou "INTERDIT"
7. Conseil diététique et avertissement sur les risques cardiaques ou osseux ($langInstruction).

Réponds UNIQUEMENT avec un JSON au format exact suivant, sans texte additionnel :
{
  "potassiumMg": 300,
  "phosphorusMg": 150,
  "sodiumMg": 200,
  "fluidMl": 0,
  "proteinG": 8.0,
  "safetyLevel": "AUTORISÉ",
  "advice": "Explication et consignes pour le patient."
}
""".trimIndent()

                val jsonBody = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().put("text", prompt))
                            })
                        })
                    })
                }

                val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder()
                    .url(endpoint)
                    .post(requestBody)
                    .build()

                val response = client.newCall(request).execute()
                val responseString = response.body?.string() ?: ""

                if (response.isSuccessful && responseString.isNotEmpty()) {
                    val jsonResponse = JSONObject(responseString)
                    val candidates = jsonResponse.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val text = candidates.getJSONObject(0)
                            .optJSONObject("content")
                            ?.optJSONArray("parts")
                            ?.getJSONObject(0)
                            ?.optString("text") ?: ""

                        val cleanJsonStr = text.substringAfter("{").substringBeforeLast("}")
                        if (cleanJsonStr.isNotEmpty()) {
                            val parsedObj = JSONObject("{$cleanJsonStr}")
                            val k = parsedObj.optInt("potassiumMg", 250)
                            val p = parsedObj.optInt("phosphorusMg", 120)
                            val na = parsedObj.optInt("sodiumMg", 200)
                            val fluid = parsedObj.optInt("fluidMl", 0)
                            val prot = parsedObj.optDouble("proteinG", 5.0)
                            val levelStr = parsedObj.optString("safetyLevel", "MODÉRÉ").uppercase()
                            val adviceText = parsedObj.optString("advice", "Consommer avec prudence selon votre bilan sanguin.")

                            val safety = when {
                                levelStr.contains("INTERDIT") || levelStr.contains("FORBIDDEN") || k > 350 || p > 250 || na > 1200 -> FoodSafetyLevel.FORBIDDEN
                                levelStr.contains("MODÉRÉ") || levelStr.contains("MODERATE") || k > 200 || p > 120 -> FoodSafetyLevel.MODERATE
                                else -> FoodSafetyLevel.ALLOWED
                            }

                            return@withContext FoodAiAnalysisResult(
                                foodName = foodName,
                                portionGrams = portionGrams,
                                potassiumMg = k,
                                phosphorusMg = p,
                                sodiumMg = na,
                                fluidMl = fluid,
                                proteinG = prot,
                                safetyLevel = safety,
                                advice = adviceText,
                                isAiGenerated = true
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                // Fallback to local heuristic
            }
        }

        return@withContext fallbackLocalFoodAnalysis(foodName, portionGrams)
    }

    private fun fallbackLocalFoodAnalysis(foodName: String, portionGrams: Int): FoodAiAnalysisResult {
        val q = foodName.lowercase()
        val dbMatch = DialysisFoodDatabase.foodItems.find { q.contains(it.name.lowercase()) || it.name.lowercase().contains(q) }

        if (dbMatch != null) {
            val ratio = portionGrams / 100.0
            val k = (dbMatch.potassiumMg100g * ratio).toInt()
            val p = (dbMatch.phosphorusMg100g * ratio).toInt()
            val na = (dbMatch.sodiumMg100g * ratio).toInt()
            val fluid = (dbMatch.fluidMl100g * ratio).toInt()
            val prot = dbMatch.proteinG100g * ratio

            val safety = DialysisFoodDatabase.evaluateFoodSafety(
                potassium100g = dbMatch.potassiumMg100g,
                phosphorus100g = dbMatch.phosphorusMg100g,
                sodium100g = dbMatch.sodiumMg100g
            )

            return FoodAiAnalysisResult(
                foodName = foodName,
                portionGrams = portionGrams,
                potassiumMg = k,
                phosphorusMg = p,
                sodiumMg = na,
                fluidMl = fluid,
                proteinG = prot,
                safetyLevel = safety,
                advice = dbMatch.advice + " (Estimation locale)",
                isAiGenerated = false
            )
        }

        // Default heuristic estimation for unknown foods
        val isHighK = q.contains("banan") || q.contains("chocolat") || q.contains("patate") || q.contains("frite") || q.contains("datte") || q.contains("avocat") || q.contains("sec")
        val isHighSalt = q.contains("sauce") || q.contains("soupe") || q.contains("fromage") || q.contains("charcuterie") || q.contains("pizza") || q.contains("chips")
        val isLiquid = q.contains("jus") || q.contains("soupe") || q.contains("boisson") || q.contains("lait") || q.contains("thé") || q.contains("café")

        val estK = if (isHighK) (350 * (portionGrams / 100.0)).toInt() else (150 * (portionGrams / 100.0)).toInt()
        val estP = if (q.contains("lait") || q.contains("fromage") || q.contains("viande")) (200 * (portionGrams / 100.0)).toInt() else (60 * (portionGrams / 100.0)).toInt()
        val estNa = if (isHighSalt) (800 * (portionGrams / 100.0)).toInt() else (100 * (portionGrams / 100.0)).toInt()
        val estFluid = if (isLiquid) portionGrams else 0

        val safety = when {
            isHighK || estK > 350 || estNa > 1000 -> FoodSafetyLevel.FORBIDDEN
            estK > 200 || estP > 120 -> FoodSafetyLevel.MODERATE
            else -> FoodSafetyLevel.ALLOWED
        }

        val advice = when (safety) {
            FoodSafetyLevel.FORBIDDEN -> "🔴 ALIMENT TRÈS RICHE EN POTASSIUM OU EN SODIUM. À consommer avec une extrême prudence ou à éviter en hémodialyse."
            FoodSafetyLevel.MODERATE -> "🟠 Teneur modérée en minéraux. Limitez la portion et adaptez vos chélateurs du phosphore."
            FoodSafetyLevel.ALLOWED -> "🟢 Aliment bien toléré en dialyse sous réserve de portions normales."
        }

        return FoodAiAnalysisResult(
            foodName = foodName,
            portionGrams = portionGrams,
            potassiumMg = estK,
            phosphorusMg = estP,
            sodiumMg = estNa,
            fluidMl = estFluid,
            proteinG = 4.0 * (portionGrams / 100.0),
            safetyLevel = safety,
            advice = advice,
            isAiGenerated = false
        )
    }

    suspend fun suggestDialysisRecipes(
        remainingKMg: Int,
        remainingPMg: Int,
        remainingNaMg: Int,
        remainingFluidMl: Int,
        languageCode: String = "fr"
    ): List<DialysisRecipeSuggestion> = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

                val langText = when (languageCode) {
                    "ar" -> "Génère TOUS les champs textuels (title, description, ingredients, instructions, dialysisTip) en ARABE (العربية)."
                    "en" -> "Generate ALL text fields (title, description, ingredients, instructions, dialysisTip) in ENGLISH."
                    else -> "Génère tous les champs textuels en FRANÇAIS."
                }

                val prompt = """
Tu es un chef cuisinier et néphrologue expert en nutrition d'hémodialyse.
Propose 3 recettes savoureuses adaptées au profil du patient dialysé ayant le budget quotidien restant suivant :
- Potassium restant : $remainingKMg mg
- Phosphore restant : $remainingPMg mg
- Sodium (sel) restant : $remainingNaMg mg
- Liquide/Eau restant : $remainingFluidMl ml

$langText
Les recettes doivent respecter strictement ces limites restantes (très pauvres en potassium, sodium et phosphore).
Inclure les techniques de cuisson dialyse (ébullition en grande eau, double cuisson des légumes/pommes de terre, épices sans sel).

Réponds UNIQUEMENT avec un tableau JSON d'objets au format exact suivant, sans aucun autre texte :
[
  {
    "title": "Titre du plat",
    "description": "Courte description appétissante",
    "prepTime": "15 min",
    "cookingTime": "20 min",
    "potassiumMg": 210,
    "phosphorusMg": 110,
    "sodiumMg": 150,
    "fluidMl": 40,
    "proteinG": 18.0,
    "ingredients": ["150g Escalope de dinde", "100g Courgettes bouillies dans grande eau", "1 pincee de curcuma"],
    "instructions": ["Couper les courgettes en dés et bouillir 15min", "Égoutter l'eau pour éliminer le potassium", "Poêler la dinde avec curcuma et huile d'olive"],
    "dialysisTip": "La pré-ébullition dans 2 volumes d'eau réduit le potassium des légumes de 50%."
  }
]
""".trimIndent()

                val jsonBody = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().put("text", prompt))
                            })
                        })
                    })
                }

                val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder()
                    .url(endpoint)
                    .post(requestBody)
                    .build()

                val response = client.newCall(request).execute()
                val responseString = response.body?.string() ?: ""

                if (response.isSuccessful && responseString.isNotEmpty()) {
                    val jsonResponse = JSONObject(responseString)
                    val candidates = jsonResponse.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val text = candidates.getJSONObject(0)
                            .optJSONObject("content")
                            ?.optJSONArray("parts")
                            ?.getJSONObject(0)
                            ?.optString("text") ?: ""

                        val cleanJsonStr = text.substringAfter("[").substringBeforeLast("]")
                        if (cleanJsonStr.isNotEmpty()) {
                            val jsonArray = JSONArray("[$cleanJsonStr]")
                            val resultList = mutableListOf<DialysisRecipeSuggestion>()
                            for (i in 0 until jsonArray.length()) {
                                val obj = jsonArray.getJSONObject(i)
                                val ingList = mutableListOf<String>()
                                val ingArr = obj.optJSONArray("ingredients")
                                if (ingArr != null) {
                                    for (j in 0 until ingArr.length()) ingList.add(ingArr.getString(j))
                                }
                                val instList = mutableListOf<String>()
                                val instArr = obj.optJSONArray("instructions")
                                if (instArr != null) {
                                    for (j in 0 until instArr.length()) instList.add(instArr.getString(j))
                                }

                                resultList.add(
                                    DialysisRecipeSuggestion(
                                        title = obj.optString("title", "Recette Dialyse"),
                                        description = obj.optString("description", "Recette saine et équilibrée"),
                                        prepTime = obj.optString("prepTime", "15 min"),
                                        cookingTime = obj.optString("cookingTime", "20 min"),
                                        potassiumMg = obj.optInt("potassiumMg", 200),
                                        phosphorusMg = obj.optInt("phosphorusMg", 120),
                                        sodiumMg = obj.optInt("sodiumMg", 150),
                                        fluidMl = obj.optInt("fluidMl", 30),
                                        proteinG = obj.optDouble("proteinG", 15.0),
                                        ingredients = ingList,
                                        instructions = instList,
                                        dialysisTip = obj.optString("dialysisTip", "Faire tremper et blanchir les légumes pour enlever le potassium.")
                                    )
                                )
                            }
                            if (resultList.isNotEmpty()) {
                                return@withContext resultList
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                // fallback
            }
        }

        return@withContext getFallbackRecipes(remainingKMg, remainingPMg, remainingNaMg)
    }

    private fun getFallbackRecipes(remK: Int, remP: Int, remNa: Int): List<DialysisRecipeSuggestion> {
        return listOf(
            DialysisRecipeSuggestion(
                title = "Filet de Poulet aux Herbes & Riz Basmati Blanchi",
                description = "Un plat chaud pauvre en potassium et en sel, hyperprotéiné pour maintenir la masse musculaire.",
                prepTime = "15 min",
                cookingTime = "20 min",
                potassiumMg = minOf(remK / 3, 220),
                phosphorusMg = minOf(remP / 3, 130),
                sodiumMg = minOf(remNa / 3, 140),
                fluidMl = 20,
                proteinG = 22.0,
                ingredients = listOf(
                    "150g d'escalope de poulet ou dinde",
                    "80g de riz basmati",
                    "1 c.à.s d'huile d'olive",
                    "Herbes de Provence, ail en poudre, poivre noir",
                    "Jus de citron frais (quelques gouttes)"
                ),
                instructions = listOf(
                    "Rincer le riz et le faire cuire dans un grand volume d'eau en jetant l'eau de cuisson mi-parcours.",
                    "Saisir l'escalope de poulet dans une poêle antiadhésive avec l'huile d'olive et les herbes.",
                    "Servir bien chaud arrosé de quelques gouttes de jus de citron."
                ),
                dialysisTip = "Ne pas saler l'eau du riz ! Utilisez les herbes et le poivre pour relever le goût sans augmenter la tension artérielle."
            ),
            DialysisRecipeSuggestion(
                title = "Omelette Légère aux Courgettes Pochées",
                description = "Idéal pour le dîner. Les courgettes sont pré-bouillies pour éliminer l'excès de potassium.",
                prepTime = "10 min",
                cookingTime = "12 min",
                potassiumMg = minOf(remK / 3, 180),
                phosphorusMg = minOf(remP / 3, 140),
                sodiumMg = minOf(remNa / 3, 160),
                fluidMl = 15,
                proteinG = 16.5,
                ingredients = listOf(
                    "2 œufs frais",
                    "100g de courgettes épluchées et coupées en dés",
                    "1 pincée de curcuma et ciboulette fraîche",
                    "1 c.à.c d'huile de tournesol"
                ),
                instructions = listOf(
                    "Faire bouillir les dés de courgette dans une grande casserole d'eau pendant 10 min. Égoutter soigneusement.",
                    "Battre les 2 œufs en omelette avec le curcuma et la ciboulette.",
                    "Verser les dés de courgettes pochées dans la poêle et couvrir avec les œufs battus.",
                    "Cuire à feu doux 5 minutes."
                ),
                dialysisTip = "Le pochage préalable des courgettes extrait plus de 50% de leur potassium dans l'eau d'ébullition."
            ),
            DialysisRecipeSuggestion(
                title = "Pavé de Cabillaud Vapeur au Citron & Semoule Fine",
                description = "Poisson blanc digeste et pauvre en phosphore assimilable, accompagné de semoule légère.",
                prepTime = "10 min",
                cookingTime = "15 min",
                potassiumMg = minOf(remK / 3, 210),
                phosphorusMg = minOf(remP / 3, 150),
                sodiumMg = minOf(remNa / 3, 120),
                fluidMl = 30,
                proteinG = 24.0,
                ingredients = listOf(
                    "140g de filet de cabillaud ou colin",
                    "70g de semoule de blé fine",
                    "Zeste et jus d'un demi-citron jaune",
                    "1 c.à.s d'huile d'olive",
                    "Aneth fraîche"
                ),
                instructions = listOf(
                    "Cuire le filet de cabillaud à la vapeur pendant 10-12 minutes avec l'aneth et le zeste de citron.",
                    "Préparer la semoule à l'eau bouillante non salée.",
                    "Dresser le poisson sur la semoule et ajouter l'huile d'olive brute au moment de servir."
                ),
                dialysisTip = "Le poisson blanc offre une excellente source de protéines à haute valeur biologique avec une meilleure tolérance que la viande rouge."
            )
        )
    }

    suspend fun askAssistant(userQuery: String, languageCode: String = "fr"): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getOfflineResponse(userQuery, languageCode)
        }

        try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

            val langInstruction = when (languageCode) {
                "ar" -> "Réponds impérativement et intégralement en langue ARABE (العربية)."
                "en" -> "Answer imperatively and entirely in ENGLISH."
                else -> "Réponds en FRANÇAIS."
            }

            val jsonBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", "$SYSTEM_PROMPT_FR\nConsigne de langue : $langInstruction\n\nQuestion du patient : $userQuery"))
                        })
                    })
                })
            }

            val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(endpoint)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseString = response.body?.string() ?: ""

            if (response.isSuccessful && responseString.isNotEmpty()) {
                val jsonResponse = JSONObject(responseString)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        val text = parts.getJSONObject(0).optString("text")
                        if (text.isNotBlank()) {
                            return@withContext text
                        }
                    }
                }
            }
            return@withContext getOfflineResponse(userQuery, languageCode)
        } catch (e: Exception) {
            return@withContext getOfflineResponse(userQuery, languageCode)
        }
    }

    private fun getOfflineResponse(query: String, lang: String): String {
        val q = query.lowercase()
        return when (lang) {
            "ar" -> when {
                q.contains("fatigue") || q.contains("تعب") || q.contains("إرهاق") -> {
                    "💡 **لماذا تشعر بالتعب بعد غسيل الكلى؟**\n\n" +
                            "التعب بعد الجلسة أمر شائع جداً بسبب التغيرات السريعة في الماء والصوديوم وضغط الدم.\n\n" +
                            "**نصائح عملية:**\n" +
                            "• خذ قسطاً من الراحة أو قيلولة لمدة ساعة إلى ساعتين بعد العودة من المركز.\n" +
                            "• تأكد من الوصول إلى وزنك الجاف بدون ترشيح مفرط.\n" +
                            "• استشر طبيبك للتأكد من أن مستوى الهيموجلوبين أعلى من 10-11 غ/دسل.\n\n" +
                            "⚠️ *إذا كان التعب مصحوباً بضيق في التنفس أو ألم في الصدر، اتصل بمركز غسيل الكلى فوراً.*"
                }
                q.contains("potassium") || q.contains("أكل") || q.contains("طعام") || q.contains("بوتاسيوم") -> {
                    "🍉 **البوتاسيوم والتغذية في غسيل الكلى**\n\n" +
                            "يتراكم البوتاسيوم بين الجلسات وقد يكون خطيراً على القلب إذا تجاوز 5.5 ملليمول/لتر.\n\n" +
                            "**أطعمة يجب تجنبها أو الحد منها:**\n" +
                            "• الموز، التمور، الحمضيات، الشوكولاتة، المكسرات.\n" +
                            "• البطاطس المقلية (يُفضل سلق البطاطس في الماء مرتين).\n\n" +
                            "💊 *تذكر تناول رابطات الفوسفات مع الوجبات.*"
                }
                else -> {
                    "👨‍⚕️ **نصيحة طبيب الكلى الذكي**\n\n" +
                            "بالنسبة لمرضى غسيل الكلى، فإن المتابعة المنتظمة للوزن الجاف وضغط الدم وسلامة الوعاء الدموي (الفستولا) أمر أساسي.\n\n" +
                            "🚨 *في حالة وجود أي عرض مقلق، اتصل بمركز غسيل الكلى فوراً.*"
                }
            }
            "en" -> when {
                q.contains("fatigue") || q.contains("tired") -> {
                    "💡 **Why do you feel tired after dialysis?**\n\n" +
                            "Post-dialysis fatigue is very common due to rapid shifts in fluid, sodium, and blood pressure during treatment.\n\n" +
                            "**Practical Advice:**\n" +
                            "• Rest or take a 1-2 hour nap after returning from your dialysis center.\n" +
                            "• Ensure you reach your target dry weight without excessive fluid removal.\n" +
                            "• Check with your nephrologist that your hemoglobin (Hb) level is above 10-11 g/dL.\n\n" +
                            "⚠️ *If fatigue is accompanied by shortness of breath or chest pain, contact your dialysis center immediately.*"
                }
                q.contains("potassium") || q.contains("food") || q.contains("diet") -> {
                    "🍉 **Potassium and Nutrition in Dialysis**\n\n" +
                            "Potassium builds up between sessions and can be dangerous for your heart if it exceeds 5.5 mmol/L.\n\n" +
                            "**Foods to avoid or strictly limit:**\n" +
                            "• Bananas, dates, citrus fruits, chocolate, nuts.\n" +
                            "• Fried potatoes (double-boil peeled potatoes in plenty of water instead).\n\n" +
                            "💊 *Remember to take your phosphate binders during meals.*"
                }
                else -> {
                    "👨‍⚕️ **Dr. Nephro-AI Medical Advice**\n\n" +
                            "For chronic hemodialysis patients, regular tracking of dry weight, blood pressure, and vascular access is vital.\n\n" +
                            "🚨 *In case of emergency or severe symptoms, call your dialysis center immediately.*"
                }
            }
            else -> when {
                q.contains("fatigue") || q.contains("fatigué") || q.contains("tired") -> {
                    "💡 **Pourquoi êtes-vous fatigué après la dialyse ?**\n\n" +
                            "La fatigue post-dialyse (parfois appelée 'l'effet essoreuse') est très fréquente. Elle est due aux variations rapides d'eau, de sodium et de tension artérielle pendant les 4 heures de séance.\n\n" +
                            "**Conseils pratiques :**\n" +
                            "• Accordez-vous un temps de repos ou une sieste de 1 à 2 heures après le retour du centre.\n" +
                            "• Assurez-vous d'avoir atteint votre poids sec sans ultrafiltration excessive.\n" +
                            "• Vérifiez avec votre néphrologue si votre taux d'hémoglobine (Hb) est bien supérieur à 10-11 g/dL.\n\n" +
                            "⚠️ *Si la fatigue s'accompagne d'un essoufflement ou d'une douleur thoracique, prévenez immédiatement votre centre.*"
                }
                q.contains("potassium") || q.contains("aliments") || q.contains("manger") || q.contains("food") -> {
                    "🍉 **Potassium et Alimentation en Dialyse**\n\n" +
                            "Le potassium s'accumule entre deux séances et peut être dangereux pour le cœur s'il dépasse 5.5 mmol/L.\n\n" +
                            "**À éviter ou limiter strictement :**\n" +
                            "• Bananes, dattes, agrumes, melons, fruits secs, chocolat, fruits à coque.\n" +
                            "• Pommes de terre frites ou sautées (préférez les pommes de terre épluchées, coupées en dés et bouillies dans 2 eaux).\n\n" +
                            "**Aliments autorisés avec modération :**\n" +
                            "• Pommes, poires, fraises, haricots verts, courgettes.\n\n" +
                            "💊 *Pensez à prendre vos chélateurs du phosphore (Renagel/Velphoro) au milieu des repas.*"
                }
                q.contains("fistule") || q.contains("thrill") || q.contains("vibre") || q.contains("bras") -> {
                    "🩺 **Surveillance essentielle de votre Fistule Artério-Veineuse (FAV)**\n\n" +
                            "La fistule est votre ligne de vie ! Vous devez vérifier le **Thrill** (vibration feutrée à la palpation) au moins 2 fois par jour.\n\n" +
                            "**Règles d'or :**\n" +
                            "1. **Si le thrill disparaît ou si la fistule devient douloureuse/froide :** C'est une URGENCE. Appelez votre centre de dialyse ou le SAMU sans attendre.\n" +
                            "2. Ne prenez JAMAIS la tension artérielle sur le bras de la fistule.\n" +
                            "3. Ne portez pas de charges lourdes ni de bijoux/montres serrés sur ce bras.\n" +
                            "4. Protégez la fistule contre les coupures et la chaleur directe."
                }
                q.contains("eau") || q.contains("boire") || q.contains("liquide") || q.contains("soif") -> {
                    "💧 **Maîtrise de la Restriction Hydrique**\n\n" +
                            "En hémodialyse, les reins n'éliminent plus l'excès d'eau. La règle habituelle est de limiter les boissons à **500 ml + le volume de votre diurèse résiduelle** (souvent 750 ml au total par jour).\n\n" +
                            "**Astuces anti-soif :**\n" +
                            "• Sucez un glaçon fait avec quelques gouttes de citron.\n" +
                            "• Rincez-vous la bouche à l'eau fraîche sans avaler.\n" +
                            "• Évitez le sel qui augmente fortement la soif.\n" +
                            "• Pesez-vous chaque matin à jeun pour vérifier que votre prise de poids ne dépasse pas 1.5 kg à 2 kg maximum entre deux séances."
                }
                else -> {
                    "👨‍⚕️ **Conseil Médical du Dr. Néphro-IA**\n\n" +
                            "Pour les patients en hémodialyse chronique, la régularité du suivi du poids sec, de la tension artérielle et de la fistule est primordiale.\n\n" +
                            "• N'hésitez pas à poser toutes vos questions à votre néphrologue et à l'équipe soignante lors de votre prochaine séance.\n" +
                            "• Pour enregistrer une donnée quotidienne, utilisez les menus **Mon Poids**, **Ma Tension** ou **Mon Accès Vasculaire**.\n\n" +
                            "🚨 *En cas d'urgence médicale ou de symptôme inquiétant, contactez immédiatement le 15 (SAMU) ou votre centre de dialyse.*"
                }
            }
        }
    }
}

