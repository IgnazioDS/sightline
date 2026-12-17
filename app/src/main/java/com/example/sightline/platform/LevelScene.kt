package com.example.sightline.platform

import android.util.Log
import com.example.sightline.domain.Level1
import com.example.sightline.domain.Vec3
import com.example.sightline.domain.floatingPosition
import com.example.sightline.domain.lerp
import com.example.sightline.domain.settleProgress
import com.example.sightline.domain.slotWorldPosition
import com.example.sightline.game.GameState
import com.example.sightline.game.Phase
import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3

private const val TAG = "SightlineScene"
private const val SHARD_RADIUS = 0.05f
private const val GHOST_RADIUS = 0.035f
private const val ALIGNED_SCALE = 1.5f
private const val FLOATING_SCALE = 1f
private val SHARD_IDLE = Color4(0.50f, 0.83f, 1.00f, 1f)
private val SHARD_ALIGNED = Color4(1.00f, 0.95f, 0.77f, 1f)
private val SHARD_SOLVED = Color4(1.00f, 0.82f, 0.48f, 1f)
private val GHOST_COLOR = Color4(0.36f, 0.88f, 0.90f, 0.45f)

/** Entities for one level: floating shards, the faint wall figure, and the shards' wall slots. */
class LevelScene {
    private val shards = mutableListOf<Entity>()
    private val shardMaterials = mutableListOf<PhysicallyBasedMaterial>()
    private val shownAligned = mutableListOf<Boolean?>()
    private val ghosts = mutableListOf<Entity>()

    fun attach(content: SpatialViewContent) {
        try {
            val shardMesh = MeshResource.createSphere(SHARD_RADIUS)
            val ghostMesh = MeshResource.createSphere(GHOST_RADIUS)
            val shardShape = ShapeResource.createSphere(SHARD_RADIUS)
            Level1.shardStarts.indices.forEach { index ->
                val material = PhysicallyBasedMaterial.create(BlendingMode.OPAQUE)
                material.setBaseColor(SHARD_IDLE)
                val shard = Entity()
                shard.components.set(ModelComponent(shardMesh, material))
                shard.components.set(CollisionComponent(listOf(shardShape), PhysicsMaterialResource()))
                shard.components.set(InteractableComponent())
                shards.add(shard)
                shardMaterials.add(material)
                shownAligned.add(null)
                content.addEntity(shard)
            }
            Level1.slots.forEach { slot ->
                val ghostMaterial = PhysicallyBasedMaterial.create(BlendingMode.TRANSPARENT)
                ghostMaterial.setBaseColor(GHOST_COLOR)
                val ghost = Entity()
                ghost.components.set(ModelComponent(ghostMesh, ghostMaterial))
                ghost.components.get<TransformComponent>()?.setPosition(
                    slotWorldPosition(Level1.plane, slot).toSdk()
                )
                ghosts.add(ghost)
                content.addEntity(ghost)
            }
        } catch (error: Exception) {
            Log.e(TAG, "Could not build the level scene", error)
            throw IllegalStateException("Sightline scene failed to build", error)
        }
    }

    /** Moves the shards for [state]. Called once per frame. */
    fun render(state: GameState) {
        val settle = settleProgress(state.solvedAtSeconds, state.seconds)
        shards.forEachIndexed { index, shard ->
            val floating = floatingPosition(index, state.seconds, Level1.shardStarts[index])
            val target = slotWorldPosition(Level1.plane, Level1.slots[index])
            val position = if (state.phase == Phase.SOLVED) lerp(floating, target, settle) else floating
            val aligned = state.aligned.getOrElse(index) { false }
            val lit = aligned || state.phase == Phase.SOLVED
            shard.components.get<TransformComponent>()?.apply {
                setPosition(position.toSdk())
                val scale = if (lit) ALIGNED_SCALE else FLOATING_SCALE
                setScaleVector(Vector3(scale, scale, scale))
            }
            if (shownAligned[index] != lit || state.phase == Phase.SOLVED) {
                shownAligned[index] = lit
                shardMaterials[index].setBaseColor(colorFor(state.phase, lit))
            }
        }
    }

    fun release() {
        shards.forEach { it.destroy() }
        ghosts.forEach { it.destroy() }
        shards.clear()
        shardMaterials.clear()
        shownAligned.clear()
        ghosts.clear()
    }
}

private fun colorFor(phase: Phase, lit: Boolean): Color4 = when {
    phase == Phase.SOLVED -> SHARD_SOLVED
    lit -> SHARD_ALIGNED
    else -> SHARD_IDLE
}

private fun Vec3.toSdk(): Vector3 = Vector3(x, y, z)
