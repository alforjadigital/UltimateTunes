// SPDX-FileCopyrightText: 2026 UltimateTunes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetunes.library

import com.alforjadigital.ultimatetunes.availability.Availability
import com.alforjadigital.ultimatetunes.core.api.InMemoryServerConfigSource
import com.alforjadigital.ultimatetunes.core.api.ServerConfig
import com.alforjadigital.ultimatetunes.core.api.fake.FakeTunesServer
import com.alforjadigital.ultimatetunes.core.api.model.ApiKeySecret
import com.alforjadigital.ultimatetunes.core.api.model.PlaylistId
import com.alforjadigital.ultimatetunes.core.library.OfflineChanges
import com.alforjadigital.ultimatetunes.core.library.PendingStatus
import com.alforjadigital.ultimatetunes.core.library.SendResult
import com.alforjadigital.ultimatetunes.core.player.offline.CollectionKind
import com.alforjadigital.ultimatetunes.ui.FakeCatalogRefresh
import com.alforjadigital.ultimatetunes.ui.FakeOfflineControls
import com.alforjadigital.ultimatetunes.ui.FakePhoneAvailability
import com.alforjadigital.ultimatetunes.ui.connect.ConnectionGate
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PendingChangesSyncTest {
    private val queued = MutableStateFlow(PendingStatus())
    private val renamed = MutableStateFlow(emptyMap<PlaylistId, PlaylistId>())
    private val changes = mockk<OfflineChanges> {
        every { status } returns queued
        every { replaced } returns renamed
        coEvery { send() } returns SendResult(changed = true)
    }
    private val phone = FakePhoneAvailability(Availability(online = false))
    private val gate = ConnectionGate(
        InMemoryServerConfigSource(
            ServerConfig(
                "https://music.example.net/".toHttpUrl(),
                ApiKeySecret(FakeTunesServer.API_KEY)
            )
        )
    )
    private val refresh = FakeCatalogRefresh()
    private val offline = FakeOfflineControls()
    private var scheduled = 0

    private fun TestScope.started() {
        val scope = CoroutineScope(
            backgroundScope.coroutineContext + UnconfinedTestDispatcher(testScheduler)
        )
        PendingChangesSync(changes, phone, gate, refresh, offline, { scheduled++ }, scope).start()
    }

    @Test
    fun `changes wait for the connection and go when it is back`() = runTest {
        started()
        assertEquals(0, scheduled)

        queued.value = PendingStatus(count = 1, latest = 1)
        assertEquals(1, scheduled)
        coVerify(exactly = 0) { changes.send() }

        phone.availability.value = Availability(online = true)

        coVerify(exactly = 1) { changes.send() }
        assertEquals(1, refresh.requests)

        phone.availability.value = Availability(offlineMode = true)
        queued.value = PendingStatus(count = 2, latest = 2)
        coVerify(exactly = 1) { changes.send() }
    }

    @Test
    fun `a kept playlist is downloaded again once its changes are sent`() = runTest {
        offline.keepCollection(CollectionKind.PLAYLIST, "p1", "Mix")
        val before = offline.syncs
        started()

        queued.value = PendingStatus(playlists = setOf(PlaylistId("p2")))
        queued.value = PendingStatus()
        assertEquals(before, offline.syncs)

        queued.value = PendingStatus(playlists = setOf(PlaylistId("p1")))
        queued.value = PendingStatus()
        assertEquals(before + 1, offline.syncs)
    }

    @Test
    fun `a playlist kept before the server had it is kept under its new id`() = runTest {
        offline.keepCollection(CollectionKind.PLAYLIST, "local:1", "Road")
        started()

        renamed.value = mapOf(PlaylistId("local:1") to PlaylistId("p9"))

        val kept = offline.selection.first().collections.single()
        assertEquals("p9" to "Road", kept.id to kept.name)
    }
}
