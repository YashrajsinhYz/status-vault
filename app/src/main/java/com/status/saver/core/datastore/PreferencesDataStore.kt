package com.status.saver.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.status.saver.domain.model.SortOrder
import com.status.saver.domain.model.ThemeMode
import com.status.saver.domain.model.UserPreferences
import com.status.saver.domain.model.WhatsAppSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "status_vault_prefs")

@Singleton
class PreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_SORT_ORDER = stringPreferencesKey("default_sort_order")
        val WHATSAPP_TREE_URI = stringPreferencesKey("whatsapp_tree_uri")
        val WHATSAPP_BUSINESS_TREE_URI = stringPreferencesKey("whatsapp_business_tree_uri")
        val ACTIVE_SOURCE = stringPreferencesKey("active_source")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            val themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM
            val sortOrder = prefs[Keys.DEFAULT_SORT_ORDER]?.let { runCatching { SortOrder.valueOf(it) }.getOrNull() }
                ?: SortOrder.NEWEST
            val activeSource = prefs[Keys.ACTIVE_SOURCE]?.let { runCatching { WhatsAppSource.valueOf(it) }.getOrNull() }
                ?: WhatsAppSource.WHATSAPP
            UserPreferences(
                themeMode = themeMode,
                defaultSortOrder = sortOrder,
                whatsappTreeUri = prefs[Keys.WHATSAPP_TREE_URI],
                whatsappBusinessTreeUri = prefs[Keys.WHATSAPP_BUSINESS_TREE_URI],
                activeSource = activeSource,
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                preferredLanguage = prefs[Keys.PREFERRED_LANGUAGE] ?: "System"
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDefaultSortOrder(order: SortOrder) {
        context.dataStore.edit { it[Keys.DEFAULT_SORT_ORDER] = order.name }
    }

    suspend fun setActiveSource(source: WhatsAppSource) {
        context.dataStore.edit { it[Keys.ACTIVE_SOURCE] = source.name }
    }

    suspend fun setTreeUri(source: WhatsAppSource, uriString: String?) {
        val key = when (source) {
            WhatsAppSource.WHATSAPP -> Keys.WHATSAPP_TREE_URI
            WhatsAppSource.WHATSAPP_BUSINESS -> Keys.WHATSAPP_BUSINESS_TREE_URI
        }
        context.dataStore.edit { prefs ->
            if (uriString == null) prefs.remove(key) else prefs[key] = uriString
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setPreferredLanguage(language: String) {
        context.dataStore.edit { it[Keys.PREFERRED_LANGUAGE] = language }
    }
}
