// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.bizconnect.data.local.BizConnectDatabase
import com.bizconnect.data.repository.RoomApplicationRepository
import com.bizconnect.data.repository.RoomAuthRepository
import com.bizconnect.data.repository.RoomNotificationRepository
import com.bizconnect.data.repository.RoomOpportunityRepository
import com.bizconnect.data.repository.RoomOrderRepository
import com.bizconnect.data.repository.RoomProviderProfileRepository
import com.bizconnect.data.repository.RoomServiceProviderRepository
import com.bizconnect.data.repository.SessionManager
import com.bizconnect.data.settings.AppLanguage
import com.bizconnect.domain.repository.ApplicationRepository
import com.bizconnect.domain.repository.AuthRepository
import com.bizconnect.domain.repository.NotificationRepository
import com.bizconnect.domain.repository.OpportunityRepository
import com.bizconnect.domain.repository.OrderRepository
import com.bizconnect.domain.repository.ProviderProfileRepository
import com.bizconnect.domain.repository.ServiceProviderRepository
import com.bizconnect.domain.usecase.SearchProvidersUseCase

/**
 * Manual dependency container: one database, one session and one instance of each repository
 * for the whole app. ViewModels get what they need from here (see bizConnectContainer()).
 */
class AppContainer(app: Application) {
    val database: BizConnectDatabase = BizConnectDatabase.get(app)
    val session = SessionManager(app)

    val authRepository: AuthRepository = RoomAuthRepository(database, session)
    val opportunityRepository: OpportunityRepository = RoomOpportunityRepository(database, session)
    val applicationRepository: ApplicationRepository = RoomApplicationRepository(database, session)
    val providerProfileRepository: ProviderProfileRepository = RoomProviderProfileRepository(database, session)
    val serviceProviderRepository: ServiceProviderRepository = RoomServiceProviderRepository(database, session)
    val orderRepository: OrderRepository = RoomOrderRepository(database, session)
    val notificationRepository: NotificationRepository = RoomNotificationRepository(database, session)

    val searchProvidersUseCase = SearchProvidersUseCase(serviceProviderRepository)
}

class BizConnectApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        AppLanguage.init(this)
        container = AppContainer(this)
    }
}

/**
 * Use inside a ViewModel factory to reach the repositories:
 *
 *     val Factory = viewModelFactory {
 *         initializer { MyOrdersViewModel(bizConnectContainer().orderRepository) }
 *     }
 */
fun CreationExtras.bizConnectContainer(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as BizConnectApp).container
