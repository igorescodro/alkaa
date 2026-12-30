package com.escodro.resources

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * String resource paired with format arguments for presentation rendering.
 *
 * @property res compose string resource
 * @property args positional format arguments
 */
@Immutable
data class TextResource(
    val res: StringResource,
    val args: ImmutableList<Any> = persistentListOf(),
)

/**
 * Resolves a [TextResource] into a localized [String] using Compose resources.
 *
 * @return formatted localized string
 */
@Suppress("SpreadOperator")
@Composable
fun TextResource.asString(): String =
    stringResource(res, *args.toTypedArray())
