package com.keyguide.app.keyboard3d

import android.content.Context
import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES20
import android.util.Log
import android.view.Surface
import com.google.android.filament.Engine
import com.google.android.filament.Entity
import com.google.android.filament.EntityManager
import com.google.android.filament.IndexBuffer
import com.google.android.filament.Material
import com.google.android.filament.MaterialInstance
import com.google.android.filament.RenderableManager
import com.google.android.filament.Scene
import com.google.android.filament.Skybox
import com.google.android.filament.TransformManager
import com.google.android.filament.View
import com.google.android.filament.Viewport
import com.google.android.filament.VertexBuffer
import com.google.android.filament.gltfio.FilamentAsset
import com.google.android.filament.gltfio.Gltfio
import com.google.android.filament.math.mat4f
import com.google.android.filament.math.quatf
import com.google.android.filament.math.float3
import com.google.android.filament.math.float4
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Real 3D Keyboard Renderer using Filament PBR Engine
 * Provides true 3D geometry with lighting, shadows, and physics-based materials
 */
class Keyboard3DRenderer(private val context: Context) {

    private var engine: Engine? = null
    private var scene: Scene? = null
    private var view: View? = null
    private var camera: Entity = Entity.NONE
    private var cameraPosition = float3(0f, 1.5f, 3f)
    private var cameraTarget = float3(0f, 0f, 0f)
    private var cameraUp = float3(0f, 1f, 0f)
    
    // Keyboard entities
    private var keyboardBase: Entity = Entity.NONE
    private val keyEntities = mutableMapOf<String, Entity>()
    private val keyInitialPositions = mutableMapOf<String, float3>()
    private val keyTargetPositions = mutableMapOf<String, float3>()
    private val keyAnimProgress = mutableMapOf<String, Float>()
    
    // Materials
    private var keyMaterial: Material? = null
    private var keyMaterialInstance: MaterialInstance? = null
    private var baseMaterial: Material? = null
    private var baseMaterialInstance: MaterialInstance? = null
    private var highlightedMaterialInstance: MaterialInstance? = null
    private var pressedMaterialInstance: MaterialInstance? = null
    
    // Animation
    private var isAnimating = false
    private val animationExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private var lastFrameTime = System.nanoTime()
    
    // Input handling
    private var rotationX = 0.25f // ~15 degrees down
    private var rotationY = 0f
    private var distance = 3.5f
    private var targetRotationX = 0.25f
    private var targetRotationY = 0f
    private var targetDistance = 3.5f
    private var isDragging = false
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    
    // Keyboard layout
    private val keyLayout = generateKeyboardLayout()
    private var highlightedKeys = mutableSetOf<String>()
    private var pressedKeys = mutableSetOf<String>()
    private var demoSequence: List<String> = emptyList()
    private var demoIndex = 0
    private var demoPhase = 0 // 0=idle, 1=demo, 2=practice
    private var practiceIndex = 0
    
    // Sound
    private var keyClickSound: KeyClickPlayer? = null
    
    // Surface
    private var surface: Surface? = null
    private var surfaceTexture: SurfaceTexture? = null
    private var width = 0
    private var height = 0
    
    init {
        keyClickSound = KeyClickPlayer(context)
    }
    
    /**
     * Initialize Filament engine and create 3D scene
     */
    fun initialize(surface: Surface, width: Int, height: Int) {
        this.surface = surface
        this.width = width
        this.height = height
        
        // Create Filament engine
        engine = Engine.create(Engine.Backend.OPENGL)
        
        // Create scene
        scene = engine!!.createScene()
        
        // Create view
        view = engine!!.createView()
        view!!.setScene(scene)
        view!!.setViewport(Viewport(0, 0, width, height))
        
        // Create camera
        camera = EntityManager.get().create()
        val cameraManager = engine!!.getCameraManager()
        cameraManager.createComponent(camera, 45f, width.toFloat() / height.toFloat(), 0.1f, 100f)
        view!!.setCamera(camera)
        
        // Create materials
        createMaterials()
        
        // Build keyboard geometry
        buildKeyboard()
        
        // Setup lighting
        setupLighting()
        
        // Setup skybox/environment
        setupEnvironment()
        
        // Start render loop
        startRenderLoop()
    }
    
    private fun createMaterials() {
        val materialBuilder = Material.Builder()
            .packageName("com.google.android.filament")
            .shading(Material.Shading.LIT)
            .build()
        
        // Load material from compiled matc file (we'll use default PBR material)
        // For now, create materials programmatically
        keyMaterial = Material.Builder()
            .packageName("com.google.android.filament")
            .shading(Material.Shading.LIT)
            .build()
            
        baseMaterial = Material.Builder()
            .packageName("com.google.android.filament")
            .shading(Material.Shading.LIT)
            .build()
        
        // Create material instances with different colors
        keyMaterialInstance = keyMaterial!!.createInstance()
        keyMaterialInstance!!.setParameter("albedo", float4(0.2f, 0.2f, 0.25f, 1f))
        keyMaterialInstance!!.setParameter("roughness", 0.3f)
        keyMaterialInstance!!.setParameter("metallic", 0.0f)
        keyMaterialInstance!!.setParameter("reflectance", 0.5f)
        
        highlightedMaterialInstance = keyMaterial!!.createInstance()
        highlightedMaterialInstance!!.setParameter("albedo", float4(1f, 0.72f, 0.3f, 1f)) // Amber
        highlightedMaterialInstance!!.setParameter("roughness", 0.2f)
        highlightedMaterialInstance!!.setParameter("metallic", 0.0f)
        highlightedMaterialInstance!!.setParameter("reflectance", 0.5f)
        highlightedMaterialInstance!!.setParameter("emissive", float4(0.3f, 0.2f, 0.05f, 1f))
        
        pressedMaterialInstance = keyMaterial!!.createInstance()
        pressedMaterialInstance!!.setParameter("albedo", float4(0.29f, 0.76f, 0.31f, 1f)) // Green
        pressedMaterialInstance!!.setParameter("roughness", 0.2f)
        pressedMaterialInstance!!.setParameter("metallic", 0.0f)
        pressedMaterialInstance!!.setParameter("reflectance", 0.5f)
        pressedMaterialInstance!!.setParameter("emissive", float4(0.05f, 0.3f, 0.05f, 1f))
        
        baseMaterialInstance = baseMaterial!!.createInstance()
        baseMaterialInstance!!.setParameter("albedo", float4(0.05f, 0.05f, 0.08f, 1f))
        baseMaterialInstance!!.setParameter("roughness", 0.4f)
        baseMaterialInstance!!.setParameter("metallic", 0.1f)
        baseMaterialInstance!!.setParameter("reflectance", 0.3f)
    }
    
    private fun buildKeyboard() {
        // Create keyboard base (floating platform)
        keyboardBase = createKeyboardBase()
        
        // Create individual keys
        keyLayout.forEach { (keyId, keyData) ->
            val keyEntity = createKey(keyId, keyData)
            keyEntities[keyId] = keyEntity
            keyInitialPositions[keyId] = keyData.position
            keyTargetPositions[keyId] = keyData.position
            keyAnimProgress[keyId] = 1f
        }
    }
    
    private fun createKeyboardBase(): Entity {
        val entity = EntityManager.get().create()
        
        // Base dimensions
        val width = 1.8f
        val depth = 0.6f
        val height = 0.03f
        val cornerRadius = 0.04f
        
        // Create vertices for rounded box
        val vertices = mutableListOf<Float>()
        val indices = mutableListOf<Short>()
        val normals = mutableListOf<Float>()
        val uvs = mutableListOf<Float>()
        
        // Generate rounded box geometry
        generateRoundedBox(width, depth, height, cornerRadius, vertices, indices, normals, uvs)
        
        val vertexBuffer = VertexBuffer.Builder()
            .vertexCount(vertices.size / 3)
            .bufferCount(3)
            .attribute(VertexBuffer.AttribType.POSITION, 0, VertexBuffer.AttribFormat.FLOAT3, 0)
            .attribute(VertexBuffer.AttribType.NORMAL, 1, VertexBuffer.AttribFormat.FLOAT3, 0)
            .attribute(VertexBuffer.AttribType.UV0, 2, VertexBuffer.AttribFormat.FLOAT2, 0)
            .build(engine!!)
        
        val posBuffer = FloatBuffer.wrap(vertices.toFloatArray())
        val normBuffer = FloatBuffer.wrap(normals.toFloatArray())
        val uvBuffer = FloatBuffer.wrap(uvs.toFloatArray())
        
        vertexBuffer.setBufferAt(engine!!, 0, VertexBuffer.BufferDescriptor(posBuffer))
        vertexBuffer.setBufferAt(engine!!, 1, VertexBuffer.BufferDescriptor(normBuffer))
        vertexBuffer.setBufferAt(engine!!, 2, VertexBuffer.BufferDescriptor(uvBuffer))
        
        val indexBuffer = IndexBuffer.Builder()
            .indexCount(indices.size)
            .bufferType(IndexBuffer.IndexType.USHORT)
            .build(engine!!)
        indexBuffer.setBuffer(engine!!, ByteBuffer.wrap(indices.toShortArray()).order(ByteOrder.nativeOrder()))
        
        val renderable = EntityManager.get().create()
        RenderableManager.Builder(1)
            .boundingBox(com.google.android.filament.Box(float3(-width/2, -height/2, -depth/2), float3(width/2, height/2, depth/2)))
            .material(0, baseMaterialInstance!!)
            .geometry(0, RenderableManager.PrimitiveType.TRIANGLES, vertexBuffer, indexBuffer, 0, indices.size)
            .culling(false)
            .receiveShadows(true)
            .castShadows(true)
            .build(engine!!, renderable)
        
        // Position base slightly below keys
        val tcm = engine!!.getTransformManager()
        val transform = mat4f()
        transform.translation = float3(0f, -0.04f, 0f)
        tcm.createComponent(entity, transform)
        
        scene!!.addEntity(entity)
        return entity
    }
    
    private fun createKey(keyId: String, keyData: KeyData): Entity {
        val entity = EntityManager.get().create()
        
        val width = keyData.width
        val depth = keyData.depth
        val height = keyData.height
        val cornerRadius = 0.015f
        
        val vertices = mutableListOf<Float>()
        val indices = mutableListOf<Short>()
        val normals = mutableListOf<Float>()
        val uvs = mutableListOf<Float>()
        
        generateRoundedBox(width, depth, height, cornerRadius, vertices, indices, normals, uvs)
        
        val vertexBuffer = VertexBuffer.Builder()
            .vertexCount(vertices.size / 3)
            .bufferCount(3)
            .attribute(VertexBuffer.AttribType.POSITION, 0, VertexBuffer.AttribFormat.FLOAT3, 0)
            .attribute(VertexBuffer.AttribType.NORMAL, 1, VertexBuffer.AttribFormat.FLOAT3, 0)
            .attribute(VertexBuffer.AttribType.UV0, 2, VertexBuffer.AttribFormat.FLOAT2, 0)
            .build(engine!!)
        
        val posBuffer = FloatBuffer.wrap(vertices.toFloatArray())
        val normBuffer = FloatBuffer.wrap(normals.toFloatArray())
        val uvBuffer = FloatBuffer.wrap(uvs.toFloatArray())
        
        vertexBuffer.setBufferAt(engine!!, 0, VertexBuffer.BufferDescriptor(posBuffer))
        vertexBuffer.setBufferAt(engine!!, 1, VertexBuffer.BufferDescriptor(normBuffer))
        vertexBuffer.setBufferAt(engine!!, 2, VertexBuffer.BufferDescriptor(uvBuffer))
        
        val indexBuffer = IndexBuffer.Builder()
            .indexCount(indices.size)
            .bufferType(IndexBuffer.IndexType.USHORT)
            .build(engine!!)
        indexBuffer.setBuffer(engine!!, ByteBuffer.wrap(indices.toShortArray()).order(ByteOrder.nativeOrder()))
        
        val renderable = EntityManager.get().create()
        RenderableManager.Builder(1)
            .boundingBox(com.google.android.filament.Box(
                float3(-width/2, 0f, -depth/2),
                float3(width/2, height, depth/2)
            ))
            .material(0, keyMaterialInstance!!)
            .geometry(0, RenderableManager.PrimitiveType.TRIANGLES, vertexBuffer, indexBuffer, 0, indices.size)
            .culling(false)
            .receiveShadows(true)
            .castShadows(true)
            .build(engine!!, renderable)
        
        // Position key
        val tcm = engine!!.getTransformManager()
        val transform = mat4f()
        transform.translation = keyData.position
        tcm.createComponent(entity, transform)
        
        scene!!.addEntity(entity)
        return entity
    }
    
    private fun generateRoundedBox(
        width: Float, depth: Float, height: Float, radius: Float,
        vertices: MutableList<Float>, indices: MutableList<Short>,
        normals: MutableList<Float>, uvs: MutableList<Float>
    ) {
        // Simplified: generate a box with beveled edges for key-like appearance
        // For production, use proper rounded box generation
        val hw = width / 2
        val hh = height / 2
        val hd = depth / 2
        
        // 8 corners of the box
        val corners = arrayOf(
            float3(-hw, 0f, -hd), float3(hw, 0f, -hd),
            float3(hw, height, -hd), float3(-hw, height, -hd),
            float3(-hw, 0f, hd), float3(hw, 0f, hd),
            float3(hw, height, hd), float3(-hw, height, hd)
        )
        
        // 6 faces
        val faces = arrayOf(
            // Bottom
            intArrayOf(0, 1, 2, 3),
            // Top
            intArrayOf(4, 7, 6, 5),
            // Front
            intArrayOf(0, 4, 5, 1),
            // Back
            intArrayOf(3, 2, 6, 7),
            // Left
            intArrayOf(0, 3, 7, 4),
            // Right
            intArrayOf(1, 5, 6, 2)
        )
        
        val faceNormals = arrayOf(
            float3(0f, -1f, 0f), float3(0f, 1f, 0f),
            float3(0f, 0f, -1f), float3(0f, 0f, 1f),
            float3(-1f, 0f, 0f), float3(1f, 0f, 0f)
        )
        
        var vertexIndex = 0
        for (faceIdx in faces.indices) {
            val face = faces[faceIdx]
            val normal = faceNormals[faceIdx]
            val baseIdx = vertexIndex
            
            for (i in face) {
                vertices.add(corners[i].x)
                vertices.add(corners[i].y)
                vertices.add(corners[i].z)
                normals.add(normal.x)
                normals.add(normal.y)
                normals.add(normal.z)
                uvs.add(if (i % 2 == 0) 0f else 1f)
                uvs.add(if (i < 4) 0f else 1f)
                vertexIndex++
            }
            
            // Two triangles per face
            indices.add(baseIdx.toShort())
            indices.add((baseIdx + 1).toShort())
            indices.add((baseIdx + 2).toShort())
            indices.add(baseIdx.toShort())
            indices.add((baseIdx + 2).toShort())
            indices.add((baseIdx + 3).toShort())
        }
    }
    
    private fun setupLighting() {
        // Add directional light (sun-like)
        val lightEntity = EntityManager.get().create()
        val lightManager = engine!!.getLightManager()
        lightManager.createComponent(lightEntity, Engine.LightType.DIRECTIONAL)
        lightManager.setColor(lightEntity, float3(1f, 0.95f, 0.9f))
        lightManager.setIntensity(lightEntity, 120000f)
        lightManager.setDirection(lightEntity, float3(0.5f, -1f, 0.3f).normalized())
        lightManager.setCastShadows(lightEntity, true)
        lightManager.setSunAngularRadius(lightEntity, 0.53f)
        lightManager.setSunHaloSize(lightEntity, 10f)
        lightManager.setSunHaloFalloff(lightEntity, 40f)
        scene!!.addEntity(lightEntity)
        
        // Add fill light
        val fillLight = EntityManager.get().create()
        lightManager.createComponent(fillLight, Engine.LightType.DIRECTIONAL)
        lightManager.setColor(fillLight, float3(0.3f, 0.4f, 0.6f))
        lightManager.setIntensity(fillLight, 15000f)
        lightManager.setDirection(fillLight, float3(-0.3f, -0.5f, -0.5f).normalized())
        lightManager.setCastShadows(fillLight, false)
        scene!!.addEntity(fillLight)
        
        // Add rim light
        val rimLight = EntityManager.get().create()
        lightManager.createComponent(rimLight, Engine.LightType.DIRECTIONAL)
        lightManager.setColor(rimLight, float3(0.1f, 0.1f, 0.2f))
        lightManager.setIntensity(rimLight, 30000f)
        lightManager.setDirection(rimLight, float3(0f, 0.5f, -1f).normalized())
        lightManager.setCastShadows(rimLight, false)
        scene!!.addEntity(rimLight)
        
        // Enable shadows
        scene!!.setShadowCaster(lightEntity)
    }
    
    private fun setupEnvironment() {
        // Create a simple skybox with gradient
        val skybox = Skybox.Builder()
            .color(Skybox.Color(float3(0.02f, 0.02f, 0.04f), float3(0.08f, 0.08f, 0.12f)))
            .build(engine!!)
        scene!!.setSkybox(skybox)
        
        // Set fog for depth perception
        scene!!.setFog(Scene.Fog(float3(0.02f, 0.02f, 0.04f), 0.02f, 2f, 10f))
        
        // Indirect light (ambient)
        scene!!.setIndirectLightIntensity(30000f)
    }
    
    private fun startRenderLoop() {
        isAnimating = true
        animationExecutor.execute {
            while (isAnimating) {
                val currentTime = System.nanoTime()
                val deltaTime = (currentTime - lastFrameTime) / 1_000_000_000.0
                lastFrameTime = currentTime
                
                updateAnimation(deltaTime.toFloat())
                renderFrame()
                
                // Cap at 60 FPS
                Thread.sleep(16)
            }
        }
    }
    
    private fun updateAnimation(deltaTime: Float) {
        // Smooth camera interpolation
        rotationX += (targetRotationX - rotationX) * min(1f, deltaTime * 8f)
        rotationY += (targetRotationY - rotationY) * min(1f, deltaTime * 8f)
        distance += (targetDistance - distance) * min(1f, deltaTime * 8f)
        
        // Update camera position based on spherical coordinates
        cameraPosition.x = distance * kotlin.math.sin(rotationY) * kotlin.math.cos(rotationX)
        cameraPosition.y = distance * kotlin.math.sin(rotationX) + 0.5f
        cameraPosition.z = distance * kotlin.math.cos(rotationY) * kotlin.math.cos(rotationX)
        
        val cm = engine!!.getCameraManager()
        val tcm = engine!!.getTransformManager()
        
        val cameraTransform = mat4f()
        cameraTransform.translation = cameraPosition
        // Look at target
        val forward = (cameraTarget - cameraPosition).normalized()
        val right = cameraUp.cross(forward).normalized()
        val up = forward.cross(right).normalized()
        
        cameraTransform[0] = right.x; cameraTransform[1] = up.x; cameraTransform[2] = -forward.x; cameraTransform[3] = 0f
        cameraTransform[4] = right.y; cameraTransform[5] = up.y; cameraTransform[6] = -forward.y; cameraTransform[7] = 0f
        cameraTransform[8] = right.z; cameraTransform[9] = up.z; cameraTransform[10] = -forward.z; cameraTransform[11] = 0f
        cameraTransform[12] = cameraPosition.x; cameraTransform[13] = cameraPosition.y; cameraTransform[14] = cameraPosition.z; cameraTransform[15] = 1f
        
        tcm.setTransform(camera, cameraTransform)
        
        // Animate key presses
        keyEntities.forEach { (keyId, entity) ->
            val progress = keyAnimProgress[keyId] ?: 1f
            val targetPos = keyTargetPositions[keyId] ?: keyInitialPositions[keyId]!!
            val initialPos = keyInitialPositions[keyId]!!
            
            if (progress < 1f) {
                val newProgress = min(1f, progress + deltaTime * 12f) // Fast press, slow release
                keyAnimProgress[keyId] = newProgress
                
                // Interpolate position (press down)
                val pressDepth = 0.025f
                val currentY = initialPos.y + (targetPos.y - initialPos.y) * (1f - newProgress) 
                    - pressDepth * (1f - newProgress) * newProgress * 4f // Parabolic press curve
                
                val transform = mat4f()
                transform.translation = float3(initialPos.x, currentY, initialPos.z)
                tcm.setTransform(entity, transform)
            }
        }
        
        // Handle demo sequence
        if (demoPhase == 1 && demoSequence.isNotEmpty()) {
            handleDemoSequence(deltaTime)
        }
    }
    
    private fun handleDemoSequence(deltaTime: Float) {
        // Demo animation logic would go here
        // For now, just highlight keys in sequence
    }
    
    private fun renderFrame() {
        engine!!.beginFrame()
        view!!.setViewport(Viewport(0, 0, width, height))
        engine!!.render(view!!)
        engine!!.endFrame()
    }
    
    /**
     * Handle touch drag for camera rotation
     */
    fun onTouchDrag(dx: Float, dy: Float) {
        targetRotationY -= dx * 0.005f
        targetRotationX = kotlin.math.clamp(targetRotationX + dy * 0.005f, -1.4f, 1.4f)
    }
    
    /**
     * Handle pinch zoom
     */
    fun onPinchZoom(scale: Float) {
        targetDistance = kotlin.math.clamp(targetDistance * scale, 1.5f, 8f)
    }
    
    /**
     * Start demo sequence for given keys
     */
    fun startDemo(keys: List<String>) {
        demoSequence = keys
        demoIndex = 0
        demoPhase = 1
        practiceIndex = 0
        highlightedKeys.clear()
        pressedKeys.clear()
        
        // Reset all key positions
        keyEntities.forEach { (_, entity) ->
            val initialPos = keyInitialPositions[entity] ?: float3(0f, 0f, 0f)
            keyTargetPositions[entity] = initialPos
            keyAnimProgress[entity] = 1f
        }
    }
    
    /**
     * Start practice mode
     */
    fun startPractice() {
        demoPhase = 2
        practiceIndex = 0
        highlightedKeys.clear()
        pressedKeys.clear()
        if (demoSequence.isNotEmpty()) {
            highlightedKeys.add(demoSequence[0])
            updateKeyMaterials()
        }
    }
    
    /**
     * Handle key press during practice
     */
    fun onKeyPressed(keyId: String): Boolean {
        if (demoPhase != 2) return false
        
        val expectedKey = if (practiceIndex < demoSequence.size) demoSequence[practiceIndex] else null
        val correct = expectedKey == keyId
        
        pressedKeys.add(keyId)
        keyTargetPositions[keyId] = keyInitialPositions[keyId]!!.copy().also { it.y = 0.005f }
        keyAnimProgress[keyId] = 0f
        
        keyClickSound?.play()
        
        if (correct) {
            // Correct key - green flash
            highlightedKeys.remove(keyId)
            pressedKeys.add(keyId)
            practiceIndex++
            
            if (practiceIndex < demoSequence.size) {
                highlightedKeys.add(demoSequence[practiceIndex])
            } else {
                // Practice complete
                demoPhase = 0
                highlightedKeys.clear()
                pressedKeys.clear()
            }
        } else {
            // Wrong key - red flash
            // Keep highlighted key highlighted
        }
        
        updateKeyMaterials()
        return correct
    }
    
    /**
     * Handle key release
     */
    fun onKeyReleased(keyId: String) {
        pressedKeys.remove(keyId)
        keyTargetPositions[keyId] = keyInitialPositions[keyId]!!
        keyAnimProgress[keyId] = 1f
        updateKeyMaterials()
    }
    
    private fun updateKeyMaterials() {
        val rm = engine!!.getRenderableManager()
        
        keyEntities.forEach { (keyId, entity) ->
            val instance: MaterialInstance = when {
                pressedKeys.contains(keyId) -> pressedMaterialInstance!!
                highlightedKeys.contains(keyId) -> highlightedMaterialInstance!!
                else -> keyMaterialInstance!!
            }
            
            // Get the renderable component
            val renderable = entity.getComponent(RenderableManager::class.java)
            if (renderable != null) {
                rm.setMaterialInstanceAt(entity, 0, instance)
            }
        }
    }
    
    /**
     * Resize viewport
     */
    fun resize(width: Int, height: Int) {
        this.width = width
        this.height = height
        view!!.setViewport(Viewport(0, 0, width, height))
        val cm = engine!!.getCameraManager()
        cm.setProjection(camera, 45f, width.toFloat() / height.toFloat(), 0.1f, 100f)
    }
    
    /**
     * Clean up resources
     */
    fun destroy() {
        isAnimating = false
        animationExecutor.shutdown()
        
        // Destroy Filament resources
        keyEntities.values.forEach { scene!!.removeEntity(it) }
        scene!!.removeEntity(keyboardBase)
        scene!!.removeEntity(camera)
        
        keyMaterialInstance?.destroy()
        highlightedMaterialInstance?.destroy()
        pressedMaterialInstance?.destroy()
        baseMaterialInstance?.destroy()
        keyMaterial?.destroy()
        baseMaterial?.destroy()
        
        view?.destroy()
        scene?.destroy()
        engine?.destroy()
        
        keyClickSound?.release()
    }
    
    private data class KeyData(
        val position: float3,
        val width: Float,
        val depth: Float,
        val height: Float
    )
    
    private fun generateKeyboardLayout(): Map<String, KeyData> {
        val layout = mutableMapOf<String, KeyData>()
        
        // Standard keyboard layout positions
        val rows = listOf(
            listOf("ESC", "F1", "F2", "F3", "F4", "F5", "F6", "F7", "F8", "F9", "F10", "F11", "F12"),
            listOf("`", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "BACKSPACE"),
            listOf("TAB", "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "[", "]", "\\"),
            listOf("CAPS", "A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'", "ENTER"),
            listOf("SHIFT", "Z", "X", "C", "V", "B", "N", "M", ",", ".", "/", "SHIFT"),
            listOf("CTRL", "WIN", "ALT", "SPACE", "ALT", "WIN", "MENU", "CTRL")
        )
        
        val keyWidth = 0.12f
        val keyDepth = 0.12f
        val keyHeight = 0.05f
        val keyGap = 0.008f
        val rowGap = 0.01f
        
        // Calculate total width for centering
        val maxKeysInRow = rows.maxByOrNull { it.size }?.size ?: 14
        val totalWidth = maxKeysInRow * keyWidth + (maxKeysInRow - 1) * keyGap
        val startX = -totalWidth / 2 + keyWidth / 2
        val startZ = -rows.size * (keyDepth + rowGap) / 2 + keyDepth / 2
        
        for (rowIdx in rows.indices) {
            val row = rows[rowIdx]
            val rowWidth = row.size * keyWidth + (row.size - 1) * keyGap
            var x = -rowWidth / 2 + keyWidth / 2
            val z = startZ + rowIdx * (keyDepth + rowGap)
            
            for (keyId in row) {
                val w = when (keyId) {
                    "SPACE" -> keyWidth * 6.5f
                    "SHIFT" -> keyWidth * 2.2f
                    "BACKSPACE", "ENTER" -> keyWidth * 2f
                    "TAB" -> keyWidth * 1.5f
                    "CAPS" -> keyWidth * 1.7f
                    "\\" -> keyWidth * 1.5f
                    else -> keyWidth
                }
                
                layout[keyId] = KeyData(
                    position = float3(x + w/2, keyHeight/2, z),
                    width = w - keyGap,
                    depth = keyDepth - keyGap,
                    height = keyHeight
                )
                
                x += w + keyGap
            }
        }
        
        return layout
    }
}

/**
 * Simple key click sound player
 */
class KeyClickPlayer(private val context: Context) {
    private var soundPool: android.media.SoundPool? = null
    private var soundId = -1
    private var loaded = false
    
    init {
        val builder = android.media.SoundPool.Builder().setMaxStreams(4)
        soundPool = builder.build()
        soundPool!!.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) loaded = true
        }
        // Generate a simple click sound programmatically
        soundId = soundPool!!.load(context, android.R.raw.key_click, 1) // Will need a raw resource
    }
    
    fun play() {
        if (loaded && soundId > 0) {
            soundPool?.play(soundId, 0.5f, 0.5f, 1, 0, 1f)
        }
    }
    
    fun release() {
        soundPool?.release()
        soundPool = null
    }
}