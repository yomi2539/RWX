package io.github.rwx.mod.impl

import io.github.rwx.Preference
import io.github.rwx.PreferenceStorage
import io.github.rwx.mod.api.ModPreferences

internal class ModPreferencesImpl(
    private val storage: PreferenceStorage?,
    modId: String,
) : ModPreferences {
    private val lock = Any()
    private val preference: Preference = storage?.preference("mod.$modId") ?: error("Storage not set")

    override fun getBoolean(key: String, default: Boolean): Boolean = synchronized(lock) {
        preference.getBoolean(key, default)
    }

    override fun getInt(key: String, default: Int): Int = synchronized(lock) {
        preference.getInt(key, default)
    }

    override fun getLong(key: String, default: Long): Long = synchronized(lock) {
        preference.getLong(key, default)
    }

    override fun getFloat(key: String, default: Float): Float = synchronized(lock) {
        preference.getFloat(key, default)
    }

    override fun getString(key: String, default: String): String = synchronized(lock) {
        preference.getString(key, default) ?: default
    }

    override fun putBoolean(key: String, value: Boolean) {
        synchronized(lock) {
            preference.putBoolean(key, value)
            storage?.flush()
        }
    }

    override fun putInt(key: String, value: Int) {
        synchronized(lock) {
            preference.putInt(key, value)
            storage?.flush()
        }
    }

    override fun putLong(key: String, value: Long) {
        synchronized(lock) {
            preference.putLong(key, value)
            storage?.flush()
        }
    }

    override fun putFloat(key: String, value: Float) {
        synchronized(lock) {
            preference.putFloat(key, value)
            storage?.flush()
        }
    }

    override fun putString(key: String, value: String) {
        synchronized(lock) {
            preference.putString(key, value)
            storage?.flush()
        }
    }

    override fun contains(key: String): Boolean = synchronized(lock) {
        preference.contains(key)
    }

    override fun remove(key: String) {
        synchronized(lock) {
            preference.remove(key)
            storage?.flush()
        }
    }

    override fun flush() {
        synchronized(lock) {
            storage?.flush()
        }
    }

}
