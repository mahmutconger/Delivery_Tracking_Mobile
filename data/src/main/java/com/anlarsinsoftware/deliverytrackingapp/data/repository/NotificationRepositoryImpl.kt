package com.anlarsinsoftware.deliverytrackingapp.data.repository

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.notification.NotificationRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverNotification
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.NotificationRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class NotificationRepositoryImpl @Inject constructor(
    private val remoteDataSource: NotificationRemoteDataSource
) : NotificationRepository {

    override fun observeNotificationsForRoute(routeId: String): Flow<AppResult<List<DriverNotification>>> =
        remoteDataSource.observeNotificationsForRoute(routeId)
}
