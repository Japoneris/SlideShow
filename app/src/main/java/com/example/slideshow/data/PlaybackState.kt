package com.example.slideshow.data

enum class PauseReason { MANUAL, INFO_PANEL, TAG_EDITOR, SLEEP }

/**
 * Playback is blocked while any pause reason is active. Keeping reasons separate
 * means, for example, closing the info panel cannot undo a manual pause.
 */
data class PlaybackState(val reasons: Set<PauseReason> = emptySet()) {
    val isPlaying: Boolean get() = reasons.isEmpty()

    fun withReason(reason: PauseReason, active: Boolean): PlaybackState = copy(
        reasons = if (active) reasons + reason else reasons - reason
    )

    fun toggleManual(): PlaybackState = withReason(
        PauseReason.MANUAL,
        !reasons.contains(PauseReason.MANUAL)
    )
}
