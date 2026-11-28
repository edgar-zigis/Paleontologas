package com.zigis.paleontologas.features.library.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

data class PeriodCharacteristics(
    val startInMillionYears: Double,
    val endInMillionYears: Double,
    val tropicalSeaSurfaceTemperature: List<Double>,
    val globalMeanTemperature: List<Double>,
    val atmosphericOxygen: List<Double>
)

class DoubleListConverter {
    @TypeConverter
    fun fromDoubleList(values: List<Double>): String = values.joinToString(",")

    @TypeConverter
    fun toDoubleList(value: String): List<Double> =
        if (value.isBlank()) emptyList() else value.split(',').map(String::toDouble)
}

@Entity(tableName = "periods")
data class Period(
    @PrimaryKey(autoGenerate = true) val id: Int,
    val title: String,
    val additionalTitle: String,
    val shortDescription: String,
    val description: String,
    val additionalDescription: String,
    val timeScale: String,
    val environmentDescription: String,
    val lifeFormDescription: String,
    val thumbnail: String,
    val artwork: String,
    val artworkAuthor: String,
    val map: String,
    val mapAuthor: String,
    @Embedded(prefix = "early_") val earlyPartCharacteristics: PeriodCharacteristics,
    @Embedded(prefix = "mid_") val midPartCharacteristics: PeriodCharacteristics,
    @Embedded(prefix = "late_") val latePartCharacteristics: PeriodCharacteristics
) {
    @Ignore
    var quizProgress: Int = 0
}
