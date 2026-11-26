package dev.coilix.intellij.slf4s

import org.jetbrains.plugins.scala.lang.psi.api.toplevel.typedef.ScTypeDefinition
import org.jetbrains.plugins.scala.lang.psi.impl.toplevel.typedef.SyntheticMembersInjector
import scala.jdk.javaapi.CollectionConverters

class Slf4sSyntheticMembersInjector(
    private val annotationDetector: AnnotationDetector = AnnotationDetector(),
    private val conflictGuard: ConflictGuard = ConflictGuard(),
    private val loggerTypeResolver: LoggerTypeResolver = LoggerTypeResolver(),
) : SyntheticMembersInjector() {

    override fun injectFunctions(source: ScTypeDefinition) = when {
        !annotationDetector.hasSlf4sAnnotation(source) -> emptySeq()
        conflictGuard.hasRealLogMember(source) -> emptySeq()
        else -> {
            val loggerType = loggerTypeResolver.resolveLoggerTypeOrFallback(source)
            toSeq(listOf("def log: $loggerType") + effectfulLogger(source))
        }
    }

    private fun effectfulLogger(source: ScTypeDefinition): List<String> =
        if (!conflictGuard.hasRealLogFMember(source) && loggerTypeResolver.hasEffectfulLogger(source)) {
            listOf("def logF: ${LoggerTypeResolver.EFFECTFUL_LOGGER_TYPE}")
        } else {
            emptyList()
        }

    private fun emptySeq() = toSeq(emptyList())

    private fun toSeq(values: List<String>) = CollectionConverters.asScala(values).toSeq()
}

