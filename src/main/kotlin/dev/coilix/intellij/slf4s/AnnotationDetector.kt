package dev.coilix.intellij.slf4s

import org.jetbrains.plugins.scala.lang.psi.api.toplevel.typedef.ScTypeDefinition

class AnnotationDetector {
    private val annotationName = "Slf4s"
    private val headerAnnotationRegex = Regex("""@\s*([A-Za-z_][\w.]*)""")
    private val scala3AliasRegex = Regex("""import\s+[\w.]*\bSlf4s\s+as\s+([A-Za-z_]\w*)""")
    private val scala2AliasRegex = Regex("""import\s+[\w.]+\.\{[^}]*\bSlf4s\s*=>\s*([A-Za-z_]\w*)[^}]*}""")

    fun hasSlf4sAnnotation(typeDefinition: ScTypeDefinition): Boolean {
        val sourceText = typeDefinition.text ?: return false
        val fileText = typeDefinition.containingFile?.text.orEmpty()
        return hasSlf4sAnnotation(sourceText, fileText)
    }

    fun hasSlf4sAnnotation(typeDefinitionText: String, fileText: String = typeDefinitionText): Boolean {
        val header = ScalaSourceText.withoutComments(typeDefinitionText).substringBefore("{")
        val aliases = collectAliases(ScalaSourceText.withoutComments(fileText))

        return headerAnnotationRegex
            .findAll(header)
            .map { it.groupValues[1] }
            .any { name ->
                name == annotationName || name.endsWith(".$annotationName") || aliases.contains(name)
            }
    }

    private fun collectAliases(fileText: String): Set<String> {
        val scala3 = scala3AliasRegex.findAll(fileText).map { it.groupValues[1] }
        val scala2 = scala2AliasRegex.findAll(fileText).map { it.groupValues[1] }
        return (scala3 + scala2).toSet()
    }
}
