package com.khaledamin.memorygame.domain.model

data class Level(
    val id:String,
    val number: Int,
    val environmentId: String,
    val title: String,
    val pairCount: Int,
    val turnTarget: Int,
    val timeTargetSeconds: Int
)