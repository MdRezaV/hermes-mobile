package com.m57.hermescontrol.ui.chat.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.m57.hermescontrol.R
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Compact `+` attach button for the start of the chat composer row.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ComposerAttachButton(
    isConnected: Boolean,
    onAttachTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = composerPalette()
    FilledIconButton(
        onClick = onAttachTap,
        shapes = IconButtonDefaults.shapes(),
        enabled = isConnected,
        colors = flatIconButtonColors(palette),
        modifier = modifier.size(ControlSize).testTag("attachment_button"),
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = stringResource(R.string.chat_attach_file),
        )
    }
}

/**
 * Compact trailing action slot for the chat composer: morphs between
 * mic (idle), send (draft present), and stop (streaming without a draft),
 * with an inline stop button next to send when interrupting mid-turn.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ComposerActionSlot(
    isConnected: Boolean,
    isListening: Boolean,
    canSend: Boolean,
    showSend: Boolean,
    onSend: () -> Unit,
    canInterrupt: Boolean,
    onStopGeneration: () -> Unit,
    onMicTap: () -> Unit,
    onMicHoldStart: () -> Unit,
    onMicHoldEnd: () -> Unit,
    onMicHoldCancel: () -> Unit,
    onMicLock: () -> Unit,
    isVoiceNoteLocked: Boolean,
    onSlideProgress: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = composerPalette()
    val currentIsConnected = rememberUpdatedState(isConnected)
    val currentShowSend = rememberUpdatedState(showSend)
    val currentCanInterrupt = rememberUpdatedState(canInterrupt)
    val currentIsVoiceNoteLocked = rememberUpdatedState(isVoiceNoteLocked)
    val currentOnMicHoldStart = rememberUpdatedState(onMicHoldStart)
    val currentOnMicHoldEnd = rememberUpdatedState(onMicHoldEnd)
    val currentOnMicHoldCancel = rememberUpdatedState(onMicHoldCancel)
    val currentOnMicLock = rememberUpdatedState(onMicLock)
    val currentOnSlideProgress = rememberUpdatedState(onSlideProgress)
    val haptic = LocalHapticFeedback.current
    val cancelDistancePx =
        with(LocalDensity.current) {
            minOf(
                LocalConfiguration.current.screenWidthDp.dp
                    .toPx() * 0.35f,
                MAX_CANCEL_DISTANCE_DP.dp.toPx(),
            )
        }
    val actionMicGesture =
        Modifier.pointerInput(Unit) {
            micHoldHandler(
                isEnabled = {
                    currentIsConnected.value && !currentShowSend.value && !currentCanInterrupt.value &&
                        !currentIsVoiceNoteLocked.value
                },
                onHoldStart = { currentOnMicHoldStart.value() },
                onHoldEnd = { currentOnMicHoldEnd.value() },
                onHoldCancel = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    currentOnMicHoldCancel.value()
                },
                onHoldLock = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    currentOnMicLock.value()
                },
                onSlideProgress = { currentOnSlideProgress.value(it) },
                cancelDistance = cancelDistancePx,
            )
        }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        AnimatedVisibility(
            visible = showSend && canInterrupt,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut() + scaleOut(targetScale = 0.8f),
        ) {
            FilledIconButton(
                onClick = onStopGeneration,
                shapes = IconButtonDefaults.shapes(),
                colors = flatIconButtonColors(palette),
                modifier = Modifier.size(ControlSize).testTag("stop_button"),
            ) {
                Icon(
                    imageVector = Icons.Default.Stop,
                    contentDescription = stringResource(R.string.chat_voice_stop_generating),
                )
            }
        }

        val actionStops = canInterrupt && !showSend
        val actionEnabled =
            if (isVoiceNoteLocked) {
                true
            } else if (showSend) {
                canSend
            } else {
                isConnected
            }
        val actionCorner by animateDpAsState(
            targetValue =
                when {
                    actionStops || isListening -> 12.dp
                    showSend || isVoiceNoteLocked -> 16.dp
                    else -> 24.dp
                },
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "composer_action_corner",
        )
        val actionContainer =
            if (!showSend && isListening) MaterialTheme.colorScheme.errorContainer else palette.action
        val actionContent =
            if (!showSend && isListening) MaterialTheme.colorScheme.onErrorContainer else palette.onAction
        val actionColors =
            IconButtonDefaults.filledIconButtonColors(
                containerColor = actionContainer,
                contentColor = actionContent,
            )
        val actionTint = if (actionEnabled) actionColors.contentColor else actionColors.disabledContentColor
        Box(
            modifier =
                Modifier
                    .size(ControlSize)
                    .clip(RoundedCornerShape(actionCorner))
                    .background(
                        if (actionEnabled) actionColors.containerColor else actionColors.disabledContainerColor,
                    ).combinedClickable(
                        enabled = actionEnabled,
                        onClick = {
                            when {
                                isVoiceNoteLocked -> onMicTap()
                                actionStops -> onStopGeneration()
                                showSend -> onSend()
                                else -> onMicTap()
                            }
                        },
                    ).testTag(
                        when {
                            isVoiceNoteLocked -> "voice_note_send_button"
                            actionStops -> "stop_button"
                            showSend -> "send_button"
                            isListening -> "mic_stop_button"
                            else -> "mic_button"
                        },
                    ).then(if (showSend || canInterrupt) Modifier else actionMicGesture),
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(
                targetState =
                    when {
                        isVoiceNoteLocked -> ActionGlyph.SEND
                        actionStops -> ActionGlyph.STOP
                        showSend -> ActionGlyph.SEND
                        isListening -> ActionGlyph.STOP
                        else -> ActionGlyph.VOICE
                    },
                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                label = "composer_action_glyph",
            ) { glyph ->
                when (glyph) {
                    ActionGlyph.SEND -> {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription =
                                if (isVoiceNoteLocked) {
                                    stringResource(R.string.chat_voice_send_desc)
                                } else {
                                    stringResource(R.string.chat_send_desc)
                                },
                            tint = actionTint,
                        )
                    }

                    ActionGlyph.STOP -> {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription =
                                if (canInterrupt) {
                                    stringResource(R.string.chat_voice_stop_generating)
                                } else {
                                    stringResource(R.string.chat_stop_listening)
                                },
                            tint = actionTint,
                        )
                    }

                    ActionGlyph.VOICE -> {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = stringResource(R.string.chat_mic),
                            tint = actionTint,
                        )
                    }
                }
            }
        }
    }
}

private val ControlSize = 48.dp

private enum class ActionGlyph { SEND, STOP, VOICE }

@Composable
private fun flatIconButtonColors(palette: ComposerPalette): IconButtonColors =
    IconButtonDefaults.filledIconButtonColors(
        containerColor = palette.control,
        contentColor = palette.onControl,
    )

/**
 * Model label for the composer pill:
 * When [showProvider] is true, shows the session's "provider/model" id with
 * only the "custom:" marker removed from the provider ("custom:acme/glm-5.3"
 * → "acme/glm-5.3"). The provider is kept so the same model served by
 * different providers never renders identically.
 * When [showProvider] is false (default), shows only the model name ("openai/gpt-5"
 * → "gpt-5", "custom:acme/glm-5.3" → "glm-5.3").
 */
internal fun composerModelLabel(
    sessionModel: String,
    showProvider: Boolean = false,
): String {
    val slash = sessionModel.indexOf('/')
    if (slash <= 0) return sessionModel

    val rawProvider = sessionModel.substring(0, slash)
    val model = sessionModel.substring(slash + 1)
    if (model.isBlank()) return sessionModel

    if (rawProvider == CUSTOM_PROVIDER_PREFIX) return sessionModel

    if (!showProvider) {
        val leaf = sessionModel.substringAfterLast('/')
        return if (leaf.isNotBlank()) leaf else sessionModel
    }

    val provider =
        if (rawProvider.startsWith(CUSTOM_PROVIDER_PREFIX) && rawProvider.length > CUSTOM_PROVIDER_PREFIX.length) {
            rawProvider.removePrefix(CUSTOM_PROVIDER_PREFIX)
        } else {
            rawProvider
        }
    return "$provider/$model"
}

private const val CUSTOM_PROVIDER_PREFIX = "custom:"

/**
 * Build a human-readable label from a reasoning effort level.
 *
 * @param level One of: "none", "minimal", "low", "medium", "high",
 *              "xhigh", "max", "ultra", or null for model default.
 * @return Display string such as "None", "Low", "XHigh", "Ultra", etc.
 */
fun buildReasoningLabel(
    level: String?,
    wireLevel: String? = null,
    defaultLabel: String = "Default",
): String {
    val reqLabel =
        when (level) {
            null -> defaultLabel
            "none" -> "None"
            "minimal" -> "Minimal"
            "low" -> "Low"
            "medium" -> "Med"
            "high" -> "High"
            "xhigh" -> "XHigh"
            "max" -> "Max"
            "ultra" -> "Ultra"
            else -> level
        }
    if (wireLevel != null && !wireLevel.equals(level, ignoreCase = true) && level != "none") {
        val wireLabel =
            when (wireLevel) {
                "minimal" -> "Minimal"
                "low" -> "Low"
                "medium" -> "Med"
                "high" -> "High"
                "xhigh" -> "XHigh"
                "max" -> "Max"
                "ultra" -> "Ultra"
                else -> wireLevel
            }
        return "$reqLabel→$wireLabel"
    }
    return reqLabel
}

/**
 * Telegram-style mic gesture: press and hold past [HOLD_TO_RECORD_THRESHOLD_MS]
 * records a voice note, release sends it, dragging into the cancel zone
 * cancels, and sliding up past [MIC_SLIDE_LOCK_DP] locks the recording
 * hands-free. Short taps use the control's normal click handler for dictation,
 * so touch and accessibility actions share one callback path.
 *
 * Distances and outcomes mirror Telegram's recorder: the full cancel distance
 * is a third of the composer capped at [MAX_CANCEL_DISTANCE_DP]; releasing
 * below [CANCEL_RELEASE_ALPHA] of it cancels (dragging back out before release
 * un-cancels); dragging all the way cancels mid-gesture; [onSlideProgress]
 * reports the 1 → 0 drag fraction so the recording strip can track and fade
 * its hint; locking only arms while the gesture stays clear of the cancel zone
 * ([LOCK_MIN_ALPHA]).
 *
 * The whole down-to-up sequence lives in this one pointer loop, so the release
 * that submits can never be lost to a recomposition between press and
 * finger-up — an earlier interaction-source based approach could lose it and
 * leave the recorder running until some later tap "sent" the stale clip.
 *
 * Once the hold phase arms, every event is consumed: the shared click handler
 * otherwise also observes the stationary release that ends a hold (there is no
 * drag to cancel it), and re-dispatches the tap action — the system dictation
 * intent launched every time a voice note was sent (regression, #1247).
 */
private suspend fun PointerInputScope.micHoldHandler(
    isEnabled: () -> Boolean,
    onHoldStart: () -> Unit,
    onHoldEnd: () -> Unit,
    onHoldCancel: () -> Unit,
    onHoldLock: () -> Unit,
    onSlideProgress: (Float) -> Unit,
    cancelDistance: Float,
) {
    val lockSlop = MIC_SLIDE_LOCK_DP.dp.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (!isEnabled()) {
            return@awaitEachGesture
        }

        fun slideAlpha(position: Offset): Float =
            (1f + (position.x - down.position.x) / cancelDistance).coerceIn(0f, 1f)

        fun slidUp(position: Offset): Boolean = position.y - down.position.y < -lockSlop

        // Phase 1 — a finger-up before the threshold is a plain tap, left to
        // the click handler. Dragging into the cancel zone aborts the gesture.
        // Events are not consumed yet, so the tap path stays intact.
        var earlyUp = false
        var gestureAborted = false
        withTimeoutOrNull(HOLD_TO_RECORD_THRESHOLD_MS) {
            while (true) {
                val event = awaitPointerEvent()
                val change =
                    event.changes.firstOrNull { it.id == down.id }
                        ?: run {
                            gestureAborted = true
                            return@withTimeoutOrNull
                        }
                if (!change.pressed) {
                    earlyUp = true
                    return@withTimeoutOrNull
                }
                if (change.isConsumed || slideAlpha(change.position) < CANCEL_RELEASE_ALPHA) {
                    gestureAborted = true
                    return@withTimeoutOrNull
                }
            }
        }
        if (gestureAborted) {
            return@awaitEachGesture
        }
        if (earlyUp) {
            return@awaitEachGesture
        }

        // Phase 2 — the threshold passed with the finger down: record until
        // the finger lifts (send, unless dragged into the cancel zone), drags
        // all the way left (cancel), or slides up (lock hands-free).
        onHoldStart()
        var send = false
        var lock = false
        try {
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                val alpha = slideAlpha(change.position)
                onSlideProgress(alpha)
                if (!change.pressed) {
                    change.consume()
                    send = alpha >= CANCEL_RELEASE_ALPHA
                    break
                }
                if (change.isConsumed) {
                    change.consume()
                    break
                }
                if (alpha <= 0f) {
                    change.consume()
                    break
                }
                if (slidUp(change.position) && alpha >= LOCK_MIN_ALPHA) {
                    lock = true
                    change.consume()
                    break
                }
                change.consume()
            }
        } finally {
            onSlideProgress(1f)
            when {
                lock -> onHoldLock()
                send -> onHoldEnd()
                else -> onHoldCancel()
            }
        }
    }
}

/** A press shorter than this is a tap; longer arms voice-note recording. */
private const val HOLD_TO_RECORD_THRESHOLD_MS = 400L

/** Sliding this far up from the mic button locks the recording hands-free. */
private const val MIC_SLIDE_LOCK_DP = 57

/** Full slide-to-cancel distance: a third of the composer (Telegram). */
private const val MAX_CANCEL_DISTANCE_DP = 140

/** Releasing below this drag fraction of the cancel distance cancels. */
private const val CANCEL_RELEASE_ALPHA = 0.45f

/** Locking only arms while the gesture stays clear of the cancel zone. */
private const val LOCK_MIN_ALPHA = 0.7f
