package com.example.clutterx.navigation

import com.example.clutterx.domain.model.MediaCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationRoutesTest {
    @Test
    fun categoryDetailsBuildsAndParsesTypedRouteArguments() {
        MediaCategory.entries.forEach { category ->
            val route = ClutterXDestination.CategoryDetails.createRoute(category)
            assertTrue(route.startsWith("category_details/"))
            val parsed = ClutterXDestination.CategoryDetails.parseCategory(category.name)
            assertEquals(category, parsed)
        }
        assertNull(ClutterXDestination.CategoryDetails.parseCategory("UNKNOWN"))
        assertNull(ClutterXDestination.CategoryDetails.parseCategory(null))
    }

    @Test
    fun bottomBarShowsOnlyOnMainDestinations() {
        assertTrue(TopLevelDestination.isTopLevel(ClutterXDestination.Home.route))
        assertTrue(TopLevelDestination.isTopLevel(ClutterXDestination.ScanResults.route))
        assertTrue(TopLevelDestination.isTopLevel(ClutterXDestination.Settings.route))

        assertFalse(TopLevelDestination.isTopLevel(ClutterXDestination.Onboarding.route))
        assertFalse(TopLevelDestination.isTopLevel(ClutterXDestination.CategoryDetails.route))
        assertFalse(TopLevelDestination.isTopLevel(ClutterXDestination.DuplicateReview.route))
        assertFalse(TopLevelDestination.isTopLevel(ClutterXDestination.LargeVideos.route))
        assertFalse(TopLevelDestination.isTopLevel(ClutterXDestination.CleanupReview.route))
        assertFalse(TopLevelDestination.isTopLevel(ClutterXDestination.AboutPrivacy.route))
    }
}
