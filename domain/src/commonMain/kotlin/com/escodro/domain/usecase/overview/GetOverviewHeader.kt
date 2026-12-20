package com.escodro.domain.usecase.overview

import com.escodro.domain.model.OverviewHeader
import kotlinx.coroutines.flow.Flow

/**
 * Use case to get the overview header information.
 */
interface GetOverviewHeader {

    /**
     * Gets the overview header information.
     *
     * @return a [Flow] emitting the [OverviewHeader]
     */
    operator fun invoke(): Flow<OverviewHeader>
}
