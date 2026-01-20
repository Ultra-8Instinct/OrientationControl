package com.example.orientationcontrol.data

data class AppSettings(
    val isServiceEnabled: Boolean,
    val singleClickPrimary: Int,
    val singleClickSecondary: Int,
    val allowedOrientations: Set<Int>
)