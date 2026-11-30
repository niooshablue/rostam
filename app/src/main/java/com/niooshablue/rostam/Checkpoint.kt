package com.niooshablue.rostam

class Checkpoint(val x: Float, val groundY: Float) {
    var activated = false
        private set

    fun activate() {
        activated = true
    }
}
