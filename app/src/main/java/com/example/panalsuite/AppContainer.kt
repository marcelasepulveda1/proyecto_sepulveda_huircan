package com.example.panalsuite

import android.app.Application
import android.content.Context
import com.example.panalsuite.local.EvidenceStorage
import com.example.panalsuite.local.TicketLocalDataSource
import com.example.panalsuite.local.SessionManager
import com.example.panalsuite.api.ApiClient
import com.example.panalsuite.repository.AuthRepository
import com.example.panalsuite.repository.HolidayRepository
import com.example.panalsuite.repository.TicketRepository

/** Simple manual dependency container shared by the whole app. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val sessionManager = SessionManager(appContext)
    val authRepository = AuthRepository(ApiClient.userApi)
    val ticketRepository = TicketRepository(ApiClient.ticketApi, TicketLocalDataSource(appContext))
    val holidayRepository = HolidayRepository(ApiClient.holidayApi)
    val evidenceStorage = EvidenceStorage(appContext)
}

class PanalSuiteApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
