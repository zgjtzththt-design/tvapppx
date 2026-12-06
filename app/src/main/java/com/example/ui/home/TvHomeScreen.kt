package com.example.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.FilterChipDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.Icon
import androidx.tv.material3.IconButton
import androidx.tv.material3.IconButtonDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.ChannelCategory
import com.example.data.model.TvChannel
import com.example.data.parser.M3uParser
import com.example.ui.TvUiState
import com.example.ui.theme.CardBorderDefault
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanSoft
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvHomeScreen(
    uiState: TvUiState,
    onChannelSelected: (TvChannel) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg)
    ) {
        // Atmospheric Cinema Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_tv_banner_1796589323796),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.28f),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightBg.copy(alpha = 0.50f),
                            MidnightBg.copy(alpha = 0.86f),
                            MidnightBg,
                        )
                    )
                )
        )

        when (uiState) {
            is TvUiState.Loading -> LoadingState()
            is TvUiState.Error -> ErrorState(
                message = uiState.message,
                onRetry = onRefresh,
            )
            is TvUiState.Success -> CatalogContent(
                state = uiState,
                onChannelSelected = onChannelSelected,
                onCategorySelected = onCategorySelected,
                onSearchQueryChanged = onSearchQueryChanged,
                onRefresh = onRefresh,
            )
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .testTag("loading_indicator"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(ElevatedCardSurface.copy(alpha = 0.85f))
                    .border(1.dp, CyanGlow.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = CyanGlow,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(38.dp),
                )
            }
            Text(
                text = stringResource(R.string.loading_channels),
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
) {
    val retryFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { retryFocusRequester.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            colors = SurfaceDefaults.colors(containerColor = DeepNavySurface.copy(alpha = 0.94f)),
            shape = RoundedCornerShape(24.dp),
            border = Border(BorderStroke(1.dp, CardBorderDefault)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 36.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.SignalWifiOff,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.error_loading_channels),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .focusRequester(retryFocusRequester)
                        .testTag("retry_button"),
                    colors = ButtonDefaults.colors(
                        containerColor = CyanGlow,
                        contentColor = MidnightBg,
                        focusedContainerColor = CyanSoft,
                        focusedContentColor = MidnightBg,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.retry),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CatalogContent(
    state: TvUiState.Success,
    onChannelSelected: (TvChannel) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onRefresh: () -> Unit,
) {
    var focusedChannel by remember(state.flatChannels) {
        mutableStateOf(state.flatChannels.firstOrNull())
    }
    val firstCardFocusRequester = remember { FocusRequester() }
    var requestedInitialFocus by remember { mutableStateOf(false) }

    LaunchedEffect(state.visibleCategories) {
        if (!requestedInitialFocus && state.visibleCategories.isNotEmpty()) {
            requestedInitialFocus = true
            runCatching { firstCardFocusRequester.requestFocus() }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        val isCompactWidth = maxWidth < 640.dp
        val horizontalPadding = if (isCompactWidth) 16.dp else 36.dp
        val cardWidth = if (isCompactWidth) 162.dp else 204.dp
        val cardHeight = if (isCompactWidth) 118.dp else 138.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("category_list"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // 1. Clean Top Utility Bar (Brand + Search + Refresh)
            item(key = "top_bar") {
                TopNavBar(
                    isCompactWidth = isCompactWidth,
                    horizontalPadding = horizontalPadding,
                    totalChannels = state.flatChannels.size,
                    searchQuery = state.searchQuery,
                    onSearchQueryChanged = onSearchQueryChanged,
                    onRefresh = onRefresh,
                )
            }

            // 2. Cinematic Hero Spotlight Card for the focused channel
            if (focusedChannel != null) {
                item(key = "hero_spotlight") {
                    HeroSpotlightBanner(
                        channel = focusedChannel!!,
                        isCompactWidth = isCompactWidth,
                        horizontalPadding = horizontalPadding,
                        onWatchNow = { onChannelSelected(focusedChannel!!) },
                    )
                }
            }

            // 3. Category Filter Strip
            item(key = "category_filters") {
                CategoryFilterStrip(
                    categories = state.allCategories,
                    selectedCategoryTitle = state.selectedCategoryTitle,
                    horizontalPadding = horizontalPadding,
                    onCategorySelected = onCategorySelected,
                )
            }

            // 4. Empty search state OR Categorized Horizontal Rows
            if (state.visibleCategories.isEmpty()) {
                item(key = "empty_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = horizontalPadding),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LiveTv,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(40.dp),
                            )
                            Text(
                                text = stringResource(R.string.no_channels_found),
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = state.visibleCategories,
                    key = { _, cat -> cat.title },
                ) { catIndex, category ->
                    ChannelCategoryRow(
                        category = category,
                        isFirstRow = catIndex == 0,
                        horizontalPadding = horizontalPadding,
                        cardWidth = cardWidth,
                        cardHeight = cardHeight,
                        firstCardFocusRequester = firstCardFocusRequester,
                        onChannelFocused = { focusedChannel = it },
                        onChannelSelected = onChannelSelected,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun TopNavBar(
    isCompactWidth: Boolean,
    horizontalPadding: Dp,
    totalChannels: Int,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    onRefresh: () -> Unit,
) {
    if (isCompactWidth) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrandLogoPill(totalChannels = totalChannels)
                RefreshIconButton(onRefresh = onRefresh)
            }
            SearchPill(
                query = searchQuery,
                onQueryChanged = onSearchQueryChanged,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandLogoPill(totalChannels = totalChannels)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SearchPill(
                    query = searchQuery,
                    onQueryChanged = onSearchQueryChanged,
                    modifier = Modifier.width(260.dp),
                )
                RefreshIconButton(onRefresh = onRefresh)
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun BrandLogoPill(totalChannels: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            colors = SurfaceDefaults.colors(containerColor = ElevatedCardSurface.copy(alpha = 0.9f)),
            shape = RoundedCornerShape(14.dp),
            border = Border(BorderStroke(1.dp, CyanGlow.copy(alpha = 0.4f))),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.LiveTv,
                    contentDescription = null,
                    tint = CyanGlow,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(LiveCrimson)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                    Text(
                        text = stringResource(R.string.live_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.channels_count, totalChannels),
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun RefreshIconButton(onRefresh: () -> Unit) {
    IconButton(
        onClick = onRefresh,
        modifier = Modifier
            .size(48.dp)
            .testTag("refresh_button"),
        colors = IconButtonDefaults.colors(
            containerColor = DeepNavySurface.copy(alpha = 0.9f),
            contentColor = TextPrimary,
            focusedContainerColor = CyanGlow,
            focusedContentColor = MidnightBg,
        ),
    ) {
        Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = stringResource(R.string.refresh),
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun HeroSpotlightBanner(
    channel: TvChannel,
    isCompactWidth: Boolean,
    horizontalPadding: Dp,
    onWatchNow: () -> Unit,
) {
    val accentColor = categoryAccentColor(channel.groupTitle)

    Surface(
        colors = SurfaceDefaults.colors(containerColor = DeepNavySurface.copy(alpha = 0.72f)),
        shape = RoundedCornerShape(22.dp),
        border = Border(BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ElevatedCardSurface.copy(alpha = 0.92f),
                            DeepNavySurface.copy(alpha = 0.78f),
                            accentColor.copy(alpha = 0.14f),
                        )
                    )
                )
                .padding(
                    horizontal = if (isCompactWidth) 16.dp else 28.dp,
                    vertical = if (isCompactWidth) 16.dp else 22.dp,
                )
        ) {
            AnimatedContent(
                targetState = channel,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "hero_spotlight_anim",
            ) { target ->
                val targetAccent = categoryAccentColor(target.groupTitle)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactWidth) 14.dp else 24.dp),
                ) {
                    // Frosted Logo Plate
                    Box(
                        modifier = Modifier
                            .size(if (isCompactWidth) 68.dp else 88.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF283A5E),
                                        Color(0xFF15223C),
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(16.dp),
                            )
                            .padding(10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ChannelLogoOrFallback(
                            channel = target,
                            accentColor = targetAccent,
                            iconSize = if (isCompactWidth) 30.dp else 38.dp,
                        )
                    }

                    // Channel Title + Category + Hint
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(targetAccent.copy(alpha = 0.18f))
                                    .border(
                                        1.dp,
                                        targetAccent.copy(alpha = 0.45f),
                                        RoundedCornerShape(8.dp),
                                    )
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = M3uParser.translateCategoryToArabic(target.groupTitle),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = targetAccent,
                                )
                            }
                            if (!isCompactWidth) {
                                Text(
                                    text = stringResource(R.string.press_ok_to_watch),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Text(
                            text = target.name,
                            style = if (isCompactWidth) {
                                MaterialTheme.typography.headlineSmall
                            } else {
                                MaterialTheme.typography.displaySmall
                            },
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Watch CTA button
                    Button(
                        onClick = onWatchNow,
                        modifier = Modifier.testTag("watch_now_button"),
                        colors = ButtonDefaults.colors(
                            containerColor = CyanGlow,
                            contentColor = MidnightBg,
                            focusedContainerColor = CyanSoft,
                            focusedContentColor = MidnightBg,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        if (!isCompactWidth) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.watch_now),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SearchPill(
    query: String,
    onQueryChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }

    Surface(
        colors = SurfaceDefaults.colors(
            containerColor = if (isFocused) ElevatedCardSurface else DeepNavySurface.copy(alpha = 0.88f),
        ),
        shape = RoundedCornerShape(24.dp),
        border = Border(
            BorderStroke(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) CyanGlow else CardBorderDefault,
            )
        ),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = if (isFocused) CyanGlow else TextSecondary,
                modifier = Modifier.size(18.dp),
            )
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        maxLines = 1,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChanged,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                    cursorBrush = SolidColor(CyanGlow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .testTag("search_input"),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChanged("") },
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CategoryFilterStrip(
    categories: List<ChannelCategory>,
    selectedCategoryTitle: String?,
    horizontalPadding: Dp,
    onCategorySelected: (String?) -> Unit,
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("category_filter_row"),
        contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "all") {
            FilterChip(
                selected = selectedCategoryTitle == null,
                onClick = { onCategorySelected(null) },
                modifier = Modifier.testTag("filter_chip_all"),
                border = FilterChipDefaults.border(
                    border = Border(BorderStroke(1.dp, CardBorderDefault)),
                    selectedBorder = Border(BorderStroke(1.5.dp, CyanGlow.copy(alpha = 0.7f))),
                    focusedBorder = Border(BorderStroke(2.dp, CyanSoft)),
                ),
                colors = FilterChipDefaults.colors(
                    containerColor = DeepNavySurface.copy(alpha = 0.85f),
                    contentColor = TextSecondary,
                    focusedContainerColor = CyanGlow,
                    focusedContentColor = MidnightBg,
                    selectedContainerColor = CyanGlow.copy(alpha = 0.18f),
                    selectedContentColor = CyanSoft,
                    focusedSelectedContainerColor = CyanGlow,
                    focusedSelectedContentColor = MidnightBg,
                ),
            ) {
                Text(
                    text = stringResource(R.string.all_categories),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        itemsIndexed(
            items = categories,
            key = { _, category -> "chip_${category.title}" },
        ) { _, category ->
            val isSelected = selectedCategoryTitle == category.title
            FilterChip(
                selected = isSelected,
                onClick = { onCategorySelected(if (isSelected) null else category.title) },
                modifier = Modifier.testTag("filter_chip_${category.title}"),
                border = FilterChipDefaults.border(
                    border = Border(BorderStroke(1.dp, CardBorderDefault)),
                    selectedBorder = Border(BorderStroke(1.5.dp, CyanGlow.copy(alpha = 0.7f))),
                    focusedBorder = Border(BorderStroke(2.dp, CyanSoft)),
                ),
                colors = FilterChipDefaults.colors(
                    containerColor = DeepNavySurface.copy(alpha = 0.85f),
                    contentColor = TextSecondary,
                    focusedContainerColor = CyanGlow,
                    focusedContentColor = MidnightBg,
                    selectedContainerColor = CyanGlow.copy(alpha = 0.18f),
                    selectedContentColor = CyanSoft,
                    focusedSelectedContainerColor = CyanGlow,
                    focusedSelectedContentColor = MidnightBg,
                ),
            ) {
                Text(
                    text = "${category.displayTitle} (${category.channels.size})",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun ChannelCategoryRow(
    category: ChannelCategory,
    isFirstRow: Boolean,
    horizontalPadding: Dp,
    cardWidth: Dp,
    cardHeight: Dp,
    firstCardFocusRequester: FocusRequester,
    onChannelFocused: (TvChannel) -> Unit,
    onChannelSelected: (TvChannel) -> Unit,
) {
    val accentColor = categoryAccentColor(category.title)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor),
            )
            Text(
                text = category.displayTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )
            Text(
                text = "${category.channels.size}",
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("channel_row_${category.title}"),
            contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            itemsIndexed(
                items = category.channels,
                key = { _, channel -> channel.id },
            ) { index, channel ->
                val cardModifier = if (isFirstRow && index == 0) {
                    Modifier.focusRequester(firstCardFocusRequester)
                } else {
                    Modifier
                }
                TvChannelCard(
                    channel = channel,
                    cardWidth = cardWidth,
                    cardHeight = cardHeight,
                    accentColor = accentColor,
                    onFocus = { onChannelFocused(channel) },
                    onClick = { onChannelSelected(channel) },
                    modifier = cardModifier,
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvChannelCard(
    channel: TvChannel,
    cardWidth: Dp,
    cardHeight: Dp,
    accentColor: Color,
    onFocus: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val footerGlowAlpha by animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = spring(),
        label = "footer_glow",
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .width(cardWidth)
            .height(cardHeight)
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
                if (focusState.isFocused) {
                    onFocus()
                }
            }
            .testTag("channel_card_${channel.id}"),
        shape = CardDefaults.shape(shape = RoundedCornerShape(16.dp)),
        colors = CardDefaults.colors(
            containerColor = ElevatedCardSurface,
            contentColor = TextPrimary,
            focusedContainerColor = Color(0xFF1E3054),
            focusedContentColor = TextPrimary,
            pressedContainerColor = Color(0xFF243A66),
        ),
        scale = CardDefaults.scale(
            scale = 1.0f,
            focusedScale = 1.08f,
            pressedScale = 1.03f,
        ),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                shape = RoundedCornerShape(16.dp),
            ),
            focusedBorder = Border(
                border = BorderStroke(2.5.dp, CyanGlow),
                shape = RoundedCornerShape(16.dp),
            ),
            pressedBorder = Border(
                border = BorderStroke(2.5.dp, GoldAccent),
                shape = RoundedCornerShape(16.dp),
            ),
        ),
        glow = CardDefaults.glow(
            focusedGlow = Glow(
                elevationColor = CyanGlow.copy(alpha = 0.65f),
                elevation = 20.dp,
            ),
            pressedGlow = Glow(
                elevationColor = GoldAccent.copy(alpha = 0.55f),
                elevation = 12.dp,
            ),
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Soft luminous radial logo stage so both light and dark logos stay legible
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cardHeight - 42.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF2C3F66),
                                Color(0xFF172440),
                                Color(0xFF0E1629),
                            )
                        )
                    )
                    .padding(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                ChannelLogoOrFallback(
                    channel = channel,
                    accentColor = accentColor,
                    iconSize = 28.dp,
                )

                // Subtle accent top bar on focus
                if (isFocused) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(6.dp))
                            .background(LiveCrimson)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                        )
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = Color.White,
                        )
                    }
                }
            }

            // Channel title footer with subtle highlight gradient when focused
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(42.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF0D1526).copy(alpha = 0.96f),
                                if (footerGlowAlpha > 0.5f) Color(0xFF163256) else Color(0xFF0B1221),
                            )
                        )
                    )
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isFocused) CyanSoft else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ChannelLogoOrFallback(
    channel: TvChannel,
    accentColor: Color,
    iconSize: Dp,
) {
    var imageFailed by remember(channel.logoUrl) { mutableStateOf(false) }

    if (!channel.logoUrl.isNullOrBlank() && !imageFailed) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(channel.logoUrl)
                .crossfade(true)
                .build(),
            contentDescription = channel.name,
            contentScale = ContentScale.Fit,
            onError = { imageFailed = true },
            modifier = Modifier.fillMaxSize(),
        )
    } else {
        val initials = channel.name
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull { it.firstOrNull() }
            .joinToString("")
            .ifEmpty { "TV" }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = categoryIcon(channel.groupTitle),
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(iconSize),
            )
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary.copy(alpha = 0.85f),
                maxLines = 1,
            )
        }
    }
}

private fun categoryAccentColor(category: String): Color {
    return when (category.trim().lowercase()) {
        "news" -> CyanGlow
        "sports" -> EmeraldLive
        "movies", "series", "classic" -> GoldAccent
        "kids", "animation", "family" -> Color(0xFFA78BFA)
        "religious" -> Color(0xFFFBBF24)
        "music" -> Color(0xFFF472B6)
        "documentary", "science", "education" -> Color(0xFF38BDF8)
        else -> CyanSoft
    }
}

private fun categoryIcon(category: String): ImageVector {
    return when (category.trim().lowercase()) {
        "news" -> Icons.Filled.Newspaper
        "sports" -> Icons.Filled.SportsSoccer
        "movies", "series" -> Icons.Filled.Movie
        "music" -> Icons.Filled.MusicNote
        else -> Icons.Filled.Tv
    }
}
