package com.escodro.test.annotation

/**
 * Annotation to ignore tests on the iOS platform.
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
expect annotation class IgnoreOnIos()
