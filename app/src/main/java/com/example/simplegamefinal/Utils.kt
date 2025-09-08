package com.example.simplegamefinal

import android.content.Context
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.delay

fun createAndAddCustomBox(
    context: Context,
    parent: ViewGroup,
    sizeDp: Int = 60, // Default size
    backgroundColor: Int = Color.Black.toArgb(), // Default color (using Android's Color)
    x: Float = 0f,
): View {
    val customBox = View(context) // 1. Create a generic View using the passed context

    // Convert dp to pixels for LayoutParams
    val sizePx = (sizeDp * context.resources.displayMetrics.density).toInt()

    // 2. Set LayoutParams - Assuming parent is FrameLayout for gravity usage
    // If parent can be other types, you might need more flexible LayoutParam creation
    val boxParams = FrameLayout.LayoutParams(
        sizePx, // Width in pixels
        sizePx  // Height in pixels
    )

    customBox.layoutParams = boxParams

    // 3. Customize the View
    customBox.setBackgroundColor(backgroundColor)
    customBox.id = View.generateViewId() // Generate a unique ID
    customBox.tag = "obstacle"

    // Example: Add an OnClickListener directly here if it's always the same
    customBox.setOnClickListener {
        // it.setBackgroundColor(AndroidColor.CYAN) // Example: Change color on click
        // Or call a lambda passed as a parameter for more flexibility
    }

    // 4. Add to parent
    parent.addView(customBox)

    customBox.y = 0f - sizePx
    customBox.x = x


    return customBox // Return the created view if the caller needs a reference

}
