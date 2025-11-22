package com.taeheum.riftarchive.data.remote

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken

class RemoteMatchParser(private val gson: Gson = Gson()) {
    fun parse(content: String): List<RemoteMatchRow> {
        if (content.isBlank()) return emptyList()
        return try {
            val type = object : TypeToken<List<RemoteMatchRow>>() {}.type
            gson.fromJson(content, type)
        } catch (error: JsonParseException) {
            throw IllegalArgumentException("Invalid match response", error)
        }
    }
}
