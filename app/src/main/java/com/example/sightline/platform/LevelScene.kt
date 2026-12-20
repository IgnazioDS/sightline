package com.example.sightline.platform

import android.util.Log
import com.example.sightline.domain.Axis
import com.example.sightline.domain.BACKDROP_HALF_HEIGHT
import com.example.sightline.domain.BACKDROP_HALF_WIDTH
import com.example.sightline.domain.Level
import com.example.sightline.domain.Triangle
import com.example.sightline.domain.Vec3
import com.example.sightline.domain.floatingPosition
import com.example.sightline.domain.lerp
import com.example.sightline.domain.lifted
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
import com.pico.spatial.core.math.Quat
import com.pico.spatial.core.math.Vector3

private const val TAG = "SightlineScene"
private const val PICK_RADIUS = 0.06f
private const val BACKDROP_DEPTH = 0.02f
private const val BACKDROP_ALPHA = 0.45f
private const val CORNER_RADIUS = 0.02f
private const val MARKER_WIDTH = 0.5f
private const val MARKER_THICKNESS = 0.02f
private const val CARD_HEIGHT = 0.85f
private const val PROGRESS_HEIGHT = 2.25f

private val BACKDROP_COLOR = Color4(0.04f, 0.05f, 0.08f, BACKDROP_ALPHA)
private val MARKER_COLOR = Color4(0.55f, 0.85f, 1.00f, 1f)
private val NO_GLOW = Color4(0f, 0f, 0f, 1f)

/** Turns a mesh's front (+Z) to face -X: the orientation of a wall on the player's right, after turning. */
private val SIDE_WALL = Quat(0f, -0.70710677f, 0f, 0.70710677f)
private val FRONT_WALL = Quat.identity()

/** How a piece is drawn: dim while floating, bright when lined up, solid gold once the picture is solved. */
private enum class Look { IDLE, ALIGNED, SOLVED }

/**
 * The 3D parts of the picture being played: a translucent backdrop, a floor marker where to stand, and one flat
 * piece per triangle. The card and progress panels belong to the view; this class only places them in front of
 * the picture.
 */
class LevelScene {
    private var content: SpatialViewContent? = null
    private var card: Entity? = null
    private var progress: Entity? = null
    private var shownLevel: Level? = null
    private var shownLift: Float? = null
    private var backdrop: Entity? = null
    private val scenery = mutableListOf<Entity>()
    private val pieces = mutableListOf<Entity>()
    private val materials = mutableListOf<PhysicallyBasedMaterial>()
    private val shownLook = mutableListOf<Look?>()

    /** Called once when the view is created. Keeps the panels so each picture can place them. */
    fun attach(content: SpatialViewContent, card: Entity?, progress: Entity?) {
        if (this.content != null) return
        this.content = content
        this.card = card?.also { content.addEntity(it) }
        this.progress = progress?.also { content.addEntity(it) }
    }

    /**
     * Builds the picture for [GameState.level] when it changes, lifts it to the player's eye, then moves and paints
     * its pieces. Once per frame. The floor marker is not lifted: it stays on the floor.
     */
    fun render(state: GameState) {
        val content = content ?: return
        val level = state.level
        if (level !== shownLevel) showLevel(content, level)
        val lift = state.pictureLift
        if (lift != shownLift) placeRig(level, lift)
        val settle = settleProgress(state.solvedAtSeconds, state.seconds)
        pieces.forEachIndexed { index, entity ->
            val floating = floatingPosition(index, state.seconds, level.shardStarts[index])
            val target = slotWorldPosition(level.plane, level.slots[index])
            val position = lerp(floating, target, settle).lifted(lift)
            val scale = pieceScale(level.lambdas[index], settle)
            entity.components.get<TransformComponent>()?.apply {
                setPosition(position.toSdk())
                setScaleVector(Vector3(scale, scale, scale))
            }
            val aligned = state.aligned.getOrElse(index) { false }
            paintIfChanged(index, lookFor(state.phase, aligned))
        }
    }

    fun release() {
        clearPicture()
        content = null
        card = null
        progress = null
    }

    private fun showLevel(content: SpatialViewContent, level: Level) {
        clearPicture()
        try {
            val board = buildBackdrop(level).also { backdrop = it }
            scenery.add(board)
            scenery.add(buildMarker(level))
            scenery.forEach { content.addEntity(it) }
            level.pieces.forEachIndexed { index, piece ->
                val entity = buildPiece(level, index, piece)
                pieces.add(entity)
                shownLook.add(null)
                content.addEntity(entity)
            }
            shownLevel = level
        } catch (error: Exception) {
            Log.e(TAG, "Could not build picture ${level.name}", error)
            throw IllegalStateException("Sightline scene failed to build", error)
        }
    }

    private fun clearPicture() {
        scenery.forEach { it.destroy() }
        pieces.forEach { it.destroy() }
        scenery.clear()
        pieces.clear()
        materials.clear()
        shownLook.clear()
        shownLevel = null
        shownLift = null
        backdrop = null
    }

    /** Places what hangs on the wall (backdrop and panels) at the player's eye height. */
    private fun placeRig(level: Level, lift: Float) {
        val centre = level.wallCentre - level.normal * BACKDROP_DEPTH
        backdrop?.components?.get<TransformComponent>()?.setPosition(centre.lifted(lift).toSdk())
        placePanel(card, level.panelPosition(CARD_HEIGHT).lifted(lift), level.plane.axis)
        placePanel(progress, level.panelPosition(PROGRESS_HEIGHT).lifted(lift), level.plane.axis)
        shownLift = lift
    }

    private fun placePanel(panel: Entity?, position: Vec3, axis: Axis) {
        panel?.components?.get<TransformComponent>()?.apply {
            setPosition(position.toSdk())
            setQuaternion(wallRotation(axis))
        }
    }

    private fun buildBackdrop(level: Level): Entity {
        // Translucent, so the room shows through the picture. The pieces themselves stay opaque.
        val material = PhysicallyBasedMaterial.create(BlendingMode.TRANSPARENT)
        material.setBaseColor(BACKDROP_COLOR)
        val size = boardSize(level.plane.axis)
        val mesh = MeshResource.createBox(size, CORNER_RADIUS)
        val target = ShapeResource.createBox(size)
        // Placed by placeRig: just behind the picture, on the side away from the viewer, at the player's eye height.
        return Entity().apply {
            components.set(ModelComponent(mesh, material))
            // A pinch anywhere on the picture selects it, so a thin gap between pieces never misses.
            components.set(CollisionComponent(listOf(target), PhysicsMaterialResource()))
            components.set(InteractableComponent())
        }
    }

    private fun buildMarker(level: Level): Entity {
        val material = PhysicallyBasedMaterial.create(BlendingMode.OPAQUE)
        material.setBaseColor(MARKER_COLOR)
        val size = Vector3(MARKER_WIDTH, MARKER_THICKNESS, MARKER_WIDTH)
        val mesh = MeshResource.createBox(size, CORNER_RADIUS)
        return Entity().apply {
            components.set(ModelComponent(mesh, material))
            components.get<TransformComponent>()?.setPosition(
                Vector3(level.spot.x, MARKER_THICKNESS / 2f, level.spot.z)
            )
        }
    }

    private fun buildPiece(level: Level, index: Int, piece: Triangle): Entity {
        val material = PhysicallyBasedMaterial.create(BlendingMode.OPAQUE)
        material.setBaseColor(lookColor(Look.IDLE))
        materials.add(material)
        val mesh: MeshResource = pieceMesh("sightline-${level.name}-$index", pieceLocalCorners(piece))
        val pick = ShapeResource.createSphere(PICK_RADIUS)
        return Entity().apply {
            components.set(ModelComponent(mesh, material))
            components.set(CollisionComponent(listOf(pick), PhysicsMaterialResource()))
            components.set(InteractableComponent())
            components.get<TransformComponent>()?.setQuaternion(wallRotation(level.plane.axis))
        }
    }

    private fun paintIfChanged(index: Int, look: Look) {
        if (shownLook[index] == look) return
        shownLook[index] = look
        paint(materials[index], look)
    }
}

private fun boardSize(axis: Axis): Vector3 = when (axis) {
    Axis.Z -> Vector3(BACKDROP_HALF_WIDTH * 2f, BACKDROP_HALF_HEIGHT * 2f, BACKDROP_DEPTH)
    Axis.X -> Vector3(BACKDROP_DEPTH, BACKDROP_HALF_HEIGHT * 2f, BACKDROP_HALF_WIDTH * 2f)
}

private fun wallRotation(axis: Axis): Quat = if (axis == Axis.X) SIDE_WALL else FRONT_WALL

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
