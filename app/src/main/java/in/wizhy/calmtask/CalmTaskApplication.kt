package `in`.wizhy.calmtask

import android.app.Application
import `in`.wizhy.calmtask.di.CalmTaskAppContainer
import `in`.wizhy.calmtask.di.DefaultCalmTaskAppContainer
import `in`.wizhy.calmtask.domain.util.ProjectLogoStorage

class CalmTaskApplication : Application() {
    lateinit var container: CalmTaskAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        ProjectLogoStorage.configure(this)
        container = DefaultCalmTaskAppContainer(this)
    }
}
