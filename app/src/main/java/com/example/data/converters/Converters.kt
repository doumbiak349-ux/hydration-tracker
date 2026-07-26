package com.example.data.converters

import androidx.room.TypeConverter
import com.example.data.model.BeverageType

class Converters {
    @TypeConverter
    fun fromBeverageType(beverageType: BeverageType): String {
        return beverageType.name
    }

    @TypeConverter
    fun toBeverageType(value: String): BeverageType {
        return try {
            BeverageType.valueOf(value)
        } catch (e: Exception) {
            BeverageType.WATER
        }
    }
}
