/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.floruitapp.smartislandcn.util

/**
 * Class names of the app's manifest components, so this layer can address them without importing the service,
 * receiver or activity classes. `AppComponentsTest` pins each name to its class
 */
object AppComponents {
    const val MAIN_ACTIVITY = "com.floruitapp.smartislandcn.MainActivity"
    const val OVERLAY_SERVICE = "com.floruitapp.smartislandcn.service.SmartIslandOverlayService"
    const val LISTENER_SERVICE = "com.floruitapp.smartislandcn.service.SmartIslandNotificationListenerService"
    const val TIMER_RECEIVER = "com.floruitapp.smartislandcn.receiver.TimerActionReceiver"
    const val STOPWATCH_RECEIVER = "com.floruitapp.smartislandcn.receiver.StopwatchActionReceiver"
}
