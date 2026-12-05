package com.escodro.test.annotation

@Target(allowedTargets = [AnnotationTarget.FUNCTION, AnnotationTarget.CLASS])
actual annotation class IgnoreOnAndroid actual constructor() // Does nothing on iOS
