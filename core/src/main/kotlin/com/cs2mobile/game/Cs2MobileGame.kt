package com.cs2mobile.game

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputProcessor
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.PerspectiveCamera
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.*
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Vector3
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * CS2 MOBILE prototype vertical slice:
 * Dust II-inspired greybox, first-person touch controls, target practice,
 * weapon magazine/reload, and basic bomb-site interaction.
 */
class Cs2MobileGame : ApplicationAdapter(), InputProcessor {
    private lateinit var camera: PerspectiveCamera
    private lateinit var batch: ModelBatch
    private lateinit var env: Environment
    private lateinit var hud: ShapeRenderer
    private lateinit var font: com.badlogic.gdx.graphics.g2d.BitmapFont
    private lateinit var textBatch: com.badlogic.gdx.graphics.g2d.SpriteBatch
    private val models = mutableListOf<Model>()
    private val objects = mutableListOf<ModelInstance>()
    private val colliders = mutableListOf<WallBox>()
    private val targets = mutableListOf<Target>()
    private val weapon = WeaponState()
    private val lan = LanSession()

    private var yaw = -90f
    private var pitch = 0f
    private var leftPointer = -1
    private var lookPointer = -1
    private var firePointer = -1
    private var joyX = 0f
    private var joyY = 0f
    private var lastLookX = 0f
    private var lastLookY = 0f
    private var firing = false
    private var statusMessage = "DUST II | TRAINING"
    private var messageTime = 4f
    private var bombPlanted = false
    private var bombTimer = 40f
    private var roundTime = 115f
    private var kills = 0

    private val player = Vector3(0f, 1.7f, 13f)
    private val forward = Vector3()
    private val speed = 4.3f
    private val radius = 0.42f

    private data class WallBox(val x: Float, val z: Float, val halfX: Float, val halfZ: Float)
    private data class Target(val position: Vector3, var hp: Float, var alive: Boolean = true, val model: ModelInstance)

    override fun create() {
        Gdx.input.inputProcessor = this
        camera = PerspectiveCamera(72f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat()).apply {
            near = 0.1f
            far = 180f
        }
        batch = ModelBatch()
        hud = ShapeRenderer()
        font = com.badlogic.gdx.graphics.g2d.BitmapFont()
        textBatch = com.badlogic.gdx.graphics.g2d.SpriteBatch()
        env = Environment().apply {
            set(ColorAttribute(ColorAttribute.AmbientLight, 0.68f, 0.68f, 0.68f, 1f))
            add(DirectionalLight().set(0.85f, 0.82f, 0.76f, -0.5f, -1f, -0.3f))
        }
        buildDust2Greybox()
        spawnTargets()
        updateCamera()
    }

    private fun makeBox(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, color: Color, solid: Boolean = true): ModelInstance {
        val model = ModelBuilder().createBox(
            sx, sy, sz,
            Material(ColorAttribute.createDiffuse(color)),
            (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()
        )
        models += model
        val instance = ModelInstance(model).also { it.transform.setToTranslation(x, y, z) }
        objects += instance
        if (solid) colliders += WallBox(x, z, sx / 2f, sz / 2f)
        return instance
    }

    private fun floor(x: Float, z: Float, sx: Float, sz: Float, color: Color) {
        makeBox(x, -0.18f, z, sx, 0.35f, sz, color, false)
    }

    private fun wall(x: Float, z: Float, sx: Float, sz: Float, h: Float = 3.2f, color: Color = Color(0.72f, 0.65f, 0.49f, 1f)) {
        makeBox(x, h / 2f, z, sx, h, sz, color, true)
    }

    private fun buildDust2Greybox() {
        val sand = Color(0.69f, 0.60f, 0.43f, 1f)
        val stone = Color(0.48f, 0.43f, 0.34f, 1f)
        val dark = Color(0.32f, 0.30f, 0.27f, 1f)
        val site = Color(0.58f, 0.52f, 0.40f, 1f)
        floor(0f, 0f, 38f, 42f, Color(0.42f, 0.39f, 0.33f, 1f))
        floor(-13f, -12f, 12f, 20f, sand)
        floor(-10f, -20f, 18f, 9f, sand)
        floor(12f, -12f, 12f, 20f, sand)
        floor(11f, -20f, 14f, 9f, sand)
        floor(0f, 8f, 13f, 13f, stone)
        floor(0f, -5f, 8f, 16f, stone)

        wall(-19f, 0f, 1f, 42f, 4f, dark)
        wall(19f, 0f, 1f, 42f, 4f, dark)
        wall(0f, 21f, 38f, 1f, 4f, dark)
        wall(0f, -21f, 38f, 1f, 4f, dark)

        // A Long and A site
        wall(-14f, -4f, 1f, 17f)
        wall(-7f, -13f, 12f, 1f)
        wall(-16f, -20f, 1f, 8f)
        wall(-5f, -20f, 10f, 1f)
        wall(-3f, -16f, 1f, 7f)
        wall(-11f, -7f, 7f, 1f, 2.8f, site)
        wall(-17f, -14f, 1f, 9f, 2.8f, site)
        makeBox(-11f, 0.9f, -16f, 2.4f, 1.8f, 2.4f, Color(0.42f, 0.28f, 0.16f, 1f))
        makeBox(-15f, 0.65f, -10f, 1.6f, 1.3f, 1.6f, Color(0.43f, 0.29f, 0.17f, 1f))

        // Mid and short
        wall(-4.8f, -4f, 0.8f, 9f, 3f, site)
        wall(4.8f, -4f, 0.8f, 9f, 3f, site)
        wall(0f, -9f, 9f, 0.8f, 3f, site)
        wall(0f, 3f, 8f, 0.8f, 3f, site)
        floor(-7f, 1f, 8f, 5f, sand)
        wall(-10.8f, 1f, 0.7f, 6f, 2.8f)
        wall(-6.8f, 3.4f, 8f, 0.7f, 2.8f)

        // B tunnels and B site
        wall(7f, -3f, 0.8f, 13f)
        wall(16f, -3f, 0.8f, 13f)
        wall(11.5f, -10f, 10f, 0.8f)
        wall(11.5f, -19f, 10f, 0.8f)
        wall(7.5f, -15f, 0.8f, 8f, 3f, site)
        wall(16f, -15f, 0.8f, 8f, 3f, site)
        makeBox(11.5f, 0.8f, -14.5f, 2.8f, 1.6f, 2.2f, Color(0.40f, 0.26f, 0.15f, 1f))
        makeBox(15f, 0.7f, -17f, 1.8f, 1.4f, 1.8f, Color(0.40f, 0.26f, 0.15f, 1f))

        // T spawn
        wall(-5f, 13f, 0.8f, 10f, 3f)
        wall(5f, 13f, 0.8f, 10f, 3f)
        makeBox(0f, 0.55f, 10f, 2.2f, 1.1f, 1.2f, Color(0.39f, 0.28f, 0.19f, 1f))
        makeBox(3f, 0.45f, 16f, 1.4f, 0.9f, 1.4f, Color(0.38f, 0.27f, 0.18f, 1f))
    }

    private fun spawnTargets() {
        val positions = listOf(Vector3(-12f, 1.0f, -5f), Vector3(11f, 1.0f, -6f), Vector3(0f, 1.0f, -2f))
        for (p in positions) {
            val m = makeBox(p.x, p.y, p.z, 0.75f, 1.9f, 0.55f, Color(0.55f, 0.18f, 0.15f, 1f), false)
            targets += Target(Vector3(p.x, p.y, p.z), 100f, true, m)
        }
    }

    private fun updateCamera() {
        val cp = MathUtils.clamp(pitch, -78f, 78f)
        val yr = yaw * MathUtils.degreesToRadians
        val pr = cp * MathUtils.degreesToRadians
        forward.set(
            MathUtils.cos(yr) * MathUtils.cos(pr),
            MathUtils.sin(pr),
            MathUtils.sin(yr) * MathUtils.cos(pr)
        ).nor()
        camera.position.set(player)
        camera.direction.set(forward)
        camera.up.set(Vector3.Y)
        camera.update()
    }

    private fun collides(nx: Float, nz: Float): Boolean {
        for (c in colliders) {
            if (abs(nx - c.x) < c.halfX + radius && abs(nz - c.z) < c.halfZ + radius) return true
        }
        return false
    }

    private fun move(dt: Float) {
        val yr = yaw * MathUtils.degreesToRadians
        val fx = -MathUtils.sin(yr)
        val fz = -MathUtils.cos(yr)
        val sx = MathUtils.cos(yr)
        val sz = -MathUtils.sin(yr)
        val dx = (fx * joyY + sx * joyX) * speed * dt
        val dz = (fz * joyY + sz * joyX) * speed * dt
        val nx = player.x + dx
        val nz = player.z + dz
        if (!collides(nx, player.z)) player.x = nx
        if (!collides(player.x, nz)) player.z = nz
        player.x = MathUtils.clamp(player.x, -18f, 18f)
        player.z = MathUtils.clamp(player.z, -20f, 20f)
    }

    private fun shoot() {
        if (!weapon.fire()) {
            if (weapon.magazine == 0) showMessage("EMPTY - TAP RELOAD")
            return
        }
        val origin = Vector3(camera.position)
        val dir = Vector3(camera.direction).nor()
        var best: Target? = null
        var bestDistance = 60f
        for (target in targets) {
            if (!target.alive) continue
            val to = Vector3(target.position).sub(origin)
            val along = to.dot(dir)
            if (along <= 0f || along > bestDistance) continue
            val closest = Vector3(origin).mulAdd(dir, along)
            val perpendicular = closest.dst(target.position)
            if (perpendicular < 0.85f) {
                best = target
                bestDistance = along
            }
        }
        best?.let {
            it.hp -= weapon.type.damage
            if (it.hp <= 0f) {
                it.alive = false
                it.model.transform.setToTranslation(0f, -100f, 0f)
                kills++
                showMessage("TARGET ELIMINATED")
            } else showMessage("HIT")
        }
    }

    private fun plantOrDefuse() {
        val nearA = player.dst(Vector3(-11f, player.y, -14f)) < 5f
        val nearB = player.dst(Vector3(11f, player.y, -15f)) < 5f
        if (!bombPlanted && (nearA || nearB)) {
            bombPlanted = true
            bombTimer = 40f
            showMessage("BOMB PLANTED - 40 SECONDS")
        } else if (bombPlanted) {
            bombPlanted = false
            showMessage("BOMB DEFUSED")
        } else showMessage("MOVE TO A OR B SITE")
    }

    private fun showMessage(s: String) {
        statusMessage = s
        messageTime = 2.5f
    }

    override fun render() {
        val dt = Gdx.graphics.deltaTime.coerceAtMost(0.05f)
        move(dt)
        weapon.update(dt)
        if (firing && weapon.canFire()) shoot()
        if (bombPlanted) {
            bombTimer -= dt
            if (bombTimer <= 0f) {
                bombPlanted = false
                showMessage("BOMB EXPLODED")
            }
        } else {
            roundTime = (roundTime - dt).coerceAtLeast(0f)
        }
        if (messageTime > 0f) messageTime -= dt
        updateCamera()

        Gdx.gl.glViewport(0, 0, Gdx.graphics.width, Gdx.graphics.height)
        Gdx.gl.glClearColor(0.52f, 0.61f, 0.68f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST)
        batch.begin(camera)
        objects.forEach { batch.render(it, env) }
        batch.end()
        drawHud()
    }

    private fun drawHud() {
        val w = Gdx.graphics.width.toFloat()
        val h = Gdx.graphics.height.toFloat()
        hud.projectionMatrix.setToOrtho2D(0f, 0f, w, h)
        hud.begin(ShapeRenderer.ShapeType.Filled)
        hud.color = Color(0f, 0f, 0f, 0.30f)
        hud.rect(12f, h - 54f, 260f, 42f)
        hud.rect(w - 180f, 12f, 168f, 142f)
        hud.rect(12f, 12f, 128f, 128f)
        hud.end()

        hud.begin(ShapeRenderer.ShapeType.Line)
        hud.color = Color.WHITE
        val cx = w / 2f
        val cy = h / 2f
        hud.line(cx - 9f, cy, cx - 3f, cy)
        hud.line(cx + 3f, cy, cx + 9f, cy)
        hud.line(cx, cy - 9f, cx, cy - 3f)
        hud.line(cx, cy + 3f, cx, cy + 9f)
        hud.color = Color(1f, 1f, 1f, 0.8f)
        hud.circle(w * 0.14f, h * 0.22f, 48f, 32)
        hud.circle(w * 0.14f + joyX * 28f, h * 0.22f + joyY * 28f, 17f, 24)
        hud.circle(w - 92f, 86f, 29f, 28) // Fire
        hud.circle(w - 92f, 32f, 22f, 24) // Reload
        hud.circle(w - 154f, 32f, 22f, 24) // Bomb
        hud.end()

        // Text is drawn with Android-independent bitmap font.
        textBatch.begin()
        font.color = Color.WHITE
        font.draw(textBatch, "CS2 MOBILE  |  DUST II  |  KILLS: $kills", 22f, h - 25f)
        font.draw(textBatch, "${weapon.type.displayName}  ${weapon.ammoText()}  [TAP TO SWITCH]", w - 390f, h - 25f)
        font.draw(textBatch, if (bombPlanted) "BOMB: ${bombTimer.toInt()}s" else "ROUND: ${roundTime.toInt()}s", w / 2f - 55f, h - 25f)
        font.draw(textBatch, "FIRE", w - 110f, 92f)
        font.draw(textBatch, "R", w - 98f, 38f)
        font.draw(textBatch, "PLANT", w - 180f, 38f)
        if (messageTime > 0f) font.draw(textBatch, statusMessage, w / 2f - 110f, h - 65f)
        font.draw(textBatch, "LAN: ${lan.status}", 22f, 24f)
        textBatch.end()
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val x = screenX.toFloat()
        val y = Gdx.graphics.height - screenY.toFloat()
        val w = Gdx.graphics.width.toFloat()
        val h = Gdx.graphics.height.toFloat()
        if (x > w - 330f && y > h - 58f) {
            weapon.cycle(1)
            showMessage("WEAPON: ${weapon.type.displayName}")
        } else if (x > w - 190f && x < w - 120f && y < 62f) {
            plantOrDefuse()
        } else if (x > w - 120f && y < 62f) {
            weapon.reload()
            showMessage("RELOADING")
        } else if (x > w - 145f && y in 62f..130f && firePointer == -1) {
            firePointer = pointer
            firing = true
        } else if (x < w * 0.45f && leftPointer == -1) {
            leftPointer = pointer
            updateJoystick(x, y, w, h)
        } else if (lookPointer == -1) {
            lookPointer = pointer
            lastLookX = x
            lastLookY = y
        }
        return true
    }

    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean {
        val x = screenX.toFloat()
        val y = Gdx.graphics.height - screenY.toFloat()
        if (pointer == leftPointer) updateJoystick(x, y, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        if (pointer == lookPointer) {
            yaw -= (x - lastLookX) * 0.18f
            pitch += (y - lastLookY) * 0.18f
            lastLookX = x
            lastLookY = y
        }
        return true
    }

    private fun updateJoystick(x: Float, y: Float, w: Float, h: Float) {
        val dx = x - w * 0.14f
        val dy = y - h * 0.22f
        val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        val scale = minOf(1f, 48f / len)
        joyX = dx / len * scale
        joyY = dy / len * scale
    }

    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        if (pointer == leftPointer) {
            leftPointer = -1
            joyX = 0f
            joyY = 0f
        }
        if (pointer == lookPointer) lookPointer = -1
        if (pointer == firePointer) {
            firePointer = -1
            firing = false
        }
        return true
    }

override fun touchCancelled(
    screenX: Int,
    screenY: Int,
    pointer: Int,
    button: Int
): Boolean {
    if (pointer == leftPointer) {
        leftPointer = -1
        joyX = 0f
        joyY = 0f
    }

    if (pointer == lookPointer) lookPointer = -1

    if (pointer == firePointer) {
        firePointer = -1
        firing = false
    }

    return true
 }

    override fun keyDown(keycode: Int): Boolean {
        when (keycode) {
            Input.Keys.R -> weapon.reload()
            Input.Keys.NUM_1 -> weapon.select(WeaponType.AK47)
            Input.Keys.NUM_2 -> weapon.select(WeaponType.AWP)
            Input.Keys.NUM_3 -> weapon.select(WeaponType.DESERT_EAGLE)
            Input.Keys.E -> plantOrDefuse()
            Input.Keys.F -> { firing = true; shoot() }
        }
        return true
    }
    override fun keyUp(keycode: Int): Boolean { if (keycode == Input.Keys.F) firing = false; return true }
    override fun keyTyped(character: Char) = false
    override fun mouseMoved(screenX: Int, screenY: Int) = false
    override fun scrolled(amountX: Float, amountY: Float): Boolean {
        weapon.cycle(if (amountY < 0) 1 else -1)
        return true
    }
    override fun resize(width: Int, height: Int) {
        camera.viewportWidth = width.toFloat()
        camera.viewportHeight = height.toFloat()
        camera.update()
    }
    override fun pause() {}
    override fun resume() {}
    override fun dispose() {
        lan.stop()
        batch.dispose()
        hud.dispose()
        font.dispose()
        textBatch.dispose()
        models.forEach { it.dispose() }
    }
}
