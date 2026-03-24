package ru.fefu.pokedex.di

import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton
import ru.fefu.pokedex.data.api.PokeApi
import ru.fefu.pokedex.fakes.FakePokeApiHolder

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [NetworkModule::class]
)
object TestNetworkModule {

    @Provides
    @Singleton
    fun providePokeApi(): PokeApi = FakePokeApiHolder.api
}
