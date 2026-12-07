package com.prometeo.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SmokeTest {
    @Test
    fun moduleName() = assertEquals("core-domain", DOMAIN_NAME)
}
