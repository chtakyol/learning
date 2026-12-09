package com.cihatakyol.learning.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.cihatakyol.learning.core.database.AppDatabase
import com.cihatakyol.learning.core.database.DatabaseFactory
import com.cihatakyol.learning.core.database.MetadataDao
import com.cihatakyol.learning.core.datastore.PreferencesRepository
import com.cihatakyol.learning.core.datastore.PreferencesStoreFactory
import com.cihatakyol.learning.core.dispatchers.DefaultDispatcherProvider
import com.cihatakyol.learning.core.dispatchers.DispatcherProvider
import com.cihatakyol.learning.core.logging.Logger
import com.cihatakyol.learning.core.network.AppConfig
import com.cihatakyol.learning.core.network.HttpClientFactory
import com.cihatakyol.learning.core.network.createHttpClientEngine
import com.cihatakyol.learning.feature.topics.data.DefaultTopicsRepository
import com.cihatakyol.learning.feature.topics.data.TopicDao
import com.cihatakyol.learning.feature.topics.data.TopicsApi
import com.cihatakyol.learning.feature.topics.domain.SyncTopicsUseCase
import com.cihatakyol.learning.feature.topics.domain.TopicsRepository
import com.cihatakyol.learning.feature.topics.presentation.catalog.TopicsViewModel
import com.cihatakyol.learning.feature.topics.presentation.detail.TopicDetailViewModel
import com.cihatakyol.learning.feature.quiz.di.quizModule
import com.cihatakyol.learning.feature.topics.presentation.lesson.LessonDetailViewModel
import io.ktor.client.HttpClient
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

/** Shared graph. Platform modules must supply [DatabaseFactory] and [PreferencesStoreFactory]. */
fun appModules(config: AppConfig): List<Module> = listOf(
    module {
        single { config }
        single<DispatcherProvider> { DefaultDispatcherProvider() }
        single { Logger(tag = "Learning") }

        single { HttpClientFactory(config = get(), engine = createHttpClientEngine()) }
        single<HttpClient> { get<HttpClientFactory>().create() }

        single { get<DatabaseFactory>().create() }
        single<MetadataDao> { get<AppDatabase>().metadataDao() }
        single<TopicDao> { get<AppDatabase>().topicsDao() }

        single { TopicsApi(get()) }
        single<TopicsRepository> { DefaultTopicsRepository(api = get(), dao = get(), logger = get()) }
        single { SyncTopicsUseCase(get()) }
        viewModel { TopicsViewModel(get()) }
        viewModel { (topicId: String) ->
            TopicDetailViewModel(topicId = topicId, repository = get())
        }
        viewModel { (lessonId: String) ->
            LessonDetailViewModel(lessonId = lessonId, repository = get())
        }

        single<DataStore<Preferences>> { get<PreferencesStoreFactory>().create() }
        single { PreferencesRepository(dataStore = get(), dispatchers = get()) }
    },
    quizModule,
)

/**
 * Starts the shared dependency graph exactly once per process.
 * Platform entry points pass their declarations through [extra].
 */
fun initKoin(
    config: AppConfig = AppConfig(),
    extra: KoinAppDeclaration? = null,
) {
    if (GlobalContext.getOrNull() != null) return

    startKoin {
        extra?.invoke(this)
        modules(appModules(config))
    }
}
