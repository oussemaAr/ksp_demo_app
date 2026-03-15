package tn.studio.processor

import com.google.auto.service.AutoService
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider


@AutoService(SymbolProcessorProvider::class)
class ComposeActionsProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor {
        return ComposeActionsProcessor(
            codeGenerator = environment.codeGenerator,
            logger = environment.logger
        )
    }
}