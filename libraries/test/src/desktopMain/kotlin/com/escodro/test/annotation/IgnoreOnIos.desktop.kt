package com.escodro.test.annotation

@Target(allowedTargets = [AnnotationTarget.FUNCTION, AnnotationTarget.CLASS])
actual annotation class IgnoreOnIos // Does nothing on Desktop
