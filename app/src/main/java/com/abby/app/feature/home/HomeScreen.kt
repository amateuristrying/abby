package com.abby.app.feature.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abby.app.R
import com.abby.app.core.design.component.AbbyAvatar
import com.abby.app.core.design.component.AbbyCard
import com.abby.app.core.design.component.AbbyIconButton
import com.abby.app.core.design.component.AbbyOrb
import com.abby.app.core.design.component.AbbySnackbarHost
import com.abby.app.core.design.component.AbbyTopBar
import com.abby.app.core.design.motion.EaseOutBack
import com.abby.app.core.design.motion.enter
import com.abby.app.core.design.motion.seg
import com.abby.app.core.design.theme.AbbyTheme
import com.abby.app.domain.model.SessionMode
import com.abby.app.feature.composer.AbbyComposer
import com.abby.app.feature.composer.ComposerMode
import com.abby.app.feature.composer.MaxAttachments
import com.abby.app.feature.composer.rememberComposerInputs
import com.abby.app.feature.conversation.icon
import com.abby.app.feature.conversation.label
import com.abby.app.feature.conversation.subtitle
import kotlinx.coroutines.launch

private val QuickModes = listOf(SessionMode.Brainstorm, SessionMode.Write, SessionMode.List, SessionMode.Plan)

/**
 * Abby's home. Every block eases in on its own beat — once per visit, not on
 * every tab switch, and instantly under reduced motion.
 *
 * The content scrolls when it doesn't fit (large fonts, landscape, keyboard
 * open); the composer stays pinned and rides up with the keyboard.
 *
 * @param contentPadding space reserved by the floating tab bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenConversation: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val motion = AbbyTheme.motion
    val spacing = AbbyTheme.spacing
    var entered by rememberSaveable { mutableStateOf(false) }
    val clock = remember { Animatable(if (motion.reduced || entered) 1f else 0f) }
    LaunchedEffect(Unit) {
        clock.animateTo(1f, tween(2800, easing = LinearEasing))
        entered = true
    }
    val c: () -> Float = { clock.value }
    val reduced = motion.reduced

    LaunchedEffect(state.openConversation) {
        state.openConversation?.let { id ->
            onOpenConversation(id)
            viewModel.onConversationOpened()
        }
    }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val voiceUnavailable = stringResource(R.string.composer_voice_unavailable)
    val photoLimit = pluralStringResource(R.plurals.composer_photo_limit, MaxAttachments, MaxAttachments)
    LaunchedEffect(state.photoLimitReached) {
        if (state.photoLimitReached) {
            viewModel.onNoticeShown()
            snackbar.showSnackbar(photoLimit)
        }
    }
    val inputs = rememberComposerInputs(
        onPhotosPicked = viewModel::addAttachments,
        onDictation = viewModel::insertDictation,
        onVoiceUnavailable = { scope.launch { snackbar.showSnackbar(voiceUnavailable) } },
    )
    var choosingMode by rememberSaveable { mutableStateOf(false) }

    // The composer sits above the tab bar, or above the keyboard once that's taller.
    val reserve = contentPadding.calculateBottomPadding()
    val composerInsets = WindowInsets.ime.add(WindowInsets(bottom = spacing.sm)).union(WindowInsets(bottom = reserve))

    val topBar: @Composable () -> Unit = {
        AbbyTopBar(
            title = stringResource(R.string.home_brand),
            modifier = Modifier
                .padding(top = spacing.sm)
                .graphicsLayer { enter(seg(c(), 0f, 0.3f), riseDp = 10f, reduced = reduced) },
        ) {
            AbbyIconButton(
                icon = painterResource(R.drawable.ic_bell),
                contentDescription = stringResource(R.string.cd_notifications),
                onClick = onOpenNotifications,
                iconSize = 26.dp,
            )
            AbbyAvatar(
                contentDescription = stringResource(R.string.cd_profile),
                onClick = onOpenProfile,
            )
        }
    }
    val hero: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(vertical = spacing.sm)) {
            AbbyOrb(
                size = 88.dp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .graphicsLayer {
                        val t = seg(c(), 0.06f, 0.46f)
                        enter(t, riseDp = 20f, blurDp = 18f, reduced = reduced)
                        if (!reduced) {
                            val s = 0.82f + 0.18f * EaseOutBack.transform(t)
                            scaleX = s; scaleY = s
                        }
                    },
            )
            Spacer(Modifier.height(spacing.sm))
            Greeting(c, reduced)
        }
    }
    val grid: @Composable () -> Unit = { QuickActionGrid(c, reduced, onSelect = viewModel::startConversation) }
    val composer: @Composable () -> Unit = {
        val mode = state.mode
        AbbyComposer(
            state = viewModel.draft,
            placeholder = stringResource(R.string.home_composer_placeholder),
            attachments = state.attachments,
            onRemoveAttachment = viewModel::removeAttachment,
            onAttach = inputs.pickPhotos,
            onVoice = inputs.startVoice,
            onSend = viewModel::send,
            onChooseMode = { choosingMode = true },
            mode = mode?.let { ComposerMode(it.icon, stringResource(it.label)) { viewModel.selectMode(null) } },
            modifier = Modifier
                .padding(horizontal = spacing.screen)
                .padding(top = spacing.sm)
                .windowInsetsPadding(composerInsets)
                .graphicsLayer { enter(seg(c(), 0.6f, 0.9f), riseDp = 24f, reduced = reduced) },
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Landscape: greeting on the left; cards and composer on the right.
        val twoPane = maxWidth > maxHeight && maxWidth >= 560.dp
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            if (twoPane) {
                Box(Modifier.padding(horizontal = spacing.screen)) { topBar() }
                Row(Modifier.weight(1f)) {
                    BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                        Column(
                            Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight)
                                .padding(horizontal = spacing.screen),
                            verticalArrangement = Arrangement.Center,
                        ) { hero() }
                    }
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        Box(
                            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                                .padding(horizontal = spacing.screen, vertical = spacing.sm),
                        ) { grid() }
                        composer()
                    }
                }
            } else {
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = maxHeight)
                            .padding(horizontal = spacing.screen),
                        // Free space goes above the orb, under the greeting and under the cards.
                        verticalArrangement = WeightedGaps(0f, 0.5f, 0.7f, 1f),
                    ) {
                        topBar()
                        hero()
                        grid()
                    }
                }
                composer()
            }
        }
        AbbySnackbarHost(
            snackbar,
            Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = spacing.screen),
        )
    }

    if (choosingMode) {
        ModalBottomSheet(
            onDismissRequest = { choosingMode = false },
            sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
            containerColor = AbbyTheme.colors.surface,
            contentColor = AbbyTheme.colors.textPrimary,
        ) {
            ModeSheet(
                selected = state.mode ?: SessionMode.Chat,
                onSelect = {
                    viewModel.selectMode(it)
                    choosingMode = false
                },
            )
        }
    }
}

/**
 * Spreads free vertical space by weight: `weights[0]` before the first child,
 * `weights[i]` between child i-1 and i, the last after the final child.
 */
private class WeightedGaps(private vararg val weights: Float) : Arrangement.Vertical {
    override fun Density.arrange(totalSize: Int, sizes: IntArray, outPositions: IntArray) {
        val free = (totalSize - sizes.sum()).coerceAtLeast(0)
        val total = weights.sum().takeIf { it > 0f } ?: 1f
        var y = 0f
        sizes.forEachIndexed { i, size ->
            y += free * (weights.getOrElse(i) { 0f } / total)
            outPositions[i] = y.toInt()
            y += size
        }
    }
}

@Composable
private fun ModeSheet(selected: SessionMode, onSelect: (SessionMode) -> Unit) {
    val colors = AbbyTheme.colors
    val spacing = AbbyTheme.spacing
    Column(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = spacing.screen)
            .padding(bottom = spacing.lg),
    ) {
        Text(
            stringResource(R.string.home_mode_sheet_title),
            style = AbbyTheme.type.title,
            color = colors.textPrimary,
            modifier = Modifier.padding(bottom = spacing.sm).semantics { heading() },
        )
        (listOf(SessionMode.Chat) + QuickModes).forEach { mode ->
            val isSelected = mode == selected
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .background(if (isSelected) colors.accentSoft.copy(alpha = 0.5f) else colors.surface, AbbyTheme.shapes.medium)
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(mode) })
                    .padding(horizontal = spacing.sm, vertical = spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ModeIcon(mode, 40.dp)
                Column(Modifier.padding(start = spacing.sm).weight(1f)) {
                    Text(
                        stringResource(if (mode == SessionMode.Chat) R.string.home_mode_chat else mode.label),
                        style = AbbyTheme.type.label,
                        color = colors.textPrimary,
                    )
                    Text(stringResource(mode.subtitle), style = AbbyTheme.type.bodySmall, color = colors.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun ModeIcon(mode: SessionMode, size: Dp) {
    Box(
        Modifier.size(size).background(AbbyTheme.colors.accentSoft, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(mode.icon), contentDescription = null, tint = AbbyTheme.colors.iconPrimary, modifier = Modifier.size(size * 0.52f))
    }
}

@Composable
private fun ColumnScope.Greeting(c: () -> Float, reduced: Boolean) {
    val colors = AbbyTheme.colors
    Text(
        stringResource(R.string.home_greeting),
        style = AbbyTheme.type.display,
        color = colors.textPrimary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .semantics { heading() }
            .graphicsLayer { enter(seg(c(), 0.2f, 0.52f), riseDp = 18f, reduced = reduced) },
    )
    Text(
        stringResource(R.string.home_greeting_question),
        style = AbbyTheme.type.subhead,
        color = colors.textSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .graphicsLayer { enter(seg(c(), 0.28f, 0.6f), riseDp = 14f, reduced = reduced) },
    )
    // Hand-drawn swoosh that draws itself in.
    Canvas(
        Modifier
            .align(Alignment.CenterHorizontally)
            .offset(x = (-24).dp)
            .padding(top = AbbyTheme.spacing.xs)
            .size(width = 120.dp, height = 10.dp),
    ) {
        val t = seg(c(), 0.5f, 0.78f)
        if (t <= 0f) return@Canvas
        val path = Path().apply {
            moveTo(0f, size.height * 0.95f)
            quadraticTo(size.width * 0.45f, -size.height * 0.2f, size.width, size.height * 0.3f)
        }
        val measure = PathMeasure().apply { setPath(path, false) }
        val part = Path()
        measure.getSegment(0f, measure.length * FastOutSlowInEasing.transform(t), part, true)
        drawPath(part, colors.accent, style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun QuickActionGrid(c: () -> Float, reduced: Boolean, onSelect: (SessionMode) -> Unit) {
    val gap = AbbyTheme.spacing.sm + 2.dp
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        QuickModes.chunked(2).forEachIndexed { row, pair ->
            // Cards in a row share the taller one's height.
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(gap)) {
                pair.forEachIndexed { col, mode ->
                    val start = 0.36f + (row * 2 + col) * 0.06f
                    QuickActionCard(
                        mode = mode,
                        onClick = { onSelect(mode) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer { enter(seg(c(), start, start + 0.3f), riseDp = 22f, reduced = reduced) },
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(mode: SessionMode, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AbbyTheme.colors
    val title = stringResource(mode.label)
    AbbyCard(modifier = modifier, onClick = onClick, onClickLabel = title) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ModeIcon(mode, 42.dp)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(30.dp).background(colors.surfaceSunken, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = colors.iconPrimary, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(AbbyTheme.spacing.sm))
        Text(title, style = AbbyTheme.type.title, color = colors.textPrimary)
        Spacer(Modifier.height(2.dp))
        Text(stringResource(mode.subtitle), style = AbbyTheme.type.bodySmall, color = colors.textSecondary)
    }
}
