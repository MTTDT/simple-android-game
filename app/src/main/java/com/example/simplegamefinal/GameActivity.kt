package com.example.simplegamefinal

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import android.widget.FrameLayout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.text
import androidx.core.util.TypedValueCompat.dpToPx
import androidx.lifecycle.observe
import kotlin.text.clear

class GameActivity : ComponentActivity() {


    private lateinit var mainObject: View
    private lateinit var touchableView: ViewGroup
    private lateinit var collisionDetection: CollidingObjects // Or whatever your TextView is for
    private lateinit var obstacleSpawningManager: ObstacleSpawningManager


    private var objectMovementController: ObjectMovementControls? = null // Hold the controller instance
    private val gameStateChecker = object : Runnable {
        @RequiresApi(Build.VERSION_CODES.Q)
        override fun run() {
            if (GameManager.currentGameState == GameState.LOST) {
                obstacleSpawningManager.removeObstacles()

                val intent = Intent(this@GameActivity, MainActivity::class.java)
                startActivity(intent)
                finish() // prevent going back to the game
            } else {
                // Keep checking every 200ms
                handler.postDelayed(this, 200)
            }
        }
    }

    private val handler = android.os.Handler()
    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        GameManager.startGame()

        setContentView(R.layout.activity_game)

        mainObject = findViewById(R.id.main_object)
        touchableView = (findViewById<ViewGroup>(android.R.id.content)).getChildAt(0) as ViewGroup // Assuming root is the touchable area

//        // Initialize the controller
        collisionDetection = CollidingObjects(mainObject)

        ObjectMovementControls(
            context = this, // Pass activity context
            touchableView = touchableView,
            objectToMove = mainObject,
            movementSpeed = 7f, // Optional: customize speed
            enableVerticalMovement = false, // Set to true if you want UP/DOWN]
            sideAcceleration = 0.2f,
            collisionDetection = collisionDetection
        )

        obstacleSpawningManager = ObstacleSpawningManager(
            context = this,
            touchableView = touchableView,
            collisionDetection = collisionDetection,
            spawnIntervalMillis = 1500L // Example: override default interval
        )

        startGame()
        handler.post(gameStateChecker)



    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(gameStateChecker) // avoid memory leaks
    }
    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onPause() {
        super.onPause()
        objectMovementController?.stopMovement()
    }

    override fun onResume() {
        super.onResume()

    }
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun startGame() {
        GameManager.startGame()

        obstacleSpawningManager.startSpawning()
    }



    // Optional: If you need to clean up more (e.g., if controller had complex resources)
    // override fun onDestroy() {
    //     objectMovementController?.stopMovement() // Ensure it's stopped
    //     objectMovementController = null
    //     super.onDestroy()
    // }
}

