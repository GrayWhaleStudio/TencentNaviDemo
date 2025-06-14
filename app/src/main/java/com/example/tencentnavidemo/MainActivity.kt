package com.example.tencentnavidemo

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tencentnavidemo.permission.BasePermissionActivity
import com.example.tencentnavidemo.navi.SimulationNavActivity

class MainActivity : BasePermissionActivity() {

    private val functions = listOf(
        "驾车模拟导航" to SimulationNavActivity::class.java,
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
