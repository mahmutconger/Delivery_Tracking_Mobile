package com.anlarsinsoftware.deliverytrackingapp.domain.repository

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverNotification
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun observeNotificationsForRoute(routeId: String): Flow<AppResult<List<DriverNotification>>>
}
