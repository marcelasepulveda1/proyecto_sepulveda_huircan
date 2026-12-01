package com.example.panalsuite.repository

import com.example.panalsuite.local.SeedTickets
import com.example.panalsuite.local.TicketLocalDataSource
import com.example.panalsuite.api.TicketApi
import com.example.panalsuite.api.dto.HistoryDto
import com.example.panalsuite.api.dto.StatusChangeDto
import com.example.panalsuite.api.dto.TicketDto
import com.example.panalsuite.api.dto.toDomain
import com.example.panalsuite.model.Category
import com.example.panalsuite.model.Priority
import com.example.panalsuite.model.Ticket
import com.example.panalsuite.model.TicketAction
import com.example.panalsuite.model.TicketStatus
import com.example.panalsuite.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.coroutines.cancellation.CancellationException

/** Result of talking to the API: the change reached the server, or it was only saved on the phone. */
enum class SyncResult { SYNCED, OFFLINE }

/** Data typed by the user in the "new ticket" form. */
data class TicketDraft(
    val title: String,
    val description: String,
    val category: Category,
    val priority: Priority,
    val branch: String,
    val evidencePaths: List<String> = emptyList()
)

data class CreateResult(val ticketId: String, val syncResult: SyncResult)

/**
 * Single source of truth for tickets (offline first).
 * The screens always read the local copy (DataStore); the ticket-service microservice is the remote copy.
 * A change made without connection is marked with pendingSync = true and is uploaded on the next refresh.
 */
class TicketRepository(
    private val api: TicketApi,
    private val local: TicketLocalDataSource,
    private val clock: () -> Long = System::currentTimeMillis
) {

    val tickets: Flow<List<Ticket>> = local.tickets.map { list ->
        list.mapNotNull { it.toDomain() }.sortedByDescending { it.updatedAt }
    }

    fun ticket(ticketId: String): Flow<Ticket?> =
        tickets.map { list -> list.firstOrNull { it.id == ticketId } }

    /**
     * GET /tickets. First uploads the pending local changes, then the server list replaces the local copy.
     * Tickets deleted on the server (for example from Swagger) also disappear from the phone.
     */
    suspend fun refresh(): SyncResult {
        val result = runRemote {
            val remoteIds = api.getTickets().mapNotNull { it.id }.toSet()
            for (pending in local.current().filter { it.pendingSync == true }) {
                val ticketId = pending.id ?: continue
                val upload = pending.copy(pendingSync = null, evidencePaths = null)
                if (ticketId in remoteIds) api.updateTicket(ticketId, upload) else api.createTicket(upload)
            }
            // The photos only live on the phone: keep them when the server list replaces the local one
            val localEvidence = local.current().associate { it.id to it.evidencePaths }
            val serverTickets = api.getTickets().map { it.copy(evidencePaths = localEvidence[it.id]) }
            local.replaceAll(serverTickets.sortedByDescending { it.updatedAt ?: 0L })
        }
        if (result == SyncResult.OFFLINE && local.current().isEmpty()) {
            local.replaceAll(SeedTickets.all)
        }
        return result
    }

    /** POST /tickets. Online the server assigns the id (PS-xxxx); offline a temporary local id is used. */
    suspend fun createTicket(draft: TicketDraft, requester: User): CreateResult {
        val now = clock()
        val ticket = TicketDto(
            title = draft.title.trim(),
            description = draft.description.trim(),
            category = draft.category.name,
            priority = draft.priority.name,
            status = TicketStatus.OPEN.name,
            branch = draft.branch,
            requesterEmail = requester.email,
            requesterName = requester.name,
            resolverTeam = draft.category.team,
            createdAt = now,
            updatedAt = now,
            history = listOf(HistoryDto(null, TicketStatus.OPEN.name, requester.name, now)),
            evidencePaths = draft.evidencePaths.ifEmpty { null }
        )
        return try {
            val created = api.createTicket(ticket.copy(evidencePaths = null))
                .copy(evidencePaths = ticket.evidencePaths)
            local.update { list -> listOf(created) + list }
            CreateResult(created.id.orEmpty(), SyncResult.SYNCED)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val offlineTicket = ticket.copy(id = "PS-L${now.toString().takeLast(6)}", pendingSync = true)
            local.update { list -> listOf(offlineTicket) + list }
            CreateResult(offlineTicket.id.orEmpty(), SyncResult.OFFLINE)
        }
    }

    /** PUT /tickets/{id}. Applies a workflow action (take, resolve, close, reopen) and records it in the history. */
    suspend fun applyAction(ticketId: String, action: TicketAction, user: User): SyncResult {
        val changed = updateLocal(ticketId) { ticket, now ->
            ticket.copy(
                status = action.targetStatus.name,
                assigneeEmail = when (action) {
                    TicketAction.TAKE -> user.email
                    TicketAction.REOPEN -> null
                    else -> ticket.assigneeEmail
                },
                assigneeName = when (action) {
                    TicketAction.TAKE -> user.name
                    TicketAction.REOPEN -> null
                    else -> ticket.assigneeName
                },
                updatedAt = now,
                history = ticket.history.orEmpty() + HistoryDto(ticket.status, action.targetStatus.name, user.name, now)
            )
        } ?: return SyncResult.OFFLINE
        return syncResult(ticketId) {
            api.updateTicket(ticketId, changed.copy(pendingSync = null, evidencePaths = null))
        }
    }

    /** PATCH /tickets/{id}/status. Used by the status combobox (supervisor only). */
    suspend fun changeStatus(ticketId: String, status: TicketStatus, user: User): SyncResult {
        updateLocal(ticketId) { ticket, now ->
            if (ticket.status == status.name) return@updateLocal ticket
            ticket.copy(
                status = status.name,
                updatedAt = now,
                history = ticket.history.orEmpty() + HistoryDto(ticket.status, status.name, user.name, now)
            )
        } ?: return SyncResult.OFFLINE
        return syncResult(ticketId) { api.changeStatus(ticketId, StatusChangeDto(status.name, user.name)) }
    }

    /**
     * DELETE /tickets/{id}. Deleting needs connection: the ticket is removed from the phone
     * only after the server confirms (204), or if the server no longer has it (404).
     */
    suspend fun deleteTicket(ticketId: String): SyncResult = runRemote {
        val response = api.deleteTicket(ticketId)
        if (!response.isSuccessful && response.code() != HTTP_NOT_FOUND) {
            error("Delete failed with HTTP ${response.code()}")
        }
        local.update { list -> list.filterNot { it.id == ticketId } }
    }

    /** Changes one ticket on the phone and marks it as pending. Returns the new version, or null if it does not exist. */
    private suspend fun updateLocal(ticketId: String, change: (TicketDto, Long) -> TicketDto): TicketDto? {
        val now = clock()
        var updated: TicketDto? = null
        local.update { list ->
            list.map { ticket ->
                if (ticket.id != ticketId) return@map ticket
                change(ticket, now).copy(pendingSync = true).also { updated = it }
            }
        }
        return updated
    }

    /** Runs the remote call; if it works, the ticket is no longer pending. */
    private suspend fun syncResult(ticketId: String, block: suspend () -> Unit): SyncResult {
        val result = runRemote(block)
        if (result == SyncResult.SYNCED) {
            local.update { list ->
                list.map { if (it.id == ticketId) it.copy(pendingSync = null) else it }
            }
        }
        return result
    }

    private suspend fun runRemote(block: suspend () -> Unit): SyncResult =
        try {
            block()
            SyncResult.SYNCED
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // No connection, server down or unexpected response: the local copy is kept.
            SyncResult.OFFLINE
        }

    private companion object {
        const val HTTP_NOT_FOUND = 404
    }
}
