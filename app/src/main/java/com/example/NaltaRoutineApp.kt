package com.example

import android.app.Application
import com.example.data.NaltaRoutineDatabase
import com.example.data.RoutineRepository
import com.example.data.UserPreferencesRepository
import com.example.notifications.RoutineNotificationHelper

class NaltaRoutineApp : Application() {
    lateinit var database: NaltaRoutineDatabase
        private set

    lateinit var routineRepository: RoutineRepository
        private set

    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = NaltaRoutineDatabase.getInstance(this)
        routineRepository = RoutineRepository(database.routineDao())
        preferencesRepository = UserPreferencesRepository(this)
        RoutineNotificationHelper.ensureChannels(this)
    }
}
