package com.paleblueapps.cmpcore.mvi

import kotlinx.coroutines.flow.StateFlow

interface MviViewModel<State, Action> {
    val state: StateFlow<State>
    fun onAction(action: Action)
}