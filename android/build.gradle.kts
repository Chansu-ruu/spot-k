plugins {
    id("com.android.application") version "9.4.0" apply false
    kotlin("jvm") version "2.3.0" apply false
    kotlin("plugin.compose") version "2.3.0" apply false
    id("com.google.dagger.hilt.android") version "2.59.2" apply false
    id("com.google.devtools.ksp") version "2.3.12" apply false
}

allprojects {
    group = "com.spotk"
    version = "0.1.0-phase1"
}

// OneDrive and similar sync clients can briefly lock incremental Android
// outputs. CI and normal local builds keep the default project build folder;
// the optional property only redirects transient outputs when needed.
providers.gradleProperty("spotkBuildRoot").orNull?.let { buildRoot ->
    allprojects {
        val projectDirectory = if (path == ":") "root" else path.removePrefix(":").replace(':', '_')
        layout.buildDirectory.set(file(buildRoot).resolve(projectDirectory))
    }
}

/**
 * Lightweight architecture guard: core layers remain usable in plain Kotlin
 * tests and must not take a dependency on Android, Compose, or DI frameworks.
 */
tasks.register("verifyArchitecture") {
    group = "verification"
    description = "Rejects Android/framework imports from the domain and application layers."
    doLast {
        val forbiddenImports = listOf("import android.", "import androidx.", "import dagger.", "import javax.inject.")
        val sourceRoots = listOf(
            file("core/model/src/main/kotlin"),
            file("core/application/src/main/kotlin"),
        )
        sourceRoots.flatMap { root -> root.walkTopDown().filter { it.extension == "kt" }.toList() }
            .forEach { source ->
                val offendingImport = forbiddenImports.firstOrNull { source.readText().contains(it) }
                check(offendingImport == null) {
                    "${source.relativeTo(projectDir)} must not contain $offendingImport"
                }
            }
    }
}
