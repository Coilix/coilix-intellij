package dev.coilix.intellij.slf4s

import com.intellij.psi.JavaPsiFacade
import com.intellij.psi.PsiElement

class LoggerTypeResolver {
    companion object {
        const val LOGGER_FQN: String = "org.slf4j.Logger"
        private const val LOGGER_TYPE: String = "_root_.$LOGGER_FQN"
        private const val FALLBACK_TYPE: String = "AnyRef"
    }

    fun resolveLoggerTypeOrFallback(context: PsiElement): String {
        val loggerClass = JavaPsiFacade.getInstance(context.project)
            .findClass(LOGGER_FQN, context.resolveScope)

        return if (loggerClass != null) LOGGER_TYPE else FALLBACK_TYPE
    }
}

