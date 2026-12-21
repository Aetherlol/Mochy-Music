// Streamy is built on top of Mochy Music by realidkroo (github.com/realidkroo/mochy-music)
package com.mochyy.mochymusic.ui.component

import android.app.Activity
import android.app.Application
import android.content.ComponentName
import android.content.ContentProvider
import android.content.ContentValues
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.mochyy.mochymusic.playback.MusicService
import com.google.common.util.concurrent.ListenableFuture

/** Adds the island on top of the main screen. Declared in the manifest, not exported. */
class StreamyHook : ContentProvider(), Application.ActivityLifecycleCallbacks {
    private val open = mutableMapOf<Activity, ListenableFuture<MediaController>>()

    override fun onCreate(): Boolean {
        (context?.applicationContext as? Application)?.registerActivityLifecycleCallbacks(this)
        return true
    }

    override fun onActivityResumed(activity: Activity) {
        if (activity !is ComponentActivity || activity in open) return
        if (activity.javaClass.name != "com.mochyy.mochymusic.MainActivity") return
        val future = runCatching {
            val token = SessionToken(activity, ComponentName(activity, MusicService::class.java))
            MediaController.Builder(activity, token).buildAsync()
        }.getOrNull() ?: return
        open[activity] = future
        future.addListener({
            val player = runCatching { future.get() }.getOrNull() ?: return@addListener
            val view = ComposeView(activity).apply { setContent { Island(player) } }
            val wrap = FrameLayout.LayoutParams.WRAP_CONTENT
            activity.addContentView(view, FrameLayout.LayoutParams(wrap, wrap, Gravity.TOP or Gravity.CENTER_HORIZONTAL))
        }, ContextCompat.getMainExecutor(activity))
    }

    override fun onActivityDestroyed(activity: Activity) {
        open.remove(activity)?.let { MediaController.releaseFuture(it) }
    }

    override fun onActivityCreated(a: Activity, b: Bundle?) {}
    override fun onActivityStarted(a: Activity) {}
    override fun onActivityPaused(a: Activity) {}
    override fun onActivityStopped(a: Activity) {}
    override fun onActivitySaveInstanceState(a: Activity, b: Bundle) {}
    override fun query(u: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?) = null
    override fun getType(u: Uri): String? = null
    override fun insert(u: Uri, v: ContentValues?): Uri? = null
    override fun delete(u: Uri, s: String?, a: Array<out String>?) = 0
    override fun update(u: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0
}

@Composable
private fun Island(player: Player) {
    var tick by remember { mutableIntStateOf(0) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onEvents(p: Player, events: Player.Events) { tick++ }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
    key(tick) {}
    val data = remember(tick) { player.mediaMetadata to player.isPlaying }
    Box {
        StreamyIsland(
            data.first.title?.toString(), data.first.artist?.toString().orEmpty(),
            data.first.artworkUri?.toString(), data.second,
            { player.seekToPrevious() },
            { if (player.isPlaying) player.pause() else player.play() },
            { player.seekToNext() },
        )
    }
}
