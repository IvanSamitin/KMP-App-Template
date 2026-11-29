package com.jetbrains.kmpapp.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.jetbrains.kmpapp.data.local.createDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val DataStoreModule = module {
    single<DataStore<Preferences>> {
        createDataStore(get<Context>())
    }
}