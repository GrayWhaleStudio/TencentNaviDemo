package com.example.tencentnavidemo.navi

import android.os.Bundle
import com.example.tencentnavidemo.BaseNavActivity
import com.tencent.navix.api.config.SimulatorConfig
import com.tencent.navix.api.model.NavRouteReqParam
import com.tencent.navix.api.model.NavSearchPoint
import com.tencent.navix.api.plan.DriveRoutePlanRequestCallback
import com.tencent.navix.api.plan.RoutePlanRequester
import com.tencent.navix.tts.DefaultTTSPlayer

class SimulationNavActivity : BaseNavActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 算路并开启模拟导航
        val routeReqParam = RoutePlanRequester.Companion.newBuilder(NavRouteReqParam.TravelMode.TravelModeDriving)
            .start(NavSearchPoint(40.007056, 116.389895))
            .end(NavSearchPoint(39.513005, 116.416642))
            .build()

        navigatorDrive.searchRoute(
            routeReqParam,
            DriveRoutePlanRequestCallback { navRoutePlan, error ->
                if (error != null) {
                    // handle error
                    return@DriveRoutePlanRequestCallback
                }

                navRoutePlan?.routes?.takeIf { it.isNotEmpty() }?.let { routeList ->
                    navigatorDrive.simulator()
                        .setConfig(
                            SimulatorConfig.builder(SimulatorConfig.Type.SIMULATE_LOCATIONS_ALONG_ROUTE)
                                .setSimulateSpeed(120) // 设置模拟导航速度
                                .build()
                        )
                        .setEnable(true)

                    navigatorDrive.startNavigation(routeList[0].routeId)
                }
            })

        navigatorDrive.ttsPlayer = DefaultTTSPlayer()
    }
}
