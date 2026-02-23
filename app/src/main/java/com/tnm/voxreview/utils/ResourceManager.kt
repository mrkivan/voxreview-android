package com.tnm.voxreview.utils

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResourceManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    fun getString(resId: Int): String {
        return context.getString(resId)
    }
}