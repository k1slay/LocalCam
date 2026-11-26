package com.k2.localstream.ui

import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.viewinterop.AndroidView
import com.pedro.library.base.StreamBase


@Composable
fun PreviewCam(stream: StreamBase) {
    AndroidView(
        modifier = Modifier
            .keepScreenOn()
            .fillMaxWidth(0.8F)
            .fillMaxHeight(0.5F),
        factory = { context ->
            SurfaceView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                holder.addCallback(object : SurfaceHolder.Callback {
                    override fun surfaceCreated(holder: SurfaceHolder) {
                        if (stream.isOnPreview.not()) {
                            stream.startPreview(this@apply)
                        }
                    }

                    override fun surfaceChanged(
                        holder: SurfaceHolder,
                        format: Int,
                        width: Int,
                        height: Int
                    ) {
                        stream.getGlInterface().setPreviewResolution(width, height)
                    }

                    override fun surfaceDestroyed(holder: SurfaceHolder) {
                        if (stream.isOnPreview) {
                            stream.stopPreview()
                        }
                    }
                })
            }
        }
    )

}
