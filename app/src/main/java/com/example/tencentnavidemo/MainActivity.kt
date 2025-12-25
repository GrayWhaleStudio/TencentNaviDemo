package com.example.tencentnavidemo

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tencentnavidemo.apm.LeakActivity
import com.example.tencentnavidemo.foreground.MyForegroundService
import com.example.tencentnavidemo.navi.SimulationNavActivity
import com.example.tencentnavidemo.permission.BasePermissionActivity
import com.yourpackage.popup.TopPopupWindow


class MainActivity : BasePermissionActivity() {

    private val functions = listOf(
        "驾车模拟导航" to SimulationNavActivity::class.java,
        "触发内存泄露2" to LeakActivity::class.java
    )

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
        // ✅ 崩溃测试按钮
//        val btnTestCrash = findViewById<Button>(R.id.btn_test_crash)
//        btnTestCrash.setOnClickListener {
//
//            ApmCrashAnalysis.getInstance().recordException(RuntimeException("这是当前的自定义错误"))
//
//            Log.d("崩溃分析","崩溃分析执行")
////            TopPopupWindow.getInstance().show(this, "准备触发崩溃...")
//
//            // 故意制造崩溃，用于验证阿里云EMAS崩溃分析是否生效
////            throw RuntimeException("手动触发的测试崩溃：验证阿里云 APM 崩溃上报功能")
//        }

//        val crashButton = Button(this)
//        crashButton.setText("触发崩溃")
//        crashButton.setOnClickListener(object : View.OnClickListener {
//            override fun onClick(view: View?) {
//                throw RuntimeException("Test Crash") //触发崩溃
//            }
//        })

//        addContentView(
//            crashButton, ViewGroup.LayoutParams(
//                ViewGroup.LayoutParams.MATCH_PARENT,
//                ViewGroup.LayoutParams.WRAP_CONTENT
//            )
//        )

//        val memButton = Button(this)
//        memButton.setText("触发内存分析")
//        memButton.setOnClickListener(object : View.OnClickListener {
//            override fun onClick(view: View?) {
//                //触发内存分析
//                ApmMemMonitor.getInstance().triggerMemAnalysis()
//            }
//        })
//
//        addContentView(
//            memButton, ViewGroup.LayoutParams(
//                ViewGroup.LayoutParams.MATCH_PARENT,
//                ViewGroup.LayoutParams.WRAP_CONTENT
//            )
//        )

//        val memButton = Button(this)
//        memButton.setText("打印日志1")
//        memButton.setOnClickListener(object : View.OnClickListener {
//            override fun onClick(view: View?) {
//                //触发内存分析
////                ApmMemMonitor.getInstance().triggerMemAnalysis()
//                TLogService.updateLogLevel(TLogLevel.DEBUG)
//
//                TLogService.logi("module","TAG","我是日志内容")
//            }
//        })
//
//        addContentView(
//            memButton, ViewGroup.LayoutParams(
//                ViewGroup.LayoutParams.MATCH_PARENT,
//                ViewGroup.LayoutParams.WRAP_CONTENT
//            )
//        )


        val memButton = Button(this)

        val _this = this

        memButton.setText("启动前台服务")
        memButton.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                val notificationManager = NotificationManagerCompat.from(_this)
                val areNotificationsEnabled = notificationManager.areNotificationsEnabled()

                if (!areNotificationsEnabled) {
                    // 提示用户启用通知权限
                    Toast.makeText(_this, "请启用通知权限以确保服务正常运行", Toast.LENGTH_LONG)
                        .show()
                    // 引导用户到设置页面
                    val intent: Intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                    startActivity(intent)
                } else {
                    // 启动前台服务
                    val serviceIntent: Intent = Intent(_this, MyForegroundService::class.java)
                    ContextCompat.startForegroundService(_this, serviceIntent)
                }
            }
        })

        addContentView(
            memButton, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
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

                // 弹出顶部提示
                TopPopupWindow.getInstance().show(context, "即将进入：$name")

                context.startActivity(Intent(context, clazz))
            }
        }

        override fun getItemCount(): Int = items.size

        class FunctionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val name: TextView = view.findViewById(R.id.item_view_name)
        }
    }
}
