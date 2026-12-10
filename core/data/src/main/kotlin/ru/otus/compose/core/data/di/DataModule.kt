package ru.otus.compose.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ru.otus.compose.core.data.repository.CharactersRepository
import ru.otus.compose.core.data.repository.DataStoreUserPreferencesRepository
import ru.otus.compose.core.data.repository.DefaultCharactersRepository
import ru.otus.compose.core.data.repository.DefaultEpisodesRepository
import ru.otus.compose.core.data.repository.EpisodesRepository
import ru.otus.compose.core.data.repository.UserPreferencesRepository

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {
    @Binds
    fun bindsCharactersRepository(impl: DefaultCharactersRepository): CharactersRepository

    @Binds
    fun bindsEpisodesRepository(impl: DefaultEpisodesRepository): EpisodesRepository

    @Binds
    fun bindsUserPreferencesRepository(impl: DataStoreUserPreferencesRepository): UserPreferencesRepository
}
