package com.tabotabo.ui.layout

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class DimensionsTest {

    @Test
    fun compactUsesTheBaseSpacingScale() {
        assertEquals(Spacing(4.dp, 8.dp, 12.dp, 16.dp, 24.dp), TabotaboDimensions.default(SizeClass.Compact).spacing)
    }

    @Test
    fun expandedUsesTheLargerSpacingScale() {
        assertEquals(Spacing(6.dp, 12.dp, 16.dp, 24.dp, 36.dp), TabotaboDimensions.default(SizeClass.Expanded).spacing)
    }

    @Test
    fun buttonsAreRounderThanCards() {
        val dimensions = TabotaboDimensions()
        assertEquals(32.dp, dimensions.buttonCorner)
        assertEquals(16.dp, dimensions.cardCorner)
    }

    @Test
    fun expandedKeepsStrokeAndShapeTokens() {
        val compact = TabotaboDimensions.default(SizeClass.Compact)
        val expanded = TabotaboDimensions.default(SizeClass.Expanded)
        assertEquals(compact.buttonCorner, expanded.buttonCorner)
        assertEquals(compact.cardCorner, expanded.cardCorner)
        assertEquals(compact.outlineWidth, expanded.outlineWidth)
    }

    @Test
    fun sizeClassSwitchesAt600dp() {
        assertEquals(SizeClass.Compact, sizeClassOf(599.dp))
        assertEquals(SizeClass.Expanded, sizeClassOf(600.dp))
    }

    @Test
    fun marginsAreAFractionOfTheShorterSideOnTheScale() {
        val dimensions = TabotaboDimensions()
        assertEquals(32.dp, dimensions.horizontalMargin(390.dp, isLandscape = false)) // 8% is 31.2
        assertEquals(60.dp, dimensions.horizontalMargin(400.dp, isLandscape = true)) // 14% is 56
    }

    @Test
    fun webPaddingIsClampedAndOnTheScale() {
        assertEquals(16.dp, webHorizontalPadding(200.dp))
        assertEquals(36.dp, webHorizontalPadding(600.dp))
        assertEquals(64.dp, webHorizontalPadding(3000.dp))
    }
}

class CardListTest {

    @Test
    fun gridFitsAsManyMinimumCellsAsPossible() {
        assertEquals(3, gridColumnCount(width = 900.dp, minCellWidth = 280.dp, gap = 12.dp))
        assertEquals(2, gridColumnCount(width = 600.dp, minCellWidth = 280.dp, gap = 12.dp))
    }

    @Test
    fun gridAccountsForGaps() {
        // Two 280dp cells need 572dp with a 12dp gap.
        assertEquals(1, gridColumnCount(width = 571.dp, minCellWidth = 280.dp, gap = 12.dp))
        assertEquals(2, gridColumnCount(width = 572.dp, minCellWidth = 280.dp, gap = 12.dp))
    }

    @Test
    fun gridAlwaysHasAColumn() {
        assertEquals(1, gridColumnCount(width = 100.dp, minCellWidth = 280.dp, gap = 12.dp))
        assertEquals(1, gridColumnCount(width = 900.dp, minCellWidth = 0.dp, gap = 12.dp))
    }
}
