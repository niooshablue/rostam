package com.niooshablue.rostam

import android.graphics.RectF

class LevelManager(val worldNumber: Int) {
    val width = 6000f
    val platforms = ArrayList<Platform>()
    val collectibles = ArrayList<Collectible>()
    val enemies = ArrayList<Enemy>()
    val checkpoints = ArrayList<Checkpoint>()
    val pits = listOf(
        RectF(1500f, 660f, 1650f, 900f),
        RectF(3000f, 660f, 3160f, 900f),
        RectF(4600f, 660f, 4790f, 900f)
    )
    val goal = RectF(5790f, 460f, 5900f, 660f)

    init {
        ground(0f, 1500f)
        ground(1650f, 3000f)
        ground(3160f, 4600f)
        ground(4790f, 6000f)

        platform(880f, 520f, 200f)
        platform(1200f, 410f, 180f)
        platform(1750f, 500f, 220f)
        platform(2150f, 390f, 180f)
        platform(2700f, 500f, 220f)
        platform(3250f, 500f, 220f)
        platform(3650f, 400f, 190f)
        platform(4050f, 490f, 210f)
        platform(5000f, 500f, 220f)
        platform(5420f, 390f, 220f)

        moving(4590f, 560f, 160f, 1, 120f, 1.2f)
        moving(2450f, 470f, 150f, 2, 90f, 1.5f)

        coinRow(480f, 590f, 3)
        coin(930f, 470f)
        coin(980f, 470f)
        coin(1300f, 360f)
        coinRow(1900f, 590f, 3)
        coin(1830f, 450f)
        coin(1890f, 450f)
        coin(2200f, 340f)
        coin(2260f, 340f)
        coin(2520f, 380f)
        coin(2780f, 450f)
        coin(2840f, 450f)
        coin(3000f, 500f)
        coin(3060f, 460f)
        coin(3120f, 500f)
        coin(3300f, 450f)
        coin(3360f, 450f)
        coin(3700f, 350f)
        coin(3760f, 350f)
        coin(4110f, 440f)
        coin(4170f, 440f)
        coin(4350f, 590f)
        coin(4410f, 590f)
        coin(4620f, 520f)
        coin(4680f, 480f)
        coin(4740f, 520f)
        coin(4950f, 590f)
        coin(5010f, 590f)
        coin(5060f, 450f)
        coin(5120f, 450f)
        coin(5470f, 340f)
        coin(5530f, 340f)
        coin(5700f, 590f)
        coin(5750f, 590f)

        collectibles.add(Collectible(1290f, 300f, 1))
        collectibles.add(Collectible(2520f, 300f, 1))
        collectibles.add(Collectible(5470f, 260f, 1))

        enemy(0, 1050f, 940f, 1450f)
        enemy(0, 2300f, 2150f, 2950f)
        enemy(0, 3450f, 3260f, 4100f)
        enemy(0, 5150f, 4850f, 5700f)
        enemy(1, 1550f, 1400f, 1900f)
        enemy(1, 3350f, 3200f, 3700f)
        enemy(1, 4400f, 4150f, 4700f)

        checkpoints.add(Checkpoint(2300f, 660f))
        checkpoints.add(Checkpoint(4200f, 660f))
    }

    private fun ground(x1: Float, x2: Float) {
        platforms.add(Platform(x1, 660f, x2 - x1, 220f))
    }

    private fun platform(x: Float, y: Float, w: Float) {
        platforms.add(Platform(x, y, w, 28f))
    }

    private fun moving(x: Float, y: Float, w: Float, axis: Int, range: Float, speed: Float) {
        val p = Platform(x, y, w, 26f)
        p.moveAxis = axis
        p.moveRange = range
        p.moveSpeed = speed
        platforms.add(p)
    }

    private fun coin(x: Float, y: Float) {
        collectibles.add(Collectible(x, y, 0))
    }

    private fun coinRow(x: Float, y: Float, n: Int) {
        for (i in 0 until n) coin(x + i * 60f, y)
    }

    private fun enemy(type: Int, x: Float, patrolLeft: Float, patrolRight: Float) {
        val y = if (type == 0) 660f - 84f else 260f
        enemies.add(Enemy(type, x, y, patrolLeft, patrolRight))
    }

    fun update(dt: Float) {
        for (p in platforms) p.update(dt)
        for (e in enemies) e.update(dt)
    }
}
