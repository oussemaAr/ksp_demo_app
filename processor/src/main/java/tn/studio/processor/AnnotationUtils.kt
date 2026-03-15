package tn.studio.processor

import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation

object AnnotationUtils {

    fun KSAnnotated.findAnnotation(qualifiedName: String): KSAnnotation? {
        val shortName = qualifiedName.substringAfterLast(".")
        return annotations.firstOrNull {
            it.shortName.asString() == shortName &&
                    it.annotationType.resolve()
                        .declaration.qualifiedName?.asString() == qualifiedName
        }
    }

    fun KSAnnotation.getString(name: String, default: String = ""): String =
        getArgumentValue(name) as? String ?: default

    fun KSAnnotation.getBoolean(name: String, default: Boolean = false): Boolean =
        getArgumentValue(name) as? Boolean ?: default

    private fun KSAnnotation.getArgumentValue(name: String): Any? =
        arguments.firstOrNull { it.name?.asString() == name }?.value
}