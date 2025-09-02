package com.ruhlan.progresscentriclocalnotification.di

import android.app.NotificationManager
import android.content.Context
import com.ruhlan.progresscentriclocalnotification.service.NotificationService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Created on 02 Sep 2025,23:11
 * @author Ruhlan Usubov
 */
@[Module InstallIn(SingletonComponent::class)]
object NotificationModule {
    @[Provides Singleton]
    fun createNotificationManagerInstance(
        @ApplicationContext context: Context
    ) = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    @[Provides Singleton]
    fun createNotificationRepository(
        @ApplicationContext context: Context,
        notificationManager: NotificationManager
    ) = NotificationService(context, notificationManager)
}
