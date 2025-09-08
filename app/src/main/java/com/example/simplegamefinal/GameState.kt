package com.example.simplegamefinal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
enum class GameState {
    IDLE, PAUSED, PLAY, FINISH, LOST
}

object GameManager{
    var currentGameState: GameState by mutableStateOf(GameState.IDLE)
        private set
    fun startGame(){
        currentGameState = GameState.PLAY
    }
    fun pauseGame(){
        currentGameState = GameState.PAUSED
    }
    fun gameOver(){
        currentGameState = GameState.LOST
    }


}