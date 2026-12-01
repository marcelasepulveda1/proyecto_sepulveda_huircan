package com.example.panalsuite.testutil

import com.example.panalsuite.local.TicketLocalDataSource
import com.example.panalsuite.api.dto.HistoryDto
import com.example.panalsuite.api.dto.TicketDto
import com.example.panalsuite.model.Category
import com.example.panalsuite.model.Priority
import com.example.panalsuite.model.Role
import com.example.panalsuite.model.Ticket
import com.example.panalsuite.model.TicketStatus
import com.example.panalsuite.model.User
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import retrofit2.HttpException
import retrofit2.Response
import kotlinx.coroutines.flow.MutableStateFlow

/** Shared test data. */
object TestData {

    val requester = User("solicitante@panalsuite.test", "Camila Rojas", Role.REQUESTER)
    val resolver = User("resolutor@panalsuite.test", "Diego Fuentes", Role.RESOLVER)
    val supervisor = User("supervisor@panalsuite.test", "Andrea Muñoz", Role.SUPERVISOR)

    fun ticketDto(
        id: String = "PS-1001",
        status: TicketStatus = TicketStatus.OPEN,
        updatedAt: Long = 1_000L,
        pendingSync: Boolean? = null
    ) = TicketDto(
        id = id,
        title = "Caja no imprime boletas",
        description = "La impresora de la caja no responde.",
        category = Category.STORE.name,
        priority = Priority.HIGH.name,
        status = status.name,
        branch = "Sucursal Alameda",
        requesterEmail = requester.email,
        requesterName = requester.name,
        resolverTeam = Category.STORE.team,
        createdAt = 1_000L,
        updatedAt = updatedAt,
        history = listOf(HistoryDto(null, TicketStatus.OPEN.name, requester.name, 1_000L)),
        pendingSync = pendingSync
    )

    fun ticket(
        id: String = "PS-1001",
        status: TicketStatus = TicketStatus.OPEN,
        priority: Priority = Priority.HIGH,
        category: Category = Category.STORE,
        title: String = "Caja no imprime boletas",
        branch: String = "Sucursal Alameda",
        assignee: User? = null
    ) = Ticket(
        id = id,
        title = title,
        description = "La impresora de la caja no responde.",
        category = category,
        priority = priority,
        status = status,
        branch = branch,
        requesterEmail = requester.email,
        requesterName = requester.name,
        resolverTeam = category.team,
        assigneeEmail = assignee?.email,
        assigneeName = assignee?.name,
        createdAt = 1_000L,
        updatedAt = 1_000L
    )

    /** HTTP error as Retrofit throws it (for example 401 or 500), built with MockK. */
    fun httpError(httpCode: Int): HttpException = mockk(relaxed = true) {
        every { code() } returns httpCode
    }

    /** Failed HTTP response without body (for example 500 on DELETE). */
    fun errorResponse(httpCode: Int): Response<Unit> = mockk {
        every { isSuccessful } returns false
        every { code() } returns httpCode
    }

    /**
     * Mock of the local DataStore that keeps the list in memory.
     * The real class needs an Android Context, so in JVM tests it is replaced with MockK.
     */
    fun inMemoryLocal(initial: List<TicketDto> = emptyList()): Pair<TicketLocalDataSource, MutableStateFlow<List<TicketDto>>> {
        val state = MutableStateFlow(initial)
        val local = mockk<TicketLocalDataSource>()
        every { local.tickets } returns state
        coEvery { local.current() } answers { state.value }
        coEvery { local.replaceAll(any()) } answers { state.value = firstArg() }
        coEvery { local.update(any()) } answers {
            state.value = firstArg<(List<TicketDto>) -> List<TicketDto>>().invoke(state.value)
        }
        return local to state
    }
}
