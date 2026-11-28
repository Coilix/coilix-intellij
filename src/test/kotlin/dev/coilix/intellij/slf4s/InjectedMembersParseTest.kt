package dev.coilix.intellij.slf4s

import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.jetbrains.plugins.scala.lang.psi.api.toplevel.typedef.ScTypeDefinition
import org.jetbrains.plugins.scala.lang.psi.impl.ScalaPsiElementFactory

/**
 * The Scala plugin builds every injected member with `createMethodWithContext` and drops all members of an injector
 * when one of them fails to parse, so a declaration without a body hides both `log` and `logF` in the editor.
 */
class InjectedMembersParseTest : BasePlatformTestCase() {

    fun testInjectedMembersParseAsMethodsOfTheAnnotatedClass() {
        val file = myFixture.configureByText(
            "Demo.scala",
            """
            import dev.coilix.annotation.Slf4s

            @Slf4s
            final class Demo(threads: Int) {
              def run(): Unit = ()
            }
            """.trimIndent(),
        )
        val demo = PsiTreeUtil.findChildOfType(file, ScTypeDefinition::class.java)!!
        val members = listOf(
            Slf4sSyntheticMembersInjector.logMember("_root_.org.slf4j.Logger"),
            Slf4sSyntheticMembersInjector.logFMember(),
        )

        members.forEach { text ->
            val method = ScalaPsiElementFactory.createMethodWithContext(text, demo, demo.extendsBlock())
            assertEquals(text.substringAfter("def ").substringBefore(":"), method.name)
        }
    }
}
