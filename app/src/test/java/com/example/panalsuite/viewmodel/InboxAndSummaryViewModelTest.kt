package com.example.panalsuite.viewmodel

import com.example.panalsuite.local.SessionManager
import com.example.panalsuite.repository.SyncResult
import com.example.panalsuite.repository.TicketRepository
import com.example.panalsuite.model.Category
import com.example.panalsuite.model.Priority
import com.example.panalsuite.model.TicketStatus
import com.example.panalsuite.model.User
import com.example.panalsuite.testutil.MainDispatcherRule
import com.example.panalsuite.testutil.TestData
import com.example.panalsuite.viewmodel.InboxViewModel
import com.example.panalsuite.viewmodel.SummaryViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Mocked: TicketRepository and SessionManager. */
@OptIn(ExperimentalCoroutinesApi::class)
class InboxAndSummaryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val tickets = listOf(
        TestData.ticket(id = "PS-1001", status = TicketStatus.OPEN, title = "Caja no imprime"),
        TestData.ticket(id = "PS-1002", status = TicketStatus.IN_PROGRESS, assignee = TestData.resolver,
            title = "Aire acondicionado", category = Category.INFRASTRUCTURE, priority = Priority.CRITICAL),
        TestData.ticket(id = "PS-1003", status = TicketStatus.CLOSED, priority = Priority.CRITICAL,
            title = "Puerta trabada", branch = "Sucursal Maipú")
    )

    private val repository = mockk<TicketRepository> {
        every { tickets } returns MutableStateFlow(this@InboxAndSummaryViewModelTest.tickets)
    }

    private fun inbox(user: User, refresh: SyncResult = SyncResult.SYNCED): InboxViewModel {
        coEvery { repository.refresh() } returns refresh
        val sessionManager = mockk<SessionManager> { every { currentUser } returns MutableStateFlow(user) }
        return InboxViewModel(repository, sessionManager)
    }

    @Test
    fun inbox_refreshesOnStart_andCountsByStatus() = runTest {
        val viewModel = inbox(TestData.supervisor)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        coVerify { repository.refresh() }
        val state = viewModel.uiState.value
        assertEquals(3, state.totalVisible)
        assertEquals(1, state.countByStatus[TicketStatus.CLOSED])
    }

    @Test
    fun inbox_resolverSeesOpenAndOwnTickets() = runTest {
        val viewModel = inbox(TestData.resolver)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertEquals(listOf("PS-1001", "PS-1002"), viewModel.uiState.value.tickets.map { it.id })
    }

    @Test
    fun inbox_filterByStatus_andSearch() = runTest {
        val viewModel = inbox(TestData.supervisor)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onStatusSelected(TicketStatus.IN_PROGRESS)
        assertEquals(listOf("PS-1002"), viewModel.uiState.value.tickets.map { it.id })

        viewModel.onStatusSelected(null)
        viewModel.onQueryChange("maipú")
        assertEquals(listOf("PS-1003"), viewModel.uiState.value.tickets.map { it.id })
    }

    @Test
    fun inbox_offline_isShown() = runTest {
        val viewModel = inbox(TestData.supervisor, SyncResult.OFFLINE)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertTrue(viewModel.uiState.value.isOffline)
    }

    @Test
    fun summary_countsCriticalPendingTickets() = runTest {
        val viewModel = SummaryViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value
        assertEquals(3, state.total)
        assertEquals(1, state.criticalPending)
        assertEquals(2, state.byCategory[Category.STORE])
    }
}
