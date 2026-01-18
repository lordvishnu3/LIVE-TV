package com.example.livetv.util

import com.example.livetv.model.Channel

object M3UParser {
    fun parse(text: String): List<Channel> {
        val lines = text.split("\n")
        val channels = mutableListOf<Channel>()
        var currentTitle: String? = null
        var currentGroup: String? = null
        var currentLogo: String? = null
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.startsWith("#EXTINF")) {
                currentTitle = extractAttribute(trimmed, "tvg-name")
                    ?: run {
                        val idx = trimmed.indexOf(",")
                        if (idx >= 0 && idx + 1 < trimmed.length) trimmed.substring(idx + 1).trim() else null
                    }
                currentGroup = extractAttribute(trimmed, "group-title")
                currentLogo = extractAttribute(trimmed, "tvg-logo")
            } else if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                val url = trimmed
                val title = currentTitle ?: url
                channels.add(Channel(title = title, url = url, group = currentGroup, logo = currentLogo))
                currentTitle = null
                currentGroup = null
                currentLogo = null
            }
        }
        return channels
    }

    private fun extractAttribute(line: String, key: String): String? {
        val regex = Regex("""$key="?([^"\s]*)""")
        val match = regex.find(line)
        return match?.groups?.get(1)?.value
    }
}
