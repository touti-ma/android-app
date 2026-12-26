package com.android.touti

import kotlin.test.Test
import kotlin.test.assertEquals

class PointTest {

  @Test
  fun checkSimpleDistance() {
    val p1 = Point(2.5, 4.0)
    val p2 = Point(5.5, 8.0)
    assertEquals(5.0, p1.distanceTo(p2), 0.01)
  }
}
