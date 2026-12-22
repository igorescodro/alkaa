package com.escodro.overview.fake

import com.escodro.domain.model.GreetingPeriod
import com.escodro.domain.model.OverviewHeader
import com.escodro.domain.usecase.overview.GetOverviewHeader
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.LocalDate

internal class GetOverviewHeaderFake : GetOverviewHeader {

    private val state = MutableStateFlow(DefaultHeader)

    var isErrorThrown: Boolean = false

    fun setHeader(header: OverviewHeader) {
        state.value = header
    }

    fun clean() {
        state.value = DefaultHeader
        isErrorThrown = false
    }

    @Suppress("TooGenericExceptionThrown")
    override fun invoke(): Flow<OverviewHeader> = flow {
        if (isErrorThrown) {
            throw Exception()
        } else {
            emitAll(state)
        }
    }

    private companion object {
        private val DefaultHeader = OverviewHeader(
            date = LocalDate(year = 2025, month = 1, day = 15),
            greetingPeriod = GreetingPeriod.Morning,
            dueTodayCount = 0,
            doneTodayCount = 0,
        )
    }
}
