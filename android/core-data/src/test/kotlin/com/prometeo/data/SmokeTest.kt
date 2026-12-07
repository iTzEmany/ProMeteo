package com.prometeo.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SmokeTest {
    @Test
    fun dependsOnDomain() = assertEquals("core-domain", dataDependsOn)
}
