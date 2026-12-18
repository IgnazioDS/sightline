package com.example.sightline.platform

import android.util.Log
import com.example.sightline.domain.BACKDROP_HALF_HEIGHT
import com.example.sightline.domain.BACKDROP_HALF_WIDTH
import com.example.sightline.domain.Level1
import com.example.sightline.domain.Triangle
import com.example.sightline.domain.Vec3
import com.example.sightline.domain.floatingPosition
import com.example.sightline.domain.lerp
import com.example.sightline.domain.pieceLocalCorners
import com.example.sightline.domain.pieceScale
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
private const val PICK_RADIUS = 0.06f
private const val BACKDROP_DEPTH = 0.02f
private const val CORNER_RADIUS = 0.02f

private val BACKDROP_COLOR = Color4(0.04f, 0.05f, 0.08f, 1f)
private val NO_GLOW = Color4(0f, 0f, 0f, 1f)

/** How a piece is drawn: dim while floating, bright when lined up, solid gold once the picture is solved. */
private enum class Look { IDLE, ALIGNED, SOLVED }

/** Entities for level 1: a dark backdrop and one flat piece per triangle of the picture. */
class LevelScene {
    private var backdrop: Entity? = null
    private val pieces = mutableListOf<Entity>()
    private val materials = mutableListOf<PhysicallyBasedMaterial>()
    private val shownLook = mutableListOf<Look?>()

    fun attach(content: SpatialViewContent) {
        // Building twice would double the piece list and index past the level's 17 entries.
        if (backdrop != null) return
        try {
            val panel = buildBackdrop()
            backdrop = panel
            content.addEntity(panel)
            Level1.pieces.forEachIndexed { index, piece ->
                val entity = buildPiece(index, piece)
                pieces.add(entity)
                shownLook.add(null)
                content.addEntity(entity)
            }
        } catch (error: Exception) {
            Log.e(TAG, "Could not build the level scene", error)
            throw IllegalStateException("Sightline scene failed to build", error)
        }
    }

    /** Moves and paints the pieces for [state]. Called once per frame. */
    fun render(state: GameState) {
        val settle = settleProgress(state.solvedAtSeconds, state.seconds)
        pieces.forEachIndexed { index, entity ->
            val floating = floatingPosition(index, state.seconds, Level1.shardStarts[index])
            val target = slotWorldPosition(Level1.plane, Level1.slots[index])
            val position = lerp(floating, target, settle)
            val scale = pieceScale(Level1.lambdas[index], settle)
            entity.components.get<TransformComponent>()?.apply {
                setPosition(position.toSdk())
                setScaleVector(Vector3(scale, scale, scale))
            }
            val aligned = state.aligned.getOrElse(index) { false }
            paintIfChanged(index, lookFor(state.phase, aligned))
        }
    }

    fun release() {
        backdrop?.destroy()
        pieces.forEach { it.destroy() }
        backdrop = null
        pieces.clear()
        materials.clear()
        shownLook.clear()
    }

    private fun buildBackdrop(): Entity {
        val material = PhysicallyBasedMaterial.create(BlendingMode.OPAQUE)
        material.setBaseColor(BACKDROP_COLOR)
        val size = Vector3(BACKDROP_HALF_WIDTH * 2f, BACKDROP_HALF_HEIGHT * 2f, BACKDROP_DEPTH)
        val mesh = MeshResource.createBox(size, CORNER_RADIUS)
        val target = ShapeResource.createBox(size)
        return Entity().apply {
            components.set(ModelComponent(mesh, material))
            // A pinch anywhere on the picture selects it, so a thin gap between pieces never misses.
            components.set(CollisionComponent(listOf(target), PhysicsMaterialResource()))
            components.set(InteractableComponent())
            components.get<TransformComponent>()?.setPosition(
                Vector3(Level1.plane.centre.x, Level1.plane.centre.y, Level1.plane.coord - BACKDROP_DEPTH)
            )
        }
    }

    private fun buildPiece(index: Int, piece: Triangle): Entity {
        val material = PhysicallyBasedMaterial.create(BlendingMode.OPAQUE)
        material.setBaseColor(lookColor(Look.IDLE))
        materials.add(material)
        val mesh: MeshResource = pieceMesh("sightline-piece-$index", pieceLocalCorners(piece))
        val pick = ShapeResource.createSphere(PICK_RADIUS)
        return Entity().apply {
            components.set(ModelComponent(mesh, material))
            components.set(CollisionComponent(listOf(pick), PhysicsMaterialResource()))
            components.set(InteractableComponent())
        }
    }

    private fun paintIfChanged(index: Int, look: Look) {
        if (shownLook[index] == look) return
        shownLook[index] = look
        paint(materials[index], look)
    }
}

private fun lookFor(phase: Phase, aligned: Boolean): Look = when {
    phase == Phase.SOLVED -> Look.SOLVED
    aligned -> Look.ALIGNED
    else -> Look.IDLE
}

private fun paint(material: PhysicallyBasedMaterial, look: Look) {
    material.setBaseColor(lookColor(look))
    material.setEmissiveColor(lookGlow(look))
}

private fun lookColor(look: Look): Color4 = when (look) {
    Look.IDLE -> Color4(0.42f, 0.52f, 0.66f, 1f)
    Look.ALIGNED -> Color4(0.85f, 0.94f, 1.00f, 1f)
    Look.SOLVED -> Color4(1.00f, 0.80f, 0.40f, 1f)
}

private fun lookGlow(look: Look): Color4 = when (look) {
    Look.IDLE -> NO_GLOW
    Look.ALIGNED -> Color4(0.35f, 0.50f, 0.65f, 1f)
    Look.SOLVED -> Color4(0.45f, 0.30f, 0.05f, 1f)
}

private fun Vec3.toSdk(): Vector3 = Vector3(x, y, z)
