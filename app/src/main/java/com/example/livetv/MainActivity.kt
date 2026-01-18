package com.example.livetv

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.livetv.databinding.ActivityMainBinding
import com.example.livetv.model.Channel
import com.example.livetv.util.M3UParser
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding
    private val client = OkHttpClient()
    private val executor = Executors.newSingleThreadExecutor()

    private val adapter = ChannelAdapter { channel ->
        val intent = Intent(this, PlayerActivity::class.java)
        intent.putExtra("title", channel.title)
        intent.putExtra("url", channel.url)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        loadPlaylist()

        binding.search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadPlaylist() {
        executor.execute {
            val request = Request.Builder()
                .url("https://iptv-org.github.io/iptv/index.m3u")
                .build()
            try {
                client.newCall(request).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    val channels = M3UParser.parse(body)
                    runOnUiThread {
                        adapter.setChannels(channels)
                    }
                }
            } catch (_: Throwable) {}
        }
    }
}

class ChannelAdapter(private val onClick: (Channel) -> Unit) :
    androidx.recyclerview.widget.RecyclerView.Adapter<ChannelViewHolder>() {

    private val all = mutableListOf<Channel>()
    private val shown = mutableListOf<Channel>()

    fun setChannels(list: List<Channel>) {
        all.clear()
        all.addAll(list)
        filter("")
    }

    fun filter(query: String) {
        val q = query.lowercase()
        shown.clear()
        shown.addAll(all.filter { it.title.lowercase().contains(q) || (it.group?.lowercase()?.contains(q) == true) })
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ChannelViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_channel, parent, false)
        return ChannelViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: ChannelViewHolder, position: Int) {
        holder.bind(shown[position])
    }

    override fun getItemCount(): Int = shown.size
}

class ChannelViewHolder(
    itemView: android.view.View,
    private val onClick: (Channel) -> Unit
) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
    private val title = itemView.findViewById<android.widget.TextView>(R.id.title)

    fun bind(channel: Channel) {
        title.text = channel.title
        itemView.setOnClickListener { onClick(channel) }
    }
}
