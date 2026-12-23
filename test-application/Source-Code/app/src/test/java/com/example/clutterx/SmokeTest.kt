package com.example.clutterx

import org.junit.Assert.assertEquals
import org.junit.Test

class SmokeTest {
    @Test
    fun appPackageMatchesConfiguredNamespace() {
        assertEquals("com.example.clutterx", SmokeTest::class.java.`package`?.name)
    }
}
