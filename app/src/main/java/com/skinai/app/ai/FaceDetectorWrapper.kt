package com.skinai.app.ai

import android.graphics.Bitmap
import android.graphics.RectF
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Thin coroutine wrapper around ML Kit Face Detection.
 *
 * Used to:
 *  - confirm exactly one face is in frame
 *  - get the face bounding box for crop + heatmap alignment
 *  - check head pose (yaw/pitch/roll) for "look straight at camera" guidance
 *
 * On-device, no network. Gracefully returns null if no face is found.
 */
class FaceDetectorWrapper {

    private val detector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .setMinFaceSize(0.25f)
            .build()
    )

    data class FaceFrame(
        val bounds: RectF,
        val yaw: Float,
        val pitch: Float,
        val roll: Float,
        val isCentered: Boolean
    )

    suspend fun detect(bitmap: Bitmap, rotationDegrees: Int = 0): FaceFrame? =
        suspendCancellableCoroutine { cont ->
            val image = InputImage.fromBitmap(bitmap, rotationDegrees)
            detector.process(image)
                .addOnSuccessListener { faces ->
                    val face: Face? = faces.firstOrNull()
                    if (face == null) {
                        cont.resume(null)
                        return@addOnSuccessListener
                    }
                    val b = face.boundingBox
                    val rect = RectF(
                        b.left.toFloat(), b.top.toFloat(),
                        b.right.toFloat(), b.bottom.toFloat()
                    )
                    val cx = rect.centerX() / bitmap.width
                    val cy = rect.centerY() / bitmap.height
                    val centered = cx in 0.35f..0.65f && cy in 0.30f..0.70f &&
                        kotlin.math.abs(face.headEulerAngleY) < 12f &&
                        kotlin.math.abs(face.headEulerAngleX) < 12f
                    cont.resume(
                        FaceFrame(
                            bounds = rect,
                            yaw = face.headEulerAngleY,
                            pitch = face.headEulerAngleX,
                            roll = face.headEulerAngleZ,
                            isCentered = centered
                        )
                    )
                }
                .addOnFailureListener { cont.resumeWithException(it) }
        }

    fun close() = detector.close()
}
