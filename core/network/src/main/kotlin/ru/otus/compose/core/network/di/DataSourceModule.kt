package ru.otus.compose.core.network.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ru.otus.compose.core.network.RickAndMortyNetworkDataSource
import ru.otus.compose.core.network.retrofit.RetrofitRickAndMortyNetwork

@Module
@InstallIn(SingletonComponent::class)
internal interface DataSourceModule {
    @Binds
    fun bindsNetworkDataSource(impl: RetrofitRickAndMortyNetwork): RickAndMortyNetworkDataSource
}
