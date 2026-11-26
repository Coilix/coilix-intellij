package dev.coilix.intellij.slf4s

import org.jetbrains.plugins.scala.lang.psi.api.toplevel.typedef.ScTypeDefinition

class ConflictGuard {
    private val logMemberRegex = Regex("""\b(?:lazy\s+val|val|var|def)\s+log\b""")
    private val logFMemberRegex = Regex("""\b(?:lazy\s+val|val|var|def)\s+logF\b""")

    fun hasRealLogMember(typeDefinition: ScTypeDefinition): Boolean {
        return hasRealLogMember(typeDefinition.text.orEmpty())
    }

    fun hasRealLogMember(typeDefinitionText: String): Boolean {
        return logMemberRegex.containsMatchIn(ScalaSourceText.withoutComments(typeDefinitionText))
    }

    /** Whether the definition declares its own `logF`, which the compiler plugin then keeps. */
    fun hasRealLogFMember(typeDefinition: ScTypeDefinition): Boolean {
        return hasRealLogFMember(typeDefinition.text.orEmpty())
    }

    fun hasRealLogFMember(typeDefinitionText: String): Boolean {
        return logFMemberRegex.containsMatchIn(ScalaSourceText.withoutComments(typeDefinitionText))
    }
}

