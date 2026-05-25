package com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.notification

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverNotification
import kotlinx.coroutines.flow.Flow

interface NotificationRemoteDataSource {
    fun observeNotificationsForRoute(routeId: String): Flow<AppResult<List<DriverNotification>>>
}
