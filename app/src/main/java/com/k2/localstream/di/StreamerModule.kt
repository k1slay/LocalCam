package com.k2.localstream.di

import com.k2.localstream.utils.InMemoryLogger
import com.k2.localstream.utils.Logger
import com.k2.localstream.utils.StreamPrefStore
import com.k2.localstream.utils.StreamPrefStoreImpl
import com.k2.localstream.utils.StreamWrapper
import com.k2.localstream.utils.StreamWrapperImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class StreamerModule {
    @Binds
    abstract fun bindAnalyticsService(
        streamWrapperImpl: StreamWrapperImpl
    ): StreamWrapper

    @Binds
    abstract fun bindPrefStore(
        streamWrapperImpl: StreamPrefStoreImpl
    ): StreamPrefStore

    @Binds
    abstract fun bindLogger(
        streamWrapperImpl: InMemoryLogger
    ): Logger
}
