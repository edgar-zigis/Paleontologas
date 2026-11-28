package com.zigis.paleontologas.features.library.stories.geologicalperiod

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zigis.paleontologas.core.extensions.getDrawableId
import com.zigis.paleontologas.core.extensions.getString
import com.zigis.paleontologas.core.extensions.parallaxLayoutModifier
import com.zigis.paleontologas.core.extensions.sendSafely
import com.zigis.paleontologas.core.providers.LifecycleEventHandler
import com.zigis.paleontologas.core.ui.NavigableScaffold
import com.zigis.paleontologas.core.ui.theme.ApplicationTheme
import com.zigis.paleontologas.features.library.R
import com.zigis.paleontologas.features.library.data.PeriodCharacteristics
import com.zigis.paleontologas.features.library.stories.geologicalperiod.list.GeologicalPeriodListItemView
import com.zigis.paleontologas.features.quiz.stories.progress.views.PaywallSheet
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun GeologicalPeriodScreen(
    viewModel: GeologicalPeriodViewModel = koinViewModel(),
    configuration: GeologicalPeriodConfiguration
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    GeologicalPeriodScreenUiImplementation(viewState = state) {
        viewModel.intents.sendSafely(it)
    }

    LifecycleEventHandler {
        if (it == Lifecycle.Event.ON_START) {
            viewModel.intents.sendSafely(
                GeologicalPeriodScreenIntent.Initialize(
                    periodId = configuration.periodId
                )
            )
        }
    }
}

@Composable
private fun GeologicalPeriodScreenUiImplementation(
    viewState: GeologicalPeriodScreenState,
    sendIntent: (GeologicalPeriodScreenIntent) -> Unit?
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val localizedTitle = context.getString(viewState.title)
    val hasAdditionalSection = context.getString(viewState.additionalTitle).isNotBlank()

    LaunchedEffect(viewState.videoDownloadNotice) {
        if (viewState.videoDownloadNotice > 0) {
            Toast.makeText(context, R.string.video_downloading, Toast.LENGTH_SHORT).show()
            sendIntent(GeologicalPeriodScreenIntent.VideoDownloadNoticeDisplayed)
        }
    }

    NavigableScaffold(
        title = context.getString(viewState.title),
        onBack = {
            sendIntent(GeologicalPeriodScreenIntent.InvokeBack)
        }
    ) {
        if (viewState.artwork.isBlank()) {
            return@NavigableScaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                .background(ApplicationTheme.colors.contentBackground)
                .verticalScroll(scrollState)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .parallaxLayoutModifier(scrollState, 2)
            ) {
                val artworkResource = painterResource(id = context.getDrawableId(viewState.artwork))
                Image(
                    artworkResource,
                    contentDescription = localizedTitle,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(
                            artworkResource.intrinsicSize.width / artworkResource.intrinsicSize.height
                        )
                )

                Text(
                    text = if (viewState.artworkAuthor.isBlank()) "" else "© ${viewState.artworkAuthor}",
                    color = ApplicationTheme.colors.headingTextSecondary,
                    style = ApplicationTheme.typography.caption1,
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 8.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ApplicationTheme.colors.contentBackground)
            ) {
                Text(
                    text = context.getString(viewState.title),
                    color = ApplicationTheme.colors.contentText,
                    style = ApplicationTheme.typography.headline1,
                    maxLines = 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = 6.dp)
                )

                Text(
                    text = stringResource(R.string.mya, viewState.timeScale),
                    color = ApplicationTheme.colors.contentText,
                    style = ApplicationTheme.typography.subtitle1,
                    fontStyle = FontStyle.Italic,
                    maxLines = 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, top = 0.dp, end = 8.dp, bottom = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ApplicationTheme.colors.headingText)
                        .padding(4.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_physics),
                        contentDescription = null
                    )
                    Text(
                        text = stringResource(id = R.string.environment),
                        color = ApplicationTheme.colors.headingTextSecondary,
                        style = ApplicationTheme.typography.title1,
                        maxLines = 1,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .align(Alignment.CenterVertically)
                    )
                }

                EnvironmentalMetrics(
                    timeScale = viewState.timeScale,
                    characteristics = listOf(
                        viewState.earlyPartCharacteristics,
                        viewState.midPartCharacteristics,
                        viewState.latePartCharacteristics
                    ),
                    modifier = Modifier.padding(8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ApplicationTheme.colors.headingText)
                        .padding(4.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_description),
                        contentDescription = null
                    )
                    Text(
                        text = stringResource(id = R.string.general_information),
                        color = ApplicationTheme.colors.headingTextSecondary,
                        style = ApplicationTheme.typography.title1,
                        maxLines = 1,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .align(Alignment.CenterVertically)
                    )
                }

                Text(
                    text = context.getString(viewState.description),
                    color = ApplicationTheme.colors.contentText,
                    style = ApplicationTheme.typography.content,
                    modifier = Modifier
                        .padding(8.dp)
                )

                if (!hasAdditionalSection) {
                    GeologicalPeriodVideoPreview(
                        videoUri = viewState.videoUri,
                        artworkResourceId = context.getDrawableId(viewState.artwork),
                        title = localizedTitle,
                        onPlay = { sendIntent(GeologicalPeriodScreenIntent.RequestVideo) },
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }

                if (viewState.map.isNotBlank()) {
                    val mapScale = remember { Animatable(1f) }
                    var mapOffset by remember { mutableStateOf(Offset.Zero) }
                    val minMapScale = 1f
                    val maxMapScale = 3f

                    var size by remember { mutableStateOf(IntSize.Zero) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                            .clipToBounds()
                            .onSizeChanged {
                                size = it
                            }
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newScale = (mapScale.value * zoom).coerceIn(minMapScale, maxMapScale)

                                    val maxX = (newScale - 1f) * size.width / 2
                                    val maxY = (newScale - 1f) * size.height / 2

                                    val newOffset = Offset(
                                        x = (mapOffset.x + pan.x).coerceIn(-maxX, maxX),
                                        y = (mapOffset.y + pan.y).coerceIn(-maxY, maxY)
                                    )
                                    coroutineScope.launch {
                                        mapScale.snapTo(newScale)
                                        mapOffset = newOffset
                                    }
                                }
                            }
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        val targetScale = if (mapScale.value >= maxMapScale) {
                                            1f
                                        } else {
                                            (mapScale.value * 2f).coerceIn(minMapScale, maxMapScale)
                                        }
                                        coroutineScope.launch {
                                            mapScale.animateTo(
                                                targetScale,
                                                animationSpec = tween(
                                                    durationMillis = 300,
                                                    easing = FastOutSlowInEasing
                                                )
                                            )
                                        }
                                        mapOffset = Offset.Zero
                                    }
                                )
                            }
                    ) {
                        Image(
                            painter = painterResource(id = context.getDrawableId(viewState.map)),
                            contentDescription = context.getString(R.string.environment),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer(
                                    scaleX = mapScale.value,
                                    scaleY = mapScale.value,
                                    translationX = mapOffset.x,
                                    translationY = mapOffset.y
                                )
                        )

                        Text(
                            text = "© ${viewState.mapAuthor}",
                            color = ApplicationTheme.colors.headingTextSecondary,
                            style = ApplicationTheme.typography.caption2,
                            maxLines = 1,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(bottom = 4.dp, end = 8.dp)
                        )
                    }
                }

                if (context.getString(viewState.additionalTitle).isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ApplicationTheme.colors.headingText)
                            .padding(4.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_additional),
                            contentDescription = null
                        )
                        Text(
                            text = context.getString(viewState.additionalTitle),
                            color = ApplicationTheme.colors.headingTextSecondary,
                            style = ApplicationTheme.typography.title1,
                            maxLines = 1,
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .align(Alignment.CenterVertically)
                        )
                    }

                    Text(
                        text = context.getString(viewState.additionalDescription),
                        color = ApplicationTheme.colors.contentText,
                        style = ApplicationTheme.typography.content,
                        modifier = Modifier
                            .padding(8.dp)
                    )

                    GeologicalPeriodVideoPreview(
                        videoUri = viewState.videoUri,
                        artworkResourceId = context.getDrawableId(viewState.artwork),
                        title = localizedTitle,
                        onPlay = { sendIntent(GeologicalPeriodScreenIntent.RequestVideo) },
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ApplicationTheme.colors.headingText)
                        .padding(4.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_life),
                        contentDescription = null
                    )
                    Text(
                        text = stringResource(id = R.string.life_forms),
                        color = ApplicationTheme.colors.headingTextSecondary,
                        style = ApplicationTheme.typography.title1,
                        maxLines = 1,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .align(Alignment.CenterVertically)
                    )
                }

                Text(
                    text = context.getString(viewState.lifeFormDescription),
                    color = ApplicationTheme.colors.contentText,
                    style = ApplicationTheme.typography.content,
                    modifier = Modifier
                        .padding(8.dp)
                )

                if (viewState.lifeFormItems.isNotEmpty()) {
                    val rowCount = viewState.lifeFormItems.count() / 2

                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(ApplicationTheme.colors.headingText)
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        userScrollEnabled = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp * rowCount + 6.dp * (rowCount - 1))
                            .background(ApplicationTheme.colors.headingText)
                    ) {
                        items(viewState.lifeFormItems) { item ->
                            GeologicalPeriodListItemView(item = item) {
                                sendIntent(GeologicalPeriodScreenIntent.OpenLifeForm(it))
                            }
                        }
                    }
                }
            }
        }
    }

    if (viewState.displayPaywallSheet) {
        PaywallSheet(
            onDismiss = {
                sendIntent(GeologicalPeriodScreenIntent.DismissPaywall(attemptPurchase = false))
            },
            onSubmit = {
                sendIntent(GeologicalPeriodScreenIntent.DismissPaywall(attemptPurchase = true))
            },
        )
    }

    if (viewState.displayVideo && viewState.videoUri != null) {
        GeologicalPeriodVideoPlayer(
            videoUri = viewState.videoUri,
            title = localizedTitle,
            onDismiss = { sendIntent(GeologicalPeriodScreenIntent.DismissVideo) },
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun GeologicalPeriodScreenPreview() {
    GeologicalPeriodScreenUiImplementation(
        viewState = GeologicalPeriodScreenState(
            periodId = 0,
            title = "quaternary",
            artwork = "item_quaternary",
            artworkAuthor = "© Masato Hattori",
            timeScale = "2.58–0",
            environmentDescription = "quaternary_physics",
            earlyPartCharacteristics = PeriodCharacteristics(
                2.58, 0.77, listOf(26.5, 26.0, 27.5), listOf(14.5, 11.0, 14.0), listOf(20.95, 20.95)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                0.77, 0.0117, listOf(27.5, 25.2, 28.0, 25.0), listOf(14.0, 9.0, 15.0, 9.0), listOf(20.95, 20.95)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                0.0117, 0.0, listOf(25.0, 27.5, 28.0), listOf(9.0, 14.0, 15.0), listOf(20.95, 20.95)
            ),
            description = "quaternary_description",
            map = "item_quaternary_map_1",
            additionalTitle = "quaternary_additional_title",
            additionalDescription = "quaternary_additional",
            lifeFormDescription = "quaternary_life_forms"
        )
    ) {
        //  here intents are being sent
    }
}