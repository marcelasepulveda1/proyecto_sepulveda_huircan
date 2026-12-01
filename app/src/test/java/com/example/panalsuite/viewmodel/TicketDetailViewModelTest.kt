package com.example.panalsuite.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.panalsuite.R
import com.example.panalsuite.local.SessionManager
import com.example.panalsuite.repository.SyncResult
import com.example.panalsuite.repository.TicketRepository
import com.example.panalsuite.model.TicketAction
import com.example.panalsuite.model.TicketStatus
import com.example.panalsuite.model.User
import com.example.panalsuite.testutil.MainDispatcherRule
import com.example.panalsuite.testutil.TestData
import com.example.panalsuite.viewmodel.TicketDetailViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Mocked: TicketRepository and SessionManager. */
@OptIn(ExperimentalCoroutinesApi::class)
class TicketDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<TicketRepository>()

    private fun viewModel(user: User, status: TicketStatus = TicketStatus.OPEN): TicketDetailViewModel {
        every { repository.ticket("PS-1001") } returns flowOf(TestData.ticket(status = status))
        val sessionManager = mockk<SessionManager> { every { currentUser } returns MutableStateFlow(user) }
        return TicketDetailViewModel(SavedStateHandle(mapOf("ticketId" to "PS-1001")), repository, sessionManager)
    }

    @Test
    fun supervisor_canChangeStatusAndDelete() = runTest {
        val viewModel = viewModel(TestData.supervisor)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value
        assertTrue(state.canChangeStatus)
        assertTrue(state.canDelete)
        assertEquals("PS-1001", state.ticket?.id)
    }

    @Test
    fun resolver_canTakeButNotDelete() = runTest {
        val viewModel = viewModel(TestData.resolver)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value
        assertEquals(listOf(TicketAction.TAKE), state.actions)
        assertFalse(state.canChangeStatus)
        assertFalse(state.canDelete)
    }

    @Test
    fun onAction_callsRepository_andShowsMessage() = runTest {
        coEvery { repository.applyAction(any(), any(), any()) } returns SyncResult.SYNCED
        val viewModel = viewModel(TestData.resolver)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onAction(TicketAction.TAKE)

        coVerify { repository.applyAction("PS-1001", TicketAction.TAKE, TestData.resolver) }
        assertEquals(R.string.msg_status_updated, viewModel.uiState.value.messageRes)
        viewModel.onMessageShown()
        assertEquals(null, viewModel.uiState.value.messageRes)
    }

    @Test
    fun onStatusSelected_usesPatch_offlineMessage() = runTest {
        coEvery { repository.changeStatus(any(), any(), any()) } returns SyncResult.OFFLINE
        val viewModel = viewModel(TestData.supervisor)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onStatusSelected(TicketStatus.CLOSED)

        coVerify { repository.changeStatus("PS-1001", TicketStatus.CLOSED, TestData.supervisor) }
        assertEquals(R.string.msg_status_saved_offline, viewModel.uiState.value.messageRes)
    }

    @Test
    fun onStatusSelected_sameStatus_doesNothing() = runTest {
        val viewModel = viewModel(TestData.supervisor, TicketStatus.OPEN)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onStatusSelected(TicketStatus.OPEN)

        coVerify(exactly = 0) { repository.changeStatus(any(), any(), any()) }
    }

    @Test
    fun onDeleteConfirmed_success_marksDeleted() = runTest {
        coEvery { repository.deleteTicket("PS-1001") } returns SyncResult.SYNCED
        val viewModel = viewModel(TestData.supervisor)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onDeleteConfirmed()

        assertTrue(viewModel.uiState.value.isDeleted)
    }

    @Test
    fun onDeleteConfirmed_withoutConnection_showsError() = runTest {
        coEvery { repository.deleteTicket("PS-1001") } returns SyncResult.OFFLINE
        val viewModel = viewModel(TestData.supervisor)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onDeleteConfirmed()

        assertFalse(viewModel.uiState.value.isDeleted)
        assertEquals(R.string.msg_delete_offline, viewModel.uiState.value.messageRes)
    }
}
