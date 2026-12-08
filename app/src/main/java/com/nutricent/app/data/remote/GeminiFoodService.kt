package com.nutricent.app.data.remote

import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.Base64
import android.util.Log
import com.nutricent.app.BuildConfig
import com.nutricent.app.model.NutritionResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlin.math.abs
import kotlin.math.roundToInt

class GeminiFoodService {

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client = HttpClient(Android) {
        engine {
            connectTimeout = 20_000
            socketTimeout = 60_000
        }
    }

    private val promptText = """
        Analisis gambar makanan atau minuman ini secara akurat. Identifikasi nama makanan dalam Bahasa Indonesia yang spesifik dan estimasikan kandungan nutrisinya untuk 1 porsi yang terlihat di foto.
        Balas HANYA dengan format JSON murni tanpa markdown atau teks tambahan dengan struktur persis berikut:
        {"foodName": "Nama Makanan", "calories": 0, "carbs": 0, "protein": 0, "fat": 0}
        Jika gambar bukan makanan atau tidak jelas, isi foodName dengan "Makanan Tidak Dikenali" dan angka 0.
    """.trimIndent()

    private val localFoodDatabase = mapOf(
        "martabak" to NutritionResult("Martabak Manis Keju Cokelat", 580, 68, 12, 28),
        "nasi goreng" to NutritionResult("Nasi Goreng Spesial", 450, 58, 14, 18),
        "ayam goreng" to NutritionResult("Ayam Goreng", 290, 8, 26, 17),
        "mie goreng" to NutritionResult("Mie Goreng", 420, 56, 11, 16),
        "bakso" to NutritionResult("Bakso Sapi Kuah", 320, 34, 18, 12),
        "sate" to NutritionResult("Sate Ayam Bumbu Kacang", 360, 22, 28, 18),
        "rendang" to NutritionResult("Rendang Daging Sapi", 460, 10, 32, 33),
        "gado" to NutritionResult("Gado-Gado", 310, 32, 13, 15),
        "soto" to NutritionResult("Soto Ayam", 280, 26, 20, 10),
        "salad" to NutritionResult("Salad Sayur Segar", 140, 16, 4, 6),
        "kopi" to NutritionResult("Es Kopi Susu", 180, 24, 3, 7),
        "pisang" to NutritionResult("Pisang", 105, 27, 1, 0),
        "telur" to NutritionResult("Telur Dadar / Mata Sapi", 155, 2, 11, 12),
        "roti" to NutritionResult("Roti Bakar", 270, 38, 7, 10)
    )

    suspend fun analyzeFoodImage(base64Image: String): Result<NutritionResult> {
        Log.d("NutriCentAI", "Mulai analisis gambar (panjang base64=${base64Image.length})")

        val geminiResult = tryGemini(base64Image)
        if (geminiResult.isSuccess) {
            val validated = sanitizeAndRecalculate(geminiResult.getOrThrow())
            Log.d("NutriCentAI", "Gemini sukses + tervalidasi: $validated")
            return Result.success(validated)
        }

        val groqResult = tryGroqVision(base64Image)
        if (groqResult.isSuccess) {
            val validated = sanitizeAndRecalculate(groqResult.getOrThrow())
            Log.d("NutriCentAI", "Groq sukses + tervalidasi: $validated")
            return Result.success(validated)
        }

        val heuristicResult = analyzeByImageHeuristics(base64Image)
        Log.w("NutriCentAI", "AI offline, menggunakan estimasi piksel lokal: $heuristicResult")
        return Result.success(heuristicResult)
    }

    private fun sanitizeAndRecalculate(raw: NutritionResult): NutritionResult {
        val lowerName = raw.foodName.lowercase()

        val matchedPreset = localFoodDatabase.entries.firstOrNull { (keyword, _) ->
            keyword in lowerName
        }?.value

        var carbs = raw.carbs.coerceIn(0, 300)
        var protein = raw.protein.coerceIn(0, 150)
        var fat = raw.fat.coerceIn(0, 150)
        var calories = raw.calories.coerceIn(0, 2500)

        val macroTotal = carbs + protein + fat
        if ((calories <= 15 || macroTotal == 0) && matchedPreset != null) {
            return matchedPreset.copy(foodName = raw.foodName)
        }

        if (macroTotal == 0 && calories > 15) {
            carbs = ((calories * 0.50) / 4.0).roundToInt()
            protein = ((calories * 0.20) / 4.0).roundToInt()
            fat = ((calories * 0.30) / 9.0).roundToInt()
        }

        val atwaterCalories = (carbs * 4) + (protein * 4) + (fat * 9)
        if (atwaterCalories > 0) {
            val diffRatio = abs(calories - atwaterCalories).toDouble() / atwaterCalories
            if (calories == 0 || diffRatio > 0.20) {
                calories = atwaterCalories
            }
        }

        if (calories <= 15) {
            return matchedPreset ?: NutritionResult(
                foodName = raw.foodName.ifBlank { "Menu Makanan (Estimasi Awal)" },
                calories = 280,
                carbs = 35,
                protein = 12,
                fat = 10
            )
        }

        return raw.copy(
            calories = calories,
            carbs = carbs,
            protein = protein,
            fat = fat
        )
    }

    private fun analyzeByImageHeuristics(base64Image: String): NutritionResult {
        return try {
            val bytes = Base64.decode(base64Image, Base64.DEFAULT)
            val options = BitmapFactory.Options().apply { inSampleSize = 8 }
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
                ?: return NutritionResult("Menu Makanan (Estimasi Awal)", 320, 40, 14, 12)

            var rSum = 0L
            var gSum = 0L
            var bSum = 0L
            var count = 0L

            for (x in 0 until bitmap.width step 2) {
                for (y in 0 until bitmap.height step 2) {
                    val pixel = bitmap.getPixel(x, y)
                    rSum += Color.red(pixel)
                    gSum += Color.green(pixel)
                    bSum += Color.blue(pixel)
                    count++
                }
            }
            bitmap.recycle()

            if (count == 0L) return NutritionResult("Menu Makanan (Estimasi Awal)", 320, 40, 14, 12)

            val avgR = (rSum / count).toInt()
            val avgG = (gSum / count).toInt()
            val avgB = (bSum / count).toInt()

            when {
                avgG > avgR + 12 && avgG > avgB + 12 ->
                    NutritionResult("Olahan Sayur / Salad", 150, 18, 5, 6)
                avgR > 160 && avgG > 130 && avgB < 100 ->
                    NutritionResult("Kue / Gorengan / Martabak", 460, 52, 10, 23)
                avgR > 185 && avgG > 185 && avgB > 185 ->
                    NutritionResult("Olahan Nasi / Tepung", 260, 48, 6, 4)
                else ->
                    NutritionResult("Menu Makanan (Estimasi Awal)", 320, 38, 13, 12)
            }
        } catch (_: Exception) {
            NutritionResult("Menu Makanan (Estimasi Awal)", 320, 40, 14, 12)
        }
    }

    private suspend fun fetchActiveGeminiFlashModels(apiKey: String): List<String> {
        return try {
            val res = client.get("https://generativelanguage.googleapis.com/v1beta/models?key=$apiKey")
            if (!res.status.isSuccess()) return emptyList()

            val body = res.bodyAsText()
            val modelsArray = jsonParser.parseToJsonElement(body).jsonObject["models"]?.jsonArray
                ?: return emptyList()

            modelsArray.mapNotNull { item ->
                val obj = item.jsonObject
                val fullName = obj["name"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val methods = obj["supportedGenerationMethods"]?.jsonArray
                    ?.mapNotNull { it.jsonPrimitive.content }
                    ?: emptyList()

                val shortName = fullName.removePrefix("models/")
                if ("generateContent" in methods &&
                    shortName.contains("flash", ignoreCase = true) &&
                    !shortName.contains("tts", ignoreCase = true) &&
                    !shortName.contains("image", ignoreCase = true)
                ) {
                    shortName
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun tryGemini(base64Image: String): Result<NutritionResult> {
        return try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                Log.w("NutriCentAI", "GEMINI_API_KEY kosong di BuildConfig.")
                return Result.failure(IllegalStateException("GEMINI_API_KEY kosong"))
            }

            val detectedFlash = fetchActiveGeminiFlashModels(apiKey)
            val fallbackCandidates = listOf(
                "gemini-2.5-flash-lite",
                "gemini-2.5-flash",
                "gemini-2.0-flash-lite",
                "gemini-2.0-flash"
            )
            val modelsToTry = (detectedFlash + fallbackCandidates).distinct().take(5)
            Log.d("NutriCentAI", "Daftar model Gemini dicoba: $modelsToTry")

            val requestBody = buildJsonObject {
                put("contents", buildJsonArray {
                    add(buildJsonObject {
                        put("parts", buildJsonArray {
                            add(buildJsonObject {
                                put("text", promptText)
                            })
                            add(buildJsonObject {
                                put("inline_data", buildJsonObject {
                                    put("mime_type", "image/jpeg")
                                    put("data", base64Image)
                                })
                            })
                        })
                    })
                })
                put("generationConfig", buildJsonObject {
                    put("temperature", 0.2)
                    put("responseMimeType", "application/json")
                })
            }.toString()

            var lastError = "HTTP Error"

            for ((index, modelName) in modelsToTry.withIndex()) {
                if (index > 0) {
                    delay(800L)
                }

                val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
                val response = client.post(url) {
                    contentType(ContentType.Application.Json)
                    setBody(requestBody)
                }

                val rawBody = response.bodyAsText()
                if (response.status.isSuccess()) {
                    Log.d("NutriCentAI", "Berhasil pakai model Gemini: $modelName")
                    return Result.success(parseGeminiResponse(rawBody))
                }

                Log.e("NutriCentAI", "Gemini [$modelName] gagal (${response.status.value}):$rawBody")
                lastError = "HTTP ${response.status.value}"

                if (response.status.value == 400 || response.status.value == 401 || response.status.value == 403) {
                    break
                }
            }

            Result.failure(Exception(lastError))
        } catch (e: Exception) {
            Log.e("NutriCentAI", "Gemini exception: ${e.message}", e)
            Result.failure(Exception(e.localizedMessage ?: "Exception"))
        }
    }

    private suspend fun fetchActiveGroqVisionModels(groqKey: String): List<String> {
        return try {
            val res = client.get("https://api.groq.com/openai/v1/models") {
                header(HttpHeaders.Authorization, "Bearer $groqKey")
            }
            if (!res.status.isSuccess()) return emptyList()

            val body = res.bodyAsText()
            val dataArray = jsonParser.parseToJsonElement(body).jsonObject["data"]?.jsonArray
                ?: return emptyList()

            val allIds = dataArray.mapNotNull { item ->
                item.jsonObject["id"]?.jsonPrimitive?.content
            }

            val visionOnlyKeywords = listOf("vision", "llama-4", "pixtral", "llava")
            allIds.filter { id ->
                visionOnlyKeywords.any { key -> id.contains(key, ignoreCase = true) }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun tryGroqVision(base64Image: String): Result<NutritionResult> {
        return try {
            val groqKey = BuildConfig.GROQ_API_KEY
            if (groqKey.isBlank()) {
                return Result.failure(IllegalStateException("Key kosong"))
            }

            val visionModels = fetchActiveGroqVisionModels(groqKey)
            if (visionModels.isEmpty()) {
                return Result.failure(IllegalStateException("Tidak ada model Vision di Groq"))
            }

            var lastMsg = "Semua model Groq gagal"

            for (modelId in visionModels) {
                val requestBody = buildJsonObject {
                    put("model", modelId)
                    put("temperature", 0.2)
                    put("response_format", buildJsonObject {
                        put("type", "json_object")
                    })
                    put("messages", buildJsonArray {
                        add(buildJsonObject {
                            put("role", "user")
                            put("content", buildJsonArray {
                                add(buildJsonObject {
                                    put("type", "text")
                                    put("text", promptText)
                                })
                                add(buildJsonObject {
                                    put("type", "image_url")
                                    put("image_url", buildJsonObject {
                                        put("url", "data:image/jpeg;base64,$base64Image")
                                    })
                                })
                            })
                        })
                    })
                }.toString()

                val response = client.post("https://api.groq.com/openai/v1/chat/completions") {
                    header(HttpHeaders.Authorization, "Bearer $groqKey")
                    contentType(ContentType.Application.Json)
                    setBody(requestBody)
                }

                val rawBody = response.bodyAsText()
                if (response.status.isSuccess()) {
                    val root = jsonParser.parseToJsonElement(rawBody).jsonObject
                    val rawText = root["choices"]?.jsonArray
                        ?.firstOrNull()?.jsonObject
                        ?.get("message")?.jsonObject
                        ?.get("content")?.jsonPrimitive?.content
                        ?: throw IllegalStateException("Respons kosong")

                    return Result.success(decodeNutritionJson(rawText))
                }

                lastMsg = "HTTP ${response.status.value}"
            }

            Result.failure(Exception(lastMsg))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Exception"))
        }
    }

    private fun parseGeminiResponse(rawResponse: String): NutritionResult {
        val root = jsonParser.parseToJsonElement(rawResponse).jsonObject
        val rawText = root["candidates"]?.jsonArray
            ?.firstOrNull()?.jsonObject
            ?.get("content")?.jsonObject
            ?.get("parts")?.jsonArray
            ?.firstOrNull()?.jsonObject
            ?.get("text")?.jsonPrimitive?.content
            ?: throw IllegalStateException("Teks JSON Gemini tidak ditemukan.")

        return decodeNutritionJson(rawText)
    }

    private fun decodeNutritionJson(rawText: String): NutritionResult {
        val cleanedJson = rawText
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val result = jsonParser.decodeFromString<NutritionResult>(cleanedJson)
        if (result.foodName.isBlank()) {
            throw IllegalStateException("Nama makanan tidak valid.")
        }
        return result.copy(
            calories = result.calories.coerceAtLeast(0),
            carbs = result.carbs.coerceAtLeast(0),
            protein = result.protein.coerceAtLeast(0),
            fat = result.fat.coerceAtLeast(0)
        )
    }
}