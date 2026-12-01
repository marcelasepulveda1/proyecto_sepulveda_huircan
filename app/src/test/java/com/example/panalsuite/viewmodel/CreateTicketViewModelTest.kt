package com.example.panalsuite.viewmodel

import android.graphics.Bitmap
import android.net.Uri
import com.example.panalsuite.R
import com.example.panalsuite.local.EvidenceStorage
import com.example.panalsuite.local.SessionManager
import com.example.panalsuite.repository.CreateResult
import com.example.panalsuite.repository.SyncResult
import com.example.panalsuite.repository.TicketRepository
import com.example.panalsuite.model.Category
import com.example.panalsuite.model.Priority
import com.example.panalsuite.testutil.MainDispatcherRule
import com.example.panalsuite.testutil.TestData
import com.example.panalsuite.viewmodel.CreateTicketViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/** Mocked: TicketRepository, SessionManager and EvidenceStorage (the phone's storage). */
class CreateTicketViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<TicketRepository>()
    private val sessionManager = mockk<SessionManager> {
        every { currentUser } returns flowOf(TestData.requester)
    }
    private val evidenceStorage = mockk<EvidenceStorage> {
        every { delete(any()) } just runs
    }
    private val viewModel = CreateTicketViewModel(
        ticketRepository = repository,
        sessionManager = sessionManager,
        evidenceStorage = evidenceStorage,
        ioDispatcher = mainDispatcherRule.dispatcher
    )

    private fun fillValidForm() {
        viewModel.onTitleChange("Caja no imprime boletas")
        viewModel.onDescriptionChange("La impresora de la caja 3 no responde.")
        viewModel.onCategorySelected(Category.STORE)
        viewModel.onPrioritySelected(Priority.HIGH)
        viewModel.onBranchSelected("Sucursal Alameda")
    }

    @Test
    fun submit_emptyForm_showsAllErrors_andDoesNotSave() {
        viewModel.submit()

        val state = viewModel.uiState.value
        assertEquals(R.string.error_title_required, state.titleError)
        assertEquals(R.string.error_description_required, state.descriptionError)
        assertEquals(R.string.error_category_required, state.categoryError)
        assertEquals(R.string.error_branch_required, state.branchError)
        coVerify(exactly = 0) { repository.createTicket(any(), any()) }
    }

    @Test
    fun submit_validForm_createsTicketWithPhoto() {
        val bitmap = mockk<Bitmap>()
        every { evidenceStorage.saveBitmap(bitmap) } returns "/evidence/1.jpg"
        coEvery { repository.createTicket(any(), any()) } returns CreateResult("PS-1121", SyncResult.SYNCED)
        fillValidForm()
        viewModel.onPhotoTaken(bitmap)

        viewModel.submit()

        assertEquals("PS-1121", viewModel.uiState.value.createdTicketId)
        assertEquals(R.string.msg_ticket_created, viewModel.uiState.value.resultMessage)
        coVerify {
            repository.createTicket(
                match { it.category == Category.STORE && it.evidencePaths == listOf("/evidence/1.jpg") },
                TestData.requester
            )
        }
    }

    @Test
    fun submit_offline_showsSavedOnPhoneMessage() {
        coEvery { repository.createTicket(any(), any()) } returns CreateResult("PS-L1", SyncResult.OFFLINE)
        fillValidForm()

        viewModel.submit()

        assertEquals(R.string.msg_ticket_saved_offline, viewModel.uiState.value.resultMessage)
    }

    @Test
    fun galleryPhoto_replacesPrevious_andCanBeRemoved() {
        val uri = mockk<Uri>()
        every { evidenceStorage.saveBitmap(any()) } returns "/evidence/camera.jpg"
        every { evidenceStorage.saveFromUri(uri) } returns "/evidence/gallery.jpg"

        viewModel.onPhotoTaken(mockk<Bitmap>())
        viewModel.onPhotoPicked(uri)
        assertEquals("/evidence/gallery.jpg", viewModel.uiState.value.evidencePath)
        verify { evidenceStorage.delete("/evidence/camera.jpg") }

        viewModel.onRemovePhoto()
        assertNull(viewModel.uiState.value.evidencePath)
    }

    @Test
    fun cancelledCameraOrGallery_changesNothing() {
        viewModel.onPhotoTaken(null)
        viewModel.onPhotoPicked(null)

        assertNull(viewModel.uiState.value.evidencePath)
    }

    @Test
    fun titleIsCutAtMaxLength_andFormResetsAfterNavigation() {
        viewModel.onTitleChange("x".repeat(100))
        assertEquals(60, viewModel.uiState.value.title.length)

        viewModel.onNavigated()
        assertEquals("", viewModel.uiState.value.title)
    }
}
