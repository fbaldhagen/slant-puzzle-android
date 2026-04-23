package dev.fbaldhagen.slant.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.fbaldhagen.slant.data.repository.GameStatsRepositoryImpl
import dev.fbaldhagen.slant.data.repository.PuzzleRepositoryImpl
import dev.fbaldhagen.slant.domain.repository.GameStatsRepository
import dev.fbaldhagen.slant.domain.repository.PuzzleRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindPuzzleRepository(impl: PuzzleRepositoryImpl): PuzzleRepository

    @Binds
    @Singleton
    abstract fun bindGameStatsRepository(impl: GameStatsRepositoryImpl): GameStatsRepository
}