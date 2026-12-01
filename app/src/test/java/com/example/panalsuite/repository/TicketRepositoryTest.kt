package com.example.panalsuite.repository

import com.example.panalsuite.api.TicketApi
import com.example.panalsuite.api.dto.StatusChangeDto
import com.example.panalsuite.api.dto.TicketDto
import com.example.panalsuite.model.Category
import com.example.panalsuite.model.Priority
import com.example.panalsuite.model.TicketAction
import com.example.panalsuite.model.TicketStatus
import com.example.panalsuite.testutil.TestData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

/**
 * Tests of the tickets repository.
 * Mocked: TicketApi (the ticket-service microservice) and the local DataStore.
 */
class TicketRepositoryTest {

    private lateinit var api: TicketApi

    private val draft = TicketDraft(
        title = "Caja no imprime boletas",
        description = "La impresora de la caja no responde.",
        category = Category.STORE,
        priority = Priority.HIGH,
        branch = "Sucursal Alameda",
        evidencePaths = listOf("/data/evidence_1.jpg")
    )

    @Before
    fun setUp() {
        api = mockk()
    }

    private fun repository(initial: List<TicketDto> = emptyList()) =
        TestData.inMemoryLocal(initial).let { (local, state) -> TicketRepository(api, local) { 5_000L } to state }

    @Test
    fun createTicket_online_usesIdFromServer_andKeepsPhotoOnPhone() = runTest {
        // Arrange
        val (repo, state) = repository()
        val sent = slot<TicketDto>()
        coEvery { api.createTicket(capture(sent)) } answers { sent.captured.copy(id = "PS-1121") }

        // Act
        val result = repo.createTicket(draft, TestData.requester)

        // Assert
        assertEquals(CreateResult("PS-1121", SyncResult.SYNCED), result)
        assertNull("The photo path is not sent to the server", sent.captured.evidencePaths)
        assertEquals(listOf("/data/evidence_1.jpg"), state.value.single().evidencePaths)
        assertEquals(Category.STORE.team, state.value.single().resolverTeam)
    }

    @Test
    fun createTicket_offline_savesPendingTicketWithLocalId() = runTest {
        val (repo, state) = repository()
        coEvery { api.createTicket(any()) } throws IOException("no connection")

        val result = repo.createTicket(draft, TestData.requester)

        assertEquals(SyncResult.OFFLINE, result.syncResult)
        assertTrue(result.ticketId.startsWith("PS-L"))
        assertEquals(true, state.value.single().pendingSync)
    }

    @Test
    fun refresh_uploadsPendingTickets_andReplacesWithServerList() = runTest {
        val pendingNew = TestData.ticketDto(id = "PS-L000001", pendingSync = true)
        val pendingEdit = TestData.ticketDto(id = "PS-1001", status = TicketStatus.IN_PROGRESS, pendingSync = true)
        val (repo, state) = repository(listOf(pendingNew, pendingEdit))
        val server = listOf(TestData.ticketDto(id = "PS-1001"), TestData.ticketDto(id = "PS-1002"))
        coEvery { api.getTickets() } returns server
        coEvery { api.createTicket(any()) } answers { firstArg() }
        coEvery { api.updateTicket(any(), any()) } answers { secondArg() }

        val result = repo.refresh()

        assertEquals(SyncResult.SYNCED, result)
        coVerify { api.createTicket(match { it.id == "PS-L000001" && it.pendingSync == null }) }
        coVerify { api.updateTicket("PS-1001", match { it.status == TicketStatus.IN_PROGRESS.name }) }
        assertEquals(listOf("PS-1001", "PS-1002"), state.value.map { it.id })
    }

    @Test
    fun refresh_removesTicketsDeletedOnServer() = runTest {
        val (repo, state) = repository(listOf(TestData.ticketDto(id = "PS-1001"), TestData.ticketDto(id = "PS-1099")))
        coEvery { api.getTickets() } returns listOf(TestData.ticketDto(id = "PS-1001"))

        repo.refresh()

        assertEquals(listOf("PS-1001"), state.value.map { it.id })
    }

    @Test
    fun refresh_offlineWithEmptyCache_loadsSeedTickets() = runTest {
        val (repo, state) = repository()
        coEvery { api.getTickets() } throws IOException("no connection")

        val result = repo.refresh()

        assertEquals(SyncResult.OFFLINE, result)
        assertTrue(state.value.isNotEmpty())
    }

    @Test
    fun applyAction_take_assignsResolverAndAddsHistory() = runTest {
        val (repo, state) = repository(listOf(TestData.ticketDto()))
        coEvery { api.updateTicket(any(), any()) } answers { secondArg() }

        val result = repo.applyAction("PS-1001", TicketAction.TAKE, TestData.resolver)

        val saved = state.value.single()
        assertEquals(SyncResult.SYNCED, result)
        assertEquals(TicketStatus.IN_PROGRESS.name, saved.status)
        assertEquals(TestData.resolver.email, saved.assigneeEmail)
        assertEquals(2, saved.history?.size)
        assertNull("Synced, so it is no longer pending", saved.pendingSync)
    }

    @Test
    fun applyAction_offline_keepsChangeAsPending() = runTest {
        val (repo, state) = repository(listOf(TestData.ticketDto(status = TicketStatus.IN_PROGRESS)))
        coEvery { api.updateTicket(any(), any()) } throws IOException("no connection")

        val result = repo.applyAction("PS-1001", TicketAction.RESOLVE, TestData.resolver)

        assertEquals(SyncResult.OFFLINE, result)
        assertEquals(TicketStatus.RESOLVED.name, state.value.single().status)
        assertEquals(true, state.value.single().pendingSync)
    }

    @Test
    fun applyAction_unknownTicket_returnsOffline() = runTest {
        val (repo, _) = repository()

        assertEquals(SyncResult.OFFLINE, repo.applyAction("PS-9999", TicketAction.TAKE, TestData.resolver))
    }

    @Test
    fun changeStatus_callsPatchEndpoint() = runTest {
        val (repo, state) = repository(listOf(TestData.ticketDto()))
        coEvery { api.changeStatus(any(), any()) } returns TestData.ticketDto(status = TicketStatus.CLOSED)

        val result = repo.changeStatus("PS-1001", TicketStatus.CLOSED, TestData.supervisor)

        assertEquals(SyncResult.SYNCED, result)
        coVerify { api.changeStatus("PS-1001", StatusChangeDto("CLOSED", TestData.supervisor.name)) }
        assertEquals(TicketStatus.CLOSED.name, state.value.single().status)
    }

    @Test
    fun deleteTicket_serverConfirms_removesFromPhone() = runTest {
        val (repo, state) = repository(listOf(TestData.ticketDto()))
        coEvery { api.deleteTicket("PS-1001") } returns Response.success(204, Unit)

        val result = repo.deleteTicket("PS-1001")

        assertEquals(SyncResult.SYNCED, result)
        assertTrue(state.value.isEmpty())
    }

    @Test
    fun deleteTicket_serverError_keepsTicket() = runTest {
        val (repo, state) = repository(listOf(TestData.ticketDto()))
        coEvery { api.deleteTicket("PS-1001") } returns TestData.errorResponse(500)

        val result = repo.deleteTicket("PS-1001")

        assertEquals(SyncResult.OFFLINE, result)
        assertEquals(1, state.value.size)
    }

    @Test
    fun ticketsFlow_mapsDtosToDomainSortedByUpdate() = runTest {
        val (repo, _) = repository(listOf(TestData.ticketDto(id = "PS-1", updatedAt = 1L), TestData.ticketDto(id = "PS-2", updatedAt = 2L)))

        assertEquals(listOf("PS-2", "PS-1"), repo.tickets.first().map { it.id })
        assertEquals("PS-1", repo.ticket("PS-1").first()?.id)
    }
}
