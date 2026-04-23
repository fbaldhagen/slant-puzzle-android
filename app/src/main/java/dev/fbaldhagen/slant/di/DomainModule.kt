package dev.fbaldhagen.slant.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.fbaldhagen.slant.domain.solver.SlantSolver
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {

    @Provides
    @Singleton
    fun provideSlantSolver(): SlantSolver {
        return SlantSolver()
    }
}