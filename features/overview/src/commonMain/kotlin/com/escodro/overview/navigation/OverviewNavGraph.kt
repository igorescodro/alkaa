package com.escodro.overview.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.ui.NavDisplay
import com.escodro.designsystem.animation.FadeInTransition
import com.escodro.designsystem.animation.FadeOutTransition
import com.escodro.navigationapi.controller.NavEventController
import com.escodro.navigationapi.destination.CategoryDestination
import com.escodro.navigationapi.destination.Destination
import com.escodro.navigationapi.destination.HomeDestination
import com.escodro.navigationapi.event.CategoryEvent
import com.escodro.navigationapi.event.HomeEvent
import com.escodro.navigationapi.event.TaskEvent
import com.escodro.navigationapi.provider.NavGraph
import com.escodro.overview.presentation.OverviewSection

internal class OverviewNavGraph : NavGraph {

    override val navGraph:
        EntryProviderScope<Destination>.(NavEventController) -> Unit = { navEventController ->
            entry<HomeDestination.Overview>(
                metadata = NavDisplay.transitionSpec { FadeInTransition } +
                    NavDisplay.popTransitionSpec { FadeOutTransition } +
                    NavDisplay.predictivePopTransitionSpec { FadeOutTransition },
            ) {
                OverviewSection(
                    onTaskClick = { taskId ->
                        navEventController.sendEvent(TaskEvent.OnTaskClick(id = taskId))
                    },
                    onCategoryClick = { categoryId ->
                        navEventController.sendEvent(
                            CategoryEvent.OnCategoryClick(
                                source = CategoryDestination.CategoryDetail.Source.Overview,
                                categoryId = categoryId,
                            ),
                        )
                    },
                    onAllCategoriesClick = {
                        navEventController.sendEvent(
                            HomeEvent.OnTabClick(HomeDestination.CategoryList),
                        )
                    },
                )
            }
        }
}
