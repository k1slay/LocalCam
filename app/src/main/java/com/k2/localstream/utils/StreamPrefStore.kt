package com.k2.localstream.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class StreamPref(
    val host: String,
    val port: String,
    val name: String,
    val internalServer: Boolean,
) {

    val toUrl: String
        get() = if (internalServer) {
            "$STREAM_PROTOCOL://127.0.0.1:${port}/${name}"
        } else {
            "$STREAM_PROTOCOL://${host}:${port}/${name}"
        }

    companion object {
        val DEFAULT = StreamPref(
            host = StreamPrefStoreImpl.HOST_DEFAULT,
            port = StreamPrefStoreImpl.PORT_DEFAULT,
            name = StreamPrefStoreImpl.NAME_DEFAULT,
            internalServer = StreamPrefStoreImpl.INTERNAL_SERVER_DEFAULT
        )
    }
}

data class WatchPref(
    val host: String,
    val port: String,
    val name: String,
    val id: String = "internal",
) {
    val toUrl: String
        get() = "$STREAM_PROTOCOL://${host}:${port}/${name}"

    companion object {
        val DEFAULT = WatchPref(
            host = StreamPrefStoreImpl.HOST_DEFAULT,
            port = StreamPrefStoreImpl.WATCH_PORT_DEFAULT,
            name = StreamPrefStoreImpl.NAME_DEFAULT,
        )
    }
}

interface StreamPrefStore {
    suspend fun setStreamHost(host: String)
    suspend fun setStreamPort(port: String)
    suspend fun setStreamName(name: String)
    suspend fun internalServer(enabled: Boolean)
    suspend fun setWatchHost(host: String)
    suspend fun setWatchPort(port: String)
    suspend fun setWatchName(name: String)
    val streamPrefs: Flow<StreamPref>
    val watchPrefs: Flow<WatchPref>
}


@Singleton
class StreamPrefStoreImpl @Inject internal constructor(
    @ApplicationContext private val context: Context
) : StreamPrefStore {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = PREF_FILE)

    override val streamPrefs: Flow<StreamPref> = context.dataStore.data.map { prefs ->
        StreamPref(
            host = prefs[stringPreferencesKey(PREF_HOST)] ?: HOST_DEFAULT,
            port = prefs[stringPreferencesKey(PREF_PORT)] ?: PORT_DEFAULT,
            name = prefs[stringPreferencesKey(PREF_NAME)] ?: NAME_DEFAULT,
            internalServer = prefs[booleanPreferencesKey(PREF_INTERNAL_SERVER)] ?: INTERNAL_SERVER_DEFAULT
        )
    }

    override val watchPrefs: Flow<WatchPref> = context.dataStore.data.map { prefs ->
        WatchPref(
            host = prefs[stringPreferencesKey(PREF_WATCH_HOST)] ?: HOST_DEFAULT,
            port = prefs[stringPreferencesKey(PREF_WATCH_PORT)] ?: WATCH_PORT_DEFAULT,
            name = prefs[stringPreferencesKey(PREF_WATCH_NAME)] ?: NAME_DEFAULT,
        )
    }

    override suspend fun internalServer(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[booleanPreferencesKey(PREF_INTERNAL_SERVER)] = enabled
        }
    }

    override suspend fun setStreamHost(host: String) {
        context.dataStore.edit { prefs ->
            prefs[stringPreferencesKey(PREF_HOST)] = host
        }
    }

    override suspend fun setStreamPort(port: String) {
        context.dataStore.edit { prefs ->
            prefs[stringPreferencesKey(PREF_PORT)] = port
        }
    }

    override suspend fun setStreamName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[stringPreferencesKey(PREF_NAME)] = name
        }
    }

    override suspend fun setWatchHost(host: String) {
        context.dataStore.edit { prefs ->
            prefs[stringPreferencesKey(PREF_WATCH_HOST)] = host
        }
    }

    override suspend fun setWatchPort(port: String) {
        context.dataStore.edit { prefs ->
            prefs[stringPreferencesKey(PREF_WATCH_PORT)] = port
        }
    }

    override suspend fun setWatchName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[stringPreferencesKey(PREF_WATCH_NAME)] = name
        }
    }

    companion object {
        const val PREF_FILE = "stream_settings"
        const val PREF_HOST = "stream_host"
        const val PREF_PORT = "stream_port"
        const val PREF_NAME = "stream_name"
        const val PREF_INTERNAL_SERVER = "stream_internal_server"

        const val PREF_WATCH_HOST = "watch_host"
        const val PREF_WATCH_PORT = "watch_port"
        const val PREF_WATCH_NAME = "watch_name"
        const val HOST_DEFAULT = "192.168.0.110"
        const val PORT_DEFAULT = "8554"
        const val INTERNAL_SERVER_DEFAULT = false
        const val WATCH_PORT_DEFAULT = "8889"
        const val NAME_DEFAULT = "cam"
    }

}
