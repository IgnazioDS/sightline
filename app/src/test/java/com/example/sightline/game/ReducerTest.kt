package com.example.sightline.game

import com.example.sightline.domain.HeadPose
import com.example.sightline.domain.Levels
import com.example.sightline.domain.ROOM_START_EYE
import com.example.sightline.domain.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

private val FORWARD = Vec3(0f, 0f, -1f)
private val BIRD = Levels.bird

class ReducerTest {
    private val start = GameState()

    /** The headset starts at the origin facing -Z, so the calibration is the identity. */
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
    fun the_level_does_not_depend_on_where_the_tracking_origin_is() {
        // The player starts 3 m away from the tracking origin and walks to the spot, 0.8 m right and 0.2 m forward.
        val begin = Vec3(3f, 1.4f, 2f)
        val calibrated = reduce(start, GameEvent.HeadMoved(HeadPose(begin, FORWARD)))
        val spot = Vec3(begin.x + 0.8f, begin.y, begin.z - 0.2f)
        val armed = reduce(
            reduce(calibrated, GameEvent.Tick(INTRO_SECONDS + 0.1f)),
            // Tracking frame: the calibration is the identity here, so the room direction to the picture is the same.
            GameEvent.HeadMoved(HeadPose(spot, Vec3(-0.3714f, 0f, -0.9285f))),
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
    fun restart_returns_to_intro_of_the_same_level_and_keeps_the_calibration() {
        val solved = reduce(at(BIRD.spot, facingBird(BIRD.spot)), GameEvent.Select)
        val restarted = reduce(solved, GameEvent.Restart)
        assertEquals(Phase.INTRO, restarted.phase)
        assertEquals(0, restarted.levelIndex)
        assertTrue(restarted.calibration != null)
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
