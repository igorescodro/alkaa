package com.escodro.task.presentation.detail.main

import com.escodro.parcelable.CommonParcelable
import com.escodro.parcelable.CommonParcelize
import kotlin.jvm.JvmInline

@Suppress("ModifierOrder")
@JvmInline
@CommonParcelize
internal value class CategoryId(val value: Long?) : CommonParcelable
