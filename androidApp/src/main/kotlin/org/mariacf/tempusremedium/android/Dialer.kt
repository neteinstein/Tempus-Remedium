package org.mariacf.tempusremedium.android

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/**
 * Opens the phone app with [telUri] ("tel:112") typed in, ready to call. ACTION_DIAL needs no
 * permission and never calls by itself. False when nothing can dial (a tablet without a phone app).
 */
fun Context.openDialer(telUri: String): Boolean {
    val intent = Intent(Intent.ACTION_DIAL, telUri.toUri())
    if (this !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return try {
        startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
