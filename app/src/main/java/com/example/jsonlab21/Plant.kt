package com.example.jsonlab21

data class Care(
    val water: String,
    val light: String
)

data class Plant(
    val id: Int,
    val name: String,
    val heightCm: Int,
    val flowering: Boolean,
    val care: Care,
    val colors: List<String>
)