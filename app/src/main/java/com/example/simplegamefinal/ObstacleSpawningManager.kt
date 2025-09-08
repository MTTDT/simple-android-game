package com.example.simplegamefinal

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.add
import kotlin.random.Random

// Assuming GameManager and GameState are globally accessible as before
// object GameManager { ... }
// enum class GameState { ... }

@RequiresApi(Build.VERSION_CODES.Q) // Because it uses ObjectMovementControls indirectly
class ObstacleSpawningManager(
    private val context: Context,
    private val touchableView: ViewGroup,
    private val collisionDetection: CollidingObjects,
    private val spawnIntervalMillis: Long = 2000L
) {

    private val spawnHandler = Handler(Looper.getMainLooper())
    private var isSpawning = false

    private val spawnRunnable = object : Runnable {
        override fun run() {
            if (isSpawning && GameManager.currentGameState == GameState.PLAY) {
                spawnSingleObstacle()
                spawnHandler.postDelayed(this, spawnIntervalMillis)
            } else {
                // If not spawning or game not in PLAY state, stop the handler loop
                isSpawning = false
            }
        }
    }

    fun startSpawning() {
        if (!isSpawning && GameManager.currentGameState == GameState.PLAY) {
            isSpawning = true
            spawnHandler.removeCallbacks(spawnRunnable) // Ensure no duplicates
            spawnHandler.post(spawnRunnable) // Start immediately or with initial delay
            // spawnHandler.postDelayed(spawnRunnable, spawnIntervalMillis) // If you want an initial delay
        }
    }

    fun stopSpawning() {
        if (isSpawning) {
            isSpawning = false
            spawnHandler.removeCallbacks(spawnRunnable)
        }
    }

    private fun spawnSingleObstacle() {
        val parentWidth = touchableView.width
        val obstacleSizeDp = 70 // You can make this configurable
        val obstacleSizePx = (obstacleSizeDp * context.resources.displayMetrics.density).toInt()

        val randomX = if (parentWidth > obstacleSizePx) {
            Random.nextInt(parentWidth - obstacleSizePx).toFloat()
        } else {
            0f
        }

        val newObstacleView = createAndAddCustomBox( // Assuming createAndAddCustomBox is a global util function
            context = context,
            parent = touchableView,
            sizeDp = obstacleSizeDp,
            x = randomX
            // You might want to pass different colors or other params for obstacles
        )

        // Create and configure the movement controller for this new obstacle
        ObjectMovementControls(
            context = context,
            touchableView = touchableView,
            objectToMove = newObstacleView,
            movementSpeed = 7f, // Configurable
            enableFreeFall = true,
            enableVerticalMovement = true,
            collisionDetection = collisionDetection // If ObjectMovementControls needs it directly
        )
    }


    fun removeObstacles() {
        for (i in touchableView.childCount - 1 downTo 0) {
            val child = touchableView.getChildAt(i)
            val tag = child.tag
            if (tag == "obstacle") {
                touchableView.removeViewAt(i)
            }
        }
    }


    fun cleanup() {
        stopSpawning()
        spawnHandler.removeCallbacksAndMessages(null)
    }
}
