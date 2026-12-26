package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

/**
 * Lightweight ACTION_DIAL handler required for RoleManager.ROLE_DIALER eligibility.
 * If another dialer exists on the device, forwards external dial intents to it;
 * otherwise opens Smart Island Pro to the Calls tab.
 */
class DialerBridgeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val incomingData = intent?.data
        val dialIntent = Intent(Intent.ACTION_DIAL, incomingData)
        val externalDialer = packageManager.queryIntentActivities(dialIntent, 0)
            .firstOrNull { it.activityInfo?.packageName != packageName }

        if (externalDialer?.activityInfo != null) {
            val forwarded = Intent(Intent.ACTION_DIAL, incomingData).apply {
                setClassName(externalDialer.activityInfo.packageName, externalDialer.activityInfo.name)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { startActivity(forwarded) }
        } else {
            val openCalls = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(MainActivity.EXTRA_OPEN_ROUTE, MainActivity.ROUTE_ARG_CALLS)
            }
            runCatching { startActivity(openCalls) }
        }
        finish()
    }
}
