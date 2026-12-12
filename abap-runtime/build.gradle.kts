plugins {
    alias(libs.plugins.android.library)
}

// TODO: Разгрести свалку
val abapDir = rootProject.layout.projectDirectory.dir("abap")

val npmCommand = if (System.getProperty("os.name").startsWith("Windows")) {
    "npm.cmd"
} else {
    "npm"
}

val installAbapDependencies = tasks.register<Exec>("installAbapDependencies") {
    group = "build"
    description = "Install ABAP build dependencies"

    workingDir(abapDir)
    commandLine(npmCommand, "ci", "--include=dev")

    inputs.file(abapDir.file("package.json"))
    inputs.file(abapDir.file("package-lock.json"))

    outputs.dir(abapDir.dir("node_modules"))
}

val buildAbap = tasks.register<Exec>("buildAbap") {
    group = "build"
    description = "Transpile ABAP and bundle JavaScript runtime"

    dependsOn(installAbapDependencies)

    workingDir(abapDir)
    commandLine(npmCommand, "run", "build")

    inputs.dir(abapDir.dir("src"))
    inputs.file(abapDir.file("bridge.mjs"))
    inputs.file(abapDir.file("abap_transpile.json"))
    inputs.file(abapDir.file("package.json"))
    inputs.file(abapDir.file("package-lock.json"))

    outputs.file(abapDir.file("build/millshift.js"))
}

abstract class GenerateAbapAssets : DefaultTask() {

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val bundle: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val destination = outputDir.file("millshift.js").get().asFile

        destination.parentFile.mkdirs()
        bundle.get().asFile.copyTo(destination, overwrite = true)
    }
}

androidComponents {
    onVariants { variant ->
        val variantName = variant.name.replaceFirstChar {
            it.uppercase()
        }

        val generateAssets = tasks.register<GenerateAbapAssets>(
            "generate${variantName}AbapAssets"
        ) {
            dependsOn(buildAbap)
            bundle.set(abapDir.file("build/millshift.js"))
        }

        variant.sources.assets?.addGeneratedSourceDirectory(
            generateAssets,
            GenerateAbapAssets::outputDir
        )
    }
}

android {
    namespace = "com.dvulist.millshift.abap_runtime"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 29

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}

dependencies {
    implementation(projects.server)

    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.javascriptengine)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.kotest.assertions.core)

    implementation(libs.kotlinx.serialization.json)

    implementation(libs.kotlinx.coroutines.core)
}