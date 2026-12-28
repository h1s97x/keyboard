package com.zenkit.keyboard.data

interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}

class InMemoryKeyValueStore(
    private val values: MutableMap<String, String> = LinkedHashMap(),
) : KeyValueStore {
    override fun getString(key: String): String? = values[key]
    override fun putString(key: String, value: String) {
        values[key] = value
    }
}
