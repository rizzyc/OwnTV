package tv.own.owntv.features.shell.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import tv.own.owntv.ui.components.ChannelGenre
import tv.own.owntv.ui.components.NavAccentBar
import tv.own.owntv.ui.components.OwnTVIcon
import tv.own.owntv.ui.components.rememberNavLadderColors
import tv.own.owntv.ui.theme.OwnTVTheme

/**
 * A category list that replaces the channel list when Left is pressed twice.
 * Allows the user to switch categories and jump back to the channel list.
 */
@Composable
fun CategoryPickerOverlay(
    categories: List<RailCategory>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OwnTVTheme.colors
    val listState = rememberLazyListState()
    val focusCurrent = remember { FocusRequester() }

    // Robust focus: retry until the node is attached and focus is accepted.
    LaunchedEffect(Unit) {
        if (categories.isEmpty()) return@LaunchedEffect
        runCatching { listState.scrollToItem(selectedIndex) }
        repeat(10) {
            if (runCatching { focusCurrent.requestFocus() }.isSuccess) return@LaunchedEffect
            delay(50)
        }
    }
    BackHandler { onDismiss() }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(380.dp)
                .background(Color.Black.copy(alpha = 0.82f))
                .padding(vertical = 18.dp),
        ) {
            Text(
                "Categories",
                style = MaterialTheme.typography.titleMedium,
                color = colors.primary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            )
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusGroup(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                itemsIndexed(categories) { index, category ->
                    val isSelected = index == selectedIndex
                    CategoryRow(
                        category = category,
                        selected = isSelected,
                        onClick = { onSelect(index) },
                        modifier = if (isSelected) Modifier.focusRequester(focusCurrent) else Modifier,
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryRow(
    category: RailCategory,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val ladder = rememberNavLadderColors(selected = selected, focused = focused)
    val activeSelected = selected && focused

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(ladder.container)
            .then(
                if (ladder.focusBorder != null) Modifier.border(2.dp, ladder.focusBorder, RoundedCornerShape(8.dp))
                else Modifier
            )
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
    ) {
        NavAccentBar(visible = ladder.showAccentBar)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            if (category.icon != null) {
                OwnTVIcon(icon = category.icon, tint = ladder.icon, filled = activeSelected, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            } else if (category.showGenreDot) {
                val genreDot = ChannelGenre.fromCategory(category.fullName).dot
                Box(Modifier.size(8.dp).clip(CircleShape).background(genreDot))
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = category.fullName,
                color = ladder.content,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (focused) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
