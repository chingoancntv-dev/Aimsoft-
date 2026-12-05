package com.vanta.aimsoft

import android.content.Context

object Prefs {
    private const val KEY_BOOST = "boost"
    private const val KEY_CHEST = "chest_ratio"
    private const val KEY_HEAD = "head_ratio"

    fun boost(ctx: Context): Float =
        ctx.getSharedPreferences("aimsoft", Context.MODE_PRIVATE)
            .getFloat(KEY_BOOST, 0.55f)

    fun setBoost(ctx: Context, v: Float) {
        ctx.getSharedPreferences("aimsoft", Context.MODE_PRIVATE)
            .edit().putFloat(KEY_BOOST, v).apply()
    }

    fun chestRatio(ctx: Context): Float =
        ctx.getSharedPreferences("aimsoft", Context.MODE_PRIVATE)
            .getFloat(KEY_CHEST, 0.42f)

    fun headRatio(ctx: Context): Float =
        ctx.getSharedPreferences("aimsoft", Context.MODE_PRIVATE)
            .getFloat(KEY_HEAD, 0.30f)
}
