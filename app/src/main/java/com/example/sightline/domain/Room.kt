package com.example.sightline.domain

/** The eye the pictures are designed for, in scene metres: at the start, 1.65 m above the floor. */
val ROOM_START_EYE = Vec3(0f, 1.65f, 0f)

/** Head position and unit forward direction, in the scene frame: the frame the pictures are drawn in. */
data class HeadPose(val position: Vec3, val forward: Vec3)

/**
 * Fits the pictures to the player's eye height. Head poses already arrive in the scene frame, so floor position and
 * heading need no fitting. The picture is lifted by [lift] and the eye is lowered by the same amount, which keeps
 * every sightline unchanged: a rigid shift of the eye and the picture together preserves the illusion.
 */
data class Calibration(val lift: Float) {
    /** The eye as the designed level sees it. */
    fun toRoom(position: Vec3): Vec3 = Vec3(position.x, position.y - lift, position.z)

    companion object {
        /** Measures the lift from the first pose of a player standing at the start. */
        fun fromFirstPose(position: Vec3): Calibration = Calibration(lift = position.y - ROOM_START_EYE.y)
    }
}

/** This point raised by [lift]. Used to move the picture to the player's eye height. */
fun Vec3.lifted(lift: Float): Vec3 = Vec3(x, y + lift, z)

/**
 * False for the tracker's placeholder: it reports exactly the origin until its first real sample. A real head is
 * never exactly there, and accepting the placeholder put the eye 1.65 m too high for the whole session. Also false
 * for a position that is not a finite number.
 *
 * Height is not range-checked on purpose: any real eye height gives a lift that keeps the sightlines intact, because
 * the picture moves with the eye, while a range could lock out a headset whose scene origin is not at the floor.
 */
fun isTrackedPosition(position: Vec3): Boolean {
    val finite = position.x.isFinite() && position.y.isFinite() && position.z.isFinite()
    val placeholder = position.x == 0f && position.y == 0f && position.z == 0f
    return finite && !placeholder
}
