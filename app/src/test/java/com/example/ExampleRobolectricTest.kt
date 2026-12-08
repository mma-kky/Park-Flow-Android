package com.example

import com.example.model.MALL_NAME
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleBrandTest {

  @Test
  fun parkFlowBrandNameIsStable() {
    assertEquals("Park Flow", MALL_NAME)
  }
}
