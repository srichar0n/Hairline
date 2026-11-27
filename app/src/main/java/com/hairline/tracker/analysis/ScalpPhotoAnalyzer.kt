package com.hairline.tracker.analysis

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import com.hairline.tracker.data.HairLossScales
import com.hairline.tracker.data.PhotoAngle
import com.hairline.tracker.data.PhotoEntry
import com.hairline.tracker.data.ScaleStageInfo
import com.hairline.tracker.data.ScaleType
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt

data class PhotoAnalysisResult(
    val estimatedStage: ScaleStageInfo,
    val confidenceLabel: String,
    val anglesAnalyzed: Int,
    val templeCoveragePct: Int?,
    val crownDensityPct: Int?,
    val midScalpDensityPct: Int?,
    val lightingNote: String,
    val analyzedAtTimestamp: Long = System.currentTimeMillis()
)

object ScalpPhotoAnalyzer {

    private data class AngleMetrics(
        val centerHairPct: Int,
        val templeHairPct: Int,
        val avgLuminance: Double,
        val sharpnessScore: Double
    )

    fun analyzeLatestPhotos(
        scaleType: ScaleType,
        latestByAngle: Map<PhotoAngle, PhotoEntry>
    ): PhotoAnalysisResult? {
        if (latestByAngle.isEmpty()) return null

        val metricsByAngle = mutableMapOf<PhotoAngle, AngleMetrics>()
        for ((angle, entry) in latestByAngle) {
            val bitmap = decodeNormalizedBitmap(entry.filePath, targetSize = 224) ?: continue
            metricsByAngle[angle] = computeMetrics(bitmap)
            bitmap.recycle()
        }

        if (metricsByAngle.isEmpty()) return null

        val front = metricsByAngle[PhotoAngle.FRONT_HAIRLINE]
        val leftT = metricsByAngle[PhotoAngle.LEFT_TEMPLE]
        val rightT = metricsByAngle[PhotoAngle.RIGHT_TEMPLE]
        val crown = metricsByAngle[PhotoAngle.CROWN]
        val top = metricsByAngle[PhotoAngle.TOP]

        val templeSamples = listOfNotNull(
            front?.templeHairPct,
            leftT?.centerHairPct,
            rightT?.centerHairPct
        )
        val templeCoveragePct = if (templeSamples.isNotEmpty()) {
            templeSamples.average().roundToInt().coerceIn(5, 98)
        } else null

        val crownDensityPct = crown?.centerHairPct?.coerceIn(5, 98)
        val midScalpDensityPct = top?.centerHairPct?.coerceIn(5, 98)

        val estimatedStage = if (scaleType == ScaleType.NORWOOD) {
            estimateNorwoodStage(
                templePct = templeCoveragePct ?: front?.centerHairPct ?: 75,
                crownPct = crownDensityPct ?: 78,
                midScalpPct = midScalpDensityPct ?: 80
            )
        } else {
            estimateLudwigStage(
                topPct = midScalpDensityPct ?: crownDensityPct ?: front?.centerHairPct ?: 75
            )
        }

        val anglesCount = metricsByAngle.size
        val confidence = when {
            anglesCount >= 4 -> "High ($anglesCount/5 angles)"
            anglesCount >= 2 -> "Medium ($anglesCount/5 angles)"
            else -> "Low (1/5 angles)"
        }

        val avgLum = metricsByAngle.values.map { it.avgLuminance }.average()
        val avgSharp = metricsByAngle.values.map { it.sharpnessScore }.average()
        val lightingNote = when {
            avgLum < 55.0 -> "Lighting looks dim — brighter, even light improves accuracy."
            avgLum > 215.0 -> "Lighting looks overexposed — avoid harsh direct glare."
            avgSharp < 8.0 -> "Photo appears slightly soft — hold steady for sharper detail."
            else -> "Good lighting & clarity for comparison."
        }

        return PhotoAnalysisResult(
            estimatedStage = estimatedStage,
            confidenceLabel = confidence,
            anglesAnalyzed = anglesCount,
            templeCoveragePct = templeCoveragePct,
            crownDensityPct = crownDensityPct,
            midScalpDensityPct = midScalpDensityPct,
            lightingNote = lightingNote
        )
    }

    private fun estimateNorwoodStage(
        templePct: Int,
        crownPct: Int,
        midScalpPct: Int
    ): ScaleStageInfo {
        val templeLevel = when {
            templePct >= 78 -> 0
            templePct >= 62 -> 1
            templePct >= 44 -> 2
            else -> 3
        }
        val crownLevel = when {
            crownPct >= 74 -> 0
            crownPct >= 58 -> 1
            crownPct >= 40 -> 2
            else -> 3
        }
        val bridgeLevel = when {
            midScalpPct >= 62 -> 0
            midScalpPct >= 42 -> 1
            else -> 2
        }
        return HairLossScales.assessNorwood(templeLevel, crownLevel, bridgeLevel)
    }

    private fun estimateLudwigStage(topPct: Int): ScaleStageInfo {
        val partWidth = when {
            topPct >= 72 -> 0
            topPct >= 52 -> 1
            else -> 2
        }
        val scalpVis = when {
            topPct >= 68 -> 0
            topPct >= 46 -> 1
            else -> 2
        }
        return HairLossScales.assessLudwig(partWidth, scalpVis)
    }

    private fun decodeNormalizedBitmap(path: String, targetSize: Int): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / sample > targetSize * 2 && bounds.outHeight / sample > targetSize * 2) {
            sample *= 2
        }

        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val raw = BitmapFactory.decodeFile(path, opts) ?: return null

        val rotation = runCatching {
            when (ExifInterface(path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        }.getOrDefault(0f)

        val oriented = if (rotation != 0f) {
            val matrix = Matrix().apply { postRotate(rotation) }
            Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true).also {
                if (it !== raw) raw.recycle()
            }
        } else {
            raw
        }

        return if (oriented.width != targetSize || oriented.height != targetSize) {
            Bitmap.createScaledBitmap(oriented, targetSize, targetSize, true).also {
                if (it !== oriented) oriented.recycle()
            }
        } else {
            oriented
        }
    }

    private fun computeMetrics(bitmap: Bitmap): AngleMetrics {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        var lumSum = 0.0
        var lumCount = 0
        var sharpSum = 0.0

        // Sample skin reference from lower-center forehead/face zone (y: 0.48..0.62, x: 0.38..0.62)
        var skinLumSum = 0.0
        var skinCount = 0
        for (y in (h * 0.48).toInt() until (h * 0.62).toInt()) {
            for (x in (w * 0.38).toInt() until (w * 0.62).toInt()) {
                val lum = luminance(pixels[y * w + x])
                skinLumSum += lum
                skinCount++
            }
        }
        val refSkinLum = if (skinCount > 0) skinLumSum / skinCount else 145.0
        val hairThreshold = (refSkinLum * 0.72).coerceIn(45.0, 140.0)

        var centerHair = 0
        var centerTotal = 0
        var templeHair = 0
        var templeTotal = 0

        for (y in (h * 0.14).toInt() until (h * 0.50).toInt()) {
            for (x in (w * 0.18).toInt() until (w * 0.82).toInt()) {
                val idx = y * w + x
                val px = pixels[idx]
                val lum = luminance(px)
                lumSum += lum
                lumCount++

                if (x + 1 < w && y + 1 < h) {
                    val dx = abs(lum - luminance(pixels[idx + 1]))
                    val dy = abs(lum - luminance(pixels[idx + w]))
                    sharpSum += (dx + dy) * 0.5
                }

                val isHair = isLikelyHairPixel(px, lum, hairThreshold)

                // Center scalp / hairline ROI
                if (x in (w * 0.32).toInt()..(w * 0.68).toInt() && y in (h * 0.16).toInt()..(h * 0.42).toInt()) {
                    centerTotal++
                    if (isHair) centerHair++
                }

                // Left & right temple corners ROI
                val inLeftTemple = x in (w * 0.18).toInt()..(w * 0.32).toInt()
                val inRightTemple = x in (w * 0.68).toInt()..(w * 0.82).toInt()
                if ((inLeftTemple || inRightTemple) && y in (h * 0.18).toInt()..(h * 0.40).toInt()) {
                    templeTotal++
                    if (isHair) templeHair++
                }
            }
        }

        val centerPct = if (centerTotal > 0) ((centerHair * 100.0) / centerTotal).roundToInt() else 50
        val templePct = if (templeTotal > 0) ((templeHair * 100.0) / templeTotal).roundToInt() else centerPct
        val avgLum = if (lumCount > 0) lumSum / lumCount else 128.0
        val avgSharp = if (lumCount > 0) sharpSum / lumCount else 10.0

        return AngleMetrics(
            centerHairPct = centerPct,
            templeHairPct = templePct,
            avgLuminance = avgLum,
            sharpnessScore = avgSharp
        )
    }

    private fun luminance(color: Int): Double {
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF
        return 0.299 * r + 0.587 * g + 0.114 * b
    }

    private fun isLikelyHairPixel(color: Int, lum: Double, hairThreshold: Double): Boolean {
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF
        // Skin tends to have higher R relative to B and higher luminance; hair is darker or lower-chroma
        val cb = 128.0 - 0.168736 * r - 0.331264 * g + 0.5 * b
        val cr = 128.0 + 0.5 * r - 0.418688 * g - 0.081312 * b
        val isSkinTone = cr in 134.0..175.0 && cb in 77.0..127.0 && lum > hairThreshold * 0.92
        return !isSkinTone && lum < hairThreshold * 1.15
    }
}
