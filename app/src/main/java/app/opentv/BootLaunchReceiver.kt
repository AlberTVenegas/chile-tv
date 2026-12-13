/*
 * This file is part of OpenTV (customized for Chile TV).
 * Licensed under the GNU General Public License v3.0 or later.
 */
package app.opentv

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Automatically launches Chile TV when the Android TV or TV Box finishes booting,
 * so the device turns straight into live television without navigating the launcher.
 */
class BootLaunchReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == "com.htc.intent.action.QUICKBOOT_POWERON"
        ) {
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP,
                )
            }
            runCatching { context.startActivity(launchIntent) }
        }
    }
}
