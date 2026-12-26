package se.consid.paddla.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import se.consid.paddla.R

fun tabTag(tab: TournamentTab): String = "tab-$tab"

private val TournamentTab.label: Int
    get() = when (this) {
        TournamentTab.ROUND -> R.string.tab_round
        TournamentTab.LEADERBOARD -> R.string.leaderboard
    }

private val TournamentTab.icon: String
    get() = when (this) {
        TournamentTab.ROUND -> "🎾"
        TournamentTab.LEADERBOARD -> "🏆"
    }

/**
 * Frames a tournament screen with navigation: a bar at the bottom in portrait, a rail at the side in landscape
 * where height is scarce.
 */
@Composable
fun TournamentScaffold(selected: TournamentTab, onSelect: (TournamentTab) -> Unit, content: @Composable () -> Unit) {
    val landscape = isLandscape()
    Row(modifier = Modifier.fillMaxSize()) {
        if (landscape) SideRail(selected, onSelect)
        Column(modifier = Modifier.weight(1f)) {
            // The one place [content] is called from: saved UI state, such as an open dialog, is lost on rotation
            // if portrait and landscape call it from different places.
            Box(modifier = Modifier.weight(1f).then(if (landscape) besideRail() else Modifier)) { content() }
            if (!landscape) BottomBar(selected, onSelect)
        }
    }
}

/** The rail takes care of the start inset, but the system navigation at the bottom still has to be avoided. */
@Composable
private fun besideRail(): Modifier = Modifier
    .consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Start))
    .navigationBarsPadding()

/** The label names the tab, so a screen reader should skip the emoji. */
@Composable
private fun TabIcon(tab: TournamentTab) {
    Text(tab.icon, modifier = Modifier.clearAndSetSemantics {})
}

@Composable
private fun SideRail(selected: TournamentTab, onSelect: (TournamentTab) -> Unit) {
    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
        TournamentTab.entries.forEach {
            NavigationRailItem(
                selected = it == selected,
                onClick = { onSelect(it) },
                icon = { TabIcon(it) },
                label = { Text(stringResource(it.label)) },
                modifier = Modifier.testTag(tabTag(it)),
                colors = NavigationRailItemDefaults.colors(
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    }
}

@Composable
private fun BottomBar(selected: TournamentTab, onSelect: (TournamentTab) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        TournamentTab.entries.forEach {
            NavigationBarItem(
                selected = it == selected,
                onClick = { onSelect(it) },
                icon = { TabIcon(it) },
                label = { Text(stringResource(it.label)) },
                modifier = Modifier.testTag(tabTag(it)),
                colors = NavigationBarItemDefaults.colors(
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    }
}
