package com.k2.localstream.utils

import android.content.Context
import com.pedro.common.AudioCodec
import com.pedro.common.ConnectChecker
import com.pedro.common.VideoCodec
import com.pedro.encoder.input.sources.video.Camera1Source
import com.pedro.encoder.input.sources.video.Camera2Source
import com.pedro.extrasources.CameraXSource
import com.pedro.library.base.StreamBase
import com.pedro.library.rtsp.RtspStream
import com.pedro.library.util.QueueAwareBitrateAdapter
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

interface StreamWrapper {
    fun prepare(context: Context): Boolean
    fun start(url: String): Boolean
    fun stop(release: Boolean = false)
    val streamer: StreamBase

    val isStreaming: StateFlow<Boolean>
    val prepared: Boolean
    fun flipCamera()
}

@Singleton
class StreamWrapperImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val logger: Logger,
) : StreamWrapper, ConnectChecker {

    val width = 1280
    val height = 720
    val vBitrate = 2_000 * 1000
    private var rotation = 0
    private val sampleRate = 48000
    private val isStereo = true
    private val aBitrate = 128 * 1000

    internal lateinit var stream: RtspStream

    override val streamer: StreamBase
        get() = stream

    private var preparedInternal: Boolean = false

    override val prepared: Boolean
        get() = preparedInternal

    override val isStreaming = MutableStateFlow(false)

    private val bitrateAdapter = QueueAwareBitrateAdapter(maxBitrate = vBitrate + aBitrate) {
        stream.setVideoBitrateOnFly(it - aBitrate)
    }

    override fun start(url: String): Boolean {
        prepare(context)
        if (!stream.isStreaming) {
            stream.startStream(url)
        }
        return true
    }

    override fun prepare(context: Context): Boolean {
        if (prepared) {
            return true
        }
        stream = RtspStream(context, this).apply {
            getGlInterface().autoHandleOrientation = true
            // Set codecs BEFORE preparing encoders
            setAudioCodec(AudioCodec.OPUS)
            setVideoCodec(VideoCodec.H264)
        }
        val prepared = try {
            stream.prepareVideo(width, height, vBitrate, rotation = rotation, fps = 24, iFrameInterval = 1)
                    && stream.prepareAudio(sampleRate, isStereo, aBitrate)
        } catch (_: IllegalArgumentException) {
            false
        }
        if (!prepared) {
            context.info("Audio or Video configuration failed")
        }
        stream.getStreamClient().setReTries(5)
        stream.getStreamClient().resizeCache(12)
        stream.changeVideoSource(CameraXSource(context.applicationContext))
        preparedInternal = prepared
        return prepared
    }

    override fun stop(release: Boolean) {
        if (prepared.not()) {
            return
        }
        if (stream.isStreaming) {
            stream.stopStream()
        }
        if (release) {
            preparedInternal = false
            stream.release()

        }
    }

    override fun onConnectionStarted(url: String) {
        bitrateAdapter.reset()
        logger.append(Log("Connecting to: $url", LogLevel.Info))
    }

    override fun onConnectionSuccess() {
        context.info("Connected")
        logger.append(Log("Connected to server", LogLevel.Info))
        isStreaming.update { true }
    }

    override fun flipCamera() {
        when (val source = stream.videoSource) {
            is Camera1Source -> source.switchCamera()
            is Camera2Source -> source.switchCamera()
            is CameraXSource -> source.switchCamera()
        }
        logger.append(Log("Flipping camera", LogLevel.Info))
    }

    override fun onConnectionFailed(reason: String) {
        if (stream.getStreamClient().reTry(5000, reason, null)) {
            context.info("Connection failed, retrying: $reason")
            logger.append(Log("Connection failed, retrying: $reason", LogLevel.Error))
            isStreaming.update { false }
        } else {
            isStreaming.update { false }
            stream.stopStream()
            context.info("Connection failed: $reason")
            logger.append(Log("Connection failed: $reason", LogLevel.Error))
        }
    }

    override fun onDisconnect() {
        isStreaming.update { false }
        context.info("Disconnected")
        logger.append(Log("Disconnected", LogLevel.Error))
    }

    override fun onAuthError() {
        stream.stopStream()
        isStreaming.update { false }
        context.info("Auth error")
        logger.append(Log("Auth error", LogLevel.Error))
    }

    override fun onAuthSuccess() {
        context.info("Auth success")
        logger.append(Log("Auth success", LogLevel.Error))
    }

}
