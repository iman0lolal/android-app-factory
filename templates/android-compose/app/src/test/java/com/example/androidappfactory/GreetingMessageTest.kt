package com.example.androidappfactory

import org.junit.Assert.assertEquals
import org.junit.Test

class GreetingMessageTest {
    @Test
    fun includesTheRoleInTheGreeting() {
        assertEquals("Hola, Researcher.", greetingMessage("Researcher"))
    }
}
