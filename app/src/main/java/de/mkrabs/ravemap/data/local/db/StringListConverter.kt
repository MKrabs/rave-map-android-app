package de.mkrabs.ravemap.data.local.db

import androidx.room.TypeConverter

class StringListConverter {

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return value.joinToString(separator = "\u001F") // Unit Separator char
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        if (value.isEmpty()) return emptyList()
        return value.split("\u001F")
    }
}
