package com.yourpackage.popup

import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.view.*
import android.view.animation.AnimationUtils
import android.widget.TextView
import android.widget.Toast
import com.example.tencentnavidemo.R

class TopPopupWindow private constructor() {

    private var windowManager: WindowManager? = null
    private var popupView: View? = null
    private var context: Context? = null

    companion object {
        private var instance: TopPopupWindow? = null

        fun getInstance(): TopPopupWindow {
            if (instance == null) {
                instance = TopPopupWindow()
            }
            return instance!!
        }
    }

    /**
     * 检查悬浮窗权限
     */
    fun checkOverlayPermission(context: Context): Boolean {
        this.context = context
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(context)) {
                Toast.makeText(context, "请先开启悬浮窗权限", Toast.LENGTH_SHORT).show()
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                intent.data = Uri.parse("package:${context.packageName}")
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return false
            }
        }
        return true
    }

    /**
     * 显示顶部弹窗
     */
    fun show(context: Context, message: String) {
        if (!checkOverlayPermission(context)) return

        if (popupView != null) {
            updateMessage(message)
            return
        }

        this.context = context
        windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val inflater = LayoutInflater.from(context)
        popupView = inflater.inflate(R.layout.top_popup, null)

        val textView = popupView!!.findViewById<TextView>(R.id.popup_text)
        val closeBtn = popupView!!.findViewById<View>(R.id.popup_close)

        textView.text = message
        closeBtn.setOnClickListener {
            // 输出日志信息
            Log.d("【TopPopupWindow】=========================================", "点击了关闭按钮")
            hide()
        }

        val layoutParams = WindowManager.LayoutParams().apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            format = PixelFormat.TRANSLUCENT
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
            type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE
        }

        windowManager!!.addView(popupView, layoutParams)

        val anim = AnimationUtils.loadAnimation(context, R.anim.slide_in_top)
        popupView!!.startAnimation(anim)
    }

    /**
     * 隐藏弹窗
     */
    fun hide() {
        if (popupView != null && windowManager != null) {
            val anim = AnimationUtils.loadAnimation(context, R.anim.slide_out_top)
            anim.setAnimationListener(object : android.view.animation.Animation.AnimationListener {
                override fun onAnimationStart(animation: android.view.animation.Animation) {}

                override fun onAnimationEnd(animation: android.view.animation.Animation) {
                    if (popupView != null) {
                        windowManager?.removeView(popupView)
                        popupView = null
                    }
                }

                override fun onAnimationRepeat(animation: android.view.animation.Animation) {}
            })
            popupView!!.startAnimation(anim)
        }
    }

    /**
     * 更新文本
     */
    fun updateMessage(message: String) {
        popupView?.findViewById<TextView>(R.id.popup_text)?.text = message
    }
}
