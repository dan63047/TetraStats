allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

val newBuildDir: Directory = rootProject.layout.buildDirectory.dir("../../build").get()
rootProject.layout.buildDirectory.value(newBuildDir)

subprojects {
    val newSubprojectBuildDir: Directory = newBuildDir.dir(project.name)
    project.layout.buildDirectory.value(newSubprojectBuildDir)
}
subprojects {
    project.evaluationDependsOn(":app")
}
gradle.beforeProject {
    if (name == "super_native_extensions") {
        // The package pins Java 8 source/target in its own build.gradle,
        // which JDK 17+ warns is obsolete. Bump to 11 to match the app module.
        plugins.withId("com.android.library") {
            extensions
                .getByType(com.android.build.gradle.LibraryExtension::class.java)
                .compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_11
                    targetCompatibility = JavaVersion.VERSION_11
                }
        }
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
