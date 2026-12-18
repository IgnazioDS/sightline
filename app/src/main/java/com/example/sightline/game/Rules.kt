package com.example.sightline.game

import com.example.sightline.domain.Level
import com.example.sightline.domain.Vec3
import com.example.sightline.domain.alignmentError
import com.example.sightline.domain.driftOffset
import com.example.sightline.domain.isAligned

/** Per-shard alignment for an eye position at a given time. Shards include their drift. */
fun alignedFlags(level: Level, eye: Vec3, seconds: Float): List<Boolean> =
    level.shardStarts.mapIndexed { index, start ->
        val shard = start + driftOffset(index, seconds)
        isAligned(alignmentError(eye, shard, level.plane, level.slots[index]))
    }

fun allAligned(flags: List<Boolean>): Boolean = flags.isNotEmpty() && flags.all { it }

/** Seconds the intro card stays up before the search begins. */
const val INTRO_SECONDS = 6f
