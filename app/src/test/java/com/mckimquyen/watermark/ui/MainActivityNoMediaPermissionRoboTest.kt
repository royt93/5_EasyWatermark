package com.mckimquyen.watermark.ui

import android.Manifest
import android.os.Build
import android.os.Looper
import com.google.common.truth.Truth.assertThat
import com.mckimquyen.watermark.ui.dlg.GalleryFragment
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Google Play: không được xin `READ_MEDIA_IMAGES` — chọn ảnh qua Photo Picker. Bấm "chọn ảnh" trên
 * Android 13+ phải mở thẳng luồng chọn, tuyệt đối không bật dialog xin quyền.
 */
@RunWith(RobolectricTestRunner::class)
class MainActivityNoMediaPermissionRoboTest {

    private fun clickPickPhoto(): MainActivity {
        val activity = Robolectric.buildActivity(MainActivity::class.java).create().start().resume().get()
        shadowOf(Looper.getMainLooper()).idle()
        activity.launchView.ivSelectedPhotoTips.performClick()
        shadowOf(Looper.getMainLooper()).idle()
        return activity
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.TIRAMISU])
    fun api33_pickPhoto_opensGallery_withoutPermissionRequest() {
        val activity = clickPickPhoto()
        assertThat(shadowOf(activity).lastRequestedPermission).isNull()
        assertThat(activity.supportFragmentManager.findFragmentByTag("GalleryFragment"))
            .isInstanceOf(GalleryFragment::class.java)
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
    fun api34_pickPhoto_neverRequestsReadMedia() {
        val activity = clickPickPhoto()
        val requested = shadowOf(activity).lastRequestedPermission?.requestedPermissions?.toList().orEmpty()
        assertThat(requested).doesNotContain(Manifest.permission.READ_MEDIA_IMAGES)
        assertThat(activity.supportFragmentManager.findFragmentByTag("GalleryFragment")).isNotNull()
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.S_V2])
    fun api32_pickPhoto_withoutLegacyRead_requestsReadExternalOnly() {
        val activity = clickPickPhoto()
        val req = shadowOf(activity).lastRequestedPermission
        assertThat(req.requestedPermissions.toList()).contains(Manifest.permission.READ_EXTERNAL_STORAGE)
        assertThat(req.requestedPermissions.toList()).doesNotContain(Manifest.permission.READ_MEDIA_IMAGES)
        assertThat(activity.supportFragmentManager.findFragmentByTag("GalleryFragment")).isNull()
    }
}
