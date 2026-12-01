package com.example.panalsuite.api.dto

/**
 * Ticket as it travels through the REST API and as it is cached on the phone.
 * Every field is nullable because the JSON may come incomplete; the mapper decides the defaults.
 */
data class TicketDto(
    val id: String? = null,
    val title: String? = null,
    val description: String? = null,
    val category: String? = null,
    val priority: String? = null,
    val status: String? = null,
    val branch: String? = null,
    val requesterEmail: String? = null,
    val requesterName: String? = null,
    val resolverTeam: String? = null,
    val assigneeEmail: String? = null,
    val assigneeName: String? = null,
    val createdAt: Long? = null,
    val updatedAt: Long? = null,
    val history: List<HistoryDto>? = null,
    /** Only used on the phone: true while a change has not reached the server yet. */
    val pendingSync: Boolean? = null,
    /** Only used on the phone: paths of the evidence photos saved in the app's storage. */
    val evidencePaths: List<String>? = null
)

data class HistoryDto(
    val fromStatus: String? = null,
    val toStatus: String? = null,
    val changedBy: String? = null,
    val changedAt: Long? = null
)

data class UserDto(
    val email: String? = null,
    val name: String? = null,
    val role: String? = null
)

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class StatusChangeDto(
    val status: String,
    val changedBy: String
)

/** One holiday as returned by the external API (only the fields we use). */
data class HolidayDto(
    val date: String? = null,
    val localName: String? = null,
    val name: String? = null
)
