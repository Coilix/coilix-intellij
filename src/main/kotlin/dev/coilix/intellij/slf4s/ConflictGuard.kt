package dev.coilix.intellij.slf4s

import org.jetbrains.plugins.scala.lang.psi.api.toplevel.typedef.ScTypeDefinition

class ConflictGuard {
    private val logMemberRegex = Regex("""\b(?:lazy\s+val|val|var|def)\s+log\b""")

    fun hasRealLogMember(typeDefinition: ScTypeDefinition): Boolean {
        return hasRealLogMember(typeDefinition.text.orEmpty())
    }

    fun hasRealLogMember(typeDefinitionText: String): Boolean {
        return logMemberRegex.containsMatchIn(ScalaSourceText.withoutComments(typeDefinitionText))
    }
}

