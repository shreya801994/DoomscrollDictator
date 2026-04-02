package com.example.doomscrolldictator

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log
import android.os.Handler
import android.os.Looper
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DictatorService : AccessibilityService() {

    // THE HIT LIST (Notice YouTube is gone from here!)
    private val forbiddenApps = listOf(
        "com.pinterest",
        "com.snapchat.android"
    )

    private val MAX_ALLOWANCE_MS = 15 * 60 * 1000L

    private var sessionStartTime = 0L
    private var currentlyInForbiddenZone = false

    private val handler = Handler(Looper.getMainLooper())
    private var timeBomb: Runnable? = null

    // THE YOUTUBE SCANNER
    private var youtubeScanner: Runnable? = null
    private var isScanningYouTube = false

    private fun getSavedTime(): Long {
        val prefs = getSharedPreferences("DictatorPrefs", Context.MODE_PRIVATE)
        return prefs.getLong("totalTimeUsed", 0L)
    }

    private fun saveTime(timeMs: Long) {
        val prefs = getSharedPreferences("DictatorPrefs", Context.MODE_PRIVATE)
        prefs.edit().putLong("totalTimeUsed", timeMs).apply()
    }

    private fun checkAndResetDailyTimer() {
        val prefs = getSharedPreferences("DictatorPrefs", Context.MODE_PRIVATE)
        val lastDate = prefs.getString("lastDate", "")
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        if (lastDate != currentDate) {
            prefs.edit().putLong("totalTimeUsed", 0L).putString("lastDate", currentDate).apply()
            Log.d("DICTATOR_LOG", "New day detected. Timer reset to 0.")
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            checkAndResetDailyTimer()

            val packageName = event.packageName?.toString() ?: return

            if (forbiddenApps.contains(packageName)) {
                // Regular hit list app opened
                stopYouTubeScanner()
                enterForbiddenZone()
            } else if (packageName == "com.google.android.youtube") {
                // YouTube opened! Start the active screen scanner
                startYouTubeScanner()
            } else {
                // Safe app or Home screen opened
                stopYouTubeScanner()
                exitForbiddenZone()
            }
        }
    }

    // --- THE YOUTUBE SURGEON LOGIC ---

    private fun startYouTubeScanner() {
        if (isScanningYouTube) return
        isScanningYouTube = true

        youtubeScanner = object : Runnable {
            override fun run() {
                val rootNode = rootInActiveWindow
                if (rootNode != null && isWatchingShorts(rootNode)) {
                    enterForbiddenZone() // We found a Short! Tick the timer.
                } else {
                    exitForbiddenZone()  // Regular video. Pause the timer.
                }

                // Scan the screen again in 1 second
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(youtubeScanner!!)
    }

    private fun stopYouTubeScanner() {
        isScanningYouTube = false
        youtubeScanner?.let { handler.removeCallbacks(it) }
    }

    // Recursively search the screen for Shorts-specific buttons
    private fun isWatchingShorts(node: AccessibilityNodeInfo): Boolean {
        val contentDesc = node.contentDescription?.toString()?.lowercase() ?: ""

        // If the screen contains any hidden button labeled for a "short"
        if (contentDesc.contains("this short") || contentDesc.contains("shorts player")) {
            return true
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null && isWatchingShorts(child)) {
                return true
            }
        }
        return false
    }

    // --- ZONE MANAGEMENT ---

    private fun enterForbiddenZone() {
        if (!currentlyInForbiddenZone) {
            currentlyInForbiddenZone = true
            sessionStartTime = System.currentTimeMillis()

            val currentTotal = getSavedTime()
            val timeLeft = MAX_ALLOWANCE_MS - currentTotal

            if (timeLeft <= 0) {
                executePunishment()
            } else {
                plantTimeBomb(timeLeft)
            }
        }
    }

    private fun exitForbiddenZone() {
        if (currentlyInForbiddenZone) {
            currentlyInForbiddenZone = false
            val timeSpentThisSession = System.currentTimeMillis() - sessionStartTime
            val newTotal = getSavedTime() + timeSpentThisSession
            saveTime(newTotal)

            timeBomb?.let { handler.removeCallbacks(it) }
        }
    }

    private fun plantTimeBomb(delayMs: Long) {
        timeBomb?.let { handler.removeCallbacks(it) }

        timeBomb = Runnable {
            saveTime(MAX_ALLOWANCE_MS)
            executePunishment()
        }
        handler.postDelayed(timeBomb!!, delayMs)
    }

    private fun executePunishment() {
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    override fun onInterrupt() {}
}