package id.koperasiku.app

import android.app.Application
import id.koperasiku.app.data.local.TokenStore

class KoperasiApp : Application() {
    lateinit var tokenStore: TokenStore
        private set

    override fun onCreate() {
        super.onCreate()
        tokenStore = TokenStore(this)
    }
}
