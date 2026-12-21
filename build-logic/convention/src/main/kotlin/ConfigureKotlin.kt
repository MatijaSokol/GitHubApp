import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.HasConfigurableKotlinCompilerOptions
import org.jetbrains.kotlin.gradle.dsl.KotlinCommonCompilerOptions
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

/**
 * Configure a Kotlin/JVM (non-Android) module: Java source and target compatibility from the `java` catalog version,
 * JUnit Jupiter unit tests and the Kotlin compiler options.
 */
internal fun Project.configureKotlinJvm() {
    val sourceTarget = javaVersion

    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = sourceTarget
        targetCompatibility = sourceTarget
    }

    configureJvmUnitTests()
    configureKotlinCompilerOptions()
}

/**
 * Configure the compiler options every Kotlin module shares: warnings fail the build, unused return values are
 * reported, the project-wide opt-ins, and JVM bytecode that targets the `java` catalog version.
 */
internal fun Project.configureKotlinCompilerOptions() {
    val bytecodeTarget = jvmTarget

    kotlinCompilerOptions.apply {
        allWarningsAsErrors.set(true)
        optIn.addAll(
            "kotlinx.coroutines.ExperimentalCoroutinesApi",
            "kotlinx.coroutines.FlowPreview",
        )
        freeCompilerArgs.add("-Xreturn-value-checker=full")
    }

    tasks.withType<KotlinJvmCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(bytecodeTarget)
        }
    }
}

/**
 * The compiler options of the module's `kotlin` extension, which every compilation of the module inherits. Kotlin/JVM
 * modules get the extension from the Kotlin JVM plugin, Android modules from AGP's built-in Kotlin support.
 */
internal val Project.kotlinCompilerOptions: KotlinCommonCompilerOptions
    get() = (extensions.getByName("kotlin") as HasConfigurableKotlinCompilerOptions<*>).compilerOptions
