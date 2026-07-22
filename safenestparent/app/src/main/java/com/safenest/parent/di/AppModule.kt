package com.safenest.parent.di

import android.content.Context
import com.safenest.parent.data.network.NetworkConnectivityObserver
import com.safenest.parent.data.network.OfflineException
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton
import io.github.jan.supabase.SupabaseClient

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(networkObserver: NetworkConnectivityObserver): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                if (!networkObserver.isConnected()) {
                    throw OfflineException("Device is offline. Cannot perform network request.")
                }
                chain.proceed(chain.request())
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideSupabaseClient(supabaseManager: com.safenest.parent.data.remote.SupabaseManager): io.github.jan.supabase.SupabaseClient {
        return supabaseManager.primaryClient
    }
}