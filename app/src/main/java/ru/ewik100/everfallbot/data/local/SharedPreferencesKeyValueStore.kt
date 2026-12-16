package ru.ewik100.everfallbot.data.local

import android.content.Context
import ru.ewik100.everfallbot.core.repository.KeyValueStore

/** Android-адаптер локального хранилища. Сетевой доступ не используется. */
class SharedPreferencesKeyValueStore(
    context: Context,
    fileName: String = "everfall_local_store"
) : KeyValueStore {
    private val preferences = context.applicationContext.getSharedPreferences(fileName, Context.MODE_PRIVATE)

    override fun getString(key: String, defaultValue: String?): String? =
        preferences.getString(key, defaultValue)

    override fun putString(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        preferences.edit().remove(key).apply()
    }
}
