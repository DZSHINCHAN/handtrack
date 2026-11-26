package com.handvision.app.analysis

import kotlin.math.hypot

/**
 * Removes jitter from landmarks. Slow movement is smoothed strongly, fast movement
 * is followed almost immediately, so the skeleton feels steady but not laggy.
 */
class LandmarkSmoother(private val minAlpha: Float, private val maxAlpha: Float = 0.95f) {
    private var previous: List<Pt>? = null

    fun smooth(current: List<Pt>): List<Pt> {
        val prev = previous
        if (prev == null || prev.size != current.size) {
            previous = current
            return current
        }
        val out = ArrayList<Pt>(current.size)
        for (i in current.indices) {
            val c = current[i]; val o = prev[i]
            val d = hypot(c.x - o.x, c.y - o.y)
            val a = minAlpha + (maxAlpha - minAlpha) * (d / 0.05f).coerceIn(0f, 1f)
            out += Pt(o.x + (c.x - o.x) * a, o.y + (c.y - o.y) * a, o.z + (c.z - o.z) * a)
        }
        previous = out
        return out
    }

    fun reset() { previous = null }
}

/**
 * Stops the displayed gesture flickering. A new gesture only becomes "current"
 * after it wins [switchVotes] of the last [window] frames.
 */
class GestureSmoother(private val window: Int = 8, private val switchVotes: Int = 5) {
    private val history = ArrayDeque<Pair<Gesture, Float>>()

    var stable: Gesture = Gesture.NONE
        private set
    var confidence: Float = 0f
        private set

    fun update(gesture: Gesture, conf: Float): Gesture {
        history.addLast(gesture to conf)
        while (history.size > window) history.removeFirst()

        val counts = history.groupingBy { it.first }.eachCount()
        val top = counts.maxByOrNull { it.value }
        if (top != null) {
            val needed = minOf(switchVotes, maxOf(3, history.size))
            if (top.key != stable && top.value >= needed) stable = top.key
        }
        val mine = history.filter { it.first == stable }
        confidence = if (mine.isEmpty() || stable == Gesture.NONE) 0f
        else (mine.map { it.second }.average().toFloat() * mine.size / history.size)
        return stable
    }

    fun reset() {
        history.clear(); stable = Gesture.NONE; confidence = 0f
    }
}
