package com.example.a0228_koperasiku

import android.app.Application
import com.example.a0228_koperasiku.data.local.TokenStore
import com.example.a0228_koperasiku.di.AppContainer

class KoperasiApp : Application() {
    lateinit var tokenStore: TokenStore
        private set

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        tokenStore = TokenStore(this)
        container = AppContainer(tokenStore)
    }
}
