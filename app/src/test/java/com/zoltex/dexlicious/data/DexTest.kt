package com.zoltex.dexlicious.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DexTest {
    @Test
    fun formatsWithThreeDigitsThenFour() {
        assertEquals("#001", Dex.format(1))
        assertEquals("#007", Dex.format(7))
        assertEquals("#049", Dex.format(49))
        assertEquals("#999", Dex.format(999))
        assertEquals("#1000", Dex.format(1000))
        assertEquals("#1234", Dex.format(1234))
    }

    @Test
    fun nextMilestoneFollowsLadder() {
        assertEquals(10, Dex.nextMilestone(0))
        assertEquals(10, Dex.nextMilestone(9))
        assertEquals(25, Dex.nextMilestone(10))
        assertEquals(50, Dex.nextMilestone(48))
        assertEquals(100, Dex.nextMilestone(50))
        assertEquals(150, Dex.nextMilestone(100))
        assertEquals(200, Dex.nextMilestone(150))
        assertEquals(300, Dex.nextMilestone(200))
        assertEquals(300, Dex.nextMilestone(299))
        assertEquals(1100, Dex.nextMilestone(1000))
    }

    @Test
    fun detectsMilestones() {
        listOf(10, 25, 50, 100, 150, 200, 300, 400, 1000).forEach { assertTrue("$it", Dex.isMilestone(it)) }
        listOf(0, 1, 11, 49, 75, 125, 250, 350).forEach { assertFalse("$it", Dex.isMilestone(it)) }
    }

    @Test
    fun allocationIncrementsCounter() {
        assertEquals(1 to 2, Dex.allocate(1))
        assertEquals(49 to 50, Dex.allocate(49))
    }

    @Test
    fun undoOfLastAllocationGivesNumberBack() {
        val (number, next) = Dex.allocate(49)
        assertEquals(49, Dex.release(next, number))
    }

    @Test
    fun numbersAreNeverReassignedAfterOlderRelease() {
        var next = 1
        val taken = mutableListOf<Int>()
        repeat(3) {
            val (number, updated) = Dex.allocate(next)
            taken += number
            next = updated
        }
        next = Dex.release(next, taken[0])
        assertEquals(4, next)
        val (fourth, _) = Dex.allocate(next)
        assertEquals(4, fourth)
    }

    @Test
    fun undoAfterNewerAllocationKeepsCounter() {
        val (first, afterFirst) = Dex.allocate(1)
        val (_, afterSecond) = Dex.allocate(afterFirst)
        assertEquals(3, Dex.release(afterSecond, first))
        val (third, _) = Dex.allocate(Dex.release(afterSecond, first))
        assertEquals(3, third)
    }
}
