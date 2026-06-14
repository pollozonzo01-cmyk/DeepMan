package com.deeptv

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.source.hls.HlsMediaSource
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.google.android.exoplayer2.util.Util
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {
    
    private lateinit var playerView: com.google.android.exoplayer2.ui.PlayerView
    private lateinit var recyclerView: RecyclerView
    private lateinit var clockText: TextView
    private lateinit var currentChannelText: TextView
    
    private var exoPlayer: ExoPlayer? = null
    private val scheduler = Executors.newSingleThreadScheduledExecutor()
    
    // Lista de canales (misma que usaste)
    private val canales = listOf(
        Canal("CANAL 5", "https://1nyaler.streamhostingcdn.top/stream/52/index.m3u8?token=aN7QrmHIoz60HOhI", "#EF4444", "C5"),
        Canal("CANAL 7", "https://1nyaler.streamhostingcdn.top/stream/117/index.m3u8?token=aN7QrmHIoz60HOhI", "#3B82F6", "C7"),
        Canal("TUDN MEX", "https://1nyaler.streamhostingcdn.top/stream/27/index.m3u8?token=aN7QrmHIoz60HOhI", "#10B981", "TUDN"),
        Canal("FOX SPORTS MEX", "https://1nyaler.streamhostingcdn.top/stream/25/index.m3u8?token=aN7QrmHIoz60HOhI", "#F59E0B", "FOX"),
        Canal("ESPN MEXICO", "https://1nyaler.streamhostingcdn.top/stream/96/index.m3u8?token=aN7QrmHIoz60HOhI", "#8B5CF6", "ESPN"),
        Canal("ESPN 2 MEX", "https://1nyaler.streamhostingcdn.top/stream/100/index.m3u8?token=aN7QrmHIoz60HOhI", "#EC4899", "ES2"),
        Canal("ESPN 3 MEX", "https://1nyaler.streamhostingcdn.top/stream/102/index.m3u8?token=aN7QrmHIoz60HOhI", "#06B6D4", "ES3"),
        Canal("WIN SPORTS COL", "https://1nyaler.streamhostingcdn.top/stream/32/index.m3u8?token=aN7QrmHIoz60HOhI", "#F97316", "WIN"),
        Canal("DGO LATINO ARG", "https://1nyaler.streamhostingcdn.top/stream/106/index.m3u8?token=aN7QrmHIoz60HOhI", "#14B8A6", "DGO"),
        Canal("TYC SPORTS ARG", "https://1nyaler.streamhostingcdn.top/stream/84/index.m3u8?token=aN7QrmHIoz60HOhI", "#A855F7", "TYC"),
        Canal("UNIVISION", "https://1nyaler.streamhostingcdn.top/stream/83/index.m3u8?token=aN7QrmHIoz60HOhI", "#EAB308", "UNI"),
        Canal("ESPN ARGENTINA", "https://1nyaler.streamhostingcdn.top/stream/99/index.m3u8?token=aN7QrmHIoz60HOhI", "#22C55E", "ESPA"),
        Canal("DSPORTS ARGENTINA", "https://1nyaler.streamhostingcdn.top/stream/106/index.m3u8?token=aN7QrmHIoz60HOhI", "#EF4444", "DSP"),
        Canal("MEX", "https://1nyaler.streamhostingcdn.top/stream/117/index.m3u8?token=aN7QrmHIoz60HOhI", "#3B82F6", "MEX"),
        Canal("CANAL 5 MEX", "https://1nyaler.streamhostingcdn.top/stream/52/index.m3u8?token=aN7QrmHIoz60HOhI", "#EF4444", "C5M")
    )
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        playerView = findViewById(R.id.playerView)
        recyclerView = findViewById(R.id.recyclerView)
        clockText = findViewById(R.id.clockText)
        currentChannelText = findViewById(R.id.currentChannelText)
        
        setupPlayer()
        setupRecyclerView()
        startClock()
    }
    
    private fun setupPlayer() {
        exoPlayer = ExoPlayer.Builder(this).build().apply {
            playerView.player = this
            // Volumen al máximo (no muteado)
            volume = 1.0f
            // Preparar para auto reproducción
            playWhenReady = true
        }
    }
    
    private fun setupRecyclerView() {
        recyclerView.layoutManager = GridLayoutManager(this, 4)
        recyclerView.adapter = ChannelAdapter(canales) { canal ->
            playChannel(canal)
        }
    }
    
    private fun playChannel(canal: Canal) {
        currentChannelText.text = "${canal.nombre} • EN VIVO"
        
        val mediaItem = MediaItem.Builder()
            .setUri(canal.url)
            .setMimeType("application/x-mpegURL")
            .build()
        
        // Crear fuente HLS con timeout mejorado
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(10000)
            .setReadTimeoutMs(10000)
        
        val hlsSource = HlsMediaSource.Factory(dataSourceFactory)
            .setAllowChunklessPreparation(true)
            .createMediaSource(mediaItem)
        
        exoPlayer?.apply {
            setMediaSource(hlsSource)
            prepare()
            playWhenReady = true
            volume = 1.0f  // Asegurar volumen máximo
        }
    }
    
    private fun startClock() {
        scheduler.scheduleAtFixedRate({
            runOnUiThread {
                val calendar = Calendar.getInstance(TimeZone.getTimeZone("America/Mexico_City"))
                val formatter = SimpleDateFormat("HH:mm:ss", Locale("es", "MX"))
                clockText.text = formatter.format(calendar.time)
            }
        }, 0, 1, TimeUnit.SECONDS)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        exoPlayer?.release()
        scheduler.shutdown()
    }
    
    // Navegación con control remoto
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                val focused = currentFocus
                if (focused?.tag is Canal) {
                    playChannel(focused.tag as Canal)
                    true
                } else {
                    super.onKeyDown(keyCode, event)
                }
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }
    
    data class Canal(
        val nombre: String,
        val url: String,
        val color: String,
        val short: String
    )
    
    inner class ChannelAdapter(
        private val channels: List<Canal>,
        private val onItemClick: (Canal) -> Unit
    ) : RecyclerView.Adapter<ChannelAdapter.ViewHolder>() {
        
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = layoutInflater.inflate(R.layout.item_channel, parent, false)
            return ViewHolder(view)
        }
        
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(channels[position], onItemClick)
        }
        
        override fun getItemCount() = channels.size
        
        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val iconView: TextView = itemView.findViewById(R.id.channelIcon)
            private val nameView: TextView = itemView.findViewById(R.id.channelName)
            
            fun bind(canal: Canal, onClick: (Canal) -> Unit) {
                iconView.text = canal.short
                iconView.setBackgroundColor(android.graphics.Color.parseColor(canal.color))
                nameView.text = canal.nombre
                itemView.setOnClickListener { onClick(canal) }
                itemView.tag = canal
            }
        }
    }
}
