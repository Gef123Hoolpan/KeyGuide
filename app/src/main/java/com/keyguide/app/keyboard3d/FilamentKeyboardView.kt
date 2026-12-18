package com.keyguide.app.keyboard3d

import android.content.Context
import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES20
import android.util.AttributeSet
import android.util.Log
import android.view.Surface
import android.view.TextureView
import androidx.annotation.Keep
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
import com.google.android.filament.math.float3
import com.google.android.filament.math.float4
import com.google.android.filament.math.mat4f
import com.google.android.filament.math.quatf
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/**
 * Filament-based 3D Keyboard View
 * Real PBR rendering with shadows, lighting, and physics-based materials
 */
@Keep
class FilamentKeyboardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : TextureView(context, attrs, defStyleAttr), TextureView.SurfaceTextureListener {

    private val TAG = "FilamentKeyboardView"

    // Rendering
    private var engine: Engine? = null
    private var scene: Scene? = null
    private var view: View? = null
    private var camera: Entity = Entity.NONE
    private var renderExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private val isRendering = AtomicBoolean(false)
    private var lastFrameTime = 0L

    // Camera
    private var cameraDistance = 3.5f
    private var targetCameraDistance = 3.5f
    private var cameraRotationX = 0.3f // ~17 degrees
    private var targetCameraRotationX = 0.3f
    private var cameraRotationY = 0f
    private var targetCameraRotationY = 0f
    private var cameraTarget = float3(0f, 0.05f, 0f)

    // Keyboard entities
    private var keyboardBase: Entity = Entity.NONE
    private val keyEntities = mutableMapOf<String, Entity>()
    private val keyRenderables = mutableMapOf<String, Entity>()
    private val keyInitialPositions = mutableMapOf<String, float3>()
    private val keyTargetPositions = mutableMapOf<String, float3>()
    private val keyAnimProgress = mutableMapOf<String, Float>()
    private val keyAnimStartTime = mutableMapOf<String, Long>()

    // Materials
    private var keyMaterial: Material? = null
    private var keyMaterialInstance: MaterialInstance? = null
    private var highlightedMaterialInstance: MaterialInstance? = null
    private var pressedMaterialInstance: MaterialInstance? = null
    private var baseMaterialInstance: MaterialInstance? = null

    // State
    private var width = 0
    private var height = 0
    private val highlightedKeys = mutableSetOf<String>()
    private val pressedKeys = mutableSetOf<String>()
    private var demoSequence: List<String> = emptyList()
    private var demoIndex = 0
    private var demoPhase = 0 // 0=idle, 1=demo, 2=practice
    private var practiceIndex = 0
    private var onKeyPressListener: ((String) -> Boolean)? = null
    private var onKeyReleaseListener: ((String) -> Unit)? = null

    // Input handling
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private var isDragging = false
    private var lastPinchDistance = 0f

    // Quality settings
    var graphicsQuality: GraphicsQuality = GraphicsQuality.AUTO

    enum class GraphicsQuality { LOW, MEDIUM, HIGH, AUTO }

    // Keyboard layout
    private val keyLayout = generateKeyboardLayout()

    init {
        surfaceTextureListener = this
        setOpaque(false)
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        this.width = width
        this.height = height
        initializeFilament(Surface(surface), width, height)
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        this.width = width
        this.height = height
        resize(width, height)
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        destroy()
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}

    private fun initializeFilament(surface: Surface, width: Int, height: Int) {
        renderExecutor.execute {
            try {
                // Create Filament engine
                engine = Engine.create(Engine.Backend.OPENGL)
                if (engine == null) {
                    Log.e(TAG, "Failed to create Filament engine")
                    return@execute
                }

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

                // Setup environment
                setupEnvironment()

                // Start render loop
                lastFrameTime = System.nanoTime()
                isRendering.set(true)
                startRenderLoop()

                Log.d(TAG, "Filament initialized successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Filament initialization failed", e)
            }
        }
    }

    private fun createMaterials() {
        // Use Filament's built-in lit material
        keyMaterial = Material.Builder()
            .packageName("com.google.android.filament")
            .shading(Material.Shading.LIT)
            .build()

        // Default key material - dark matte plastic
        keyMaterialInstance = keyMaterial!!.createInstance()
        keyMaterialInstance!!.setParameter("baseColor", float4(0.15f, 0.15f, 0.18f, 1f))
        keyMaterialInstance!!.setParameter("roughness", 0.4f)
        keyMaterialInstance!!.setParameter("metallic", 0.0f)
        keyMaterialInstance!!.setParameter("reflectance", 0.5f)

        // Highlighted key - amber glow
        highlightedMaterialInstance = keyMaterial!!.createInstance()
        highlightedMaterialInstance!!.setParameter("baseColor", float4(1f, 0.72f, 0.15f, 1f))
        highlightedMaterialInstance!!.setParameter("roughness", 0.3f)
        highlightedMaterialInstance!!.setParameter("metallic", 0.0f)
        highlightedMaterialInstance!!.setParameter("reflectance", 0.5f)
        highlightedMaterialInstance!!.setParameter("emissive", float4(0.5f, 0.3f, 0.05f, 1f))

        // Pressed key - green
        pressedMaterialInstance = keyMaterial!!.createInstance()
        pressedMaterialInstance!!.setParameter("baseColor", float4(0.2f, 0.7f, 0.25f, 1f))
        pressedMaterialInstance!!.setParameter("roughness", 0.2f)
        pressedMaterialInstance!!.setParameter("metallic", 0.0f)
        pressedMaterialInstance!!.setParameter("reflectance", 0.5f)
        pressedMaterialInstance!!.setParameter("emissive", float4(0.05f, 0.4f, 0.05f, 1f))

        // Base material
        val baseMaterial = Material.Builder()
            .packageName("com.google.android.filament")
            .shading(Material.Shading.LIT)
            .build()
        baseMaterialInstance = baseMaterial.createInstance()
        baseMaterialInstance!!.setParameter("baseColor", float4(0.03f, 0.03f, 0.05f, 1f))
        baseMaterialInstance!!.setParameter("roughness", 0.5f)
        baseMaterialInstance!!.setParameter("metallic", 0.1f)
        baseMaterialInstance!!.setParameter("reflectance", 0.3f)
    }

    private fun buildKeyboard() {
        keyboardBase = createKeyboardBase()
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

        val width = 1.85f
        val depth = 0.62f
        val height = 0.025f
        val cornerRadius = 0.05f

        val vertices = mutableListOf<Float>()
        val indices = mutableListOf<Short>()
        val normals = mutableListOf<Float>()

        generateRoundedBoxGeometry(width, depth, height, cornerRadius, vertices, indices, normals)

        val vertexBuffer = VertexBuffer.Builder()
            .vertexCount(vertices.size / 3)
            .bufferCount(2)
            .attribute(VertexBuffer.AttribType.POSITION, 0, VertexBuffer.AttribFormat.FLOAT3, 0)
            .attribute(VertexBuffer.AttribType.NORMAL, 1, VertexBuffer.AttribFormat.FLOAT3, 0)
            .build(engine!!)

        vertexBuffer.setBufferAt(engine!!, 0, VertexBuffer.BufferDescriptor(FloatBuffer.wrap(vertices.toFloatArray())))
        vertexBuffer.setBufferAt(engine!!, 1, VertexBuffer.BufferDescriptor(FloatBuffer.wrap(normals.toFloatArray())))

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
        val cornerRadius = 0.012f

        val vertices = mutableListOf<Float>()
        val indices = mutableListOf<Short>()
        val normals = mutableListOf<Float>()

        generateRoundedBoxGeometry(width, depth, height, cornerRadius, vertices, indices, normals)

        val vertexBuffer = VertexBuffer.Builder()
            .vertexCount(vertices.size / 3)
            .bufferCount(2)
            .attribute(VertexBuffer.AttribType.POSITION, 0, VertexBuffer.AttribFormat.FLOAT3, 0)
            .attribute(VertexBuffer.AttribType.NORMAL, 1, VertexBuffer.AttribFormat.FLOAT3, 0)
            .build(engine!!)

        vertexBuffer.setBufferAt(engine!!, 0, VertexBuffer.BufferDescriptor(FloatBuffer.wrap(vertices.toFloatArray())))
        vertexBuffer.setBufferAt(engine!!, 1, VertexBuffer.BufferDescriptor(FloatBuffer.wrap(normals.toFloatArray())))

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

        keyRenderables[keyId] = renderable

        val tcm = engine!!.getTransformManager()
        val transform = mat4f()
        transform.translation = keyData.position
        tcm.createComponent(entity, transform)

        scene!!.addEntity(entity)
        return entity
    }

    private fun generateRoundedBoxGeometry(
        width: Float, depth: Float, height: Float, radius: Float,
        vertices: MutableList<Float>, indices: MutableList<Short>, normals: MutableList<Float>
    ) {
        // Simplified box with beveled edges
        val hw = width / 2
        val hh = height / 2
        val hd = depth / 2

        val corners = arrayOf(
            float3(-hw, 0f, -hd), float3(hw, 0f, -hd),
            float3(hw, height, -hd), float3(-hw, height, -hd),
            float3(-hw, 0f, hd), float3(hw, 0f, hd),
            float3(hw, height, hd), float3(-hw, height, hd)
        )

        val faces = arrayOf(
            intArrayOf(0, 1, 2, 3), // bottom
            intArrayOf(4, 7, 6, 5), // top
            intArrayOf(0, 4, 5, 1), // front
            intArrayOf(3, 2, 6, 7), // back
            intArrayOf(0, 3, 7, 4), // left
            intArrayOf(1, 5, 6, 2)  // right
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
                vertexIndex++
            }

            indices.add(baseIdx.toShort())
            indices.add((baseIdx + 1).toShort())
            indices.add((baseIdx + 2).toShort())
            indices.add(baseIdx.toShort())
            indices.add((baseIdx + 2).toShort())
            indices.add((baseIdx + 3).toShort())
        }
    }

    private fun setupLighting() {
        // Main directional light (sun)
        val sunLight = EntityManager.get().create()
        val lightManager = engine!!.getLightManager()
        lightManager.createComponent(sunLight, Engine.LightType.DIRECTIONAL)
        lightManager.setColor(sunLight, float3(1f, 0.96f, 0.9f))
        lightManager.setIntensity(sunLight, 110000f)
        lightManager.setDirection(sunLight, float3(0.4f, -1f, 0.3f).normalized())
        lightManager.setCastShadows(sunLight, true)
        lightManager.setSunAngularRadius(sunLight, 0.53f)
        lightManager.setSunHaloSize(sunLight, 10f)
        lightManager.setSunHaloFalloff(sunLight, 40f)
        scene!!.addEntity(sunLight)

        // Fill light
        val fillLight = EntityManager.get().create()
        lightManager.createComponent(fillLight, Engine.LightType.DIRECTIONAL)
        lightManager.setColor(fillLight, float3(0.3f, 0.4f, 0.6f))
        lightManager.setIntensity(fillLight, 12000f)
        lightManager.setDirection(fillLight, float3(-0.4f, -0.5f, -0.4f).normalized())
        lightManager.setCastShadows(fillLight, false)
        scene!!.addEntity(fillLight)

        // Rim light
        val rimLight = EntityManager.get().create()
        lightManager.createComponent(rimLight, Engine.LightType.DIRECTIONAL)
        lightManager.setColor(rimLight, float3(0.1f, 0.15f, 0.25f))
        lightManager.setIntensity(rimLight, 25000f)
        lightManager.setDirection(rimLight, float3(0f, 0.4f, -1f).normalized())
        lightManager.setCastShadows(rimLight, false)
        scene!!.addEntity(rimLight)

        scene!!.setShadowCaster(sunLight)
    }

    private fun setupEnvironment() {
        // Skybox with subtle gradient
        val skybox = Skybox.Builder()
            .color(Skybox.Color(float3(0.015f, 0.015f, 0.03f), float3(0.06f, 0.06f, 0.1f)))
            .build(engine!!)
        scene!!.setSkybox(skybox)

        // Fog for depth
        scene!!.setFog(Scene.Fog(float3(0.015f, 0.015f, 0.03f), 0.015f, 2f, 12f))

        // Indirect light
        scene!!.setIndirectLightIntensity(25000f)
    }

    private fun startRenderLoop() {
        renderExecutor.execute {
            while (isRendering.get()) {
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
        cameraRotationX += (targetCameraRotationX - cameraRotationX) * min(1f, deltaTime * 10f)
        cameraRotationY += (targetCameraRotationY - cameraRotationY) * min(1f, deltaTime * 10f)
        cameraDistance += (targetCameraDistance - cameraDistance) * min(1f, deltaTime * 10f)

        // Update camera position
        val camX = cameraDistance * kotlin.math.sin(cameraRotationY) * kotlin.math.cos(cameraRotationX)
        val camY = cameraDistance * kotlin.math.sin(cameraRotationX) + 0.5f
        val camZ = cameraDistance * kotlin.math.cos(cameraRotationY) * kotlin.math.cos(cameraRotationX)
        cameraPosition = float3(camX, camY, camZ)

        updateCameraTransform()

        // Animate key presses
        val now = System.currentTimeMillis()
        keyEntities.forEach { (keyId, entity) ->
            val progress = keyAnimProgress[keyId] ?: 1f
            val startTime = keyAnimStartTime[keyId] ?: 0L

            if (progress < 1f) {
                val elapsed = (now - startTime) / 1000.0f
                val newProgress = min(1f, progress + elapsed * 15f) // Fast press, smooth release
                keyAnimProgress[keyId] = newProgress

                val initialPos = keyInitialPositions[keyId]!!
                val pressDepth = 0.022f
                // Parabolic curve: fast down, slow up
                val curve = 4f * (1f - newProgress) * newProgress
                val currentY = initialPos.y - pressDepth * curve

                val transform = mat4f()
                transform.translation = float3(initialPos.x, currentY, initialPos.z)
                engine!!.getTransformManager().setTransform(entity, transform)
            }
        }
    }

    private var cameraPosition = float3(0f, 1.5f, 3.5f)

    private fun updateCameraTransform() {
        val cm = engine!!.getCameraManager()
        val tcm = engine!!.getTransformManager()

        val forward = (cameraTarget - cameraPosition).normalized()
        val worldUp = float3(0f, 1f, 0f)
        val right = worldUp.cross(forward).normalized()
        val up = forward.cross(right).normalized()

        val transform = mat4f()
        transform[0] = right.x; transform[1] = up.x; transform[2] = -forward.x; transform[3] = 0f
        transform[4] = right.y; transform[5] = up.y; transform[6] = -forward.y; transform[7] = 0f
        transform[8] = right.z; transform[9] = up.z; transform[10] = -forward.z; transform[11] = 0f
        transform[12] = cameraPosition.x; transform[13] = cameraPosition.y; transform[14] = cameraPosition.z; transform[15] = 1f

        tcm.setTransform(camera, transform)
    }

    private fun renderFrame() {
        engine!!.beginFrame()
        view!!.setViewport(Viewport(0, 0, width, height))
        engine!!.render(view!!)
        engine!!.endFrame()
    }

    fun resize(width: Int, height: Int) {
        this.width = width
        this.height = height
        view!!.setViewport(Viewport(0, 0, width, height))
        val cm = engine!!.getCameraManager()
        cm.setProjection(camera, 45f, width.toFloat() / height.toFloat(), 0.1f, 100f)
    }

    fun destroy() {
        isRendering.set(false)
        renderExecutor.shutdown()

        if (engine != null) {
            keyEntities.values.forEach { scene!!.removeEntity(it) }
            scene!!.removeEntity(keyboardBase)
            scene!!.removeEntity(camera)

            keyMaterialInstance?.destroy()
            highlightedMaterialInstance?.destroy()
            pressedMaterialInstance?.destroy()
            baseMaterialInstance?.destroy()
            keyMaterial?.destroy()

            view?.destroy()
            scene?.destroy()
            engine?.destroy()
            engine = null
        }
    }

    // Touch handling
    override fun onTouchEvent(event: android.view.MotionEvent): Boolean {
        when (event.actionMasked) {
            android.view.MotionEvent.ACTION_DOWN -> {
                if (event.pointerCount == 1) {
                    isDragging = true
                    lastTouchX = event.x
                    lastTouchY = event.y
                    return true
                } else if (event.pointerCount == 2) {
                    isDragging = false
                    lastPinchDistance = calculatePinchDistance(event)
                    return true
                }
            }
            android.view.MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount == 1 && isDragging) {
                    val dx = event.x - lastTouchX
                    val dy = event.y - lastTouchY
                    targetCameraRotationY -= dx * 0.004f
                    targetCameraRotationX = kotlin.math.clamp(targetCameraRotationX + dy * 0.004f, -1.3f, 1.3f)
                    lastTouchX = event.x
                    lastTouchY = event.y
                    return true
                } else if (event.pointerCount >= 2) {
                    val currentDistance = calculatePinchDistance(event)
                    if (lastPinchDistance > 0) {
                        val scale = lastPinchDistance / currentDistance
                        targetCameraDistance = kotlin.math.clamp(targetCameraDistance * scale, 1.5f, 8f)
                    }
                    lastPinchDistance = currentDistance
                    isDragging = false
                    return true
                }
            }
            android.view.MotionEvent.ACTION_UP,
            android.view.MotionEvent.ACTION_CANCEL -> {
                isDragging = false
                lastPinchDistance = 0f
            }
        }
        return super.onTouchEvent(event)
    }

    private fun calculatePinchDistance(event: android.view.MotionEvent): Float {
        if (event.pointerCount < 2) return 0f
        val dx = event.getX(0) - event.getX(1)
        val dy = event.getY(0) - event.getY(1)
        return kotlin.math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
    }

    // Public API
    fun setKeyPressListener(listener: ((String) -> Boolean)?) {
        onKeyPressListener = listener
    }

    fun setKeyReleaseListener(listener: ((String) -> Unit)?) {
        onKeyReleaseListener = listener
    }

    fun onKeyPressed(keyId: String): Boolean {
        pressedKeys.add(keyId)
        keyTargetPositions[keyId] = keyInitialPositions[keyId]!!.copy().also { it.y = 0.006f }
        keyAnimProgress[keyId] = 0f
        keyAnimStartTime[keyId] = System.currentTimeMillis()
        updateKeyMaterial(keyId)
        return onKeyPressListener?.invoke(keyId) ?: false
    }

    fun onKeyReleased(keyId: String) {
        pressedKeys.remove(keyId)
        keyTargetPositions[keyId] = keyInitialPositions[keyId]!!
        keyAnimProgress[keyId] = 1f
        keyAnimStartTime[keyId] = System.currentTimeMillis()
        updateKeyMaterial(keyId)
        onKeyReleaseListener?.invoke(keyId)
    }

    fun highlightKey(keyId: String, highlight: Boolean) {
        if (highlight) highlightedKeys.add(keyId) else highlightedKeys.remove(keyId)
        updateKeyMaterial(keyId)
    }

    fun highlightKeys(keys: Set<String>) {
        highlightedKeys.clear()
        highlightedKeys.addAll(keys)
        keys.forEach { updateKeyMaterial(it) }
    }

    fun clearHighlights() {
        highlightedKeys.clear()
        keyEntities.keys.forEach { updateKeyMaterial(it) }
    }

    private fun updateKeyMaterial(keyId: String) {
        val renderable = keyRenderables[keyId] ?: return
        val rm = engine!!.getRenderableManager()
        val instance = when {
            pressedKeys.contains(keyId) -> pressedMaterialInstance!!
            highlightedKeys.contains(keyId) -> highlightedMaterialInstance!!
            else -> keyMaterialInstance!!
        }
        rm.setMaterialInstanceAt(renderable, 0, instance)
    }

    fun startDemo(keys: List<String>) {
        demoSequence = keys
        demoIndex = 0
        demoPhase = 1
        practiceIndex = 0
        highlightedKeys.clear()
        pressedKeys.clear()
        keyEntities.forEach { (_, entity) ->
            val initialPos = keyInitialPositions[entity] ?: float3(0f, 0f, 0f)
            keyTargetPositions[entity] = initialPos
            keyAnimProgress[entity] = 1f
        }
    }

    fun startPractice() {
        demoPhase = 2
        practiceIndex = 0
        highlightedKeys.clear()
        pressedKeys.clear()
        if (demoSequence.isNotEmpty()) {
            highlightedKeys.add(demoSequence[0])
            updateKeyMaterial(demoSequence[0])
        }
    }

    fun resetCamera() {
        targetCameraDistance = 3.5f
        targetCameraRotationX = 0.3f
        targetCameraRotationY = 0f
    }

    fun setCameraDistance(distance: Float) {
        targetCameraDistance = kotlin.math.clamp(distance, 1.5f, 8f)
    }

    fun setCameraRotation(x: Float, y: Float) {
        targetCameraRotationX = kotlin.math.clamp(x, -1.3f, 1.3f)
        targetCameraRotationY = y
    }

    private data class KeyData(
        val position: float3,
        val width: Float,
        val depth: Float,
        val height: Float
    )

    private fun generateKeyboardLayout(): Map<String, KeyData> {
        val layout = mutableMapOf<String, KeyData>()

        val rows = listOf(
            listOf("ESC", "F1", "F2", "F3", "F4", "F5", "F6", "F7", "F8", "F9", "F10", "F11", "F12"),
            listOf("`", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "BACKSPACE"),
            listOf("TAB", "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "[", "]", "\\"),
            listOf("CAPS", "A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'", "ENTER"),
            listOf("SHIFT", "Z", "X", "C", "V", "B", "N", "M", ",", ".", "/", "SHIFT"),
            listOf("CTRL", "WIN", "ALT", "SPACE", "ALT", "WIN", "MENU", "CTRL")
        )

        val keyWidth = 0.115f
        val keyDepth = 0.115f
        val keyHeight = 0.045f
        val keyGap = 0.006f
        val rowGap = 0.008f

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
                    "SPACE" -> keyWidth * 6.2f
                    "SHIFT" -> keyWidth * 2.1f
                    "BACKSPACE", "ENTER" -> keyWidth * 1.9f
                    "TAB" -> keyWidth * 1.4f
                    "CAPS" -> keyWidth * 1.6f
                    "\\" -> keyWidth * 1.4f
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

    companion object {
        @JvmStatic
        fun isFilamentAvailable(): Boolean {
            return try {
                Class.forName("com.google.android.filament.Engine")
                true
            } catch (e: ClassNotFoundException) {
                false
            }
        }
    }
}