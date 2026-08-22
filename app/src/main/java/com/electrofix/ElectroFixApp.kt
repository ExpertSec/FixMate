package com.electrofix

import android.app.Application
import com.electrofix.data.remote.RetrofitClient
import com.google.firebase.FirebaseApp

class ElectroFixApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)

        // Alamat backend Django. Default cocok untuk emulator Android Studio
        // (10.0.2.2 = localhost komputer kamu, dilihat dari dalam emulator).
        // GANTI kalau pakai HP fisik atau server sudah di-deploy:
        RetrofitClient.configure("http://10.0.2.2:8000/")
    }
}
