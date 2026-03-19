plugins {
    kotlin("multiplatform") version "1.7.20"
    id("com.google.devtools.ksp") version "1.7.20-1.0.6"
}

repositories {
    mavenCentral()
    maven("https://s01.oss.sonatype.org/content/repositories/snapshots/")
}

val fritz2Version = "1.0-RC5"

kotlin {
    jvm {
        withJava()
    }
    js(IR) {
        browser()
    }.binaries.executable()

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("dev.fritz2:core:$fritz2Version")
            }
        }
        val jvmMain by getting {
            dependencies {
                implementation("org.commonmark:commonmark:0.21.0")
            }
        }
        val jsMain by getting {
            dependencies {
                implementation(npm("marked", "9.1.6"))
            }
        }
    }
}

val generateBlogPages by tasks.registering(JavaExec::class) {
    group = "build"
    description = "Generate static HTML pages for blog posts (SSG)"
    val jvmCompilation = kotlin.targets.getByName("jvm").compilations.getByName("main")
    classpath = jvmCompilation.output.allOutputs + jvmCompilation.compileDependencyFiles
    mainClass.set("codes.miley.generator.BlogGeneratorKt")
    val jsDistDir = layout.buildDirectory.dir("dist/js/productionExecutable")
    args = listOf(jsDistDir.get().asFile.absolutePath)
    dependsOn("jvmJar")
}

tasks.named("jsBrowserProductionWebpack") {
    finalizedBy(generateBlogPages)
}

dependencies {
    add("kspCommonMainMetadata", "dev.fritz2:lenses-annotation-processor:$fritz2Version")
}
kotlin.sourceSets.commonMain { kotlin.srcDir("build/generated/ksp/metadata/commonMain/kotlin") }
tasks.withType<org.jetbrains.kotlin.gradle.dsl.KotlinCompile<*>>().all {
    if (name != "kspCommonMainKotlinMetadata") dependsOn("kspCommonMainKotlinMetadata")
}
