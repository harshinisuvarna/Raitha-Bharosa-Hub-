package com.rbh.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey val id: String,
    val date: Long,
    val crop: String,
    val sowingIndex: Int,
    val status: String,
    val npkN: Int,
    val npkP: Int,
    val npkK: Int,
    val moisture: Int,
    val observation: String
)
