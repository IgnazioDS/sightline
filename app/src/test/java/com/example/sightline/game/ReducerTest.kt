package com.example.sightline.game

import com.example.sightline.domain.HeadPose
import com.example.sightline.domain.Levels
import com.example.sightline.domain.ROOM_START_EYE
import com.example.sightline.domain.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

private val FORWARD = Vec3(0f, 0f, -1f)
private val BIRD = Levels.bird

class ReducerTest {
    private val start = GameState()

    /** The player starts at the designed eye height facing -Z, so the picture needs no lift. */
    private fun atStart(state: GameState = start): GameState =
        reduce(state, GameEvent.HeadMoved(HeadPose(ROOM_START_EYE, FORWARD)))

    private fun afterIntro(state: GameState = atStart()): GameState =
        reduce(state, GameEvent.Tick(INTRO_SECONDS + 0.1f))

    private fun at(eye: Vec3, forward: Vec3 = FORWARD): GameState =
        reduce(afterIntro(), GameEvent.HeadMoved(HeadPose(eye, forward)))

    /** Facing from [eye] straight at the middle of [BIRD]'s picture. */
    private fun facingBird(eye: Vec3): Vec3 {
        val to = BIRD.plane.centre - eye
        val length = sqrt(to.x * to.x + to.z * to.z)
        return Vec3(to.x / length, 0f, to.z / length)
    }

    @Test
    fun new_game_starts_in_intro_on_the_first_level() {
        assertEquals(Phase.INTRO, start.phase)
        assertEquals(0, start.levelIndex)
    }

    @Test
    fun the_first_head_pose_becomes_the_start() {
        val first = atStart()
        assertEquals(ROOM_START_EYE, first.eye)
        assertTrue(first.calibration != null)
    }

    @Test
    fun a_taller_player_arms_at_the_marker_at_their_own_eye_height() {
        // Poses are in the scene frame. The emulator's eye is 1.866 m, so the picture is lifted 0.216 m to meet it.
        val lift = 0.216f
        val begin = Vec3(0f, ROOM_START_EYE.y + lift, -0.256f)
        val calibrated = reduce(start, GameEvent.HeadMoved(HeadPose(begin, FORWARD)))
        val spot = Vec3(BIRD.spot.x, BIRD.spot.y + lift, BIRD.spot.z)
        val armed = reduce(
            reduce(calibrated, GameEvent.Tick(INTRO_SECONDS + 0.1f)),
            GameEvent.HeadMoved(HeadPose(spot, facingBird(BIRD.spot))),
        )
        assertEquals(lift, armed.calibration!!.lift, 1e-4f)
        assertEquals(Phase.ARMED, armed.phase)
    }

    @Test
    fun the_first_heading_does_not_turn_the_room() {
        // Starting while facing the side wall must not rotate where the picture is: it is drawn where it is drawn.
        val sideways = Vec3(1f, 0f, 0f)
        val calibrated = reduce(start, GameEvent.HeadMoved(HeadPose(ROOM_START_EYE, sideways)))
        val armed = reduce(
            reduce(calibrated, GameEvent.Tick(INTRO_SECONDS + 0.1f)),
            GameEvent.HeadMoved(HeadPose(BIRD.spot, facingBird(BIRD.spot))),
        )
        assertEquals(Phase.ARMED, armed.phase)
    }

    @Test
    fun intro_holds_until_its_timer_runs_out() {
        val next = reduce(atStart(), GameEvent.Tick(INTRO_SECONDS - 0.5f))
        assertEquals(Phase.INTRO, next.phase)
    }

    @Test
    fun intro_moves_to_searching_when_the_timer_runs_out() {
        assertEquals(Phase.SEARCHING, afterIntro().phase)
    }

    @Test
    fun select_while_searching_is_a_no_op_that_counts_a_rejection() {
        val next = reduce(afterIntro(), GameEvent.Select)
        assertEquals(Phase.SEARCHING, next.phase)
        assertEquals(1, next.rejectedSelects)
    }

    @Test
    fun standing_at_the_spot_and_facing_the_picture_arms_the_level() {
        val armed = at(BIRD.spot, facingBird(BIRD.spot))
        assertEquals(Phase.ARMED, armed.phase)
        assertEquals(BIRD.pieces.size, armed.alignedCount)
    }

    @Test
    fun all_shards_lined_up_but_facing_away_does_not_arm() {
        val away = Vec3(-0.866f, 0f, -0.5f)
        val state = at(BIRD.spot, away)
        assertEquals(BIRD.pieces.size, state.alignedCount)
        assertEquals(false, state.facing)
        assertEquals(Phase.SEARCHING, state.phase)
    }

    @Test
    fun walking_away_disarms_the_level() {
        val armed = at(BIRD.spot, facingBird(BIRD.spot))
        val away = reduce(armed, GameEvent.HeadMoved(HeadPose(ROOM_START_EYE, FORWARD)))
        assertEquals(Phase.SEARCHING, away.phase)
    }

    @Test
    fun select_while_armed_solves_the_level() {
        val armed = at(BIRD.spot, facingBird(BIRD.spot))
        assertEquals(Phase.SOLVED, reduce(armed, GameEvent.Select).phase)
    }

    @Test
    fun solved_state_ignores_further_head_movement() {
        val solved = reduce(at(BIRD.spot, facingBird(BIRD.spot)), GameEvent.Select)
        val after = reduce(solved, GameEvent.HeadMoved(HeadPose(ROOM_START_EYE, FORWARD)))
        assertEquals(Phase.SOLVED, after.phase)
    }

    @Test
    fun restart_returns_to_intro_of_the_same_level_and_asks_for_a_new_height() {
        val solved = reduce(at(BIRD.spot, facingBird(BIRD.spot)), GameEvent.Select)
        val restarted = reduce(solved, GameEvent.Restart)
        assertEquals(Phase.INTRO, restarted.phase)
        assertEquals(0, restarted.levelIndex)
        assertTrue(restarted.remeasureHeight)
    }

    @Test
    fun restart_keeps_the_picture_where_it_is_until_the_next_head_pose() {
        // Restart arrives after the frame's pose, so dropping the lift here would snap the picture for one frame.
        val tall = reduce(start, GameEvent.HeadMoved(HeadPose(Vec3(0f, 1.866f, 0f), FORWARD)))
        val restarted = reduce(tall, GameEvent.Restart)
        assertEquals(tall.pictureLift, restarted.pictureLift, 0f)
    }

    @Test
    fun the_new_height_is_measured_once() {
        val restarted = reduce(atStart(), GameEvent.Restart)
        val measured = reduce(restarted, GameEvent.HeadMoved(HeadPose(Vec3(0f, 1.8f, 0f), FORWARD)))
        val crouched = reduce(measured, GameEvent.HeadMoved(HeadPose(Vec3(0f, 1.2f, 0f), FORWARD)))
        assertFalse(measured.remeasureHeight)
        assertEquals(0.15f, crouched.calibration!!.lift, 1e-4f)
    }

    @Test
    fun after_restart_the_next_head_pose_sets_the_new_height() {
        val restarted = reduce(atStart(), GameEvent.Restart)
        val standing = reduce(restarted, GameEvent.HeadMoved(HeadPose(Vec3(0f, 1.8f, 0f), FORWARD)))
        assertEquals(0.15f, standing.calibration!!.lift, 1e-4f)
        assertEquals(ROOM_START_EYE.y, standing.eye.y, 1e-4f)
    }

    @Test
    fun the_picture_lift_is_zero_until_the_height_is_measured() {
        assertEquals(0f, start.pictureLift, 0f)
        val tall = reduce(start, GameEvent.HeadMoved(HeadPose(Vec3(0f, 1.866f, 0f), FORWARD)))
        assertEquals(0.216f, tall.pictureLift, 1e-4f)
    }

    @Test
    fun continue_keeps_the_measured_height() {
        val solved = reduce(at(BIRD.spot, facingBird(BIRD.spot)), GameEvent.Select)
        val next = reduce(solved, GameEvent.Continue)
        assertEquals(solved.calibration, next.calibration)
    }

    @Test
    fun continue_after_the_first_level_starts_the_second() {
        val solved = reduce(at(BIRD.spot, facingBird(BIRD.spot)), GameEvent.Select)
        val next = reduce(solved, GameEvent.Continue)
        assertEquals(1, next.levelIndex)
        assertEquals(Phase.INTRO, next.phase)
    }

    @Test
    fun continue_after_the_last_level_starts_again_from_the_first() {
        val last = GameState(levelIndex = Levels.all.lastIndex, phase = Phase.SOLVED)
        assertEquals(0, reduce(last, GameEvent.Continue).levelIndex)
    }

    @Test
    fun continue_while_still_searching_does_nothing() {
        val searching = afterIntro()
        assertEquals(searching, reduce(searching, GameEvent.Continue))
    }

    @Test
    fun reduce_never_changes_the_previous_state() {
        val before = afterIntro()
        val after = reduce(before, GameEvent.HeadMoved(HeadPose(BIRD.spot, facingBird(BIRD.spot))))
        assertNotSame(before, after)
        assertEquals(Phase.SEARCHING, before.phase)
    }

    @Test
    fun full_path_from_intro_to_solved() {
        val events = listOf(
            GameEvent.HeadMoved(HeadPose(ROOM_START_EYE, FORWARD)),
            GameEvent.Tick(INTRO_SECONDS + 0.1f),
            GameEvent.HeadMoved(HeadPose(Vec3(0.2f, 1.6f, 0f), FORWARD)),
            GameEvent.HeadMoved(HeadPose(BIRD.spot, facingBird(BIRD.spot))),
            GameEvent.Tick(1f),
            GameEvent.Select,
        )
        val final = events.fold(start) { state, event -> reduce(state, event) }
        assertEquals(Phase.SOLVED, final.phase)
        assertEquals(0, final.rejectedSelects)
    }

    @Test
    fun pinching_the_solved_picture_moves_on_once_a_second_has_passed() {
        val solved = reduce(at(BIRD.spot, facingBird(BIRD.spot)), GameEvent.Select)
        val moved = reduce(reduce(solved, GameEvent.Tick(1.5f)), GameEvent.Select)
        assertEquals(1, moved.levelIndex)
        assertEquals(Phase.INTRO, moved.phase)
    }

    @Test
    fun a_pinch_right_after_solving_does_not_skip_the_picture() {
        val solved = reduce(at(BIRD.spot, facingBird(BIRD.spot)), GameEvent.Select)
        val still = reduce(solved, GameEvent.Select)
        assertEquals(0, still.levelIndex)
        assertEquals(Phase.SOLVED, still.phase)
    }

    @Test
    fun pinching_the_last_solved_picture_plays_again_from_the_first() {
        val last = GameState(levelIndex = Levels.all.lastIndex, phase = Phase.SOLVED, seconds = 5f, solvedAtSeconds = 1f)
        assertEquals(0, reduce(last, GameEvent.Select).levelIndex)
    }
}
