package io.github.jqssun.airplay.dlna

import org.junit.Assert.assertEquals
import org.junit.Test

class DlnaVolumeTest {
    private val changes = mutableListOf<String>()
    private val player = object : DlnaPlayerController {
        override fun snapshot() = DlnaPlaybackSnapshot(volume = 18, muted = true)
        override fun setVolume(percent: Int) { changes += "volume=$percent" }
        override fun setMute(muted: Boolean) { changes += "mute=$muted" }
        override fun setUri(uri: String, metadata: String) { error("Unexpected URI") }
        override fun play() { error("Unexpected play") }
        override fun pause() { error("Unexpected pause") }
        override fun stop() { error("Unexpected stop") }
        override fun seek(positionMs: Long) { error("Unexpected seek") }
    }

    private fun send(action: String, vararg args: Pair<String, String>) {
        val command = DlnaSoap.Command(action, DlnaDescriptions.RCS, mapOf("InstanceID" to "0", *args))
        DlnaSoap.execute("RenderingControl", command, player)
    }

    @Test fun selectingTheDefaultPresetDoesNotWriteVolumeOrMute() {
        send("SelectPreset", "PresetName" to "FactoryDefaults")
        assertEquals(emptyList<String>(), changes)
    }

    @Test fun explicitControlsStillReachThePlayer() {
        send("SetVolume", "Channel" to "Master", "DesiredVolume" to "24")
        send("SetMute", "Channel" to "Master", "DesiredMute" to "0")
        assertEquals(listOf("volume=24", "mute=false"), changes)
    }
}
