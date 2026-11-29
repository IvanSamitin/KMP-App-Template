package com.jetbrains.kmpapp.data.local

import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.error_handling.DataError
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemoryCache {

    private val cache = mutableMapOf<Any, Result<Any, DataError>>()
    private val lock = Mutex()

    suspend fun readCache(key: Any): Result<Any, DataError>? {
        return lock.withLock {
            val cache = cache[key]
            println(cache)
            cache as? Result.Success<Any, DataError>
        }
    }

    fun writeCache(key: Any, data: Result<Any, DataError>) {
        if (data is Result.Success) cache[key] = data else return
        println(cache[key])
    }
}
