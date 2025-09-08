package com.example.simplegamefinal

import android.view.View
import android.view.ViewGroup
import android.widget.Toast

class CollidingObjects(private val mainObject: View) {
    private val objectList: MutableList<View> = mutableListOf()

    public fun checkForCollision(objectToCheck: View): Boolean{

        return (
                objectToCheck.y + objectToCheck.height >= mainObject.y
                        &&
                            (
                            objectToCheck.x + objectToCheck.width >= mainObject.x
                                    && objectToCheck.x <= mainObject.x + mainObject.width
                            )
                )
    }
}