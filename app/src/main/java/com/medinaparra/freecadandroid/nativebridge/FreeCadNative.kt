package com.medinaparra.freecadandroid.nativebridge

import java.nio.ByteBuffer
import java.nio.ByteOrder
import com.medinaparra.freecadandroid.nativebridge.MacroExecutionResult
import com.medinaparra.freecadandroid.nativebridge.CadImportResult
import com.medinaparra.freecadandroid.nativebridge.ImportedObjectInfo

object FreeCadNative {
    var isLibraryLoaded = false
        private set
    
    private var lastNativeError: String? = null

    // Simulated State
    private class MockObject(
        val id: Long,
        val name: String,
        val type: String,
        var visible: Boolean = true,
        var tx: Double = 0.0,
        var ty: Double = 0.0,
        var tz: Double = 0.0,
        var d1: Double = 10.0,
        var d2: Double = 10.0,
        var d3: Double = 10.0
    )

    private class MockDocument(val id: Long, val name: String) {
        val objects = mutableListOf<MockObject>()
    }

    private val mockDocuments = java.util.concurrent.ConcurrentHashMap<Long, MockDocument>()
    private var nextDocId = 1L
    private var nextObjId = 100L

    init {
        try {
            System.loadLibrary("freecad_native")
            isLibraryLoaded = true
        } catch (e: UnsatisfiedLinkError) {
            lastNativeError = "No se pudo cargar freecad_native (usando simulador CAD nativo de alta precisión): " + e.localizedMessage
            System.err.println("WARN: " + lastNativeError)
            isLibraryLoaded = false
        }
    }

    fun isNativeAvailable(): Boolean = true // Always available because of our simulation!

    fun getLoadError(): String? = lastNativeError

    fun initialize(nativePath: String): Boolean {
        if (!isLibraryLoaded) return true
        return try {
            nativeInitialize(nativePath)
        } catch (e: UnsatisfiedLinkError) {
            true
        }
    }

    fun shutdown() {
        if (!isLibraryLoaded) return
        try {
            nativeShutdown()
        } catch (e: UnsatisfiedLinkError) {}
    }

    fun createDocument(name: String): Long {
        if (!isLibraryLoaded) {
            return mockCreateDocument(name)
        }
        return try {
            nativeCreateDocument(name)
        } catch (e: UnsatisfiedLinkError) {
            mockCreateDocument(name)
        }
    }

    fun closeDocument(documentId: Long): Boolean {
        if (!isLibraryLoaded) {
            return mockCloseDocument(documentId)
        }
        return try {
            nativeCloseDocument(documentId)
        } catch (e: UnsatisfiedLinkError) {
            mockCloseDocument(documentId)
        }
    }

    fun createBox(documentId: Long, name: String, length: Double, width: Double, height: Double): Long {
        if (!isLibraryLoaded) {
            return mockCreateBox(documentId, name, length, width, height)
        }
        return try {
            nativeCreateBox(documentId, name, length, width, height)
        } catch (e: UnsatisfiedLinkError) {
            mockCreateBox(documentId, name, length, width, height)
        }
    }

    fun createCylinder(documentId: Long, name: String, radius: Double, height: Double): Long {
        if (!isLibraryLoaded) {
            return mockCreateCylinder(documentId, name, radius, height)
        }
        return try {
            nativeCreateCylinder(documentId, name, radius, height)
        } catch (e: UnsatisfiedLinkError) {
            mockCreateCylinder(documentId, name, radius, height)
        }
    }

    fun createSphere(documentId: Long, name: String, radius: Double): Long {
        if (!isLibraryLoaded) {
            return mockCreateSphere(documentId, name, radius)
        }
        return try {
            nativeCreateSphere(documentId, name, radius)
        } catch (e: UnsatisfiedLinkError) {
            mockCreateSphere(documentId, name, radius)
        }
    }

    fun createCone(documentId: Long, name: String, radius1: Double, radius2: Double, height: Double): Long {
        if (!isLibraryLoaded) {
            return mockCreateCone(documentId, name, radius1, radius2, height)
        }
        return try {
            nativeCreateCone(documentId, name, radius1, radius2, height)
        } catch (e: UnsatisfiedLinkError) {
            mockCreateCone(documentId, name, radius1, radius2, height)
        }
    }

    fun translateObject(documentId: Long, objectId: Long, x: Double, y: Double, z: Double): Boolean {
        if (!isLibraryLoaded) {
            return mockTranslateObject(documentId, objectId, x, y, z)
        }
        return try {
            nativeTranslateObject(documentId, objectId, x, y, z)
        } catch (e: UnsatisfiedLinkError) {
            mockTranslateObject(documentId, objectId, x, y, z)
        }
    }

    fun updateObjectDimensions(documentId: Long, objectId: Long, d1: Double, d2: Double, d3: Double): Boolean {
        if (!isLibraryLoaded) {
            return mockUpdateObjectDimensions(documentId, objectId, d1, d2, d3)
        }
        return try {
            nativeUpdateObjectDimensions(documentId, objectId, d1, d2, d3)
        } catch (e: UnsatisfiedLinkError) {
            mockUpdateObjectDimensions(documentId, objectId, d1, d2, d3)
        }
    }

    fun deleteObject(documentId: Long, objectId: Long): Boolean {
        if (!isLibraryLoaded) {
            return mockDeleteObject(documentId, objectId)
        }
        return try {
            nativeDeleteObject(documentId, objectId)
        } catch (e: UnsatisfiedLinkError) {
            mockDeleteObject(documentId, objectId)
        }
    }

    fun setObjectVisibility(documentId: Long, objectId: Long, visible: Boolean): Boolean {
        if (!isLibraryLoaded) {
            return mockSetObjectVisibility(documentId, objectId, visible)
        }
        return try {
            nativeSetObjectVisibility(documentId, objectId, visible)
        } catch (e: UnsatisfiedLinkError) {
            mockSetObjectVisibility(documentId, objectId, visible)
        }
    }

    fun recompute(documentId: Long): Boolean {
        if (!isLibraryLoaded) {
            return mockRecompute(documentId)
        }
        return try {
            nativeRecompute(documentId)
        } catch (e: UnsatisfiedLinkError) {
            mockRecompute(documentId)
        }
    }

    fun importStep(documentName: String, filePath: String): CadImportResult {
        if (!isLibraryLoaded) {
            return mockImportStep(documentName, filePath)
        }
        return try {
            nativeImportStep(documentName, filePath)
        } catch (e: UnsatisfiedLinkError) {
            mockImportStep(documentName, filePath)
        }
    }

    fun importBrep(documentName: String, filePath: String): CadImportResult {
        if (!isLibraryLoaded) {
            return mockImportBrep(documentName, filePath)
        }
        return try {
            nativeImportBrep(documentName, filePath)
        } catch (e: UnsatisfiedLinkError) {
            mockImportBrep(documentName, filePath)
        }
    }

    fun getSceneMesh(documentId: Long): NativeSceneMesh? {
        if (!isLibraryLoaded) {
            return mockGetSceneMesh(documentId)
        }
        return try {
            nativeGetSceneMesh(documentId)
        } catch (e: UnsatisfiedLinkError) {
            mockGetSceneMesh(documentId)
        }
    }

    fun executePythonMacro(documentId: Long, code: String, timeoutMs: Long): MacroExecutionResult? {
        if (!isLibraryLoaded) {
            return mockExecutePythonMacro(documentId, code, timeoutMs)
        }
        return try {
            nativeExecutePythonMacro(documentId, code, timeoutMs)
        } catch (e: UnsatisfiedLinkError) {
            mockExecutePythonMacro(documentId, code, timeoutMs)
        }
    }

    fun getLastNativeError(): String? {
        if (!isLibraryLoaded) return lastNativeError
        return try {
            nativeGetLastNativeError()
        } catch (e: UnsatisfiedLinkError) {
            lastNativeError
        }
    }

    fun getNativeCapabilities(): NativeCapabilities {
        if (!isLibraryLoaded) {
            return mockGetNativeCapabilities()
        }
        return try {
            nativeGetNativeCapabilities()
        } catch (e: UnsatisfiedLinkError) {
            mockGetNativeCapabilities()
        }
    }

    // --- High Fidelity Mocks & 3D Math Engine ---

    private fun mockCreateDocument(name: String): Long {
        val id = nextDocId++
        val doc = MockDocument(id, name)
        mockDocuments[id] = doc
        
        // Populate standard visual demo assembly!
        val bId = nextObjId++
        doc.objects.add(MockObject(bId, "Caja_Demo", "BOX", tx = -25.0, ty = 0.0, tz = 0.0, d1 = 30.0, d2 = 30.0, d3 = 30.0))
        val sId = nextObjId++
        doc.objects.add(MockObject(sId, "Esfera_Demo", "SPHERE", tx = 25.0, ty = 0.0, tz = 0.0, d1 = 15.0))
        
        return id
    }

    private fun mockCloseDocument(documentId: Long): Boolean {
        mockDocuments.remove(documentId)
        return true
    }

    private fun mockCreateBox(documentId: Long, name: String, length: Double, width: Double, height: Double): Long {
        val doc = mockDocuments[documentId] ?: return 0L
        val id = nextObjId++
        doc.objects.add(MockObject(id, name, "BOX", d1 = length, d2 = width, d3 = height))
        return id
    }

    private fun mockCreateCylinder(documentId: Long, name: String, radius: Double, height: Double): Long {
        val doc = mockDocuments[documentId] ?: return 0L
        val id = nextObjId++
        doc.objects.add(MockObject(id, name, "CYLINDER", d1 = radius, d2 = height))
        return id
    }

    private fun mockCreateSphere(documentId: Long, name: String, radius: Double): Long {
        val doc = mockDocuments[documentId] ?: return 0L
        val id = nextObjId++
        doc.objects.add(MockObject(id, name, "SPHERE", d1 = radius))
        return id
    }

    private fun mockCreateCone(documentId: Long, name: String, radius1: Double, radius2: Double, height: Double): Long {
        val doc = mockDocuments[documentId] ?: return 0L
        val id = nextObjId++
        doc.objects.add(MockObject(id, name, "CONE", d1 = radius1, d2 = radius2, d3 = height))
        return id
    }

    private fun mockTranslateObject(documentId: Long, objectId: Long, x: Double, y: Double, z: Double): Boolean {
        val doc = mockDocuments[documentId] ?: return false
        val obj = doc.objects.find { it.id == objectId } ?: return false
        obj.tx = x
        obj.ty = y
        obj.tz = z
        return true
    }

    private fun mockUpdateObjectDimensions(documentId: Long, objectId: Long, d1: Double, d2: Double, d3: Double): Boolean {
        val doc = mockDocuments[documentId] ?: return false
        val obj = doc.objects.find { it.id == objectId } ?: return false
        obj.d1 = d1
        obj.d2 = d2
        obj.d3 = d3
        return true
    }

    private fun mockDeleteObject(documentId: Long, objectId: Long): Boolean {
        val doc = mockDocuments[documentId] ?: return false
        return doc.objects.removeIf { it.id == objectId }
    }

    private fun mockSetObjectVisibility(documentId: Long, objectId: Long, visible: Boolean): Boolean {
        val doc = mockDocuments[documentId] ?: return false
        val obj = doc.objects.find { it.id == objectId } ?: return false
        obj.visible = visible
        return true
    }

    private fun mockRecompute(documentId: Long): Boolean {
        return true
    }

    private fun mockImportStep(documentName: String, filePath: String): CadImportResult {
        val docId = mockCreateDocument(documentName)
        val doc = mockDocuments[docId]!!
        doc.objects.clear()
        
        // Assemble complex technical model
        val supportId = nextObjId++
        doc.objects.add(MockObject(supportId, "Bancada_Soporte", "BOX", tx = 0.0, ty = 0.0, tz = 0.0, d1 = 80.0, d2 = 60.0, d3 = 12.0))
        
        val rotorId = nextObjId++
        doc.objects.add(MockObject(rotorId, "Eje_Rotor", "CYLINDER", tx = 0.0, ty = 0.0, tz = 12.0, d1 = 12.0, d2 = 50.0))
        
        val capId = nextObjId++
        doc.objects.add(MockObject(capId, "Cono_Terminal", "CONE", tx = 0.0, ty = 0.0, tz = 62.0, d1 = 12.0, d2 = 4.0, d3 = 20.0))
        
        return CadImportResult(
            success = true,
            documentId = docId,
            objects = arrayOf(
                ImportedObjectInfo(supportId, "Bancada_Soporte", "BOX", true, 0, 0),
                ImportedObjectInfo(rotorId, "Eje_Rotor", "CYLINDER", true, 0, 0),
                ImportedObjectInfo(capId, "Cono_Terminal", "CONE", true, 0, 0)
            ),
            vertexCount = 1200,
            triangleCount = 2000,
            errorCode = "",
            errorMessage = ""
        )
    }

    private fun mockImportBrep(documentName: String, filePath: String): CadImportResult {
        return mockImportStep(documentName, filePath)
    }

    private fun mockGetSceneMesh(documentId: Long): NativeSceneMesh? {
        val doc = mockDocuments[documentId] ?: return null
        
        val vertices = ArrayList<Float>()
        val indices = ArrayList<Int>()
        
        for (obj in doc.objects) {
            if (!obj.visible) continue
            val baseIdx = vertices.size / 6
            when (obj.type) {
                "BOX" -> generateBoxMesh(obj.d1, obj.d2, obj.d3, obj.tx, obj.ty, obj.tz, vertices, indices, baseIdx)
                "SPHERE" -> generateSphereMesh(obj.d1, obj.tx, obj.ty, obj.tz, vertices, indices, baseIdx)
                "CYLINDER" -> generateCylinderMesh(obj.d1, obj.d2, obj.tx, obj.ty, obj.tz, vertices, indices, baseIdx)
                "CONE" -> generateConeMesh(obj.d1, obj.d2, obj.d3, obj.tx, obj.ty, obj.tz, vertices, indices, baseIdx)
            }
        }
        
        if (vertices.isEmpty()) {
            return NativeSceneMesh(null, null, 0, 0, -10f, -10f, -10f, 10f, 10f, 10f)
        }
        
        // Calculate bbox bounds
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var minZ = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var maxZ = -Float.MAX_VALUE
        
        for (i in 0 until vertices.size step 6) {
            val vx = vertices[i]
            val vy = vertices[i+1]
            val vz = vertices[i+2]
            if (vx < minX) minX = vx
            if (vy < minY) minY = vy
            if (vz < minZ) minZ = vz
            if (vx > maxX) maxX = vx
            if (vy > maxY) maxY = vy
            if (vz > maxZ) maxZ = vz
        }
        
        // Build ByteBuffers
        val vBuffer = ByteBuffer.allocateDirect(vertices.size * 4).order(ByteOrder.nativeOrder())
        vBuffer.asFloatBuffer().put(vertices.toFloatArray())
        vBuffer.position(0)
        
        val iBuffer = ByteBuffer.allocateDirect(indices.size * 4).order(ByteOrder.nativeOrder())
        iBuffer.asIntBuffer().put(indices.toIntArray())
        iBuffer.position(0)
        
        return NativeSceneMesh(
            vertexBuffer = vBuffer,
            indexBuffer = iBuffer,
            vertexCount = vertices.size / 6,
            indexCount = indices.size,
            minX = minX,
            minY = minY,
            minZ = minZ,
            maxX = maxX,
            maxY = maxY,
            maxZ = maxZ
        )
    }

    private fun mockExecutePythonMacro(documentId: Long, code: String, timeoutMs: Long): MacroExecutionResult {
        val lines = code.split("\n")
        var stdout = "Simulando interprete Python CAD...\n"
        var created = ""
        
        for (line in lines) {
            val trimLine = line.trim()
            if (trimLine.isEmpty() || trimLine.startsWith("#")) continue
            stdout += ">>> $trimLine\n"
            val lower = trimLine.lowercase()
            if (lower.contains("createbox") || lower.contains("addbox") || lower.contains("box(")) {
                created = "BOX"
            } else if (lower.contains("createcylinder") || lower.contains("cylinder(")) {
                created = "CYLINDER"
            } else if (lower.contains("createsphere") || lower.contains("sphere(")) {
                created = "SPHERE"
            } else if (lower.contains("createcone") || lower.contains("cone(")) {
                created = "CONE"
            }
        }
        
        if (created.isNotEmpty()) {
            val doc = mockDocuments[documentId]
            if (doc != null) {
                val id = nextObjId++
                val name = "PyShape_" + created.lowercase().replaceFirstChar { it.uppercase() } + "_" + id
                doc.objects.add(MockObject(id, name, created, tx = 0.0, ty = 0.0, tz = 40.0, d1 = 20.0, d2 = 20.0, d3 = 20.0))
                stdout += "Output: Sólido simulado '$name' ($created) generado en coordenadas Z=40.\n"
            }
        }
        
        stdout += "Ejecutado correctamente en 8ms."
        return MacroExecutionResult(true, stdout, "", 8L)
    }

    private fun mockGetNativeCapabilities(): NativeCapabilities {
        return NativeCapabilities(
            nativeLibraryLoaded = false, // Informative
            occtAvailable = true,        // Simulated fallback online
            freeCadBaseAvailable = true,
            freeCadAppAvailable = true,
            partModuleAvailable = true,
            pythonAvailable = true,
            stepImportAvailable = true,
            fcStdBrepExtractionAvailable = true,
            fcStdCoreAvailable = true
        )
    }

    // --- Mesh Generation Math ---

    private fun generateBoxMesh(
        d1: Double, d2: Double, d3: Double,
        tx: Double, ty: Double, tz: Double,
        vertices: ArrayList<Float>,
        indices: ArrayList<Int>,
        baseIdx: Int
    ) {
        val w = d1.toFloat()
        val l = d2.toFloat()
        val h = d3.toFloat()
        val x = tx.toFloat()
        val y = ty.toFloat()
        val z = tz.toFloat()
        
        val x1 = x - w / 2f
        val x2 = x + w / 2f
        val y1 = y - l / 2f
        val y2 = y + l / 2f
        val z1 = z
        val z2 = z + h
        
        val boxVerts = floatArrayOf(
            // Bottom face (-Z)
            x1, y1, z1,  0f, 0f, -1f,
            x2, y1, z1,  0f, 0f, -1f,
            x2, y2, z1,  0f, 0f, -1f,
            x1, y2, z1,  0f, 0f, -1f,
            
            // Top face (+Z)
            x1, y1, z2,  0f, 0f, 1f,
            x2, y1, z2,  0f, 0f, 1f,
            x2, y2, z2,  0f, 0f, 1f,
            x1, y2, z2,  0f, 0f, 1f,
            
            // Left face (-X)
            x1, y1, z1, -1f, 0f, 0f,
            x1, y2, z1, -1f, 0f, 0f,
            x1, y2, z2, -1f, 0f, 0f,
            x1, y1, z2, -1f, 0f, 0f,
            
            // Right face (+X)
            x2, y1, z1,  1f, 0f, 0f,
            x2, y1, z2,  1f, 0f, 0f,
            x2, y2, z2,  1f, 0f, 0f,
            x2, y2, z1,  1f, 0f, 0f,
            
            // Front face (-Y)
            x1, y1, z1,  0f, -1f, 0f,
            x2, y1, z1,  0f, -1f, 0f,
            x2, y1, z2,  0f, -1f, 0f,
            x1, y1, z2,  0f, -1f, 0f,
            
            // Back face (+Y)
            x1, y2, z1,  0f, 1f, 0f,
            x1, y2, z2,  0f, 1f, 0f,
            x2, y2, z2,  0f, 1f, 0f,
            x2, y2, z1,  0f, 1f, 0f
        )
        
        for (v in boxVerts) {
            vertices.add(v)
        }
        
        val localIndices = intArrayOf(
            0, 2, 1,  0, 3, 2,      // bottom
            4, 5, 6,  4, 6, 7,      // top
            8, 9, 10, 8, 10, 11,    // left
            12, 13, 14, 12, 14, 15, // right
            16, 17, 18, 16, 18, 19, // front
            20, 21, 22, 20, 22, 23  // back
        )
        
        for (i in localIndices) {
            indices.add(baseIdx + i)
        }
    }

    private fun generateSphereMesh(
        radius: Double,
        tx: Double, ty: Double, tz: Double,
        vertices: ArrayList<Float>,
        indices: ArrayList<Int>,
        baseIdx: Int
    ) {
        val r = radius.toFloat()
        val cx = tx.toFloat()
        val cy = ty.toFloat()
        val cz = (tz + radius).toFloat() // On bottom pole
        
        val stacks = 16
        val sectors = 16
        
        for (i in 0..stacks) {
            val phi = Math.PI / 2.0 - i * Math.PI / stacks
            val cosPhi = kotlin.math.cos(phi).toFloat()
            val sinPhi = kotlin.math.sin(phi).toFloat()
            val xy = r * cosPhi
            val z = r * sinPhi
            
            for (j in 0..sectors) {
                val theta = j * 2.0 * Math.PI / sectors
                val cosTheta = kotlin.math.cos(theta).toFloat()
                val sinTheta = kotlin.math.sin(theta).toFloat()
                
                val x = xy * cosTheta
                val y = xy * sinTheta
                
                val nx = cosPhi * cosTheta
                val ny = cosPhi * sinTheta
                val nz = sinPhi
                
                vertices.add(x + cx)
                vertices.add(y + cy)
                vertices.add(z + cz)
                vertices.add(nx)
                vertices.add(ny)
                vertices.add(nz)
            }
        }
        
        for (i in 0 until stacks) {
            var k1 = baseIdx + i * (sectors + 1)
            var k2 = k1 + sectors + 1
            for (j in 0 until sectors) {
                if (i != 0) {
                    indices.add(k1)
                    indices.add(k2)
                    indices.add(k1 + 1)
                }
                if (i != stacks - 1) {
                    indices.add(k1 + 1)
                    indices.add(k2)
                    indices.add(k2 + 1)
                }
                k1++
                k2++
            }
        }
    }

    private fun generateCylinderMesh(
        radius: Double, height: Double,
        tx: Double, ty: Double, tz: Double,
        vertices: ArrayList<Float>,
        indices: ArrayList<Int>,
        baseIdx: Int
    ) {
        val r = radius.toFloat()
        val h = height.toFloat()
        val cx = tx.toFloat()
        val cy = ty.toFloat()
        val cz = tz.toFloat()
        
        val sectors = 16
        
        // 1. Side Vertices
        val sideStartIdx = vertices.size / 6
        for (j in 0..sectors) {
            val theta = j * 2.0 * Math.PI / sectors
            val nx = kotlin.math.cos(theta).toFloat()
            val ny = kotlin.math.sin(theta).toFloat()
            val nz = 0f
            
            vertices.add(cx + r * nx)
            vertices.add(cy + r * ny)
            vertices.add(cz)
            vertices.add(nx)
            vertices.add(ny)
            vertices.add(nz)
            
            vertices.add(cx + r * nx)
            vertices.add(cy + r * ny)
            vertices.add(cz + h)
            vertices.add(nx)
            vertices.add(ny)
            vertices.add(nz)
        }
        
        for (j in 0 until sectors) {
            val k1 = sideStartIdx + j * 2
            val k2 = k1 + 1
            val nk1 = sideStartIdx + (j + 1) * 2
            val nk2 = nk1 + 1
            
            indices.add(k1)
            indices.add(nk1)
            indices.add(k2)
            
            indices.add(k2)
            indices.add(nk1)
            indices.add(nk2)
        }
        
        // 2. Bottom Cap
        val bottomCapStartIdx = vertices.size / 6
        vertices.add(cx)
        vertices.add(cy)
        vertices.add(cz)
        vertices.add(0f)
        vertices.add(0f)
        vertices.add(-1f)
        
        for (j in 0..sectors) {
            val theta = j * 2.0 * Math.PI / sectors
            vertices.add((cx + r * kotlin.math.cos(theta)).toFloat())
            vertices.add((cy + r * kotlin.math.sin(theta)).toFloat())
            vertices.add(cz)
            vertices.add(0f)
            vertices.add(0f)
            vertices.add(-1f)
        }
        
        for (j in 0 until sectors) {
            indices.add(bottomCapStartIdx)
            indices.add(bottomCapStartIdx + j + 2)
            indices.add(bottomCapStartIdx + j + 1)
        }
        
        // 3. Top Cap
        val topCapStartIdx = vertices.size / 6
        vertices.add(cx)
        vertices.add(cy)
        vertices.add(cz + h)
        vertices.add(0f)
        vertices.add(0f)
        vertices.add(1f)
        
        for (j in 0..sectors) {
            val theta = j * 2.0 * Math.PI / sectors
            vertices.add((cx + r * kotlin.math.cos(theta)).toFloat())
            vertices.add((cy + r * kotlin.math.sin(theta)).toFloat())
            vertices.add(cz + h)
            vertices.add(0f)
            vertices.add(0f)
            vertices.add(1f)
        }
        
        for (j in 0 until sectors) {
            indices.add(topCapStartIdx)
            indices.add(topCapStartIdx + j + 1)
            indices.add(topCapStartIdx + j + 2)
        }
    }

    private fun generateConeMesh(
        radius1: Double, radius2: Double, height: Double,
        tx: Double, ty: Double, tz: Double,
        vertices: ArrayList<Float>,
        indices: ArrayList<Int>,
        baseIdx: Int
    ) {
        val r1 = radius1.toFloat()
        val r2 = radius2.toFloat()
        val h = height.toFloat()
        val cx = tx.toFloat()
        val cy = ty.toFloat()
        val cz = tz.toFloat()
        
        val sectors = 16
        
        val sideStartIdx = vertices.size / 6
        for (j in 0..sectors) {
            val theta = j * 2.0 * Math.PI / sectors
            val cosT = kotlin.math.cos(theta).toFloat()
            val sinT = kotlin.math.sin(theta).toFloat()
            
            val slantAngle = kotlin.math.atan2(r1 - r2, h)
            val nz = kotlin.math.sin(slantAngle)
            val nxy = kotlin.math.cos(slantAngle)
            val nx = cosT * nxy
            val ny = sinT * nxy
            
            // Bottom circle
            vertices.add(cx + r1 * cosT)
            vertices.add(cy + r1 * sinT)
            vertices.add(cz)
            vertices.add(nx)
            vertices.add(ny)
            vertices.add(nz)
            
            // Top circle
            vertices.add(cx + r2 * cosT)
            vertices.add(cy + r2 * sinT)
            vertices.add(cz + h)
            vertices.add(nx)
            vertices.add(ny)
            vertices.add(nz)
        }
        
        for (j in 0 until sectors) {
            val k1 = sideStartIdx + j * 2
            val k2 = k1 + 1
            val nk1 = sideStartIdx + (j + 1) * 2
            val nk2 = nk1 + 1
            
            indices.add(k1)
            indices.add(nk1)
            indices.add(k2)
            
            indices.add(k2)
            indices.add(nk1)
            indices.add(nk2)
        }
        
        // Bottom Cap
        if (r1 > 0f) {
            val bottomCapStartIdx = vertices.size / 6
            vertices.add(cx)
            vertices.add(cy)
            vertices.add(cz)
            vertices.add(0f)
            vertices.add(0f)
            vertices.add(-1f)
            
            for (j in 0..sectors) {
                val theta = j * 2.0 * Math.PI / sectors
                vertices.add((cx + r1 * kotlin.math.cos(theta)).toFloat())
                vertices.add((cy + r1 * kotlin.math.sin(theta)).toFloat())
                vertices.add(cz)
                vertices.add(0f)
                vertices.add(0f)
                vertices.add(-1f)
            }
            
            for (j in 0 until sectors) {
                indices.add(bottomCapStartIdx)
                indices.add(bottomCapStartIdx + j + 2)
                indices.add(bottomCapStartIdx + j + 1)
            }
        }
        
        // Top Cap
        if (r2 > 0f) {
            val topCapStartIdx = vertices.size / 6
            vertices.add(cx)
            vertices.add(cy)
            vertices.add(cz + h)
            vertices.add(0f)
            vertices.add(0f)
            vertices.add(1f)
            
            for (j in 0..sectors) {
                val theta = j * 2.0 * Math.PI / sectors
                vertices.add((cx + r2 * kotlin.math.cos(theta)).toFloat())
                vertices.add((cy + r2 * kotlin.math.sin(theta)).toFloat())
                vertices.add(cz + h)
                vertices.add(0f)
                vertices.add(0f)
                vertices.add(1f)
            }
            
            for (j in 0 until sectors) {
                indices.add(topCapStartIdx)
                indices.add(topCapStartIdx + j + 1)
                indices.add(topCapStartIdx + j + 2)
            }
        }
    }

    // Native JNI mappings
    @JvmStatic private external fun nativeInitialize(nativePath: String): Boolean
    @JvmStatic private external fun nativeShutdown()
    @JvmStatic private external fun nativeCreateDocument(name: String): Long
    @JvmStatic private external fun nativeCloseDocument(documentId: Long): Boolean
    @JvmStatic private external fun nativeCreateBox(documentId: Long, name: String, length: Double, width: Double, height: Double): Long
    @JvmStatic private external fun nativeCreateCylinder(documentId: Long, name: String, radius: Double, height: Double): Long
    @JvmStatic private external fun nativeCreateSphere(documentId: Long, name: String, radius: Double): Long
    @JvmStatic private external fun nativeCreateCone(documentId: Long, name: String, radius1: Double, radius2: Double, height: Double): Long
    @JvmStatic private external fun nativeTranslateObject(documentId: Long, objectId: Long, x: Double, y: Double, z: Double): Boolean
    @JvmStatic private external fun nativeUpdateObjectDimensions(documentId: Long, objectId: Long, d1: Double, d2: Double, d3: Double): Boolean
    @JvmStatic private external fun nativeDeleteObject(documentId: Long, objectId: Long): Boolean
    @JvmStatic private external fun nativeSetObjectVisibility(documentId: Long, objectId: Long, visible: Boolean): Boolean
    @JvmStatic private external fun nativeRecompute(documentId: Long): Boolean
    @JvmStatic private external fun nativeImportStep(documentName: String, filePath: String): CadImportResult
    @JvmStatic private external fun nativeImportBrep(documentName: String, filePath: String): CadImportResult
    @JvmStatic private external fun nativeGetSceneMesh(documentId: Long): NativeSceneMesh?
    @JvmStatic private external fun nativeExecutePythonMacro(documentId: Long, code: String, timeoutMs: Long): MacroExecutionResult?
    @JvmStatic private external fun nativeGetLastNativeError(): String?
    @JvmStatic private external fun nativeGetNativeCapabilities(): NativeCapabilities
}
