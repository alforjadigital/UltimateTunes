// SPDX-FileCopyrightText: 2026 UltimateTunes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetunes

import android.app.Application
import com.alforjadigital.ultimatetunes.availability.OfflineCoverSync
import com.alforjadigital.ultimatetunes.library.PendingChangesSync
import com.alforjadigital.ultimatetunes.playback.ListeningSync
import com.alforjadigital.ultimatetunes.playback.PlaybackStartup
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class UltimateTunesApp : Application() {
    /** Restores the saved server and key (Keystore work off the main thread) and keeps saving. */
    @Inject
    lateinit var playbackStartup: PlaybackStartup

    /** Play history and the play queue shared across devices (RF-09). */
    @Inject
    lateinit var listeningSync: ListeningSync

    /** Keeps the covers of the downloaded songs on the phone. */
    @Inject
    lateinit var offlineCovers: OfflineCoverSync

    /** Sends the changes made on the phone. */
    @Inject
    lateinit var pendingChanges: PendingChangesSync

    override fun onCreate() {
        super.onCreate()
        playbackStartup.onAppCreate()
        listeningSync.start()
        offlineCovers.start()
        pendingChanges.start()
    }
}
