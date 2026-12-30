// SPDX-FileCopyrightText: 2026 UltimateTunes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetunes.library

import android.content.Context
import com.alforjadigital.ultimatetunes.core.api.ServerConfigSource
import com.alforjadigital.ultimatetunes.core.api.TunesApi
import com.alforjadigital.ultimatetunes.core.library.CatalogSync
import com.alforjadigital.ultimatetunes.core.library.LibraryRepository
import com.alforjadigital.ultimatetunes.core.library.LocalCatalog
import com.alforjadigital.ultimatetunes.core.library.OfflineChanges
import com.alforjadigital.ultimatetunes.ui.settings.PlaybackSettingsStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/** The local catalog of `:core:library`: one database and one syncer per process. */
@Module
@InstallIn(SingletonComponent::class)
object LibraryModule {
    @Provides
    @Singleton
    fun localCatalog(
        @ApplicationContext context: Context,
        api: TunesApi,
        configSource: ServerConfigSource,
        clock: Clock,
        settings: PlaybackSettingsStore
    ): LocalCatalog = LocalCatalog.open(context, api, configSource, clock) {
        settings.settings.first().offlineOnly
    }

    @Provides
    fun libraryRepository(catalog: LocalCatalog): LibraryRepository = catalog.repository

    @Provides
    fun catalogSync(catalog: LocalCatalog): CatalogSync = catalog.sync

    @Provides
    fun offlineChanges(catalog: LocalCatalog): OfflineChanges = catalog.changes
}

/** How screens ask the catalog to catch up. */
@Module
@InstallIn(SingletonComponent::class)
interface CatalogRefreshModule {
    @Binds
    fun catalogRefresh(refresh: CoalescedCatalogRefresh): CatalogRefresh

    @Binds
    fun sendLater(work: WorkSendLater): SendLater
}
