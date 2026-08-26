package com.example.mediapipe

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import kotlin.math.atan2
import kotlin.math.PI
import kotlin.math.abs

class HighKneesCounter {
    var repCount: Int = 0
        private set

    private var leftKneeRaised = false
    private var rightKneeRaised = false

    // Threshholds for determining if a knee is raised
    private val kneeAngleThreshold = 120.0 // degrees
    private val relativeHeightThreshold = -0.10 // knee can be slightly below hip level

    fun processLandmarks(result: PoseLandmarkerResult): Int {
        if (result.landmarks().isEmpty()) return repCount

        val landmarks = result.landmarks()[0]

        // LEFT leg landmarks (MediaPipe index: 23=hip, 25=knee, 27=ankle)
        val leftHip = landmarks[23]
        val leftKnee = landmarks[25]
        val leftAnkle = landmarks[27]

        // RIGHT leg landmarks (MediaPipe index: 24=hip, 26=knee, 28=ankle)
        val rightHip = landmarks[24]
        val rightKnee = landmarks[26]
        val rightAnkle = landmarks[28]

        if (isKneeRaised(leftHip, leftKnee, leftAnkle)) {
            leftKneeRaised = true
        }

        if (isKneeRaised(rightHip, rightKnee, rightAnkle)) {
            rightKneeRaised = true
        }

        // Dual Flag logic: If both knees have been raised (regardless of order/timing)
        if (leftKneeRaised && rightKneeRaised) {
            repCount++
            leftKneeRaised = false
            rightKneeRaised = false
        }

        return repCount
    }

    fun reset() {
        repCount = 0
        leftKneeRaised = false
        rightKneeRaised = false
    }

    private fun isKneeRaised(
        hip: NormalizedLandmark,
        knee: NormalizedLandmark,
        ankle: NormalizedLandmark
    ): Boolean {
        val angle = calculateAngle(hip, knee, ankle)
        // In MediaPipe (and Android), Y increases downwards. 
        // So hip.y() > knee.y() means the knee is visually higher than the hip,
        // but for High Knees, it's usually enough if the knee comes close to hip level.
        // We use a relative height: how high is the knee compared to the hip.
        // If knee.y() is smaller than hip.y(), it's physically higher.
        val relativeHeight = hip.y() - knee.y() 
        
        return angle < kneeAngleThreshold && relativeHeight > relativeHeightThreshold
    }

    private fun calculateAngle(
        a: NormalizedLandmark,
        b: NormalizedLandmark,
        c: NormalizedLandmark
    ): Double {
        val radians = atan2(c.y() - b.y(), c.x() - b.x()) - 
                      atan2(a.y() - b.y(), a.x() - b.x())
        var angle = abs(radians * 180.0 / PI)
        if (angle > 180.0) {
            angle = 360.0 - angle
        }
        return angle
    }
}
