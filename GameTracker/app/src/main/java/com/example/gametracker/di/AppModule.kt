package com.example.gametracker.di

import androidx.room.Room
import com.example.gametracker.data.api.RawgApi
import com.example.gametracker.data.local.GameDatabase
import com.example.gametracker.data.repository.ConcreteGameRepository
import com.example.gametracker.domain.repository.GameRepository
import com.example.gametracker.ui.viewmodel.LibraryViewModel
import com.example.gametracker.ui.viewmodel.DiscoveryViewModel
import com.example.gametracker.ui.viewmodel.HomeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.koin.core.module.dsl.viewModel
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {

    // ROOM
    single {
        Room.databaseBuilder(
            androidContext(),
            GameDatabase::class.java,
            "game_tracker.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    // DAO (Games)
    single { get<GameDatabase>().gameDao() }
    single { get<GameDatabase>().gamePostDao() }

    // Retrofit
    single {
        Retrofit.Builder()
            .baseUrl("https://api.rawg.io/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // RawgAPI
    single { get<Retrofit>().create(RawgApi::class.java) }

    // Repository
    single<GameRepository> {
        ConcreteGameRepository(
            api = get(),
            dao = get(),
            postDao = get(),
            context = androidContext(),
            apiKey = "b9e45507eea746a9a1f6291707df5c8c"
        )
    }

    viewModel {
        LibraryViewModel(repository = get())
    }

    viewModel {
        HomeViewModel(repository = get())
    }

    viewModel {
        DiscoveryViewModel(repository = get())
    }
}