package com.example.data

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 3D biomechanical vector & articulated skeleton pose catalog for real-time interactive
 * 3D exercise and yoga demonstrations (rotate 360°, tilt pitch, zoom, slow-mo/play/pause,
 * active muscle highlights, and Anime-world 3D environments).
 *
 * Coordinate space (meters, centered on training mat):
 *   x: right (+), left (-)
 *   y: up (+), ground = 0.0
 *   z: forward facing viewer (+), backward (-)
 */
data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
}

fun lerpVec3(a: Vec3, b: Vec3, t: Float): Vec3 {
    val c = t.coerceIn(0f, 1f)
    return Vec3(
        a.x + (b.x - a.x) * c,
        a.y + (b.y - a.y) * c,
        a.z + (b.z - a.z) * c
    )
}

data class Exercise3DPose(
    val head: Vec3,
    val neck: Vec3,
    val chest: Vec3,
    val pelvis: Vec3,
    val shoulderL: Vec3,
    val shoulderR: Vec3,
    val elbowL: Vec3,
    val elbowR: Vec3,
    val wristL: Vec3,
    val wristR: Vec3,
    val hipL: Vec3,
    val hipR: Vec3,
    val kneeL: Vec3,
    val kneeR: Vec3,
    val ankleL: Vec3,
    val ankleR: Vec3
)

data class Exercise3DSpec(
    val id: String,
    val name: String,
    val category: String,
    val targetMuscles: List<String>,
    val activeSegmentKeys: Set<String>, // e.g. "arms", "chest", "core", "legs", "glutes", "back"
    val difficulty: String,
    val tempoLabel: String,
    val defaultYawDeg: Float,
    val defaultPitchDeg: Float,
    val breathCue: String,
    val easierModification: String,
    val formCues: List<String>,
    val poseAt: (phase: Float) -> Exercise3DPose
) {
    val isYogaPose: Boolean
        get() = category.contains("Yoga", ignoreCase = true) ||
            category.contains("Balance", ignoreCase = true)
}

object Exercise3DCatalog {

    private fun smoothWave(phase: Float): Float =
        ((1f - cos(phase * 2f * PI.toFloat())) * 0.5f).coerceIn(0f, 1f)

    // =========================================================================
    // 1. CONTROLLED PUSH-UP
    // =========================================================================
    private fun pushUpPose(phase: Float): Exercise3DPose {
        val down = smoothWave(phase) // 0 = high plank, 1 = lowered chest
        val hipY = 0.42f - down * 0.20f
        val chestY = 0.56f - down * 0.34f
        val headY = 0.64f - down * 0.36f
        val elbowY = 0.30f - down * 0.04f
        val elbowOut = 0.24f + down * 0.14f
        val elbowZ = 0.34f - down * 0.10f
        return Exercise3DPose(
            head = Vec3(0f, headY, 0.78f),
            neck = Vec3(0f, chestY + 0.04f, 0.60f),
            chest = Vec3(0f, chestY, 0.44f),
            pelvis = Vec3(0f, hipY, -0.10f),
            shoulderL = Vec3(-0.20f, chestY, 0.46f),
            shoulderR = Vec3(0.20f, chestY, 0.46f),
            elbowL = Vec3(-elbowOut, elbowY, elbowZ),
            elbowR = Vec3(elbowOut, elbowY, elbowZ),
            wristL = Vec3(-0.24f, 0.04f, 0.48f),
            wristR = Vec3(0.24f, 0.04f, 0.48f),
            hipL = Vec3(-0.12f, hipY, -0.10f),
            hipR = Vec3(0.12f, hipY, -0.10f),
            kneeL = Vec3(-0.12f, hipY * 0.52f, -0.52f),
            kneeR = Vec3(0.12f, hipY * 0.52f, -0.52f),
            ankleL = Vec3(-0.12f, 0.06f, -0.92f),
            ankleR = Vec3(0.12f, 0.06f, -0.92f)
        )
    }

    // =========================================================================
    // 2. BODYWEIGHT SQUAT
    // =========================================================================
    private fun squatPose(phase: Float): Exercise3DPose {
        val depth = smoothWave(phase)
        val pelvisY = 0.94f - depth * 0.42f
        val pelvisZ = -depth * 0.28f
        val chestY = pelvisY + 0.44f - depth * 0.06f
        val chestZ = pelvisZ + depth * 0.16f
        val headY = chestY + 0.24f
        val headZ = chestZ + depth * 0.08f
        val kneeY = 0.50f - depth * 0.03f
        val kneeZ = 0.03f + depth * 0.24f
        val armForward = depth * 0.46f
        val armUp = depth * 0.42f
        return Exercise3DPose(
            head = Vec3(0f, headY, headZ),
            neck = Vec3(0f, chestY + 0.09f, chestZ + 0.02f),
            chest = Vec3(0f, chestY, chestZ),
            pelvis = Vec3(0f, pelvisY, pelvisZ),
            shoulderL = Vec3(-0.20f, chestY + 0.04f, chestZ),
            shoulderR = Vec3(0.20f, chestY + 0.04f, chestZ),
            elbowL = Vec3(-0.22f, chestY - 0.24f + armUp * 0.6f, chestZ + armForward * 0.55f),
            elbowR = Vec3(0.22f, chestY - 0.24f + armUp * 0.6f, chestZ + armForward * 0.55f),
            wristL = Vec3(-0.18f, chestY - 0.46f + armUp, chestZ + armForward),
            wristR = Vec3(0.18f, chestY - 0.46f + armUp, chestZ + armForward),
            hipL = Vec3(-0.13f, pelvisY, pelvisZ),
            hipR = Vec3(0.13f, pelvisY, pelvisZ),
            kneeL = Vec3(-0.18f - depth * 0.04f, kneeY, kneeZ),
            kneeR = Vec3(0.18f + depth * 0.04f, kneeY, kneeZ),
            ankleL = Vec3(-0.18f, 0.06f, 0.02f),
            ankleR = Vec3(0.18f, 0.06f, 0.02f)
        )
    }

    // =========================================================================
    // 3. FOREARM PLANK HOLD
    // =========================================================================
    private fun plankPose(phase: Float): Exercise3DPose {
        val breathe = sin(phase * 2f * PI.toFloat()) * 0.025f
        val hipY = 0.34f + breathe
        val chestY = 0.38f + breathe * 0.7f
        return Exercise3DPose(
            head = Vec3(0f, 0.44f + breathe * 0.5f, 0.74f),
            neck = Vec3(0f, chestY + 0.02f, 0.58f),
            chest = Vec3(0f, chestY, 0.42f),
            pelvis = Vec3(0f, hipY, -0.10f),
            shoulderL = Vec3(-0.20f, chestY, 0.44f),
            shoulderR = Vec3(0.20f, chestY, 0.44f),
            elbowL = Vec3(-0.20f, 0.06f, 0.46f),
            elbowR = Vec3(0.20f, 0.06f, 0.46f),
            wristL = Vec3(-0.14f, 0.05f, 0.74f),
            wristR = Vec3(0.14f, 0.05f, 0.74f),
            hipL = Vec3(-0.12f, hipY, -0.10f),
            hipR = Vec3(0.12f, hipY, -0.10f),
            kneeL = Vec3(-0.12f, 0.21f + breathe * 0.4f, -0.52f),
            kneeR = Vec3(0.12f, 0.21f + breathe * 0.4f, -0.52f),
            ankleL = Vec3(-0.12f, 0.06f, -0.92f),
            ankleR = Vec3(0.12f, 0.06f, -0.92f)
        )
    }

    // =========================================================================
    // 4. ALTERNATING REVERSE LUNGE
    // =========================================================================
    private fun lungePose(phase: Float): Exercise3DPose {
        val sideRightBack = phase < 0.5f
        val local = if (sideRightBack) phase * 2f else (phase - 0.5f) * 2f
        val d = smoothWave(local)
        val pelvisY = 0.94f - d * 0.34f
        val chestY = pelvisY + 0.46f
        val frontKneeZ = 0.04f + d * 0.26f
        val backAnkleZ = -d * 0.64f
        val backKneeZ = -d * 0.34f
        val backKneeY = 0.50f - d * 0.34f
        val lKnee = if (sideRightBack) Vec3(-0.14f, 0.50f - d * 0.04f, frontKneeZ) else Vec3(-0.14f, backKneeY, backKneeZ)
        val rKnee = if (sideRightBack) Vec3(0.14f, backKneeY, backKneeZ) else Vec3(0.14f, 0.50f - d * 0.04f, frontKneeZ)
        val lAnkle = if (sideRightBack) Vec3(-0.14f, 0.06f, 0.20f * d) else Vec3(-0.14f, 0.08f, backAnkleZ)
        val rAnkle = if (sideRightBack) Vec3(0.14f, 0.08f, backAnkleZ) else Vec3(0.14f, 0.06f, 0.20f * d)
        return Exercise3DPose(
            head = Vec3(0f, chestY + 0.25f, 0.04f * d),
            neck = Vec3(0f, chestY + 0.10f, 0.02f * d),
            chest = Vec3(0f, chestY, 0.02f * d),
            pelvis = Vec3(0f, pelvisY, 0f),
            shoulderL = Vec3(-0.20f, chestY + 0.04f, 0.02f * d),
            shoulderR = Vec3(0.20f, chestY + 0.04f, 0.02f * d),
            elbowL = Vec3(-0.24f, chestY - 0.18f, if (sideRightBack) 0.16f * d else -0.10f * d),
            elbowR = Vec3(0.24f, chestY - 0.18f, if (sideRightBack) -0.10f * d else 0.16f * d),
            wristL = Vec3(-0.20f, chestY - 0.06f * d - 0.34f * (1f - d), if (sideRightBack) 0.28f * d else 0.02f),
            wristR = Vec3(0.20f, chestY - 0.06f * d - 0.34f * (1f - d), if (sideRightBack) 0.02f else 0.28f * d),
            hipL = Vec3(-0.13f, pelvisY, 0f),
            hipR = Vec3(0.13f, pelvisY, 0f),
            kneeL = lKnee,
            kneeR = rKnee,
            ankleL = lAnkle,
            ankleR = rAnkle
        )
    }

    // =========================================================================
    // 5. CONTROLLED MOUNTAIN CLIMBERS
    // =========================================================================
    private fun mountainClimberPose(phase: Float): Exercise3DPose {
        val driveL = sin(phase * 2f * PI.toFloat()).coerceAtLeast(0f)
        val driveR = (-sin(phase * 2f * PI.toFloat())).coerceAtLeast(0f)
        val lKnee = Vec3(-0.13f, 0.24f + driveL * 0.10f, -0.50f + driveL * 0.68f)
        val rKnee = Vec3(0.13f, 0.24f + driveR * 0.10f, -0.50f + driveR * 0.68f)
        val lAnkle = Vec3(-0.13f, 0.06f + driveL * 0.08f, -0.92f + driveL * 0.56f)
        val rAnkle = Vec3(0.13f, 0.06f + driveR * 0.08f, -0.92f + driveR * 0.56f)
        return Exercise3DPose(
            head = Vec3(0f, 0.64f, 0.76f),
            neck = Vec3(0f, 0.60f, 0.58f),
            chest = Vec3(0f, 0.56f, 0.44f),
            pelvis = Vec3(0f, 0.44f + (driveL + driveR) * 0.03f, -0.10f),
            shoulderL = Vec3(-0.20f, 0.56f, 0.46f),
            shoulderR = Vec3(0.20f, 0.56f, 0.46f),
            elbowL = Vec3(-0.22f, 0.30f, 0.47f),
            elbowR = Vec3(0.22f, 0.30f, 0.47f),
            wristL = Vec3(-0.22f, 0.04f, 0.48f),
            wristR = Vec3(0.22f, 0.04f, 0.48f),
            hipL = Vec3(-0.12f, 0.44f, -0.10f),
            hipR = Vec3(0.12f, 0.44f, -0.10f),
            kneeL = lKnee,
            kneeR = rKnee,
            ankleL = lAnkle,
            ankleR = rAnkle
        )
    }

    // =========================================================================
    // 6. LOW-IMPACT STAR STEP / JUMPING JACK
    // =========================================================================
    private fun starStepPose(phase: Float): Exercise3DPose {
        val open = smoothWave(phase)
        val bounce = sin(open * PI.toFloat()) * 0.04f
        val armAngle = (-PI.toFloat() * 0.46f) + open * (PI.toFloat() * 0.90f)
        val shoulderY = 1.44f + bounce
        val elbowX = 0.20f + cos(armAngle) * 0.28f
        val elbowY = shoulderY + sin(armAngle) * 0.28f
        val wristX = 0.20f + cos(armAngle) * 0.54f
        val wristY = shoulderY + sin(armAngle) * 0.54f
        val footSpread = 0.14f + open * 0.30f
        return Exercise3DPose(
            head = Vec3(0f, 1.68f + bounce, 0f),
            neck = Vec3(0f, 1.52f + bounce, 0f),
            chest = Vec3(0f, 1.40f + bounce, 0f),
            pelvis = Vec3(0f, 0.94f + bounce, 0f),
            shoulderL = Vec3(-0.20f, shoulderY, 0f),
            shoulderR = Vec3(0.20f, shoulderY, 0f),
            elbowL = Vec3(-elbowX, elbowY, 0.03f),
            elbowR = Vec3(elbowX, elbowY, 0.03f),
            wristL = Vec3(-wristX, wristY, 0.04f),
            wristR = Vec3(wristX, wristY, 0.04f),
            hipL = Vec3(-0.13f, 0.94f + bounce, 0f),
            hipR = Vec3(0.13f, 0.94f + bounce, 0f),
            kneeL = Vec3(-footSpread * 0.78f, 0.50f + bounce * 0.5f, 0.04f),
            kneeR = Vec3(footSpread * 0.78f, 0.50f + bounce * 0.5f, 0.04f),
            ankleL = Vec3(-footSpread, 0.06f, 0f),
            ankleR = Vec3(footSpread, 0.06f, 0f)
        )
    }

    // =========================================================================
    // 7. SUPINE GLUTE BRIDGE
    // =========================================================================
    private fun gluteBridgePose(phase: Float): Exercise3DPose {
        val lift = smoothWave(phase)
        val pelvisY = 0.12f + lift * 0.34f
        val chestY = 0.12f + lift * 0.08f
        val kneeY = 0.44f + lift * 0.04f
        return Exercise3DPose(
            head = Vec3(0f, 0.13f, -0.78f),
            neck = Vec3(0f, 0.11f, -0.60f),
            chest = Vec3(0f, chestY, -0.44f),
            pelvis = Vec3(0f, pelvisY, 0.06f),
            shoulderL = Vec3(-0.20f, 0.12f, -0.46f),
            shoulderR = Vec3(0.20f, 0.12f, -0.46f),
            elbowL = Vec3(-0.26f, 0.07f, -0.18f),
            elbowR = Vec3(0.26f, 0.07f, -0.18f),
            wristL = Vec3(-0.26f, 0.04f, 0.12f),
            wristR = Vec3(0.26f, 0.04f, 0.12f),
            hipL = Vec3(-0.13f, pelvisY, 0.06f),
            hipR = Vec3(0.13f, pelvisY, 0.06f),
            kneeL = Vec3(-0.14f, kneeY, 0.44f),
            kneeR = Vec3(0.14f, kneeY, 0.44f),
            ankleL = Vec3(-0.14f, 0.06f, 0.56f),
            ankleR = Vec3(0.14f, 0.06f, 0.56f)
        )
    }

    // =========================================================================
    // 8. DOWNWARD DOG TO COBRA YOGA FLOW
    // =========================================================================
    private fun yogaCobraDogPose(phase: Float): Exercise3DPose {
        val t = smoothWave(phase) // 0 = Downward Dog, 1 = Cobra
        val dog = downwardDogBasePose(0f)
        val cobra = cobraBasePose(1f)
        return Exercise3DPose(
            head = lerpVec3(dog.head, cobra.head, t),
            neck = lerpVec3(dog.neck, cobra.neck, t),
            chest = lerpVec3(dog.chest, cobra.chest, t),
            pelvis = lerpVec3(dog.pelvis, cobra.pelvis, t),
            shoulderL = lerpVec3(dog.shoulderL, cobra.shoulderL, t),
            shoulderR = lerpVec3(dog.shoulderR, cobra.shoulderR, t),
            elbowL = lerpVec3(dog.elbowL, cobra.elbowL, t),
            elbowR = lerpVec3(dog.elbowR, cobra.elbowR, t),
            wristL = lerpVec3(dog.wristL, cobra.wristL, t),
            wristR = lerpVec3(dog.wristR, cobra.wristR, t),
            hipL = lerpVec3(dog.hipL, cobra.hipL, t),
            hipR = lerpVec3(dog.hipR, cobra.hipR, t),
            kneeL = lerpVec3(dog.kneeL, cobra.kneeL, t),
            kneeR = lerpVec3(dog.kneeR, cobra.kneeR, t),
            ankleL = lerpVec3(dog.ankleL, cobra.ankleL, t),
            ankleR = lerpVec3(dog.ankleR, cobra.ankleR, t)
        )
    }

    private fun downwardDogBasePose(phase: Float): Exercise3DPose {
        val breathe = sin(phase * 2f * PI.toFloat()) * 0.035f
        val hipY = 0.98f + breathe
        return Exercise3DPose(
            head = Vec3(0f, 0.44f - breathe * 0.3f, 0.34f),
            neck = Vec3(0f, 0.56f, 0.24f),
            chest = Vec3(0f, 0.66f + breathe * 0.2f, 0.14f),
            pelvis = Vec3(0f, hipY, -0.22f),
            shoulderL = Vec3(-0.19f, 0.58f, 0.24f),
            shoulderR = Vec3(0.19f, 0.58f, 0.24f),
            elbowL = Vec3(-0.20f, 0.32f, 0.44f),
            elbowR = Vec3(0.20f, 0.32f, 0.44f),
            wristL = Vec3(-0.20f, 0.04f, 0.62f),
            wristR = Vec3(0.20f, 0.04f, 0.62f),
            hipL = Vec3(-0.13f, hipY, -0.22f),
            hipR = Vec3(0.13f, hipY, -0.22f),
            kneeL = Vec3(-0.13f, 0.52f + breathe * 0.2f, -0.48f),
            kneeR = Vec3(0.13f, 0.52f + breathe * 0.2f, -0.48f),
            ankleL = Vec3(-0.13f, 0.06f, -0.74f),
            ankleR = Vec3(0.13f, 0.06f, -0.74f)
        )
    }

    private fun cobraBasePose(phase: Float): Exercise3DPose {
        val lift = 0.65f + smoothWave(phase) * 0.35f
        val chestY = 0.24f + lift * 0.26f
        val headY = chestY + 0.24f
        return Exercise3DPose(
            head = Vec3(0f, headY, 0.64f),
            neck = Vec3(0f, chestY + 0.10f, 0.58f),
            chest = Vec3(0f, chestY, 0.48f),
            pelvis = Vec3(0f, 0.11f, -0.02f),
            shoulderL = Vec3(-0.20f, chestY + 0.02f, 0.48f),
            shoulderR = Vec3(0.20f, chestY + 0.02f, 0.48f),
            elbowL = Vec3(-0.22f, 0.18f + lift * 0.08f, 0.42f),
            elbowR = Vec3(0.22f, 0.18f + lift * 0.08f, 0.42f),
            wristL = Vec3(-0.20f, 0.04f, 0.54f),
            wristR = Vec3(0.20f, 0.04f, 0.54f),
            hipL = Vec3(-0.13f, 0.11f, -0.02f),
            hipR = Vec3(0.13f, 0.11f, -0.02f),
            kneeL = Vec3(-0.13f, 0.08f, -0.46f),
            kneeR = Vec3(0.13f, 0.08f, -0.46f),
            ankleL = Vec3(-0.13f, 0.06f, -0.88f),
            ankleR = Vec3(0.13f, 0.06f, -0.88f)
        )
    }

    // =========================================================================
    // 9. STANDING TREE POSE BALANCE
    // =========================================================================
    private fun treeBalancePose(phase: Float): Exercise3DPose {
        val reach = smoothWave(phase) // arms rise calmly from heart prayer to overhead lotus
        val sway = sin(phase * 2f * PI.toFloat()) * 0.02f
        val elbowY = 1.24f + reach * 0.44f
        val elbowX = 0.26f + reach * 0.04f
        val wristY = 1.32f + reach * 0.62f
        val wristX = 0.04f + (1f - reach) * 0.02f
        return Exercise3DPose(
            head = Vec3(sway, 1.68f, 0f),
            neck = Vec3(sway * 0.8f, 1.52f, 0f),
            chest = Vec3(sway * 0.5f, 1.40f, 0f),
            pelvis = Vec3(0f, 0.94f, 0f),
            shoulderL = Vec3(-0.20f + sway * 0.5f, 1.44f, 0f),
            shoulderR = Vec3(0.20f + sway * 0.5f, 1.44f, 0f),
            elbowL = Vec3(-elbowX + sway, elbowY, 0.08f * (1f - reach)),
            elbowR = Vec3(elbowX + sway, elbowY, 0.08f * (1f - reach)),
            wristL = Vec3(-wristX + sway, wristY, 0.14f * (1f - reach)),
            wristR = Vec3(wristX + sway, wristY, 0.14f * (1f - reach)),
            hipL = Vec3(-0.12f, 0.94f, 0f),
            hipR = Vec3(0.12f, 0.94f, 0f),
            kneeL = Vec3(-0.08f, 0.50f, 0.02f),
            kneeR = Vec3(0.36f, 0.76f, 0.10f),
            ankleL = Vec3(-0.06f, 0.06f, 0f),
            ankleR = Vec3(0.06f, 0.54f, 0.04f)
        )
    }

    // =========================================================================
    // 10. ATHLETIC HIGH-KNEE MARCH / AGILITY
    // =========================================================================
    private fun highKneesPose(phase: Float): Exercise3DPose {
        val liftL = sin(phase * 2f * PI.toFloat()).coerceAtLeast(0f)
        val liftR = (-sin(phase * 2f * PI.toFloat())).coerceAtLeast(0f)
        val bob = (liftL + liftR) * 0.04f
        return Exercise3DPose(
            head = Vec3(0f, 1.68f + bob, 0.04f),
            neck = Vec3(0f, 1.52f + bob, 0.03f),
            chest = Vec3(0f, 1.40f + bob, 0.02f),
            pelvis = Vec3(0f, 0.94f + bob, 0f),
            shoulderL = Vec3(-0.20f, 1.44f + bob, 0.02f),
            shoulderR = Vec3(0.20f, 1.44f + bob, 0.02f),
            elbowL = Vec3(-0.24f, 1.18f + bob + liftR * 0.08f, -0.06f + liftR * 0.24f - liftL * 0.16f),
            elbowR = Vec3(0.24f, 1.18f + bob + liftL * 0.08f, -0.06f + liftL * 0.24f - liftR * 0.16f),
            wristL = Vec3(-0.20f, 1.24f + bob + liftR * 0.18f, 0.14f + liftR * 0.28f - liftL * 0.16f),
            wristR = Vec3(0.20f, 1.24f + bob + liftL * 0.18f, 0.14f + liftL * 0.28f - liftR * 0.16f),
            hipL = Vec3(-0.13f, 0.94f + bob, 0f),
            hipR = Vec3(0.13f, 0.94f + bob, 0f),
            kneeL = Vec3(-0.13f, 0.50f + liftL * 0.48f, 0.04f + liftL * 0.34f),
            kneeR = Vec3(0.13f, 0.50f + liftR * 0.48f, 0.04f + liftR * 0.34f),
            ankleL = Vec3(-0.13f, 0.06f + liftL * 0.46f, -0.02f + liftL * 0.16f),
            ankleR = Vec3(0.13f, 0.06f + liftR * 0.46f, -0.02f + liftR * 0.16f)
        )
    }

    // =========================================================================
    // NEW YOGA POSES (16–20)
    // =========================================================================
    private fun warriorTwoPose(phase: Float): Exercise3DPose {
        val sink = smoothWave(phase)
        val pelvisY = 0.86f - sink * 0.14f
        val chestY = pelvisY + 0.46f
        val armLift = 0.03f * sin(phase * 2f * PI.toFloat())
        return Exercise3DPose(
            head = Vec3(0.04f, chestY + 0.24f, 0f),
            neck = Vec3(0f, chestY + 0.10f, 0f),
            chest = Vec3(0f, chestY, 0f),
            pelvis = Vec3(0f, pelvisY, 0f),
            shoulderL = Vec3(-0.22f, chestY + 0.04f, 0f),
            shoulderR = Vec3(0.22f, chestY + 0.04f, 0f),
            elbowL = Vec3(-0.52f, chestY + 0.03f + armLift, 0.02f),
            elbowR = Vec3(0.52f, chestY + 0.03f + armLift, 0.02f),
            wristL = Vec3(-0.82f, chestY + 0.02f + armLift, 0.04f),
            wristR = Vec3(0.82f, chestY + 0.02f + armLift, 0.04f),
            hipL = Vec3(-0.14f, pelvisY, 0f),
            hipR = Vec3(0.14f, pelvisY, 0f),
            kneeL = Vec3(-0.36f, 0.48f - sink * 0.05f, 0.02f),
            kneeR = Vec3(0.48f + sink * 0.06f, 0.50f - sink * 0.06f, 0.08f),
            ankleL = Vec3(-0.66f, 0.06f, 0f),
            ankleR = Vec3(0.56f, 0.06f, 0.06f)
        )
    }

    private fun chairBreathPose(phase: Float): Exercise3DPose {
        val sink = 0.55f + smoothWave(phase) * 0.45f
        val pelvisY = 0.92f - sink * 0.30f
        val pelvisZ = -sink * 0.24f
        val chestY = pelvisY + 0.42f
        val chestZ = pelvisZ + sink * 0.18f
        return Exercise3DPose(
            head = Vec3(0f, chestY + 0.23f, chestZ + 0.07f),
            neck = Vec3(0f, chestY + 0.09f, chestZ + 0.03f),
            chest = Vec3(0f, chestY, chestZ),
            pelvis = Vec3(0f, pelvisY, pelvisZ),
            shoulderL = Vec3(-0.19f, chestY + 0.04f, chestZ),
            shoulderR = Vec3(0.19f, chestY + 0.04f, chestZ),
            elbowL = Vec3(-0.22f, chestY + 0.28f, chestZ + 0.16f),
            elbowR = Vec3(0.22f, chestY + 0.28f, chestZ + 0.16f),
            wristL = Vec3(-0.20f, chestY + 0.52f, chestZ + 0.32f),
            wristR = Vec3(0.20f, chestY + 0.52f, chestZ + 0.32f),
            hipL = Vec3(-0.12f, pelvisY, pelvisZ),
            hipR = Vec3(0.12f, pelvisY, pelvisZ),
            kneeL = Vec3(-0.12f, 0.48f, 0.06f + sink * 0.18f),
            kneeR = Vec3(0.12f, 0.48f, 0.06f + sink * 0.18f),
            ankleL = Vec3(-0.10f, 0.06f, 0.02f),
            ankleR = Vec3(0.10f, 0.06f, 0.02f)
        )
    }

    val exercises: List<Exercise3DSpec> = listOf(
        Exercise3DSpec(
            id = "pushups",
            name = "Controlled Push-Up",
            category = "Strength",
            targetMuscles = listOf("Chest", "Triceps", "Front Shoulders", "Core"),
            activeSegmentKeys = setOf("arms", "chest", "core"),
            difficulty = "Beginner–Hero",
            tempoLabel = "2s Lower • 1s Press",
            defaultYawDeg = 38f,
            defaultPitchDeg = 18f,
            breathCue = "Inhale smoothly as you lower; exhale steadily as you press back up.",
            easierModification = "Place hands on a wall or sturdy table to reduce load while keeping a straight torso.",
            formCues = listOf(
                "Keep a clean straight line from head through ribs, hips, and heels.",
                "Track elbows roughly 45° back from ribs rather than flaring wide.",
                "Press the floor away smoothly without letting hips sag."
            ),
            poseAt = ::pushUpPose
        ),
        Exercise3DSpec(
            id = "squats",
            name = "Bodyweight Squat",
            category = "Strength",
            targetMuscles = listOf("Quads", "Glutes", "Core", "Hips"),
            activeSegmentKeys = setOf("legs", "glutes", "core"),
            difficulty = "All Levels",
            tempoLabel = "3s Descend • 1s Rise",
            defaultYawDeg = 34f,
            defaultPitchDeg = 14f,
            breathCue = "Inhale as hips sit back and down; exhale tall as you stand up.",
            easierModification = "Tap your hips lightly to a sturdy chair and keep depth comfortable.",
            formCues = listOf(
                "Keep whole foot grounded—weight balanced across heel and forefoot.",
                "Track knees gently in line with your middle toes.",
                "Reach arms forward to keep chest upright and balanced."
            ),
            poseAt = ::squatPose
        ),
        Exercise3DSpec(
            id = "plank",
            name = "Forearm Plank Hold",
            category = "Core",
            targetMuscles = listOf("Deep Core", "Obliques", "Shoulders", "Glutes"),
            activeSegmentKeys = setOf("core", "chest"),
            difficulty = "Beginner–Steady",
            tempoLabel = "Isometric • Slow Nasal Breath",
            defaultYawDeg = 46f,
            defaultPitchDeg = 16f,
            breathCue = "Breathe calmly through your nose—never hold your breath during planks.",
            easierModification = "Rest knees softly on a padded mat while keeping torso braced straight.",
            formCues = listOf(
                "Stack elbows directly beneath shoulders with forearms parallel.",
                "Gently tuck ribs toward hips and squeeze glutes lightly.",
                "Look down between forearms to keep your neck long and neutral."
            ),
            poseAt = ::plankPose
        ),
        Exercise3DSpec(
            id = "lunges",
            name = "Alternating Reverse Lunge",
            category = "Agility",
            targetMuscles = listOf("Glutes", "Quads", "Balance", "Hip Stabilizers"),
            activeSegmentKeys = setOf("legs", "glutes"),
            difficulty = "Beginner–Hero",
            tempoLabel = "2s Step Back • 1s Drive Up",
            defaultYawDeg = 52f,
            defaultPitchDeg = 14f,
            breathCue = "Inhale stepping smoothly back; exhale driving through your front foot.",
            easierModification = "Hold lightly onto a wall or chair back and take a shorter step.",
            formCues = listOf(
                "Step straight back on train-tracks rather than a tightrope for stability.",
                "Keep torso tall with front shin roughly vertical.",
                "Lower back knee smoothly toward the mat without slamming."
            ),
            poseAt = ::lungePose
        ),
        Exercise3DSpec(
            id = "mountain_climbers",
            name = "Controlled Mountain Climbers",
            category = "Cardio & Core",
            targetMuscles = listOf("Core", "Hip Flexors", "Shoulders", "Cardio"),
            activeSegmentKeys = setOf("core", "legs", "arms"),
            difficulty = "Steady–Hero",
            tempoLabel = "Crisp Alternating Rhythm",
            defaultYawDeg = 44f,
            defaultPitchDeg = 18f,
            breathCue = "Keep rhythmic steady exhales as each knee drives forward.",
            easierModification = "Place hands on a sturdy bench or table and march knees slowly.",
            formCues = listOf(
                "Keep shoulders stacked steadily over wrists without bouncing hips high.",
                "Drive one knee cleanly toward your chest under core control.",
                "Move smoothly before adding speed."
            ),
            poseAt = ::mountainClimberPose
        ),
        Exercise3DSpec(
            id = "star_step",
            name = "Low-Impact Star Step",
            category = "Cardio",
            targetMuscles = listOf("Shoulders", "Outer Hips", "Heart & Lungs"),
            activeSegmentKeys = setOf("arms", "legs"),
            difficulty = "All Levels • Zero Jump",
            tempoLabel = "Fluid Aerobic Cadence",
            defaultYawDeg = 16f,
            defaultPitchDeg = 10f,
            breathCue = "Inhale sweeping arms overhead; exhale returning to center.",
            easierModification = "Step one foot out at a time with hands rising only to shoulder height.",
            formCues = listOf(
                "Soft knees and light quiet feet protect ankles and joints.",
                "Sweep arms smoothly without shrugging shoulders into ears.",
                "Keep a comfortable conversational breathing rhythm."
            ),
            poseAt = ::starStepPose
        ),
        Exercise3DSpec(
            id = "glute_bridge",
            name = "Supine Glute Bridge",
            category = "Recovery & Core",
            targetMuscles = listOf("Glutes", "Hamstrings", "Lower Back Support"),
            activeSegmentKeys = setOf("glutes", "core", "legs"),
            difficulty = "All Levels",
            tempoLabel = "2s Lift • 1s Pause • 2s Lower",
            defaultYawDeg = 55f,
            defaultPitchDeg = 18f,
            breathCue = "Exhale as you press heels and lift hips; inhale lowering vertebra by vertebra.",
            easierModification = "Lift hips half-way with a relaxed neck and cushion under your head.",
            formCues = listOf(
                "Keep ribs soft and avoid hyper-arching your lower back at the top.",
                "Press evenly through both heels with knees hip-width apart.",
                "Pause for one full beat squeezing glutes at the top."
            ),
            poseAt = ::gluteBridgePose
        ),
        Exercise3DSpec(
            id = "yoga_cobra_dog",
            name = "Downward Dog to Cobra Flow",
            category = "Yoga & Mobility",
            targetMuscles = listOf("Spine", "Hamstrings", "Shoulders", "Chest"),
            activeSegmentKeys = setOf("back", "arms", "legs"),
            difficulty = "All Levels",
            tempoLabel = "Slow Breath-Led Wave",
            defaultYawDeg = 60f,
            defaultPitchDeg = 16f,
            breathCue = "Exhale lifting hips into Downward Dog; inhale rippling smoothly into Cobra.",
            easierModification = "Keep knees softly bent in Downward Dog and rest forearms in Sphinx pose.",
            formCues = listOf(
                "Spread fingers wide and press evenly through palms.",
                "Lengthen spine toward the ceiling in Downward Dog—heels do not need to touch.",
                "Keep shoulders relaxed away from ears in gentle Cobra."
            ),
            poseAt = ::yogaCobraDogPose
        ),
        Exercise3DSpec(
            id = "tree_balance",
            name = "Tree Pose Standing Balance",
            category = "Yoga & Balance",
            targetMuscles = listOf("Ankles", "Core Poise", "Outer Hips", "Focus"),
            activeSegmentKeys = setOf("legs", "core", "arms"),
            difficulty = "All Levels",
            tempoLabel = "Calm Hold • Gentle Breath",
            defaultYawDeg = 18f,
            defaultPitchDeg = 10f,
            breathCue = "Slow 4-second inhales and 6-second exhales anchor your balance.",
            easierModification = "Rest toes lightly on the floor in Kickstand Tree with a wall nearby.",
            formCues = listOf(
                "Place lifted foot against ankle or inner calf—never press sideways into the knee joint.",
                "Fix your gaze gently on one calm spot ahead.",
                "Grow tall through the crown of your head as arms float overhead."
            ),
            poseAt = ::treeBalancePose
        ),
        Exercise3DSpec(
            id = "high_knees",
            name = "Athletic High-Knee March",
            category = "Agility & Endurance",
            targetMuscles = listOf("Hip Flexors", "Core", "Calves", "Coordination"),
            activeSegmentKeys = setOf("legs", "core", "arms"),
            difficulty = "Beginner–Hero",
            tempoLabel = "Crisp Opposite Arm-Leg Drive",
            defaultYawDeg = 32f,
            defaultPitchDeg = 12f,
            breathCue = "Rhythmic nasal/mouth cadence matching each crisp knee lift.",
            easierModification = "March smoothly with zero impact, lifting knees to comfortable waist height.",
            formCues = listOf(
                "Stay tall—avoid leaning backward as your knee lifts.",
                "Swing opposite arm smoothly cheek-to-hip for athletic coordination.",
                "Land lightly under your hips rather than pounding heels."
            ),
            poseAt = ::highKneesPose
        ),
        Exercise3DSpec(
            id = "pike_pushups",
            name = "Pike-Ups (Pike Push-Ups)",
            category = "Shoulders & Strength",
            targetMuscles = listOf("Shoulders", "Upper Chest", "Triceps", "Core"),
            activeSegmentKeys = setOf("arms", "chest", "core"),
            difficulty = "Steady–Hero",
            tempoLabel = "2s Lower • 1s Press Up",
            defaultYawDeg = 50f,
            defaultPitchDeg = 18f,
            breathCue = "Inhale lowering crown of head smoothly forward; exhale pressing straight up.",
            easierModification = "Bend knees slightly or elevate hands on a sturdy low step to reduce shoulder load.",
            formCues = listOf(
                "Hinge hips high into a crisp inverted V shape.",
                "Lower your head forward in front of your hands to form a tripod, not straight between wrists.",
                "Drive firmly through palms and lock shoulders tall at the top."
            ),
            poseAt = { phase ->
                val down = smoothWave(phase)
                val hipY = 1.06f - down * 0.08f
                val chestY = 0.64f - down * 0.26f
                val headY = 0.44f - down * 0.24f
                val elbowOut = 0.24f + down * 0.14f
                Exercise3DPose(
                    head = Vec3(0f, headY, 0.58f + down * 0.08f),
                    neck = Vec3(0f, chestY - 0.04f, 0.44f),
                    chest = Vec3(0f, chestY, 0.30f),
                    pelvis = Vec3(0f, hipY, -0.08f),
                    shoulderL = Vec3(-0.20f, chestY, 0.32f),
                    shoulderR = Vec3(0.20f, chestY, 0.32f),
                    elbowL = Vec3(-elbowOut, 0.34f - down * 0.08f, 0.36f - down * 0.06f),
                    elbowR = Vec3(elbowOut, 0.34f - down * 0.08f, 0.36f - down * 0.06f),
                    wristL = Vec3(-0.24f, 0.04f, 0.44f),
                    wristR = Vec3(0.24f, 0.04f, 0.44f),
                    hipL = Vec3(-0.12f, hipY, -0.08f),
                    hipR = Vec3(0.12f, hipY, -0.08f),
                    kneeL = Vec3(-0.13f, 0.56f, -0.36f),
                    kneeR = Vec3(0.13f, 0.56f, -0.36f),
                    ankleL = Vec3(-0.13f, 0.06f, -0.58f),
                    ankleR = Vec3(0.13f, 0.06f, -0.58f)
                )
            }
        ),
        Exercise3DSpec(
            id = "dips",
            name = "Bench / Parallel Bar Dips",
            category = "Arms & Chest",
            targetMuscles = listOf("Triceps", "Lower Chest", "Front Delts"),
            activeSegmentKeys = setOf("arms", "chest"),
            difficulty = "Beginner–Hero",
            tempoLabel = "2s Dip • 1s Lockout",
            defaultYawDeg = 48f,
            defaultPitchDeg = 16f,
            breathCue = "Inhale bending elbows back smoothly; exhale pressing tall through palms.",
            easierModification = "Keep knees bent with feet flat close to the bench for lighter bodyweight support.",
            formCues = listOf(
                "Keep shoulders pressed down away from your ears.",
                "Track elbows straight back rather than flaring wide.",
                "Stop at a comfortable 90° elbow bend before driving up."
            ),
            poseAt = { phase ->
                val down = smoothWave(phase)
                val hipY = 0.62f - down * 0.24f
                val chestY = hipY + 0.34f
                Exercise3DPose(
                    head = Vec3(0f, chestY + 0.22f, 0.06f),
                    neck = Vec3(0f, chestY + 0.08f, 0.03f),
                    chest = Vec3(0f, chestY, 0.0f),
                    pelvis = Vec3(0f, hipY, 0.06f),
                    shoulderL = Vec3(-0.20f, chestY, -0.02f),
                    shoulderR = Vec3(0.20f, chestY, -0.02f),
                    elbowL = Vec3(-0.24f, chestY - 0.14f + down * 0.10f, -0.22f - down * 0.10f),
                    elbowR = Vec3(0.24f, chestY - 0.14f + down * 0.10f, -0.22f - down * 0.10f),
                    wristL = Vec3(-0.24f, 0.56f, -0.22f),
                    wristR = Vec3(0.24f, 0.56f, -0.22f),
                    hipL = Vec3(-0.12f, hipY, 0.06f),
                    hipR = Vec3(0.12f, hipY, 0.06f),
                    kneeL = Vec3(-0.13f, 0.34f - down * 0.06f, 0.44f),
                    kneeR = Vec3(0.13f, 0.34f - down * 0.06f, 0.44f),
                    ankleL = Vec3(-0.13f, 0.06f, 0.72f),
                    ankleR = Vec3(0.13f, 0.06f, 0.72f)
                )
            }
        ),
        Exercise3DSpec(
            id = "burpees",
            name = "Athletic Full-Extension Burpees",
            category = "Full-Body Conditioning",
            targetMuscles = listOf("Full Body", "Cardio", "Core", "Legs"),
            activeSegmentKeys = setOf("legs", "core", "arms", "chest"),
            difficulty = "Steady–Hero",
            tempoLabel = "Step/Snap Plank • Tall Reach",
            defaultYawDeg = 46f,
            defaultPitchDeg = 16f,
            breathCue = "Exhale driving upright to tall reach; inhale dropping smoothly into plank.",
            easierModification = "Step back one foot at a time into plank and rise onto toes without jumping.",
            formCues = listOf(
                "Brace your core firmly when landing in high plank so hips never sag.",
                "Bring feet flat near hands before driving upright through heels.",
                "Reach hands cleanly overhead with soft knee landings."
            ),
            poseAt = { phase ->
                val toPlank = smoothWave(phase)
                val standing = Exercise3DPose(
                    head = Vec3(0f, 1.72f, 0f),
                    neck = Vec3(0f, 1.54f, 0f),
                    chest = Vec3(0f, 1.40f, 0f),
                    pelvis = Vec3(0f, 0.96f, 0f),
                    shoulderL = Vec3(-0.20f, 1.44f, 0f),
                    shoulderR = Vec3(0.20f, 1.44f, 0f),
                    elbowL = Vec3(-0.22f, 1.72f, 0.04f),
                    elbowR = Vec3(0.22f, 1.72f, 0.04f),
                    wristL = Vec3(-0.18f, 1.98f, 0.06f),
                    wristR = Vec3(0.18f, 1.98f, 0.06f),
                    hipL = Vec3(-0.12f, 0.96f, 0f),
                    hipR = Vec3(0.12f, 0.96f, 0f),
                    kneeL = Vec3(-0.13f, 0.50f, 0.04f),
                    kneeR = Vec3(0.13f, 0.50f, 0.04f),
                    ankleL = Vec3(-0.13f, 0.06f, 0f),
                    ankleR = Vec3(0.13f, 0.06f, 0f)
                )
                val plank = pushUpPose(0f)
                Exercise3DPose(
                    head = lerpVec3(standing.head, plank.head, toPlank),
                    neck = lerpVec3(standing.neck, plank.neck, toPlank),
                    chest = lerpVec3(standing.chest, plank.chest, toPlank),
                    pelvis = lerpVec3(standing.pelvis, plank.pelvis, toPlank),
                    shoulderL = lerpVec3(standing.shoulderL, plank.shoulderL, toPlank),
                    shoulderR = lerpVec3(standing.shoulderR, plank.shoulderR, toPlank),
                    elbowL = lerpVec3(standing.elbowL, plank.elbowL, toPlank),
                    elbowR = lerpVec3(standing.elbowR, plank.elbowR, toPlank),
                    wristL = lerpVec3(standing.wristL, plank.wristL, toPlank),
                    wristR = lerpVec3(standing.wristR, plank.wristR, toPlank),
                    hipL = lerpVec3(standing.hipL, plank.hipL, toPlank),
                    hipR = lerpVec3(standing.hipR, plank.hipR, toPlank),
                    kneeL = lerpVec3(standing.kneeL, plank.kneeL, toPlank),
                    kneeR = lerpVec3(standing.kneeR, plank.kneeR, toPlank),
                    ankleL = lerpVec3(standing.ankleL, plank.ankleL, toPlank),
                    ankleR = lerpVec3(standing.ankleR, plank.ankleR, toPlank)
                )
            }
        ),
        Exercise3DSpec(
            id = "pullups_rows",
            name = "Pull-Ups & Inverted Rows",
            category = "Back & Arms",
            targetMuscles = listOf("Lats", "Upper Back", "Biceps", "Grip"),
            activeSegmentKeys = setOf("back", "arms", "core"),
            difficulty = "Steady–Hero",
            tempoLabel = "1s Pull • 1s Hold • 2s Lower",
            defaultYawDeg = 24f,
            defaultPitchDeg = 8f,
            breathCue = "Exhale driving elbows down toward ribs; inhale lowering under full control.",
            easierModification = "Use inverted table/bar rows or resistance band assistance with feet planted.",
            formCues = listOf(
                "Start every rep by pulling shoulder blades down and back.",
                "Lead with your chest toward the bar instead of craning your chin.",
                "Keep core braced and legs steady without swinging."
            ),
            poseAt = { phase ->
                val pull = smoothWave(phase)
                val rise = pull * 0.42f
                val chestY = 1.18f + rise
                val pelvisY = 0.76f + rise
                Exercise3DPose(
                    head = Vec3(0f, chestY + 0.24f, 0.04f),
                    neck = Vec3(0f, chestY + 0.10f, 0.02f),
                    chest = Vec3(0f, chestY, 0f),
                    pelvis = Vec3(0f, pelvisY, 0f),
                    shoulderL = Vec3(-0.21f, chestY + 0.04f, 0f),
                    shoulderR = Vec3(0.21f, chestY + 0.04f, 0f),
                    elbowL = Vec3(-0.32f - pull * 0.06f, 1.56f - pull * 0.24f, 0.06f),
                    elbowR = Vec3(0.32f + pull * 0.06f, 1.56f - pull * 0.24f, 0.06f),
                    wristL = Vec3(-0.28f, 1.88f, 0.04f),
                    wristR = Vec3(0.28f, 1.88f, 0.04f),
                    hipL = Vec3(-0.12f, pelvisY, 0f),
                    hipR = Vec3(0.12f, pelvisY, 0f),
                    kneeL = Vec3(-0.12f, pelvisY - 0.36f, 0.06f),
                    kneeR = Vec3(0.12f, pelvisY - 0.36f, 0.06f),
                    ankleL = Vec3(-0.12f, pelvisY - 0.66f, -0.06f),
                    ankleR = Vec3(0.12f, pelvisY - 0.66f, -0.06f)
                )
            }
        ),
        Exercise3DSpec(
            id = "core_vups",
            name = "Explosive Core V-Ups",
            category = "Core & Explosive",
            targetMuscles = listOf("Abs", "Hip Flexors", "Lower Core"),
            activeSegmentKeys = setOf("core", "legs", "arms"),
            difficulty = "Steady–Hero",
            tempoLabel = "1s Fold • 2s Controlled Lower",
            defaultYawDeg = 58f,
            defaultPitchDeg = 18f,
            breathCue = "Exhale crisply as hands reach toward ankles; inhale extending long without arching.",
            easierModification = "Tuck knees cleanly toward chest (tuck-ups) with lower back glued to the mat.",
            formCues = listOf(
                "Press lower back gently toward the mat before lifting.",
                "Lift torso and straight legs together in a smooth V shape.",
                "Lower slowly with control rather than dropping feet to the floor."
            ),
            poseAt = { phase ->
                val fold = smoothWave(phase)
                val chestY = 0.16f + fold * 0.50f
                val chestZ = -0.42f + fold * 0.28f
                val footY = 0.14f + fold * 0.72f
                val footZ = 0.88f - fold * 0.56f
                Exercise3DPose(
                    head = Vec3(0f, chestY + 0.16f, chestZ - 0.14f + fold * 0.08f),
                    neck = Vec3(0f, chestY + 0.06f, chestZ - 0.06f),
                    chest = Vec3(0f, chestY, chestZ),
                    pelvis = Vec3(0f, 0.12f, 0f),
                    shoulderL = Vec3(-0.19f, chestY, chestZ),
                    shoulderR = Vec3(0.19f, chestY, chestZ),
                    elbowL = Vec3(-0.18f, chestY + 0.12f + fold * 0.14f, chestZ - 0.14f + fold * 0.34f),
                    elbowR = Vec3(0.18f, chestY + 0.12f + fold * 0.14f, chestZ - 0.14f + fold * 0.34f),
                    wristL = Vec3(-0.14f, footY - 0.04f, lerpVec3(Vec3(0f, 0f, -0.78f), Vec3(0f, 0f, footZ - 0.06f), fold).z),
                    wristR = Vec3(0.14f, footY - 0.04f, lerpVec3(Vec3(0f, 0f, -0.78f), Vec3(0f, 0f, footZ - 0.06f), fold).z),
                    hipL = Vec3(-0.12f, 0.12f, 0f),
                    hipR = Vec3(0.12f, 0.12f, 0f),
                    kneeL = Vec3(-0.12f, 0.13f + fold * 0.36f, 0.44f - fold * 0.26f),
                    kneeR = Vec3(0.12f, 0.13f + fold * 0.36f, 0.44f - fold * 0.26f),
                    ankleL = Vec3(-0.12f, footY, footZ),
                    ankleR = Vec3(0.12f, footY, footZ)
                )
            }
        ),
        // =========================================================================
        // 5 DEDICATED YOGA POSE 3D MODELS (16–20)
        // =========================================================================
        Exercise3DSpec(
            id = "warrior_two_yoga",
            name = "Warrior II Stance Flow",
            category = "Yoga & Strength",
            targetMuscles = listOf("Quads", "Hips", "Shoulders", "Core Poise"),
            activeSegmentKeys = setOf("legs", "arms", "core"),
            difficulty = "All Levels",
            tempoLabel = "4s Inhale • 4s Deepen Stance",
            defaultYawDeg = 18f,
            defaultPitchDeg = 12f,
            breathCue = "Inhale lengthening fingertips wide; exhale sinking calmly into your front knee.",
            easierModification = "Shorten your stance width and rest hands on hips while building hip endurance.",
            formCues = listOf(
                "Stack front knee directly over the front ankle, never collapsing inward.",
                "Keep shoulders stacked effortlessly over hips with soft relaxed jaw.",
                "Gaze steadily over your extended front fingertips."
            ),
            poseAt = ::warriorTwoPose
        ),
        Exercise3DSpec(
            id = "downward_dog_yoga",
            name = "Downward-Facing Dog Hold",
            category = "Yoga & Mobility",
            targetMuscles = listOf("Hamstrings", "Calves", "Spine", "Shoulders"),
            activeSegmentKeys = setOf("back", "legs", "arms"),
            difficulty = "All Levels",
            tempoLabel = "Isometric Breath Wave • 5 Breaths",
            defaultYawDeg = 62f,
            defaultPitchDeg = 15f,
            breathCue = "Inhale lifting sit-bones high; exhale softening heels gently toward the floor.",
            easierModification = "Bend knees generously so your spine stays long and comfortable.",
            formCues = listOf(
                "Press evenly through index-finger knuckles and thumb pads.",
                "Create one clean diagonal line from wrists through shoulders to hips.",
                "Relax your head between upper arms with ears aligned to biceps."
            ),
            poseAt = ::downwardDogBasePose
        ),
        Exercise3DSpec(
            id = "tree_balance_yoga",
            name = "Lotus Tree Balance Hold",
            category = "Yoga & Balance",
            targetMuscles = listOf("Ankle Stability", "Core", "Outer Hips", "Focus"),
            activeSegmentKeys = setOf("legs", "core", "arms"),
            difficulty = "All Levels",
            tempoLabel = "Calm Hold • 4-6 Breath",
            defaultYawDeg = 12f,
            defaultPitchDeg = 10f,
            breathCue = "Inhale growing tall through your crown; exhale grounding into your standing foot.",
            easierModification = "Keep lifted toes lightly touching the mat near your ankle for gentle balance.",
            formCues = listOf(
                "Keep hips level and open the bent knee comfortably to the side.",
                "Press foot gently against calf or ankle—avoid pressing on the knee joint.",
                "Float arms upward into a calm lotus silhouette."
            ),
            poseAt = ::treeBalancePose
        ),
        Exercise3DSpec(
            id = "cobra_stretch_yoga",
            name = "Bhujangasana Cobra Stretch",
            category = "Yoga & Recovery",
            targetMuscles = listOf("Upper Back", "Chest Opener", "Core Stretch"),
            activeSegmentKeys = setOf("back", "chest", "arms"),
            difficulty = "All Levels",
            tempoLabel = "3s Lift • 2s Breath Hold • 3s Lower",
            defaultYawDeg = 58f,
            defaultPitchDeg = 16f,
            breathCue = "Inhale peeling chest forward and upward; exhale melting ribs gently down.",
            easierModification = "Slide elbows under shoulders into Sphinx Pose for a milder lower-back curve.",
            formCues = listOf(
                "Keep elbows softly hugged toward your ribs rather than locked stiff.",
                "Draw shoulders down and away from ears to open your collarbone.",
                "Press tops of feet lightly into the mat to support your lower spine."
            ),
            poseAt = ::cobraBasePose
        ),
        Exercise3DSpec(
            id = "chair_breath_yoga",
            name = "Utkatasana Chair Breath Pose",
            category = "Yoga & Strength",
            targetMuscles = listOf("Quads", "Glutes", "Upper Back", "Ankles"),
            activeSegmentKeys = setOf("legs", "glutes", "arms", "core"),
            difficulty = "Beginner–Steady",
            tempoLabel = "3s Sink • 3s Tall Breath Hold",
            defaultYawDeg = 42f,
            defaultPitchDeg = 14f,
            breathCue = "Exhale sitting hips back into an invisible chair; inhale lifting heart and arms tall.",
            easierModification = "Keep hands at heart center (prayer) and choose a shallower comfortable bend.",
            formCues = listOf(
                "Shift weight evenly into heels so toes can stay light and relaxed.",
                "Keep knees aligned parallel over ankles without caving inward.",
                "Draw ribs gently inward to keep the lower back neutral."
            ),
            poseAt = ::chairBreathPose
        )
    )

    val yogaPoses: List<Exercise3DSpec>
        get() = exercises.filter { it.isYogaPose }

    val fitnessExercises: List<Exercise3DSpec>
        get() = exercises.filterNot { it.isYogaPose }

    fun byId(id: String): Exercise3DSpec =
        exercises.firstOrNull { it.id == id } ?: exercises.first()

    fun recommendedForTemplate(template: AnimeWorkoutTemplate): Exercise3DSpec {
        val tag = template.focusTag.lowercase()
        val id = template.id.lowercase()
        return when {
            id.contains("jinwoo") || id.contains("pushup") || id.contains("upper") -> byId("pushups")
            id.contains("limitless") || id.contains("gojo") || id.contains("balance") -> byId("tree_balance_yoga")
            id.contains("hero_steady") || id.contains("saitama") || id.contains("squat") -> byId("squats")
            id.contains("goku") || id.contains("burpee") -> byId("burpees")
            id.contains("naruto") || id.contains("boruto") -> byId("high_knees")
            id.contains("breath") || id.contains("tanjiro") -> byId("warrior_two_yoga")
            id.contains("levi") || id.contains("scout") -> byId("pullups_rows")
            id.contains("ichigo") || id.contains("reaper") -> byId("pike_pushups")
            id.contains("luffy") || id.contains("pirate") -> byId("core_vups")
            id.contains("asta") || id.contains("antimagic") -> byId("dips")
            id.contains("natsu") || id.contains("dragon") -> byId("mountain_climbers")
            id.contains("gon") || id.contains("nen") -> byId("lunges")
            id.contains("deku") || id.contains("ofa") -> byId("squats")
            id.contains("light") || id.contains("tactician") -> byId("plank")
            id.contains("kaneki") || id.contains("ghoul") -> byId("mountain_climbers")
            id.contains("denji") || id.contains("chainsaw") -> byId("burpees")
            id.contains("senku") || id.contains("science") -> byId("chair_breath_yoga")
            id.contains("meliodas") || id.contains("wrath") -> byId("pushups")
            id.contains("dandadan") || id.contains("okarun") -> byId("high_knees")
            id.contains("mob") || id.contains("psychic") -> byId("star_step")
            tag.contains("yoga") || tag.contains("sleep") -> byId("yoga_cobra_dog")
            tag.contains("agility") || tag.contains("martial") -> byId("mountain_climbers")
            tag.contains("running") || tag.contains("cardio") -> byId("high_knees")
            else -> byId("squats")
        }
    }

    fun recommendedForSession(sessionId: String, category: String): Exercise3DSpec = when {
        sessionId.contains("bodyweight") -> byId("squats")
        sessionId.contains("core") -> byId("glute_bridge")
        sessionId.contains("balance") -> byId("tree_balance_yoga")
        sessionId.contains("mobility") || sessionId.contains("yoga") || sessionId.contains("reset") -> byId("warrior_two_yoga")
        sessionId.contains("walk") || sessionId.contains("low_impact") -> byId("star_step")
        category == "yoga" -> byId("downward_dog_yoga")
        category == "endurance" -> byId("high_knees")
        category == "recovery" -> byId("cobra_stretch_yoga")
        else -> byId("pushups")
    }
}
