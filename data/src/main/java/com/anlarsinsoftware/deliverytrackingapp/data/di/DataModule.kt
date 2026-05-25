package com.anlarsinsoftware.deliverytrackingapp.data.di

import com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.AuthLocalDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.InMemoryAuthLocalDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.media.AndroidMediaLocalDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.media.MediaLocalDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.pending.DataStorePendingUploadLocalDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.local.pending.PendingUploadLocalDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.AuthRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.FirebaseAuthRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.delivery.DeliveryRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.delivery.FirestoreDeliveryRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.location.FirestoreLocationRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.location.LocationRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.notification.FirestoreNotificationRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.notification.NotificationRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.route.FirestoreRouteRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.datasource.remote.route.RouteRemoteDataSource
import com.anlarsinsoftware.deliverytrackingapp.data.firebase.FirestoreOfflineConfigurator
import com.anlarsinsoftware.deliverytrackingapp.data.repository.AuthRepositoryImpl
import com.anlarsinsoftware.deliverytrackingapp.data.repository.DeliveryRepositoryImpl
import com.anlarsinsoftware.deliverytrackingapp.data.repository.LocationTrackingRepositoryImpl
import com.anlarsinsoftware.deliverytrackingapp.data.repository.MediaRepositoryImpl
import com.anlarsinsoftware.deliverytrackingapp.data.repository.NotificationRepositoryImpl
import com.anlarsinsoftware.deliverytrackingapp.data.repository.RouteRepositoryImpl
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.AuthRepository
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.DeliveryRepository
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.LocationTrackingRepository
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.MediaRepository
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.NotificationRepository
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.RouteRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.ktx.storage
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataBindingsModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindRouteRepository(
        routeRepositoryImpl: RouteRepositoryImpl
    ): RouteRepository

    @Binds
    @Singleton
    abstract fun bindLocationTrackingRepository(
        locationTrackingRepositoryImpl: LocationTrackingRepositoryImpl
    ): LocationTrackingRepository

    @Binds
    @Singleton
    abstract fun bindDeliveryRepository(
        deliveryRepositoryImpl: DeliveryRepositoryImpl
    ): DeliveryRepository

    @Binds
    @Singleton
    abstract fun bindMediaRepository(
        mediaRepositoryImpl: MediaRepositoryImpl
    ): MediaRepository

    @Binds
    @Singleton
    abstract fun bindAuthRemoteDataSource(
        firebaseAuthRemoteDataSource: FirebaseAuthRemoteDataSource
    ): AuthRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindAuthLocalDataSource(
        inMemoryAuthLocalDataSource: InMemoryAuthLocalDataSource
    ): AuthLocalDataSource

    @Binds
    @Singleton
    abstract fun bindRouteRemoteDataSource(
        firestoreRouteRemoteDataSource: FirestoreRouteRemoteDataSource
    ): RouteRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindDeliveryRemoteDataSource(
        firestoreDeliveryRemoteDataSource: FirestoreDeliveryRemoteDataSource
    ): DeliveryRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindLocationRemoteDataSource(
        firestoreLocationRemoteDataSource: FirestoreLocationRemoteDataSource
    ): LocationRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindPendingUploadLocalDataSource(
        dataStorePendingUploadLocalDataSource: DataStorePendingUploadLocalDataSource
    ): PendingUploadLocalDataSource

    @Binds
    @Singleton
    abstract fun bindMediaLocalDataSource(
        androidMediaLocalDataSource: AndroidMediaLocalDataSource
    ): MediaLocalDataSource

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        notificationRepositoryImpl: NotificationRepositoryImpl
    ): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRemoteDataSource(
        firestoreNotificationRemoteDataSource: FirestoreNotificationRemoteDataSource
    ): NotificationRemoteDataSource
}

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = Firebase.auth

    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = Firebase.storage

    @Provides
    @Singleton
    fun provideFirebaseFirestore(
        configurator: FirestoreOfflineConfigurator
    ): FirebaseFirestore {
        val firestore = FirebaseFirestore.getInstance()
        return configurator.configure(firestore)
    }
}
