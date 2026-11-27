package com.abby.app.domain.repository

import kotlinx.coroutines.flow.Flow

/** Whether the user has been through the welcome flow on this device. */
interface OnboardingRepository {
    val isComplete: Flow<Boolean>
    suspend fun setComplete(complete: Boolean)
}
