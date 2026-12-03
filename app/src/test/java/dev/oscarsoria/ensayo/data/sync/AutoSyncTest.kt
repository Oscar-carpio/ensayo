package dev.oscarsoria.ensayo.data.sync

import dev.oscarsoria.ensayo.testing.FakeAuthRepository
import dev.oscarsoria.ensayo.testing.FakeSyncRepository
import dev.oscarsoria.ensayo.testing.FakeSyncScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AutoSyncTest {

    private val auth = FakeAuthRepository()
    private val sync = FakeSyncRepository()
    private val scheduler = FakeSyncScheduler()
    private val autoSync = AutoSync(auth, sync, scheduler)

    // backgroundScope: se cancela solo al acabar el test
    private fun TestScope.start() {
        autoSync.start(backgroundScope)
        runCurrent()
    }

    @Test
    fun `sin sesion no se programa nada`() = runTest {
        start()
        assertEquals(0, scheduler.periodicStarts)
        assertEquals(0, scheduler.requests)
        assertEquals(1, scheduler.cancels)
    }

    @Test
    fun `al iniciar sesion arranca la sincronizacion periodica`() = runTest {
        start()
        auth.login("ana@ensayo.dev", "secreto123")
        runCurrent()
        assertEquals(1, scheduler.periodicStarts)
    }

    @Test
    fun `si ya habia cambios al entrar pide sincronizar`() = runTest {
        sync.pending.value = 3
        auth.login("ana@ensayo.dev", "secreto123")
        start()
        assertEquals(1, scheduler.requests)
    }

    @Test
    fun `cada cambio nuevo pide sincronizar pero la subida no`() = runTest {
        auth.login("ana@ensayo.dev", "secreto123")
        start()
        assertEquals(0, scheduler.requests)

        sync.pending.value = 1 // guardas una canción
        runCurrent()
        sync.pending.value = 2 // y otra
        runCurrent()
        assertEquals(2, scheduler.requests)

        sync.pending.value = 1 // se está subiendo: baja
        runCurrent()
        sync.pending.value = 0
        runCurrent()
        assertEquals(2, scheduler.requests)
    }

    @Test
    fun `al cerrar sesion se cancela todo y se dejan de vigilar los cambios`() = runTest {
        auth.login("ana@ensayo.dev", "secreto123")
        start()
        auth.logout()
        runCurrent()
        assertEquals(1, scheduler.cancels)

        sync.pending.value = 5
        runCurrent()
        assertEquals(0, scheduler.requests)
    }
}
