package com.example.ontapde3

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Work(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String,
    val startDate: String,
    val endDate: String,
    val completed: Boolean,
    val priority: String,
)
