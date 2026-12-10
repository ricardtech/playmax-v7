package com.ricardtech.playmax

import com.studio.gpcpro.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildConfigFlavorTest {

    @Test
    fun versionIs709WithCode70009() {
        assertEquals("7.0.9", BuildConfig.VERSION_NAME)
        assertEquals(70009, BuildConfig.VERSION_CODE)
    }

    @Test
    fun flavorApplicationIdMatchesPlatformFlag() {
        if (BuildConfig.IS_TV) {
            assertEquals("com.ricardtech.playmaxtv", BuildConfig.APPLICATION_ID)
            assertEquals("Play Max - SmartTV", BuildConfig.APP_LABEL)
        } else {
            assertEquals("com.ricardtech.playmax", BuildConfig.APPLICATION_ID)
            assertEquals("Play Max", BuildConfig.APP_LABEL)
        }
        assertTrue(BuildConfig.APPLICATION_ID.startsWith("com.ricardtech.playmax"))
    }
}
