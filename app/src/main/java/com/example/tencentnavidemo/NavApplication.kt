package com.example.tencentnavidemo

import android.app.Application
import com.tencent.navix.api.NavigatorConfig
import com.tencent.navix.api.NavigatorZygote
import com.tencent.tencentmap.mapsdk.maps.TencentMapInitializer
import com.tencent.trackx.api.TrackerXCreator

class NavApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 设置同意地图SDK隐私协议
        TencentMapInitializer.setAgreePrivacy(applicationContext, true)
        TencentMapInitializer.start(applicationContext)

        // 初始化导航SDK
        val config = NavigatorConfig.builder()
            .setUserAgreedPrivacy(true) // 设置同意导航SDK隐私协议
            .setDeviceId("develop_custom_id_123456") // 设置自定义的可区分设备的ID
//          .experiment().setDebug(true) // 如需启用调试，可取消注释
            .build()

        NavigatorZygote.with(applicationContext).init(config)
        NavigatorZygote.with(applicationContext).start()

        TrackerXCreator.setUserAgreePrivacy(true);
    }
}
