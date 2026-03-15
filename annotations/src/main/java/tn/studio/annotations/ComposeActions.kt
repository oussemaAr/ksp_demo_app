package tn.studio.annotations

/**
 * Annotate an interface with this to generate a Compose Actions Dispatcher
 * data class and a Preview dummy implementation.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class ComposeActions(
    val suffix: String = "Dispatcher",
    val generatePreview: Boolean = true,
    val generateRemember: Boolean = true
)