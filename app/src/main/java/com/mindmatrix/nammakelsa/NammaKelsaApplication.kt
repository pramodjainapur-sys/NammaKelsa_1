package com.mindmatrix.nammakelsa

import android.app.Application
import com.mindmatrix.nammakelsa.data.AppDatabase
import com.mindmatrix.nammakelsa.data.NammaKelsaRepository

class NammaKelsaApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { NammaKelsaRepository(database) }
}
