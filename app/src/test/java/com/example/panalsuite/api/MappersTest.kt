package com.example.panalsuite.api

import com.example.panalsuite.api.dto.TicketDto
import com.example.panalsuite.api.dto.UserDto
import com.example.panalsuite.api.dto.toDomain
import com.example.panalsuite.model.Category
import com.example.panalsuite.model.Role
import com.example.panalsuite.model.TicketStatus
import com.example.panalsuite.testutil.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MappersTest {

    @Test
    fun ticketDto_withUnknownValues_usesDefaults() {
        val ticket = TicketDto(id = "PS-1", title = "Algo", category = "OTHER", status = null).toDomain()

        assertEquals(Category.INTERNAL_SUPPORT, ticket?.category)
        assertEquals(TicketStatus.OPEN, ticket?.status)
    }

    @Test
    fun ticketDto_withoutIdOrTitle_isDiscarded() {
        assertNull(TicketDto(title = "Sin id").toDomain())
        assertNull(TicketDto(id = "PS-1").toDomain())
    }

    @Test
    fun ticketDto_keepsHistoryAndEvidence() {
        val ticket = TestData.ticketDto().copy(evidencePaths = listOf("/evidence/1.jpg")).toDomain()

        assertEquals(1, ticket?.history?.size)
        assertEquals(listOf("/evidence/1.jpg"), ticket?.evidenceUris)
    }

    @Test
    fun userDto_toDomain() {
        assertEquals(Role.RESOLVER, UserDto("a@b.cl", "Ana", "RESOLVER").toDomain()?.role)
        assertNull(UserDto(email = null).toDomain())
    }
}
