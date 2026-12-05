package com.campusmate.app

import android.app.Application
import com.campusmate.app.data.Reminders
import com.campusmate.app.data.Store

class CampusMateApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Store.init(this)
        Reminders.createChannel(this)
        Reminders.scheduleAll(this, Store.state.value)
    }
}