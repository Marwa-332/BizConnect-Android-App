// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.local

import androidx.room.TypeConverter

/** Stores List<String> (requiredSkills, inclusions) as one text column separated by "|". */
class Converters {
    @TypeConverter
    fun fromList(value: List<String>): String = value.joinToString(separator = "|")

    @TypeConverter
    fun toList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split("|")
}
