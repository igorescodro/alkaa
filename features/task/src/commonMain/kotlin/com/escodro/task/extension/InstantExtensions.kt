package com.escodro.task.extension

import kotlin.time.Instant

/**
 * Formats the [Instant] to a user-friendly string.
 */
expect fun Instant.format(): String
