package com.escodro.designsystem.kuvio.components.navigation

enum class KuvioNavigationLayout {
    BottomBar,
    Rail,
    Sidebar,
    ;

    val isSideNavigation: Boolean
        get() = this != BottomBar
}
