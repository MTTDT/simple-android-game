package com.example.simplegamefinal

import android.content.Intent
import android.os.Bundle
import android.widget.Button // Assuming you add a button
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // You'll need a layout for MainActivity, e.g., activity_main.xml
        // This layout would typically contain a button to start GameActivity.
        setContentView(R.layout.activity_main) // Make sure this layout exists and is simple

        val startGameButton: Button? = findViewById(R.id.playBtn) // Assuming you have this button

        startGameButton?.setOnClickListener {
            val intent = Intent(this, GameActivity::class.java)
            startActivity(intent)
        }

        // If you want to launch GameActivity directly without a button for now:
        // val intent = Intent(this, GameActivity::class.java)
        // startActivity(intent)
        // finish() // Optional: if you don't want MainActivity in the back stack
    }
}
