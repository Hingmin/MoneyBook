package com.example.moneybook.data.local

import androidx.room.TypeConverter
import com.example.moneybook.ui.model.TxKind

class Converters {
    @TypeConverter
    fun kindToString(kind: TxKind): String = kind.name

    @TypeConverter
    fun stringToKind(value: String): TxKind = TxKind.valueOf(value)
}
