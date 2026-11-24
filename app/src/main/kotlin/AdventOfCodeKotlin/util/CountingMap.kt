package AdventOfCodeKotlin.util

class CountingMap<K> : LinkedHashMap<K, Long>() {
    fun increment(key: K, value: Long = 1) {
        this[key] = this.getOrDefault(key, 0L) + value
    }
    fun decrement(key: K, value: Long = 1) {
        this[key] = this.getOrDefault(key, 0L) - value
    }
    fun add(key: K, value: Long = 1L) {
        this[key] = this.getOrDefault(key, 0L) + value
    }
}