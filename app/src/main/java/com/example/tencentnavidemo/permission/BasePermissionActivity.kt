package com.example.tencentnavidemo.permission

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.core.app.ActivityCompat

open class BasePermissionActivity : Activity() {

    private val REQUEST_PERMISSIONS = 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!hasPermissions() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions()
        }
    }

    private fun hasPermissions(): Boolean {
        val granted = packageManager.checkPermission(Manifest.permission.RECORD_AUDIO, packageName)
        return granted == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermissions() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        val showRationale = permissions.any {
            ActivityCompat.shouldShowRequestPermissionRationale(this, it)
        }

        if (!showRationale) {
            ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSIONS)
            return
        }

        AlertDialog.Builder(this)
            .setMessage("使用腾讯导航SDK")
            .setCancelable(false)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSIONS)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .create()
            .show()
    }
}
