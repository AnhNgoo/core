package com.simpmusic.media_jvm.mpv

import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.StreamRepository
import java.lang.reflect.Proxy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertNotNull
import org.junit.Test

class MpvPlayerAdapterInitTest {
    @Test
    fun immediateSettingsEmissionsDoNotRaceHandleInitialization() {
        val dataStore =
            Proxy.newProxyInstance(
                DataStoreManager::class.java.classLoader,
                arrayOf(DataStoreManager::class.java),
            ) { _, method, _ ->
                when (method.name) {
                    "getCrossfadeDuration" -> flowOf(0)
                    "getString" -> flowOf(DataStoreManager.TRUE)
                    else -> flowOf(DataStoreManager.TRUE)
                }
            } as DataStoreManager
        val streams =
            Proxy.newProxyInstance(
                StreamRepository::class.java.classLoader,
                arrayOf(StreamRepository::class.java),
            ) { _, _, _ -> null } as StreamRepository
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            // Dispatchers.Unconfined runs init collectors synchronously during construction.
            val adapter = MpvPlayerAdapter(scope, dataStore, streams)
            assertNotNull(adapter)
        } finally {
            scope.cancel()
        }
    }
}
