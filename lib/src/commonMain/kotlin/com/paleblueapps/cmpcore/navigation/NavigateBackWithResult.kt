package com.paleblueapps.cmpcore.navigation

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.coroutineScope
import androidx.navigation.NavController
import kotlin.coroutines.resume
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json

private const val RESULT_KEY = "result"

/**
 * Sets a value as navigation result and navigates back in the navigation stack.
 * The value must be of a type that can be stored in [Bundle].
 * And the previous screen should retrieve this result using [navigateForResult].
 *
 * Example usage:
 * ```
 * navController.navigateBackWithResult("Selected item")
 * navController.navigateBackWithResult(selectedUser)
 * ```
 *
 * @param T The type of the result value
 * @param value The result value to be passed back. Must be a type that Bundle can store:
 *             - Primitives (Int, Long, Float, Double, Boolean)
 *             - String and CharSequence
 *             - Parcelable and Serializable objects
 *             - Arrays and ArrayLists of the above types
 * @throws IllegalArgumentException if the value type cannot be stored in a Bundle
 */
fun <T> NavController.navigateBackWithResult(value: T) {
    previousBackStackEntry?.savedStateHandle?.set(RESULT_KEY, value)
    navigateUp()
}

/**
 * Sets a serializable value as navigation result and navigates back in the navigation stack.
 * The value must be a type that can be serialized using kotlinx.serialization.
 * The previous screen should retrieve this result using [navigateForSerializableResult].
 *
 * Example usage:
 * ```
 * navController.navigateBackWithSerializableResult(mySerializableObject)
 * ```
 *
 * @param T The type of the serializable result value
 * @param value The result value to be passed back. Must be a serializable type.
 */
inline fun <reified T> NavController.navigateBackWithSerializableResult(value: T) {
    navigateBackWithResult(value = Json.encodeToString(value))
}

/**
 * Navigates to a specified route and waits for a result from the next screen.
 * And on the next screen, the result should be set using [navigateBackWithResult].
 *
 * Example usage:
 * ```
 * {
 *      val result: String = navController.navigateForResult("NextScreen")
 * }
 * ```
 *
 * @param T The expected type of the result
 * @param route The route to navigate to. This can be a string or any other type that is supported by the navigation system.
 * @return The result value of type T
 * @throws ClassCastException if the stored result cannot be cast to type T
 */
suspend fun <T> NavController.navigateForResult(route: Any): T? =
    suspendCancellableCoroutine { continuation ->
        val currentNavEntry = currentBackStackEntry
            ?: throw IllegalStateException("No current back stack entry found")

        // Drop any result left over from an earlier navigation, so it is not
        // handed back as this navigation's result.
        currentNavEntry.savedStateHandle.remove<T>(RESULT_KEY)

        // navigate(Any) is the type-safe overload: for a String it looks for a destination
        // named "kotlin.String".
        if (route is String) navigate(route) else navigate(route)

        val lifecycleObserver = object : LifecycleEventObserver {
            override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
                // A new observer is replayed ON_START while a dialog is open above the caller,
                // so also check that the caller is back on top.
                if ((event == Lifecycle.Event.ON_START || event == Lifecycle.Event.ON_RESUME) &&
                    currentBackStackEntry == currentNavEntry
                ) {
                    continuation.resume(value = currentNavEntry.savedStateHandle[RESULT_KEY])
                    currentNavEntry.savedStateHandle.remove<T>(RESULT_KEY)
                    currentNavEntry.lifecycle.removeObserver(this)
                }
            }
        }

        currentNavEntry.lifecycle.addObserver(lifecycleObserver)

        continuation.invokeOnCancellation {
            // Runs on whichever thread cancelled us (e.g. the withTimeout timer thread), but
            // removeObserver must be called on the main thread.
            currentNavEntry.lifecycle.coroutineScope.launch {
                runCatching { currentNavEntry.savedStateHandle.remove<T>(RESULT_KEY) }
                currentNavEntry.lifecycle.removeObserver(lifecycleObserver)
            }
        }
    }

/**
 * Navigates to a specified route and waits for a result from the next screen.
 * The result is expected to be a serializable object, which will be decoded using kotlinx.serialization.
 *
 * Example usage:
 * ```
 *
 * val result: MySerializableType = navController.navigateForSerializableResult<MySerializableType>("NextScreen")
 *
 * ```
 *
 * @param T The expected type of the result, which must be serializable
 * @param route The route to navigate to. This can be a string or any other type that is supported by the navigation system.
 * @return The result value of type T
 */
suspend inline fun <reified T> NavController.navigateForSerializableResult(route: Any): T? {
    val result: String = navigateForResult(route) ?: return null
    return Json.decodeFromString(result)
}