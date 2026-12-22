package com.escodro.designsystem.kuvio.layout

/**
 * Window size buckets used to adapt Kuvio layouts across screens and navigation chrome.
 */
enum class KuvioWindowSize {
    Compact,
    Medium,
    Expanded,
    ;

    /**
     * Whether the layout uses the compact bucket (bottom bar / single-pane content).
     */
    val isCompact: Boolean
        get() = this == Compact

    val isMedium: Boolean
        get() = this == Medium

    /**
     * Whether the navigation chrome renders on the side (rail or sidebar).
     */
    val isSideNavigation: Boolean
        get() = this != Compact
}
