package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "preferences")
data class BankPreference(
    @PrimaryKey val key: String,
    val value: String
)
