package com.escodro.parcelable

/**
 * Annotation to be used in the common code to ignore a property from the Parcelable generation.
 */
@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.SOURCE)
expect annotation class CommonIgnoredOnParcel()
