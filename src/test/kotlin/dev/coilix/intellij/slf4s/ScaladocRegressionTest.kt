package dev.coilix.intellij.slf4s

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ScaladocRegressionTest {
    private val code = """
        /**
         * HOCON substitutions such as `${'$'}{other.key}` are resolved. Never `def log` here.
         */
        @Slf4s
        final class Loader(base: String)
            extends EnvironmentLoader {
          private def parsed(r: String) = { log.info(s"Loading ${'$'}r") }
        }
    """.trimIndent()

    @Test
    fun `detects annotation after scaladoc containing a brace`() {
        assertTrue(AnnotationDetector().hasSlf4sAnnotation(code, "import dev.coilix.annotation.Slf4s\n$code"))
    }

    @Test
    fun `ignores log member mentioned only in scaladoc`() {
        assertFalse(ConflictGuard().hasRealLogMember(code))
    }

    @Test
    fun `detects scala3 alias from any package`() {
        val file = "import dev.coilix.annotation.Slf4s as Logging\n@Logging\nclass Demo {\n}"
        assertTrue(AnnotationDetector().hasSlf4sAnnotation(file, file))
    }
}
