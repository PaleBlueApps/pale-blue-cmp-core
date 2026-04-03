# Pale Blue CMP Core

A Kotlin Multiplatform (KMP) library for common androidx extensions, including Navigation and MVI utilities.

[![Maven Central](https://img.shields.io/maven-central/v/com.paleblueapps/cmpcore.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.paleblueapps/cmpcore)

## Features

-   **Navigation Extensions:** Type-safe and suspendable navigation with results for `NavController`. Supports primitives and serializable objects.
-   **MVI:** A lightweight `MviViewHolder` interface to standardize state management in Compose Multiplatform or Android apps.

## Getting Started

Add the library dependency to your `build.gradle.kts` file.
```kotlin
dependencies {
    implementation("com.paleblueapps:cmpcore:[latest-version]")
}
```

### Navigation with Results
This extension allows you to navigate to a screen and wait for a result asynchronously.

#### Simple result
```kotlin
// Screen A: Navigate and wait for result
val result: String? = navController.navigateForResult("NextScreen")

// Screen B: Navigate back with result
navController.navigateBackWithResult("Success")
```

#### Serializable result
```kotlin
@Serializable
data class User(val id: String, val name: String)

// Screen A: Navigate and wait for serializable result
val user: User? = navController.navigateForSerializableResult<User>("UserSelectionScreen")

// Screen B: Navigate back with serializable result
navController.navigateBackWithSerializableResult(User("1", "John Doe"))
```

### MVI (Model-View-Intent)
Standardize your ViewModels or ViewHolders using the `MviViewHolder` interface.

```kotlin
data class MyState(val isLoading: Boolean = false)
sealed class MyAction { object Refresh : MyAction() }

class MyViewModel : ViewModel(), MviViewHolder<MyState, MyAction> {
    private val _model = MutableStateFlow(MyState())
    override val model: StateFlow<MyState> = _model.asStateFlow()

    override fun onAction(action: MyAction) {
        when (action) {
            MyAction.Refresh -> { /* handle refresh */ }
        }
    }
}
```
