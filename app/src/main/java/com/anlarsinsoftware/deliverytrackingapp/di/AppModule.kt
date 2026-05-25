package com.anlarsinsoftware.deliverytrackingapp.di

import com.anlarsinsoftware.deliverytrackingapp.core.common.coroutine.DefaultDispatcherProvider
import com.anlarsinsoftware.deliverytrackingapp.core.common.coroutine.DispatcherProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider()
}
