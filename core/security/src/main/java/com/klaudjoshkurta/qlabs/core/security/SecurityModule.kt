package com.klaudjoshkurta.qlabs.core.security

import android.content.Context
import com.klaudjoshkurta.qlabs.core.security.hardware.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    fun provideSecurityPreferences(
        @ApplicationContext context: Context
    ): SecurityPreferences {
        return SecurityPreferences(context)
    }

    @Provides
    @Singleton
    fun provideSensorManagerWrapper(
        @ApplicationContext context: Context
    ): SensorManagerWrapper {
        return AndroidSensorManagerWrapper(context)
    }

    @Provides
    @Singleton
    fun provideFlashlightController(
        @ApplicationContext context: Context
    ): FlashlightController {
        return AndroidFlashlightController(context)
    }

    @Provides
    @Singleton
    fun provideVibratorController(
        @ApplicationContext context: Context
    ): VibratorController {
        return AndroidVibratorController(context)
    }
}
