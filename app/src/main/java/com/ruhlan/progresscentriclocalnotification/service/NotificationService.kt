package com.ruhlan.progresscentriclocalnotification.service

import android.app.NotificationManager
import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.util.fastForEach
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import com.ruhlan.progresscentriclocalnotification.R
import com.ruhlan.progresscentriclocalnotification.common.CHANNEL_ID
import com.ruhlan.progresscentriclocalnotification.ui.presentation.OrderState
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Created on 01 Sep 2025,15:35
 * @author Ruhlan Usubov
 */
class NotificationService @Inject constructor(
    private val context: Context,
    private val notificationManager: NotificationManager
) {
    private fun buildNotificationStyle(orderState: OrderState): NotificationCompat.ProgressStyle {
        val progressStyle = NotificationCompat.ProgressStyle()
            .setProgressStartIcon(
                IconCompat.createWithResource(
                    context,
                    R.drawable.ic_launcher_foreground
                )
            ).setProgressTrackerIcon(
                IconCompat.createWithResource(
                    context,
                    R.drawable.ic_taxi_40_dp
                )
            ).setProgressEndIcon(
                IconCompat.createWithResource(
                    context,
                    R.drawable.ic_launcher_foreground
                )
            ).setProgressSegments(
                listOf(
                    NotificationCompat.ProgressStyle.Segment(100)
                        .setColor(android.graphics.Color.RED),
                )
            )
            .setProgressPoints(
                listOf(
                    NotificationCompat.ProgressStyle.Point(33)
                        .setColor(android.graphics.Color.CYAN),
                    NotificationCompat.ProgressStyle.Point(66)
                        .setColor(android.graphics.Color.CYAN),
                    NotificationCompat.ProgressStyle.Point(100)
                        .setColor(android.graphics.Color.CYAN)
                )
            )

        when (orderState) {
            OrderState.Accepted -> {
                progressStyle.setProgressPoints(
                    listOf(
                        NotificationCompat.ProgressStyle.Point(33)
                            .setColor(android.graphics.Color.CYAN)
                    )
                )
            }

            OrderState.Cooked -> {
                progressStyle.setProgressPoints(
                    listOf(
                        NotificationCompat.ProgressStyle.Point(33)
                            .setColor(android.graphics.Color.CYAN),
                        NotificationCompat.ProgressStyle.Point(66)
                            .setColor(android.graphics.Color.CYAN)
                    )
                )
            }

            OrderState.Delivered -> Unit
        }

        return progressStyle
    }


    private fun buildBaseNotification(
        orderState: OrderState,
        progress: Int,
        @StringRes contentTitle: Int,
        message: String
    ): NotificationCompat.Builder {
        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_taxi_40_dp)
            .setContentTitle(context.getString(contentTitle))
            .setContentText(message)
            .setOngoing(true)
            .setRequestPromotedOngoing(true)


        return when (orderState) {
            OrderState.Accepted -> {
                notificationBuilder
                    .setContentTitle(orderState.name)
                    .setStyle(
                        buildNotificationStyle(orderState).setProgress(progress)
                    )
            }

            OrderState.Cooked -> {
                notificationBuilder
                    .setContentTitle(orderState.name)
                    .setStyle(
                        buildNotificationStyle(orderState).setProgress(progress)
                    )
            }

            OrderState.Delivered -> {
                notificationBuilder
                    .setContentTitle(orderState.name)
                    .setStyle(
                        buildNotificationStyle(orderState).setProgress(progress)
                    )
            }
        }
    }

    fun initDelivery() {
        var progress = 0
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            OrderState.entries.fastForEach { status ->
                while (
                    when (status) {
                        OrderState.Accepted -> progress <= 33
                        OrderState.Cooked -> progress <= 66
                        OrderState.Delivered -> progress <= 100
                    }
                ) {
                    notificationManager.notify(
                        1,
                        buildBaseNotification(
                            orderState = status,
                            progress = progress,
                            contentTitle = R.string.app_name,
                            message = "ACH023 * White Camry"
                        ).build()
                    )
                    delay(if (progress % 3 == 0) 1000 else 200)
                    progress++
                }
            }
        }
    }
}
