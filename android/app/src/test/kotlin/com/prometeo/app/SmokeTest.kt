package com.prometeo.app

import org.junit.Assert.assertEquals
import org.junit.Test

class SmokeTest {
    @Test
    fun activityName() = assertEquals("com.prometeo.app.MainActivity", MainActivity::class.java.name)
}
