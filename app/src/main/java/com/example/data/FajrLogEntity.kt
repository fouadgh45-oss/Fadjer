package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fajr_logs")
data class FajrLogEntity(
    /** ISO date key formatted as yyyy-MM-dd (local calendar date). */
    @PrimaryKey val dateKey: String,
    /** When the user confirmed waking up for Fajr. */
    val confirmedAtMillis: Long,
    /** Optional saved URI/path of captured or selected dawn photo. */
    val photoUri: String? = null,
    /** Number of times the user shared encouragement on this day. */
    val sharedCount: Int = 0
)
