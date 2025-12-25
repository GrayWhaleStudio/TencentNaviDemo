package com.example.tencentnavidemo

import android.app.Application
import com.aliyun.emas.apm.Apm
import com.aliyun.emas.apm.ApmOptions
import com.aliyun.emas.apm.crash.ApmCrashAnalysisComponent
import com.aliyun.emas.apm.mem.monitor.ApmMemMonitorComponent
import com.aliyun.emas.apm.performance.ApmPerformanceComponent
import com.aliyun.emas.apm.remote.log.ApmRemoteLogComponent
import com.aliyun.emas.apm.remote.log.RemoteLogOptions
import com.tencent.navix.api.NavigatorConfig
import com.tencent.navix.api.NavigatorZygote
import com.tencent.tencentmap.mapsdk.maps.TencentMapInitializer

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

        // 初始化监控SDK
        Apm.preStart(ApmOptions.Builder()
            .setApplication(this)
            .setAppKey("335552013")
            .setAppSecret("60a0bd93d7b04ea5a61c06e6516300bc")
            //使用性能分析或者远程日志，必须配置EMAS的appRsaSecret
            .setAppRsaSecret("MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCFNe0aSzgznzCvvy2cUiJH0P09BHrS7OHIhQbpV5pqnjAdWAjWRhNSd5+cl/wDVfygl6aNYktu0CQvVNHFTn6rXIDu59JVUVXP79TQhPhf4WoqL2nf5Tfgqm5ojey2mw7lm7FyfnvVtjWt9F8Mg+1aPq2WZU85hll6cFnnO/1PowIDAQAB")
            //配置使用崩溃分析功能
            .addComponent(ApmCrashAnalysisComponent::class.java)
            //配置使用内存分析功能
            .addComponent(ApmMemMonitorComponent::class.java)
            //配置使用远程日志功能
            .addComponent(ApmRemoteLogComponent::class.java)
            //配置使用性能分析功能
            .addComponent(ApmPerformanceComponent::class.java)
            // 设置App渠道
            .setChannel("uniapp")
            // 开启debug模式
            .openDebug(true)
            .addProductOptions(RemoteLogOptions.Builder()
                .setRemoteLogFileMaxSize(30)
                .build())
            .build())
        Apm.start()

        Apm.setUserId("202510221046")
        Apm.setUserNick("yyb")
    }
}
