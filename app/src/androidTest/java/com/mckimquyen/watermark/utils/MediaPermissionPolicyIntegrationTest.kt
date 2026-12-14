package com.mckimquyen.watermark.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

/** Google Play photo/video policy: APK thật cài trên máy không được khai báo quyền media rộng. */
@RunWith(AndroidJUnit4::class)
class MediaPermissionPolicyIntegrationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun requested(): List<String> = context.packageManager
        .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        .requestedPermissions.orEmpty().toList()

    @Test
    fun apk_doesNotDeclareReadMediaImagesOrVideo() {
        assertThat(requested()).doesNotContain(Manifest.permission.READ_MEDIA_IMAGES)
        assertThat(requested()).doesNotContain(Manifest.permission.READ_MEDIA_VIDEO)
    }

    @Test
    fun apk_keepsPermissionsNeededByExistingFeatures() {
        assertThat(requested()).contains(Manifest.permission.ACCESS_MEDIA_LOCATION)
        // maxSdkVersion=32: the system filters READ_EXTERNAL_STORAGE out on Android 13+.
        if (android.os.Build.VERSION.SDK_INT <= android.os.Build.VERSION_CODES.S_V2) {
            assertThat(requested()).contains(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    @Test
    fun photoPicker_isResolvable_onApi33Plus() {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) return
        val intent = android.content.Intent(android.provider.MediaStore.ACTION_PICK_IMAGES)
        assertThat(context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)).isNotNull()
    }
}
