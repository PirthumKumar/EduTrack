package com.example.edutrack

import android.app.Application
import com.example.edutrack.data.EduDatabase
import com.example.edutrack.data.EduRepository

class EduTrackApplication : Application() {
    val repository: EduRepository by lazy { EduRepository(EduDatabase.get(this)) }
}
