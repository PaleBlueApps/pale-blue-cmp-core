package com.paleblueapps.androidext.mvi

import kotlinx.coroutines.flow.StateFlow

interface MviViewHolder<State, Action> {
    val model: StateFlow<State>
    fun onAction(action: Action)
}