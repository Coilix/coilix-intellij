package dev.coilix.intellij.slf4s

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ConflictGuardTest {
    private val guard = ConflictGuard()

    @Test
    fun `returns true when val log exists`() {
        val code = """
            @Slf4s
            class Demo {
              val log = "mine"
            }
        """.trimIndent()

        assertTrue(guard.hasRealLogMember(code))
    }

    @Test
    fun `returns true when def log exists`() {
        val code = """
            @Slf4s
            class Demo {
              def log = logger
            }
        """.trimIndent()

        assertTrue(guard.hasRealLogMember(code))
    }

    @Test
    fun `returns false when log member does not exist`() {
        val code = """
            @Slf4s
            class Demo {
              def x = 1
            }
        """.trimIndent()

        assertFalse(guard.hasRealLogMember(code))
    }

    @Test
    fun `finds an own logF and does not take logF for log`() {
        val withLogF = """
            @Slf4s
            class Demo {
              val logF = 1
            }
        """.trimIndent()
        val withLog = """
            @Slf4s
            class Demo {
              def log = logger
            }
        """.trimIndent()

        assertTrue(guard.hasRealLogFMember(withLogF))
        assertFalse(guard.hasRealLogMember(withLogF))
        assertFalse(guard.hasRealLogFMember(withLog))
    }

    @Test
    fun `ignores logF in comments`() {
        val code = """
            @Slf4s
            class Demo {
              // val logF = 1
              def x = 1
            }
        """.trimIndent()

        assertFalse(guard.hasRealLogFMember(code))
    }
}
