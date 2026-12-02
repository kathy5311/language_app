package com.languageapp

import android.app.Application
import com.languageapp.alarm.StudyNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class LanguageApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch { container.repository.importBundledPacks() }
        StudyNotifier.ensureChannel(this)
    }
}
