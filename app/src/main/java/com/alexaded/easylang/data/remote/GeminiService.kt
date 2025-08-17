package com.alexaded.easylang.data.remote

import android.graphics.BitmapFactory
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.alexaded.easylang.domain.model.VisionResult
import org.json.JSONObject

class GeminiService(model: String, apiKey: String) {
    private val client = GenerativeModel(modelName = model, apiKey = apiKey)

    private fun JSONObject.optNullable(key: String): String? =
        optString(key, "").takeIf { it.isNotBlank() }

    suspend fun analyze(imageJpeg: ByteArray, targetLang: String): VisionResult {
        val prompt = """
            You are a JSON API. Respond with ONLY valid JSON, no extra text.
            Identify the everyday object in the image and translate to $targetLang.
            Output exactly this shape:
            {
              "label_en": "",
              "label_target": "",
              "ipa": "<must always include IPA pronunciation, estimate if unknown>",
              "example_target": "",
              "confidence": 0.0,
              "notes": ""
            }
        """.trimIndent()

        val bitmap = BitmapFactory.decodeByteArray(imageJpeg, 0, imageJpeg.size)
            ?: error("Could not decode image bytes")

        val input = content {
            text(prompt)
            image(bitmap)
        }

        // Call model
        val raw = client.generateContent(input).text ?: error("Empty model response")

        // --- sanitize non-JSON wrappers (markdown/code fences/extra text) ---
        val cleaned = raw
            .replace("```json", "")
            .replace("```", "")
            .trim()
        val jsonOnly = cleaned.substringAfter("{", missingDelimiterValue = "")
            .substringBeforeLast("}", missingDelimiterValue = "")
            .let { if (it.isNotEmpty()) "{${it}}" else cleaned }

        val o = try {
            JSONObject(jsonOnly)
        } catch (e: Exception) {
            // surface a helpful message (you can log `raw` during debug)
            throw IllegalStateException("Model returned non-JSON. First 100 chars: ${cleaned.take(100)}", e)
        }

        return VisionResult(
            labelEn = o.getString("label_en"),
            labelTarget = o.getString("label_target"),
            ipa = o.optNullable("ipa"),
            exampleTarget = o.optNullable("example_target"),
            confidence = o.optDouble("confidence", 0.0).toFloat(),
            exampleEn = o.optNullable("example_en"),
            notes = o.optNullable("notes")
        )
    }
}
