package com.example.tencentnavidemo

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tencentnavidemo.navi.ReadNavActivity
import com.example.tencentnavidemo.navi.SimulationNavActivity
import com.example.tencentnavidemo.permission.BasePermissionActivity
import com.tencent.map.geolocation.TencentLocation
import com.tencent.map.geolocation.TencentLocationListener
import com.tencent.map.geolocation.TencentLocationManager
import com.tencent.map.geolocation.TencentLocationRequest
import com.tencent.map.geolocation.internal.TencentExtraKeys
import com.tencent.trackx.api.InitCallback
import com.tencent.trackx.api.InitConfig
import com.tencent.trackx.api.InitResult
import com.tencent.trackx.api.TrackerX
import com.tencent.trackx.api.TrackerXCreator
import com.tencent.trackx.api.model.CacheTracePoint
import com.tencent.trackx.api.model.EntityVerifiedResult
import com.tencent.trackx.api.model.EvictedInfo
import com.tencent.trackx.api.model.NetworkStatus
import com.tencent.trackx.api.model.QueryOptions
import com.tencent.trackx.api.model.QueryResult
import com.tencent.trackx.api.model.RefluxResult
import com.tencent.trackx.api.query.QueryCallback
import com.tencent.trackx.api.trace.TerminalOptions
import com.tencent.trackx.api.trace.TraceConfig
import com.tencent.trackx.api.trace.TraceEventCallback
import com.tencent.trackx.api.trace.Tracer
import com.tencent.trackx.support.nav.loc.TrackerXNavLocation


class MainActivity : BasePermissionActivity() {

    private val functions = listOf(
        "驾车模拟导航" to SimulationNavActivity::class.java,
        "驾车真实导航" to ReadNavActivity::class.java,
    )

    private var mTracer: Tracer? = null

    private var mTrackX: TrackerX? = null

    // 是否开启mock
    private var isMock: Boolean = false

    private val TAG = "【TencentTrackX轨迹云】"

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = FunctionAdapter(functions)

        // 如需添加分割线，可取消注释
        // val divider = DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        // divider.setDrawable(ResourcesCompat.getDrawable(resources, R.drawable.list_divider, theme)!!)
        // recyclerView.addItemDecoration(divider)
        // 如需显示 SDK 信息可取消以下注释
        // findViewById<TextView>(R.id.info_sdk_version).text = "导航SDK版本: ${NavigatorZygote.with(this).context().version}"
        // findViewById<TextView>(R.id.info_device_id).text = "设备ID: ${NavigatorZygote.with(this).context().config.deviceId}"
        // findViewById<TextView>(R.id.info_privacy).text = "隐私协议: https://privacy.qq.com/document/preview/ba5687d1f4054fed8e108645255320f7"

        val _this = this
        // 初始化轨迹云按钮
        val btnTestCrash = findViewById<Button>(R.id.btn_test_crash)
        btnTestCrash.setOnClickListener {
            mTrackX = TrackerXCreator.instance(this).newTrackX()
            Log.i(TAG,"开始初始化轨迹云...")
            mTrackX?.init(
                InitConfig.newBuilder()
                    .appKey("GNFBZ-VHVKI-VODGO-UPWVO-Y35MV-FABTV")
                    .deviceId("your_device_id")
                    .secretKey("OagDIqqQUKAbUrFupGpWF128vR3P3fSN")
                    .debuggable(true)
                    .build(), object : InitCallback {
                    override fun onInitResult(result: InitResult) {
                        val code = result.getCode()
                        val message = result.getMessage()
                        Log.i(
                            TAG,
                            "onInitResult,初始化结果 code: " + code + ", message: " + message + ", suid: " + result.getSuid() +"，网络状态code:"+NetworkStatus.OK.getCode()
                        )
                        if (code == NetworkStatus.OK.getCode()) {
                            Toast.makeText(this@MainActivity, "初始化成功", Toast.LENGTH_SHORT).show()
                            // 获取轨迹云实例
                            mTracer = mTrackX?.tracer(
                                    TerminalOptions.newBuilder(
                                        "689bec49ba3cf9402c4e5e50",  // 服务id
                                        "华为P40" // 终端名称
                                    )
                                        .entityId("your_device_id") // 终端id
                                        .entityDesc("我是终端描述") // 终端描述
                                        .entityFields("{\"name\":\"张三\"}") // 终端自定义字段
                                        .build())
                            // 导航轨迹源
                            mTracer?.setTracePointSource(TrackerXNavLocation.create(_this))

                            // 设置轨迹采集配置
                            var traceConfig = TraceConfig.newBuilder().build()
                            // 轨迹采集配置
                            traceConfig = TraceConfig.newBuilder(traceConfig)
                                .traceInterval(1) // 设置采集频率，1s
                                .packInterval(60) // 设置上报频率，60s
                                .maxCacheCount(10000) // 设置最大缓存条数，1000条
                                .build();

                            mTracer?.setConfig(traceConfig)

                            mTracer?.addTraceEventCallback(object : TraceEventCallback {
                                override fun onEntityVerified(result: EntityVerifiedResult?) {
                                    // 设备验证结果
                                    Log.i(TAG, "设备验证结果: ${result?.message}，验证code：${result?.status}")
                                }

                                override fun onTraceDidStart() {
                                    Log.i(TAG, "轨迹采集已启动 ✅")
                                }

                                override fun onTraceDidStop() {
                                    Log.i(TAG, "轨迹采集已结束 🛑")
                                }

                                override fun onTracePointPreCache(point: CacheTracePoint?) {
                                    // 轨迹点入库前回调（由于点很多，建议用 d 级别日志以免刷屏）
                                    Log.d(TAG, "轨迹点入库前: 坐标(${point?.latitude},${point?.longitude})")
                                }

                                override fun onTracePointRefluxed(result: RefluxResult?) {
                                    // 轨迹点回流（上传）结果
                                    Log.i(TAG, "轨迹点回流结果: ${result?.message},回流数量：${result?.current}")
                                }

                                override fun onTracePointEvicted(info: EvictedInfo?) {
                                    // 轨迹点淘汰回调（例如：内存溢出或策略剔除）
                                    Log.w(TAG, "轨迹点被淘汰: ${info?.type}")
                                }
                            })

                        }
                    }
                })
        }

        // 开始上报轨迹云
        val btnStartTrack = findViewById<Button>(R.id.btn_start_track)

        btnStartTrack.setOnClickListener{
            Log.i(TAG,"开始采集轨迹")
            // 开始采集
            mTracer?.beginTrace()
        }

        // 停止上报轨迹云
        val btnStopTrack = findViewById<Button>(R.id.btn_stop_track)

        btnStopTrack.setOnClickListener {
            Log.i(TAG,"停止采集轨迹")
            mTracer?.endTrace(true)
        }

        // 轨迹查询
        val btnCxTrack = findViewById<Button>(R.id.btn_cx_track)

        btnCxTrack.setOnClickListener {

            // 获取轨迹查询实例
            val mQuerier = mTrackX?.querier();

            // 获取当前时间（秒）
            val currentTimeSec = System.currentTimeMillis() / 1000
            // 设置开始时间为 1 小时前（秒）
            val startTimeSec = currentTimeSec - 7200

            Log.i(TAG,"开始查询轨迹，开始时间：${startTimeSec},结束时间：${currentTimeSec}")

            val options = QueryOptions.newBuilder(
                "689bec49ba3cf9402c4e5e50",
                "your_device_id",           // 再次确认：日志里注册成功的那个 ID
                startTimeSec,               // 开始时间
                currentTimeSec,              // 结束时间：现在
            ).mode("driving") // 优化方式，
                .optimize(1) // 是否优化轨迹，0 不优化， 1 优化
                .denoising(1) // 是否去噪，0 不去噪，1 去噪
                .snapToRoads(1) // 是否绑路，0 不绑路，1 绑路
                .supplement(1) // 是否补偿，0 不补偿，1 补偿
                .compression(1) // 抽稀，0-5个档位，0 不抽稀，1-5值越大抽稀粒度越大
                .accuracy(50) // 精度过滤，单位：米，精度大于此值时将被过滤.build()
                .build()

            // 轨迹查询
            val netRequest = mQuerier?.queryTrace(
                options,
                object : QueryCallback {
                    override fun onQueryResult(result:QueryResult ) {
                            // 轨迹查询结果回调
                        Log.i(TAG,"轨迹查询结果========${result.message},${result.queryInfo},${result.suid}")
                    }
                }
            );
        }

        // 开启定位
        val btnStartLoc = findViewById<Button>(R.id.btn_start_loc)
        btnStartLoc.setOnClickListener {
            //
            val pair = android.util.Pair("anyKey", "anyValue")
            // 定位管理
            val locationManager = TencentLocationManager.getInstance(this, pair)
            //设置坐标系
            locationManager.coordinateType = TencentLocationManager.COORDINATE_TYPE_GCJ02;
            // 创建位置请求对象
            val locationRequest = TencentLocationRequest.create();

            // 发起请求
            locationManager.requestLocationUpdates(
                locationRequest,
                object:TencentLocationListener {
                    override fun onGnssInfoChanged(p0: Any?) {
                    }

                    override fun onLocationChanged(p0: TencentLocation?, p1: Int, p2: String?) {
                        Log.i("【位置监听器】","位置发生变化，坐标${p0?.latitude},${p0?.longitude}")
                    }

                    override fun onNmeaMsgChanged(p0: String?) {
                    }

                    override fun onStatusUpdate(p0: String?, p1: Int, p2: String?) {
                    }
                },
                3
            );
        }

        // 开启定位
        val btnOnMock = findViewById<Button>(R.id.btn_on_mock)
        btnOnMock.setOnClickListener {
           if (!isMock) {
               // 开启mock
               isMock = true
               // 不过滤mock点
               TencentExtraKeys.enableMockLocationFilter(false)
               Toast.makeText(this@MainActivity, "开启mock", Toast.LENGTH_SHORT).show()
           }else{
               // 关闭mock
               isMock = false
               // 过滤mock点
               TencentExtraKeys.enableMockLocationFilter(true)
               Toast.makeText(this@MainActivity, "关闭mock", Toast.LENGTH_SHORT).show()
           }
        }
    }

    private class FunctionAdapter(
        private val items: List<Pair<String, Class<*>>>
    ) : RecyclerView.Adapter<FunctionAdapter.FunctionViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FunctionViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_view, parent, false)
            return FunctionViewHolder(view)
        }

        override fun onBindViewHolder(holder: FunctionViewHolder, position: Int) {
            val (name, clazz) = items[position]
            holder.name.text = name
            holder.itemView.setOnClickListener {
                val context = holder.itemView.context
                context.startActivity(Intent(context, clazz))
            }
        }

        override fun getItemCount(): Int = items.size

        class FunctionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val name: TextView = view.findViewById(R.id.item_view_name)
        }
    }
}
