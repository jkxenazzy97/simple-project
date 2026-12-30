package com.example.bridge

import org.junit.Assert.*
import org.junit.Test

class ExternalLaunchSelectionTest {
    @Test fun packageVariantsCanBeExplicitlySelected() {
        assertTrue(ExternalLaunchPolicy.eligibleActivity("com.simp", "game.variant", "GameLauncher", true, true, true, false))
        assertTrue(ExternalLaunchPolicy.matchesSelection("game.variant", "GameLauncher", "game.variant", "GameLauncher"))
        assertFalse(ExternalLaunchPolicy.matchesSelection("game.variant", "GameLauncher", "other.app", "GameLauncher"))
        assertFalse(ExternalLaunchPolicy.matchesSelection("game.variant", "GameLauncher", "game.variant", "PrivateActivity"))
    }
    @Test fun onlyPublicEnabledActivitiesAreEligible() {
        assertFalse(ExternalLaunchPolicy.eligibleActivity("com.simp", "com.simp", "Launcher", true, true, true, false))
        assertFalse(ExternalLaunchPolicy.eligibleActivity("com.simp", "game.variant", "Launcher", false, true, true, false))
        assertFalse(ExternalLaunchPolicy.eligibleActivity("com.simp", "game.variant", "Launcher", true, false, true, false))
        assertFalse(ExternalLaunchPolicy.eligibleActivity("com.simp", "game.variant", "Launcher", true, true, false, false))
        assertFalse(ExternalLaunchPolicy.eligibleActivity("com.simp", "game.variant", "Launcher", true, true, true, true))
        assertFalse(ExternalLaunchPolicy.eligibleActivity("com.simp", "", "Launcher", true, true, true, false))
    }
    @Test fun baselineOnlyIndicatesMetadataNotLaunchPermission() {
        assertTrue(ExternalLaunchPolicy.supportedVersion("1.61.1"))
        assertFalse(ExternalLaunchPolicy.supportedVersion(null))
        assertFalse(ExternalLaunchPolicy.supportedVersion("1.6.1-custom"))
        assertFalse(ExternalLaunchPolicy.preferred("game.variant", "1.61.1"))
        assertTrue(ExternalLaunchPolicy.preferred("com.thegwchr.fuzzy", "1.61.1"))
    }
}
