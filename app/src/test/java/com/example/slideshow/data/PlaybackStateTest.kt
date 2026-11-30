package com.example.slideshow.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackStateTest {

    @Test
    fun manualPauseSurvivesInfoPanelClosing() {
        var state = PlaybackState()
            .withReason(PauseReason.MANUAL, true)
            .withReason(PauseReason.INFO_PANEL, true)

        state = state.withReason(PauseReason.INFO_PANEL, false)

        assertFalse(state.isPlaying)
        assertTrue(state.withReason(PauseReason.MANUAL, false).isPlaying)
    }

    @Test
    fun everyPauseReasonStopsPlaybackIndependently() {
        PauseReason.values().forEach { reason ->
            assertFalse(PlaybackState().withReason(reason, true).isPlaying)
        }
        assertTrue(PlaybackState().isPlaying)
    }

    @Test
    fun manualPauseSurvivesTagEditorClosing() {
        var state = PlaybackState()
            .withReason(PauseReason.MANUAL, true)
            .withReason(PauseReason.TAG_EDITOR, true)

        state = state.withReason(PauseReason.TAG_EDITOR, false)

        assertFalse(state.isPlaying)
        assertTrue(state.withReason(PauseReason.MANUAL, false).isPlaying)
    }

    @Test
    fun manualToggleDoesNotClearOtherReasons() {
        val state = PlaybackState().withReason(PauseReason.SLEEP, true)
        val toggled = state.toggleManual()

        assertFalse(toggled.isPlaying)
        assertTrue(toggled.reasons.contains(PauseReason.SLEEP))
        assertTrue(toggled.reasons.contains(PauseReason.MANUAL))
        assertFalse(toggled.toggleManual().reasons.contains(PauseReason.MANUAL))
    }
}
