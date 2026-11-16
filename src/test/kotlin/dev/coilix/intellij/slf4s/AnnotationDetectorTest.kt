package dev.coilix.intellij.slf4s

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AnnotationDetectorTest {
    private val detector = AnnotationDetector()

    @Test
    fun `detects short annotation name`() {
        val code = """
            @Slf4s
            class Demo {
              def x = 1
            }
        """.trimIndent()

        assertTrue(detector.hasSlf4sAnnotation(code, code))
    }

    @Test
    fun `detects fully qualified annotation name`() {
        val code = """
            @org.scaling.Slf4s
            class Demo {
              def x = 1
            }
        """.trimIndent()

        assertTrue(detector.hasSlf4sAnnotation(code, code))
    }

    @Test
    fun `detects scala3 import alias`() {
        val file = """
            import org.scaling.Slf4s as Logging

            @Logging
            class Demo {
              def x = 1
            }
        """.trimIndent()

        assertTrue(detector.hasSlf4sAnnotation(file, file))
    }

    @Test
    fun `returns false when annotation is missing`() {
        val code = """
            class Demo {
              def x = 1
            }
        """.trimIndent()

        assertFalse(detector.hasSlf4sAnnotation(code, code))
    }
}

