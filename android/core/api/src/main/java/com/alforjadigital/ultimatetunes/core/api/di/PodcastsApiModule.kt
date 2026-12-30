// SPDX-FileCopyrightText: 2026 UltimateTunes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetunes.core.api.di

import com.alforjadigital.ultimatetunes.core.api.PodcastsApi
import com.alforjadigital.ultimatetunes.core.api.ServerConfigSource
import com.alforjadigital.ultimatetunes.core.api.TunesApiFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton
import okhttp3.OkHttpClient

/** Its own module: tests that replace `TunesApiModule` keep this one. */
@Module
@InstallIn(SingletonComponent::class)
object PodcastsApiModule {
    @Provides
    @Singleton
    fun podcastsApi(
        @TunesHttpClient client: OkHttpClient,
        configSource: ServerConfigSource,
        clock: Clock
    ): PodcastsApi = TunesApiFactory.createPodcasts(client, configSource, clock)
}
