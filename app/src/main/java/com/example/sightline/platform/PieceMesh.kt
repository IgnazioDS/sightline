package com.example.sightline.platform

import com.example.sightline.domain.Vec2
import com.pico.spatial.core.ecs.BoundingBox
import com.pico.spatial.core.ecs.resource.MeshIndexSizeType
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.MeshVertexAttribute
import com.pico.spatial.core.ecs.resource.MeshVertexAttributeType
import com.pico.spatial.core.ecs.resource.PrimitiveType
import com.pico.spatial.core.ecs.resource.RawMesh
import com.pico.spatial.core.ecs.resource.RawMeshDescriptorBuilder
import com.pico.spatial.core.ecs.resource.RawMeshStreamAttribute
import com.pico.spatial.core.ecs.resource.RawMeshStreamLayout
import com.pico.spatial.core.math.Vector3
import java.nio.ByteBuffer
import kotlin.math.abs

private const val CORNER_COUNT = 3
private const val FLOAT_BYTES = 4
private const val SHORT_BYTES = 2
private const val FLOATS_PER_VERTEX = 6 // position (3) then normal (3)
private const val VERTEX_STRIDE = FLOATS_PER_VERTEX * FLOAT_BYTES
private const val NORMAL_OFFSET = 3 * FLOAT_BYTES
private const val PIECE_THICKNESS = 0.01f

/**
 * A flat triangle, built from its three corners (relative to its centre, in the wall plane, counter-clockwise
 * as seen from +Z). Built with RawMesh, so the shape is our own code and no asset file is loaded.
 */
fun pieceMesh(name: String, corners: List<Vec2>): MeshResource {
    require(corners.size == CORNER_COUNT) { "A piece is a triangle" }
    val descriptor = RawMeshDescriptorBuilder().use { builder ->
        builder
            .streamLayout(RawMeshStreamLayout(bufferSlot = 0, stride = VERTEX_STRIDE))
            .streamAttribute(
                RawMeshStreamAttribute(
                    attribute = MeshVertexAttribute.POSITION,
                    valueType = MeshVertexAttributeType.FLOAT3,
                    recordByteOffset = 0,
                )
            )
            .streamAttribute(
                RawMeshStreamAttribute(
                    attribute = MeshVertexAttribute.NORMAL,
                    valueType = MeshVertexAttributeType.FLOAT3,
                    recordByteOffset = NORMAL_OFFSET,
                )
            )
            .vertexCount(CORNER_COUNT)
            .indexCount(CORNER_COUNT)
            .indexType(MeshIndexSizeType.UNSIGNED_SHORT)
            .isDynamic(false)
            .boundingBox(objectBounds(corners))
            .addSubMesh(0, CORNER_COUNT, 0, name, PrimitiveType.TRIANGLES)
            .build()
    }
    return descriptor.use { desc ->
        RawMesh.create(desc).use { rawMesh ->
            check(rawMesh.populateVertexBuffer(0) { buffer -> writeCorners(buffer, corners) }) {
                "Could not write piece vertices for $name"
            }
            check(rawMesh.populateIndicesBuffer { buffer -> writeIndices(buffer) }) {
                "Could not write piece indices for $name"
            }
            MeshResource.createWithRawMesh(rawMesh, name)
        }
    }
}

private fun objectBounds(corners: List<Vec2>): BoundingBox {
    val halfWidth = corners.maxOf { abs(it.x) }
    val halfHeight = corners.maxOf { abs(it.y) }
    return BoundingBox(
        center = Vector3.ZERO,
        halfExtent = Vector3(halfWidth, halfHeight, PIECE_THICKNESS),
    )
}

private fun writeCorners(buffer: ByteBuffer, corners: List<Vec2>): Boolean {
    corners.forEachIndexed { vertex, corner ->
        val base = vertex * VERTEX_STRIDE
        buffer.putFloat(base, corner.x)
        buffer.putFloat(base + FLOAT_BYTES, corner.y)
        buffer.putFloat(base + 2 * FLOAT_BYTES, 0f)
        buffer.putFloat(base + NORMAL_OFFSET, 0f)
        buffer.putFloat(base + NORMAL_OFFSET + FLOAT_BYTES, 0f)
        buffer.putFloat(base + NORMAL_OFFSET + 2 * FLOAT_BYTES, 1f)
    }
    return true
}

private fun writeIndices(buffer: ByteBuffer): Boolean {
    repeat(CORNER_COUNT) { index ->
        buffer.putShort(index * SHORT_BYTES, index.toShort())
    }
    return true
}
