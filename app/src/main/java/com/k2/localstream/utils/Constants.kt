package com.k2.localstream.utils

import android.Manifest
import android.content.Context
import android.os.Build

internal fun String.toReadablePermission(): String {
    return substringAfterLast('.')
        .replace('_', ' ')
        .lowercase()
        .replaceFirstChar { it.uppercase() }
}

internal val PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
    listOf(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.ACCESS_LOCAL_NETWORK,
    )
} else {
    listOf(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO,
    )
}

const val STREAM_PROTOCOL = "rtsp"
private const val VIEW_PROTOCOL = "http"
private const val VIEW_PORT = "8889"

fun webRtcWatchUrl(pref: StreamPref): String {
    return "$VIEW_PROTOCOL://${pref.host}:${VIEW_PORT}/${pref.name}"
}

fun rtspWatchUrl(context: Context, pref: StreamPref): String {
    val ip = getLocalIpAddress(context) ?: "localhost"
    return "$STREAM_PROTOCOL://${ip}:${pref.port}/${pref.name}"
}

fun webRtcWatchUrl(pref: WatchPref): String {
    return "$VIEW_PROTOCOL://${pref.host}:${pref.port}/${pref.name}"
}

 const val mediamtxConfig =
    "{" +
            "  \"logLevel\": \"info\"," +
            "  \"logDestinations\": [" +
            "    \"stdout\"" +
            "  ]," +
            "  \"logFile\": \"mediamtx.log\"," +
            "  \"readTimeout\": \"10s\"," +
            "  \"writeTimeout\": \"10s\"," +
            "  \"writeQueueSize\": 512," +
            "  \"udpMaxPayloadSize\": 1472," +
            "  \"externalAuthenticationURL\": \"\"," +
            "  \"api\": false," +
            "  \"apiAddress\": \"127.0.0.1:9997\"," +
            "  \"metrics\": false," +
            "  \"metricsAddress\": \"127.0.0.1:9998\"," +
            "  \"pprof\": false," +
            "  \"pprofAddress\": \"127.0.0.1:9999\"," +
            "  \"runOnConnect\": \"\"," +
            "  \"runOnConnectRestart\": false," +
            "  \"runOnDisconnect\": \"\"," +
            "  \"rtsp\": true," +
            "  \"protocols\": [" +
            "    \"multicast\"," +
            "    \"tcp\"," +
            "    \"udp\"" +
            "  ]," +
            "  \"encryption\": \"no\"," +
            "  \"rtspAddress\": \":8554\"," +
            "  \"rtspsAddress\": \":8322\"," +
            "  \"rtpAddress\": \":8000\"," +
            "  \"rtcpAddress\": \":8001\"," +
            "  \"multicastIPRange\": \"224.1.0.0/16\"," +
            "  \"multicastRTPPort\": 8002," +
            "  \"multicastRTCPPort\": 8003," +
            "  \"serverKey\": \"server.key\"," +
            "  \"serverCert\": \"server.crt\"," +
            "  \"authMethods\": [" +
            "    \"basic\"" +
            "  ]," +
            "  \"rtmp\": true," +
            "  \"rtmpAddress\": \":1935\"," +
            "  \"rtmpEncryption\": \"no\"," +
            "  \"rtmpsAddress\": \":1936\"," +
            "  \"rtmpServerKey\": \"server.key\"," +
            "  \"rtmpServerCert\": \"server.crt\"," +
            "  \"hls\": true," +
            "  \"hlsAddress\": \":8888\"," +
            "  \"hlsEncryption\": false," +
            "  \"hlsServerKey\": \"server.key\"," +
            "  \"hlsServerCert\": \"server.crt\"," +
            "  \"hlsAlwaysRemux\": false," +
            "  \"hlsVariant\": \"lowLatency\"," +
            "  \"hlsSegmentCount\": 7," +
            "  \"hlsSegmentDuration\": \"1s\"," +
            "  \"hlsPartDuration\": \"200ms\"," +
            "  \"hlsSegmentMaxSize\": \"50M\"," +
            "  \"hlsAllowOrigin\": \"*\"," +
            "  \"hlsTrustedProxies\": []," +
            "  \"hlsDirectory\": \"\"," +
            "  \"webrtc\": true," +
            "  \"webrtcAddress\": \":8889\"," +
            "  \"webrtcEncryption\": false," +
            "  \"webrtcServerKey\": \"server.key\"," +
            "  \"webrtcServerCert\": \"server.crt\"," +
            "  \"webrtcAllowOrigin\": \"*\"," +
            "  \"webrtcTrustedProxies\": []," +
            "  \"webrtcLocalUDPAddress\": \":8189\"," +
            "  \"webrtcLocalTCPAddress\": \"\"," +
            "  \"webrtcIPsFromInterfaces\": true," +
            "  \"webrtcIPsFromInterfacesList\": []," +
            "  \"webrtcAdditionalHosts\": []," +
            "  \"webrtcICEServers2\": []," +
            "  \"srt\": true," +
            "  \"srtAddress\": \":8890\"," +
            "  \"pathDefaults\": {" +
            "    \"name\": \"\"," +
            "    \"source\": \"publisher\"," +
            "    \"sourceFingerprint\": \"\"," +
            "    \"sourceOnDemand\": false," +
            "    \"sourceOnDemandStartTimeout\": \"10s\"," +
            "    \"sourceOnDemandCloseAfter\": \"10s\"," +
            "    \"maxReaders\": 0," +
            "    \"srtReadPassphrase\": \"\"," +
            "    \"fallback\": \"\"," +
            "    \"record\": false," +
            "    \"recordPath\": \"./recordings/%path/%Y-%m-%d_%H-%M-%S-%f\"," +
            "    \"recordFormat\": \"fmp4\"," +
            "    \"recordPartDuration\": \"100ms\"," +
            "    \"recordSegmentDuration\": \"1h0m0s\"," +
            "    \"recordDeleteAfter\": \"24h0m0s\"," +
            "    \"publishUser\": \"\"," +
            "    \"publishPass\": \"\"," +
            "    \"publishIPs\": []," +
            "    \"readUser\": \"\"," +
            "    \"readPass\": \"\"," +
            "    \"readIPs\": []," +
            "    \"overridePublisher\": true," +
            "    \"srtPublishPassphrase\": \"\"," +
            "    \"rtspTransport\": \"automatic\"," +
            "    \"rtspAnyPort\": false," +
            "    \"rtspRangeType\": \"\"," +
            "    \"rtspRangeStart\": \"\"," +
            "    \"sourceRedirect\": \"\"," +
            "    \"rpiCameraCamID\": 0," +
            "    \"rpiCameraWidth\": 1920," +
            "    \"rpiCameraHeight\": 1080," +
            "    \"rpiCameraHFlip\": false," +
            "    \"rpiCameraVFlip\": false," +
            "    \"rpiCameraBrightness\": 0," +
            "    \"rpiCameraContrast\": 1," +
            "    \"rpiCameraSaturation\": 1," +
            "    \"rpiCameraSharpness\": 1," +
            "    \"rpiCameraExposure\": \"normal\"," +
            "    \"rpiCameraAWB\": \"auto\"," +
            "    \"rpiCameraDenoise\": \"off\"," +
            "    \"rpiCameraShutter\": 0," +
            "    \"rpiCameraMetering\": \"centre\"," +
            "    \"rpiCameraGain\": 0," +
            "    \"rpiCameraEV\": 0," +
            "    \"rpiCameraROI\": \"\"," +
            "    \"rpiCameraHDR\": false," +
            "    \"rpiCameraTuningFile\": \"\"," +
            "    \"rpiCameraMode\": \"\"," +
            "    \"rpiCameraFPS\": 30," +
            "    \"rpiCameraIDRPeriod\": 60," +
            "    \"rpiCameraBitrate\": 1000000," +
            "    \"rpiCameraProfile\": \"main\"," +
            "    \"rpiCameraLevel\": \"4.1\"," +
            "    \"rpiCameraAfMode\": \"continuous\"," +
            "    \"rpiCameraAfRange\": \"normal\"," +
            "    \"rpiCameraAfSpeed\": \"normal\"," +
            "    \"rpiCameraLensPosition\": 0," +
            "    \"rpiCameraAfWindow\": \"\"," +
            "    \"rpiCameraTextOverlayEnable\": false," +
            "    \"rpiCameraTextOverlay\": \"%Y-%m-%d %H:%M:%S - MediaMTX\"," +
            "    \"runOnInit\": \"\"," +
            "    \"runOnInitRestart\": false," +
            "    \"runOnDemand\": \"\"," +
            "    \"runOnDemandRestart\": false," +
            "    \"runOnDemandStartTimeout\": \"10s\"," +
            "    \"runOnDemandCloseAfter\": \"10s\"," +
            "    \"runOnUnDemand\": \"\"," +
            "    \"runOnReady\": \"\"," +
            "    \"runOnReadyRestart\": false," +
            "    \"runOnNotReady\": \"\"," +
            "    \"runOnRead\": \"\"," +
            "    \"runOnReadRestart\": false," +
            "    \"runOnUnread\": \"\"," +
            "    \"runOnRecordSegmentCreate\": \"\"," +
            "    \"runOnRecordSegmentComplete\": \"\"" +
            "  }," +
            "  \"paths\": {" +
            "    \"all_others\": null" +
            "  }" +
            "}"
