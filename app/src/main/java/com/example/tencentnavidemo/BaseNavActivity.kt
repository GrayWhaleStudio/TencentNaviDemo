package com.example.tencentnavidemo

import android.app.Activity
import android.os.Bundle
import com.tencent.navix.api.NavigatorZygote
import com.tencent.navix.api.layer.NavigatorLayerRootDrive
import com.tencent.navix.api.layer.NavigatorViewStub
import com.tencent.navix.api.model.NavRouteReqParam
import com.tencent.navix.api.navigator.NavigatorDrive
import com.tencent.navix.api.observer.SimpleNavigatorDriveObserver
import com.tencent.navix.tts.api.TTSPlayer
import com.tencent.navix.ui.NavigatorLayerViewDrive

abstract class BaseNavActivity : Activity() {

    protected lateinit var navigatorDrive: NavigatorDrive
    protected lateinit var layerRootDrive: NavigatorLayerRootDrive
    protected lateinit var layerViewDrive: NavigatorLayerViewDrive

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_nav)

        // 创建驾车 NavigatorDrive
        navigatorDrive = NavigatorZygote.with(applicationContext).navigator(NavigatorDrive::class.java)

        // 创建导航地图层 NavigatorLayerRootDrive
        val navigatorViewStub = findViewById<NavigatorViewStub>(R.id.navigator_view_stub)
        navigatorViewStub.setTravelMode(NavRouteReqParam.TravelMode.TravelModeDriving)
        navigatorViewStub.inflate()
        layerRootDrive = navigatorViewStub.getNavigatorView() as NavigatorLayerRootDrive

        // 创建默认面板 NavigatorLayerViewDrive，并添加到导航地图层
        layerViewDrive = NavigatorLayerViewDrive(this)
        layerRootDrive.addViewLayer(layerViewDrive)

        // 将导航地图层绑定到Navigator
        navigatorDrive.bindView(layerRootDrive)

        // 注册导航监听
        navigatorDrive.registerObserver(driveObserver)

        navigatorDrive.navRouteDataInfo
    }

    override fun onStart() {
        super.onStart()
        layerRootDrive.onStart()
    }

    override fun onRestart() {
        super.onRestart()
        layerRootDrive.onRestart()
    }

    override fun onResume() {
        super.onResume()
        layerRootDrive.onResume()
    }

    override fun onPause() {
        super.onPause()
        layerRootDrive.onPause()
    }

    override fun onStop() {
        super.onStop()
        layerRootDrive.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        layerRootDrive.onDestroy()

        // 移除导航监听
        navigatorDrive.unregisterObserver(driveObserver)

        // 移除默认面板
        layerRootDrive.removeViewLayer(layerViewDrive)

        // 解绑导航地图
        navigatorDrive.unbindView(layerRootDrive)

        // 关闭TTS和导航
        val ttsPlayer = navigatorDrive.ttsPlayer
        if (ttsPlayer is TTSPlayer) {
            ttsPlayer.stop()
        }

        navigatorDrive.stopNavigation()
    }

    private val driveObserver = object : SimpleNavigatorDriveObserver() {
        override fun onWillArriveDestination() {
            super.onWillArriveDestination()
            navigatorDrive.stopNavigation()
        }
    }
}
