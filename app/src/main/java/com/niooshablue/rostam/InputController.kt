package com.niooshablue.rostam

import kotlin.math.hypot

class InputController {
    enum class Button { LEFT, RIGHT, JUMP, ATTACK, PAUSE }

    var leftHeld = false
        private set
    var rightHeld = false
        private set
    var jumpPressed = false
    var attackPressed = false

    private val pointerButtons = HashMap<Int, Button>()

    private fun hitTest(x: Float, y: Float): Button? = when {
        hypot(x - 100f, y - 640f) < 62f -> Button.LEFT
        hypot(x - 240f, y - 640f) < 62f -> Button.RIGHT
        hypot(x - 1170f, y - 640f) < 66f -> Button.JUMP
        hypot(x - 1035f, y - 640f) < 60f -> Button.ATTACK
        hypot(x - 1215f, y - 60f) < 44f -> Button.PAUSE
        else -> null
    }

    fun onTouchDown(id: Int, x: Float, y: Float): Button? {
        val b = hitTest(x, y) ?: return null
        pointerButtons[id] = b
        when (b) {
            Button.LEFT -> leftHeld = true
            Button.RIGHT -> rightHeld = true
            Button.JUMP -> jumpPressed = true
            Button.ATTACK -> attackPressed = true
            Button.PAUSE -> {}
        }
        return b
    }

    fun onTouchUp(id: Int) {
        when (pointerButtons.remove(id)) {
            Button.LEFT -> leftHeld = false
            Button.RIGHT -> rightHeld = false
            else -> {}
        }
    }

    fun clear() {
        pointerButtons.clear()
        leftHeld = false
        rightHeld = false
        jumpPressed = false
        attackPressed = false
    }
}
