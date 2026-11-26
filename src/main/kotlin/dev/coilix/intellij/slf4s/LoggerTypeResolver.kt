package dev.coilix.intellij.slf4s

import com.intellij.psi.JavaPsiFacade
import com.intellij.psi.PsiElement

class LoggerTypeResolver {
    companion object {
        const val LOGGER_FQN: String = "org.slf4j.Logger"
        private const val LOGGER_TYPE: String = "_root_.$LOGGER_FQN"
        private const val FALLBACK_TYPE: String = "AnyRef"
        const val EFFECTFUL_LOGGER_FQN: String = "dev.coilix.common.logging.IOLogger"
        const val EFFECTFUL_LOGGER_TYPE: String = "_root_.$EFFECTFUL_LOGGER_FQN"
    }

    /** Whether `IOLogger` of Coilix is visible from [context], which is when the compiler plugin adds `logF`. */
    fun hasEffectfulLogger(context: PsiElement): Boolean =
        JavaPsiFacade.getInstance(context.project).findClass(EFFECTFUL_LOGGER_FQN, context.resolveScope) != null

    fun resolveLoggerTypeOrFallback(context: PsiElement): String {
        val loggerClass = JavaPsiFacade.getInstance(context.project)
            .findClass(LOGGER_FQN, context.resolveScope)

        return if (loggerClass != null) LOGGER_TYPE else FALLBACK_TYPE
    }
}

