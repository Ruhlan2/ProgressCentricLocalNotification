package com.ruhlan.progresscentriclocalnotification.service

import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.util.fastForEach
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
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
    @RequiresApi(Build.VERSION_CODES.BAKLAVA)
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
                        .setColor(android.graphics.Color.GRAY),
                )
            ).setProgressPoints(
                listOf(
                    NotificationCompat.ProgressStyle.Point(25)
                        .setColor(android.graphics.Color.GREEN),
                    NotificationCompat.ProgressStyle.Point(75)
                        .setColor(android.graphics.Color.GREEN),
                    NotificationCompat.ProgressStyle.Point(100)
                        .setColor(android.graphics.Color.GREEN)
                )
            )

        when (orderState) {
            OrderState.START -> {
                progressStyle.setProgressPoints(
                    listOf(
                        NotificationCompat.ProgressStyle.Point(25)
                            .setColor(android.graphics.Color.GREEN)
                    )
                )
            }

            OrderState.DESTINATION_1 -> {
                progressStyle.setProgressPoints(
                    listOf(
                        NotificationCompat.ProgressStyle.Point(25)
                            .setColor(android.graphics.Color.GREEN),
                        NotificationCompat.ProgressStyle.Point(50)
                            .setColor(android.graphics.Color.GREEN)
                    )
                )
            }

            OrderState.DESTINATION_2 -> {
                progressStyle.setProgressPoints(
                    listOf(
                        NotificationCompat.ProgressStyle.Point(25)
                            .setColor(android.graphics.Color.GREEN),
                        NotificationCompat.ProgressStyle.Point(50)
                            .setColor(android.graphics.Color.GREEN),
                        NotificationCompat.ProgressStyle.Point(75)
                            .setColor(android.graphics.Color.GREEN)
                    )
                )
            }

            OrderState.FINISH -> Unit
        }

        return progressStyle
    }


    @RequiresApi(Build.VERSION_CODES.BAKLAVA)
    private fun buildBaseNotification(
        orderState: OrderState,
        progress: Int,
        contentTitle: String,
        subText: String
    ): NotificationCompat.Builder {
        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_taxi_40_dp)
            .setSubText(subText)
            .setContentText(contentTitle)
            .setLargeIcon(getBitmapFromVectorDrawable(context, R.drawable.kia_k5))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setRequestPromotedOngoing(true)

        return when (orderState) {
            OrderState.START -> {
                notificationBuilder
                    .setContentTitle(orderState.name)
                    .setStyle(
                        buildNotificationStyle(orderState).setProgress(progress)
                    )
            }

            OrderState.DESTINATION_1 -> {
                notificationBuilder
                    .setContentTitle(orderState.name)
                    .setStyle(
                        buildNotificationStyle(orderState).setProgress(progress)
                    )
            }

            OrderState.DESTINATION_2 -> {
                notificationBuilder
                    .setContentTitle(orderState.name)
                    .setStyle(
                        buildNotificationStyle(orderState).setProgress(progress)
                    )
            }

            OrderState.FINISH -> {
                notificationBuilder
                    .setContentTitle(orderState.name)
                    .setStyle(
                        buildNotificationStyle(orderState).setProgress(progress)
                    )
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.BAKLAVA)
    fun initDelivery() {
        var progress = 0
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            OrderState.entries.fastForEach { status ->
                while (
                    when (status) {
                        OrderState.START -> progress <= 25
                        OrderState.DESTINATION_1 -> progress <= 50
                        OrderState.DESTINATION_2 -> progress <= 75
                        OrderState.FINISH -> progress <= 100
                    }
                ) {
                    notificationManager.notify(
                        1,
                        buildBaseNotification(
                            orderState = status,
                            progress = progress,
                            contentTitle = "KIA K5, 2020 * White",
                            subText = "PIN 2234"
                        ).build()
                    )
                    delay(if (progress % 25 == 0) 1000 else 200)
                    progress++
                }
            }
        }
    }

    fun getBitmapFromVectorDrawable(context: Context?, drawableId: Int): Bitmap {
        val drawable = ContextCompat.getDrawable(context!!, drawableId)
        val bitmap = createBitmap(drawable!!.intrinsicWidth, drawable.intrinsicHeight)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
