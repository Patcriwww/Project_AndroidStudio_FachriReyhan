package com.example.a0112523013_fachrireyhan_p1.navigation

import kotlinx.serialization.Serializable

/** AuthGraph routes (SignedOut) */
sealed interface AuthRoute {
    @Serializable
    data object AuthScreen : AuthRoute
}

/** MainGraph routes (SignedIn - Protected) */
sealed interface MainRoute {
    @Serializable
    data object StudentListRoute : MainRoute
    @Serializable
    data class StudentDetailRoute(val studentId: Int) : MainRoute
    @Serializable
    data class StudentFormRoute(val studentId: Int = 0) : MainRoute
    @Serializable
    data object StudentSettingsRoute : MainRoute
    @Serializable
    data object RemoteUserListRoute : MainRoute
    @Serializable
    data class RemoteUserDetailRoute(val userId: Int) : MainRoute
}

/** Root route untuk AuthGate switching */
sealed interface RootRoute {
    @Serializable
    data object AuthGraph : RootRoute
    @Serializable
    data object MainGraph : RootRoute
}