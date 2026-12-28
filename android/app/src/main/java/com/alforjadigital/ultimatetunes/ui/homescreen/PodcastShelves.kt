// SPDX-FileCopyrightText: 2026 UltimateTunes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetunes.ui.homescreen

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alforjadigital.ultimatetunes.R
import com.alforjadigital.ultimatetunes.core.api.TunesApi
import com.alforjadigital.ultimatetunes.core.api.model.EpisodeId
import com.alforjadigital.ultimatetunes.core.api.model.PodcastEpisode
import com.alforjadigital.ultimatetunes.core.library.PodcastLibrary
import com.alforjadigital.ultimatetunes.ui.designsystem.ItemRow
import com.alforjadigital.ultimatetunes.ui.designsystem.SectionHeader
import com.alforjadigital.ultimatetunes.ui.model.coverUrl
import com.alforjadigital.ultimatetunes.ui.navigation.Navigator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val SHOWN = 5

data class HomeEpisode(
    val id: EpisodeId,
    val title: String,
    val showTitle: String,
    val coverUrl: String?
)

/** "Continue listening" and "New episodes" of Home; both read with no connection. */
data class HomePodcasts(
    val inProgress: List<HomeEpisode> = emptyList(),
    val new: List<HomeEpisode> = emptyList()
)

@HiltViewModel
class HomePodcastsViewModel @Inject constructor(
    private val api: TunesApi,
    private val podcasts: PodcastLibrary
) : ViewModel() {
    val state: StateFlow<HomePodcasts> =
        combine(podcasts.inProgress(), podcasts.newEpisodes()) { started, new ->
            val going = started.take(SHOWN)
            val ids = going.mapTo(HashSet()) { it.id }
            HomePodcasts(
                inProgress = going.map { it.toHome() },
                // What is being heard is not shown twice.
                new = new.filterNot { it.id in ids }.take(SHOWN).map { it.toHome() }
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, HomePodcasts())

    init {
        load()
    }

    fun load() {
        viewModelScope.launch { podcasts.sync() }
    }

    private fun PodcastEpisode.toHome() = HomeEpisode(id, title, showTitle, api.coverUrl(coverArt))
}

internal fun LazyListScope.podcastShelves(podcasts: HomePodcasts, navigator: Navigator) {
    shelf(R.string.home_continue_listening, "continue", podcasts.inProgress, navigator)
    shelf(R.string.home_new_episodes, "new", podcasts.new, navigator)
}

private fun LazyListScope.shelf(
    title: Int,
    kind: String,
    episodes: List<HomeEpisode>,
    navigator: Navigator
) {
    if (episodes.isEmpty()) return
    item { SectionHeader(stringResource(title)) }
    itemsIndexed(episodes, key = { _, e -> "$kind-${e.id.value}" }) { i, episode ->
        ItemRow(
            title = episode.title,
            subtitle = episode.showTitle,
            artworkUrl = episode.coverUrl,
            placeholderKey = episode.title,
            onClick = { navigator.openEpisode(episode.id) },
            showDivider = i < episodes.lastIndex
        )
    }
}
