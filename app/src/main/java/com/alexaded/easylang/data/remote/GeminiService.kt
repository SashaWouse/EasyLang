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
            Return ONLY JSON.
            Identify the everyday object in the image and translate to $targetLang.
            {
              "label_en": "", "label_target": "",
              "ipa": null, "example_target": "",
              "confidence": 0.0, "notes": ""
            }
        """.trimIndent()

        val bitmap = BitmapFactory.decodeByteArray(imageJpeg, 0, imageJpeg.size)

        val input = content {
            text(prompt)
            image(bitmap)
        }

        val json = client.generateContent(input).text ?: error("Empty")
        val o = JSONObject(json)

        return VisionResult(
            labelEn = o.getString("label_en"),
            labelTarget = o.getString("label_target"),
            ipa = o.optNullable("ipa"),
            exampleTarget = o.optNullable("example_target"),
            confidence = o.optDouble("confidence", 0.0).toFloat(),
            notes = o.optNullable("notes")
        )
    }
}
