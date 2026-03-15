package tn.studio.processor

import com.google.devtools.ksp.getDeclaredFunctions
import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSVisitorVoid
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.ksp.toTypeName
import com.squareup.kotlinpoet.ksp.writeTo
import tn.studio.processor.AnnotationUtils.findAnnotation
import tn.studio.processor.AnnotationUtils.getBoolean
import tn.studio.processor.AnnotationUtils.getString
import kotlin.collections.forEach

class ComposeActionsVisitor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger
) : KSVisitorVoid() {

    override fun visitClassDeclaration(
        classDeclaration: KSClassDeclaration,
        data: Unit
    ) {
        val annotation = classDeclaration
            .findAnnotation(ComposeActionsProcessor.ANNOTATION)!!
        val suffix = annotation.getString("suffix", "Dispatcher")
        val generatePreview = annotation.getBoolean("generatePreview", true)
        val generateRemember = annotation.getBoolean("generateRemember", true)

        val packageName = classDeclaration.packageName.asString()
        val interfaceName = classDeclaration.simpleName.asString()
        val dispatcherName = "$interfaceName$suffix"

        val functions = classDeclaration
            .getDeclaredFunctions()
            .filter { it.simpleName.asString() !in setOf("equals", "hashCode", "toString") }
            .map { fn ->
                ActionFunction(
                    name = fn.simpleName.asString(),
                    params = fn.parameters.map { param ->
                        ActionParam(
                            name = param.name!!.asString(),
                            typeName = param.type.toTypeName()
                        )
                    }
                )
            }
            .toList()

        val fileSpec = buildDispatcherFile(
            packageName = packageName,
            interfaceName = interfaceName,
            dispatcherName = dispatcherName,
            functions = functions,
            generatePreview = generatePreview,
            generateRemember = generateRemember
        )

        logger.warn("@ComposeActions → Generating $dispatcherName")

        fileSpec.writeTo(
            codeGenerator,
            Dependencies(aggregating = false, classDeclaration.containingFile!!)
        )
    }
}