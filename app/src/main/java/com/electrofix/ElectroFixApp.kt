package com.electrofix

import android.app.Application
import com.google.firebase.FirebaseApp

class ElectroFixApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
