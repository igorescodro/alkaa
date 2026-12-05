package com.escodro.test.annotation

/**
 * Annotation to ignore tests on Desktop platforms.
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
expect annotation class IgnoreOnDesktop()
