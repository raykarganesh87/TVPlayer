package com.example.tvplayer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private var showVideo = true
    private var items: List<MediaFile> = emptyList()
    private lateinit var adapter: MediaAdapter
    private lateinit var empty: TextView

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { refresh() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        empty = findViewById(R.id.empty)
        adapter = MediaAdapter(emptyList()) { index -> play(index) }
        findViewById<RecyclerView>(R.id.list).apply {
            layoutManager = GridLayoutManager(this@MainActivity, 3)
            adapter = this@MainActivity.adapter
        }
        findViewById<Button>(R.id.btnVideos).setOnClickListener { showVideo = true; refresh() }
        findViewById<Button>(R.id.btnMusic).setOnClickListener { showVideo = false; refresh() }

        ensurePermissionThenLoad()
    }

    private fun neededPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= 33)
            arrayOf(Manifest.permission.READ_MEDIA_VIDEO, Manifest.permission.READ_MEDIA_AUDIO)
        else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)

    private fun ensurePermissionThenLoad() {
        val missing = neededPermissions().filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) refresh() else permissionLauncher.launch(missing.toTypedArray())
    }

    private fun refresh() {
        val granted = neededPermissions().all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
        items = if (granted) MediaRepository.load(this, showVideo) else emptyList()
        adapter.submit(items)
        empty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        empty.text = if (granted) getString(R.string.no_media) else getString(R.string.need_permission)
    }

    private fun play(index: Int) {
        startActivity(Intent(this, PlayerActivity::class.java).apply {
            putStringArrayListExtra("uris", ArrayList(items.map { it.uri.toString() }))
            putStringArrayListExtra("titles", ArrayList(items.map { it.title }))
            putExtra("index", index)
            putExtra("video", showVideo)
        })
    }
}
