package tn.studio.processor

import com.squareup.kotlinpoet.TypeName

data class ActionFunction(
    val name: String,
    val params: List<ActionParam>
)

data class ActionParam(
    val name: String,
    val typeName: TypeName
)