package com.example.simplegamefinal

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import kotlin.math.abs

// Renamed file to ObjectMovementController.kt for clarity
// Made it a class for better organization and state management

@RequiresApi(Build.VERSION_CODES.Q)
class ObjectMovementControls(
    private val context: Context, // Context is needed for ViewConfiguration
    private val touchableView: ViewGroup,
    private val objectToMove: View,
    private val movementSpeed: Float = 5f,
    private val updateIntervalMillis: Long = 16L,
    private val enableVerticalMovement: Boolean = false,
    private val enableHorizontalMovement: Boolean = true,
    private val enableFreeFall: Boolean = false,
    private val sideAcceleration: Float = 0f,
    private val collisionDetection: CollidingObjects
) {

    private var downEventX: Float = 0f
    private var downEventY: Float = 0f
    private var downEventTime: Long = 0
    private var currentSpeed = movementSpeed

    // currentMovementDirection is now a local property of this controller
    var currentMovementDirection = MovementDirection.NONE
        private set // Allow external read but internal set

    private val uiUpdateHandler = Handler(Looper.getMainLooper())

    private val movementRunnable = object : Runnable {
        override fun run() {
            if (currentMovementDirection != MovementDirection.NONE) {
                // Ensure views are still valid (e.g., activity not destroyed)
                if (touchableView.width == 0 || objectToMove.width == 0) {
                    if (touchableView.isAttachedToWindow && objectToMove.isAttachedToWindow) {
                        uiUpdateHandler.postDelayed(this, updateIntervalMillis)
                    }
                    return
                }

                when (currentMovementDirection) {
                    MovementDirection.LEFT -> {
                        if (enableHorizontalMovement) {
                            if(objectToMove.x < 0) currentMovementDirection = MovementDirection.NONE
                            else {
                                objectToMove.x -= currentSpeed
                                currentSpeed += sideAcceleration
                            }

                        }
                    }
                    MovementDirection.RIGHT -> {
                        if (enableHorizontalMovement) {
                            if(objectToMove.x > touchableView.width - objectToMove.height) currentMovementDirection = MovementDirection.NONE
                            else {
                                objectToMove.x += currentSpeed
                                currentSpeed += sideAcceleration
                            }
                        }
                    }
                    MovementDirection.UP -> {
                        if(objectToMove.y < 0) currentMovementDirection = MovementDirection.NONE
                        else objectToMove.y -= movementSpeed
                    }
                    MovementDirection.DOWN -> {
                        if (enableVerticalMovement) {
                            val height = objectToMove.height

                            if(enableFreeFall) {

                                if(collisionDetection.checkForCollision(objectToMove)){
                                    touchableView.removeView(objectToMove)
                                    Log.d("Collision state", "true - with object")


                                    stopMovement()
                                    GameManager.gameOver()

                                    return
                                }
                                if (objectToMove.y > touchableView.height){
                                    touchableView.removeView(objectToMove)
                                    Log.d("Collision state", "true - with screen")



                                    stopMovement()
                                    return
                                }
                                else objectToMove.y += movementSpeed
                            }
                            else{
                                if(objectToMove.y > touchableView.height - height) currentMovementDirection = MovementDirection.NONE
                                else objectToMove.y += movementSpeed
                            }

                        }
                    }
                    MovementDirection.NONE -> { /* No ongoing movement */ }
                }
                // Continue moving if a direction is set
                if (currentMovementDirection != MovementDirection.NONE) {
                    uiUpdateHandler.postDelayed(this, updateIntervalMillis)
                }
            }
        }
    }

    private val touchSlop: Int = ViewConfiguration.get(context).scaledTouchSlop
    private val tapTimeout: Int = ViewConfiguration.getTapTimeout()

    init {

        if (enableFreeFall){
            initializeFall()
            uiUpdateHandler.removeCallbacks(movementRunnable) // Ensure no duplicates
            uiUpdateHandler.post(movementRunnable)


        }
        else{
            setupTouchListener()

        }

    }

    @RequiresApi(Build.VERSION_CODES.Q)
    @SuppressLint("ClickableViewAccessibility")
    private fun setupTouchListener() {
        touchableView.setOnTouchListener { view, event ->
            val touchX = event.x
            val touchY = event.y
            val viewWidth = view.width
            val viewHeight = view.height

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downEventX = touchX
                    downEventY = touchY
                    downEventTime = System.currentTimeMillis()

                    if (viewWidth > 0 && viewHeight > 0) {

                        if (enableVerticalMovement) {
                            val horizontalMid = viewWidth / 2f
                            val verticalMid = viewHeight / 2f
                            if (abs(touchX - horizontalMid) > abs(touchY - verticalMid)) {
                                currentMovementDirection = if (touchX > horizontalMid) MovementDirection.RIGHT else MovementDirection.LEFT
                            } else {
                                currentMovementDirection = if (touchY > verticalMid) MovementDirection.DOWN else MovementDirection.UP
                            }
                        } else {
                            currentMovementDirection = if (touchX > viewWidth / 2) MovementDirection.RIGHT else MovementDirection.LEFT
                        }

                        uiUpdateHandler.removeCallbacks(movementRunnable)
                        uiUpdateHandler.post(movementRunnable)
                    }
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (viewWidth > 0 && viewHeight > 0) {
                        // Update direction if finger moves significantly to another "zone"
                        val newDirection: MovementDirection
                        if (enableVerticalMovement) {
                            val horizontalMid = viewWidth / 2f
                            val verticalMid = viewHeight / 2f
                            newDirection = if (abs(touchX - horizontalMid) > abs(touchY - verticalMid)) {
                                if (touchX > horizontalMid) MovementDirection.RIGHT else MovementDirection.LEFT
                            } else {
                                if (touchY > verticalMid) MovementDirection.DOWN else MovementDirection.UP
                            }
                        } else {
                            newDirection = if (touchX > viewWidth / 2) MovementDirection.RIGHT else MovementDirection.LEFT
                        }

                        if (newDirection != currentMovementDirection) {
                            currentMovementDirection = newDirection
                            // The movementRunnable will pick up the new direction and update color.
                            // If not already running, restart it (optional, depends on desired behavior)
                            if (!uiUpdateHandler.hasCallbacks(movementRunnable)) {
                                uiUpdateHandler.post(movementRunnable)
                            }
                        }
                    }
                    true // Consume event
                }
                MotionEvent.ACTION_UP -> {
                    stopMovement() // Clear direction and stop runnable

                    val timeSinceDown = System.currentTimeMillis() - downEventTime
                    val distanceMovedX = abs(touchX - downEventX)
                    val distanceMovedY = abs(touchY - downEventY)

                    if (timeSinceDown < tapTimeout && distanceMovedX < touchSlop && distanceMovedY < touchSlop) {
                        view.performClick() // For accessibility and standard click handling
                    }
                    // Optionally reset object color to a default state
                    // objectToMove.setBackgroundColor(android.graphics.Color.DKGRAY)
                    true // Consume event
                }
                else -> false // Don't consume other events
            }
        }

        // It's good practice for the touchable view itself to be clickable
        // if it's intercepting all touch events that could lead to a click.
        touchableView.isClickable = true
        touchableView.setOnClickListener {
            // This ensures accessibility services can recognize it as clickable.
            // Actual click logic (if any specific to the area itself) could go here,
            // but for controlling an object, performClick() in ACTION_UP is key.
            // android.util.Log.d("ObjectMovementController", "TouchableView area clicked")
        }
    }



    private fun initializeFall(){
        currentMovementDirection = MovementDirection.DOWN
    }

    /**
     * Call this to explicitly stop the object's movement and clear pending updates,
     * for example, when the activity is paused.
     */
    fun stopMovement() {
        currentSpeed = movementSpeed
        currentMovementDirection = MovementDirection.NONE
        uiUpdateHandler.removeCallbacks(movementRunnable)
    }

    /**
     * Call this to resume movement if it was previously active and should continue.
     * Note: For touch-driven, typically movement restarts on new ACTION_DOWN.
     * This might be useful if you have a non-touch trigger to resume a known direction.
     */
    fun resumeMovementIfActive() {
        if (currentMovementDirection != MovementDirection.NONE && !uiUpdateHandler.hasCallbacks(movementRunnable)) {
            uiUpdateHandler.post(movementRunnable)
        }
    }
}
