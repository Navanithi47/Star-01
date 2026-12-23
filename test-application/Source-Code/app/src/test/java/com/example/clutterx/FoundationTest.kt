package com.example.clutterx

import com.example.clutterx.navigation.ClutterXDestination
import com.example.clutterx.util.DefaultDispatcherProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class FoundationTest {
    @Test
    fun homeDestinationHasExpectedRoute() {
        assertEquals("home", ClutterXDestination.Home.route)
    }

    @Test
    fun defaultDispatcherProviderExposesDispatchers() {
        val provider = DefaultDispatcherProvider()
        assertNotNull(provider.io)
        assertNotNull(provider.default)
        assertNotNull(provider.main)
    }
}
