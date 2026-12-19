package io.github.rwx.di

import io.github.rwx.PlatformStorage
import io.github.rwx.PreferenceStorage
import io.github.rwx.mod.ModRepository
import io.github.rwx.net.ResourceBrowserRepository
import io.github.rwx.net.UpdateRepository
import org.koin.dsl.module

val coreModule = module {
    single { ModRepository(storage = get<PlatformStorage>(), preferenceStorage = get<PreferenceStorage>()) }
    single { ResourceBrowserRepository(storage = get<PlatformStorage>()) }
    single { UpdateRepository() }
}
