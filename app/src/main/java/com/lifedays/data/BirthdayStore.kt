package com.lifedays.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.birthdayDataStore: DataStore<Preferences> by
    preferencesDataStore(name = "lifedays_settings")

/**
 * 用 DataStore 记住用户自己的生日，冷启动直接回到那一天，不必每次重新滚。
 */
class BirthdayStore(private val context: Context) {

    private val birthdayKey = stringPreferencesKey("birthday")

    val birthday: Flow<LocalDate?> = context.birthdayDataStore.data.map { prefs ->
        prefs[birthdayKey]?.let { raw ->
            runCatching { LocalDate.parse(raw) }.getOrNull()
        }
    }

    suspend fun load(): LocalDate? = birthday.first()

    suspend fun save(date: LocalDate) {
        context.birthdayDataStore.edit { it[birthdayKey] = date.toString() }
    }
}
