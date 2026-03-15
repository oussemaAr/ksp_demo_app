package tn.studio.processor

import com.google.devtools.ksp.getDeclaredFunctions
import com.google.devtools.ksp.getDeclaredProperties
import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.validate


class ComposeActionsProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger
) : SymbolProcessor {

    companion object {
        const val ANNOTATION = "tn.studio.annotations.ComposeActions"
    }

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val symbols = resolver
            .getSymbolsWithAnnotation(ANNOTATION)
            .filterIsInstance<KSClassDeclaration>()

        val (valid, deferred) = symbols.partition { it.validate() }

        valid.forEach { validateAndProcess(it) }

        return deferred
    }

    private fun validateAndProcess(cls: KSClassDeclaration) {

        if (cls.classKind != ClassKind.INTERFACE) {
            logger.error(
                "@ComposeActions must be applied to an interface, " +
                        "found ${cls.classKind.name} '${cls.simpleName.asString()}'",
                cls
            )
            return
        }

        val hasProperties = cls.getDeclaredProperties().any()
        if (hasProperties) {
            logger.error(
                "@ComposeActions interface '${cls.simpleName.asString()}' " +
                        "must only contain functions, not properties.",
                cls
            )
            return
        }

        cls.getDeclaredFunctions().forEach { fn ->
            val returnType = fn.returnType?.resolve()
            val isUnit = returnType?.declaration
                ?.qualifiedName?.asString() == "kotlin.Unit"

            if (!isUnit) {
                logger.error(
                    "Function '${fn.simpleName.asString()}' in " +
                            "@ComposeActions must return Unit",
                    fn
                )
                return
            }
        }

        cls.accept(ComposeActionsVisitor(codeGenerator, logger), Unit)
    }
}