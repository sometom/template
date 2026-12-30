package com.example

import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun counterState_incrementsDecrementsAndClampsAtZero() {
    val state = CounterState()
    assertEquals(0, state.count)

    assertEquals(1, state.increment())
    assertEquals(2, state.increment())
    assertEquals(1, state.decrement())
    assertEquals(0, state.decrement())
    assertEquals(0, state.decrement())

    state.increment()
    state.increment()
    assertEquals(0, state.reset())
  }

  @Test
  fun formatVersionName_fallsBackToBuildNumber() {
    assertEquals("v12", formatVersionName("v12", 12L))
    assertEquals("v7", formatVersionName("", 7L))
    assertEquals("v3", formatVersionName(null, 3L))
  }
}
