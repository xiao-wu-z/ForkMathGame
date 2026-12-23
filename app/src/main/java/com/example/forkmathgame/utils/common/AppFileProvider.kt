package com.example.forkmathgame.utils.common

import android.content.Context
import android.content.pm.ProviderInfo
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import java.io.File

class APPFileProvider : FileProvider() {

    override fun attachInfo(context: Context, info: ProviderInfo) {
        super.attachInfo(getDeviceProtectedStorageContext(context), info)
    }

    companion object {
        fun authority(context: Context) = "${context.packageName}.fileprovider"

        fun getDeviceProtectedStorageContext(context: Context): Context {
            if (Build.VERSION.SDK_INT >= 24 && !context.isDeviceProtectedStorage) {
                return context.createDeviceProtectedStorageContext()
            }
            return context
        }

        fun getUriFromFile(context: Context, file: File): Uri {
            return getUriForFile(getDeviceProtectedStorageContext(context), authority(context), file)
        }
    }
}