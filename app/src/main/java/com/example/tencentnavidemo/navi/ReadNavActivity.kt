package com.example.tencentnavidemo.navi

import android.os.Bundle
import com.example.tencentnavidemo.BaseNavActivity
import com.tencent.map.geolocation.internal.TencentExtraKeys
import com.tencent.navix.api.config.SimulatorConfig
import com.tencent.navix.api.model.NavRouteReqParam
import com.tencent.navix.api.model.NavSearchPoint
import com.tencent.navix.api.plan.DriveRoutePlanRequestCallback
import com.tencent.navix.api.plan.RoutePlanRequester
import com.tencent.navix.tts.DefaultTTSPlayer

class ReadNavActivity : BaseNavActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 算路并开启真实导航
        val routeReqParam = RoutePlanRequester.Companion.newBuilder(NavRouteReqParam.TravelMode.TravelModeDriving)
            .start(NavSearchPoint(38.483025, 106.212975))
            .end(NavSearchPoint(38.47943, 106.22479))
            .build()

        navigatorDrive.searchRoute(
            routeReqParam,
            DriveRoutePlanRequestCallback { navRoutePlan, error ->
                if (error != null) {
                    // handle error
                    return@DriveRoutePlanRequestCallback
                }

//                TencentExtraKeys.enableMockLocationFilter(false)

                navRoutePlan?.routes?.takeIf { it.isNotEmpty() }?.let { routeList ->
//                    navigatorDrive.simulator()
//                        .setConfig(
//                            SimulatorConfig.builder(SimulatorConfig.Type.SIMULATE_LOCATIONS_ALONG_ROUTE)
//                                .setSimulateSpeed(120) // 设置模拟导航速度
//                                .build()
//                        )
//                        .setEnable(true)

                    navigatorDrive.startNavigation(routeList[0].routeId)
                }
            })

        navigatorDrive.ttsPlayer = DefaultTTSPlayer()
    }
}
