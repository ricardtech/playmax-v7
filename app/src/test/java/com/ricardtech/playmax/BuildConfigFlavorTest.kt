package com.ricardtech.playmax

import com.studio.gpcpro.BuildConfig
import com.studio.gpcpro.iptv.api.ApiClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildConfigFlavorTest {

    @Test
    fun versionFollowsSemanticFormat() {
        assertTrue(BuildConfig.VERSION_NAME.matches(Regex("\\d+\\.\\d+\\.\\d+")))
        assertTrue(BuildConfig.VERSION_CODE >= 70202)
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

    @Test
    fun userAgentPrefixMatchesPlatformFlag() {
        val expected = if (BuildConfig.IS_TV) "PlayMax-SmartTV" else "PlayMax-Mobile"
        assertEquals(expected, ApiClient.USER_AGENT)
    }
}
