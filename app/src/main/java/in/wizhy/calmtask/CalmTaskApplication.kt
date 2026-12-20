package `in`.wizhy.calmtask

import android.app.Application
import `in`.wizhy.calmtask.di.CalmTaskAppContainer
import `in`.wizhy.calmtask.di.DefaultCalmTaskAppContainer

class CalmTaskApplication : Application() {
    lateinit var container: CalmTaskAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultCalmTaskAppContainer(this)
    }
}
