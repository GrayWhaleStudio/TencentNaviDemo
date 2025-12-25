package com.example.tencentnavidemo.apm

import android.app.Activity
import android.os.Bundle
import android.util.Log

@Suppress("DEPRECATION")
class LeakActivity : Activity() {

    companion object {
        // 静态集合持有对象，制造泄漏
        val leakedObjects = mutableListOf<ByteArray>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("LeakActivity", "LeakActivity 创建 - 开始死循环分配内存")

                while (true) {
                    val data = ByteArray(1000 * 1024 * 1024) // 1MB
                    leakedObjects.add(data) // 静态集合持有，永远不释放
                    Thread.sleep(100) // 每 0.1 秒分配一次，避免 CPU 占满
                    Log.d("LeakActivity", "已分配内存：${leakedObjects.size} MB")
                }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("LeakActivity", "LeakActivity 销毁")
    }
}
