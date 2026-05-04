import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone
import org.gradle.api.tasks.compile.JavaCompile
import java.nio.charset.StandardCharsets

plugins {
  id("com.ibm.wala.gradle.java")
  id("com.ibm.wala.gradle.publishing")
}

eclipse.project.natures("org.eclipse.pde.PluginNature")

repositories { mavenLocal() }

dependencies {
  api(projects.util)

  annotationProcessor("com.uber.nullaway:nullaway:0.12.4-SNAPSHOT")
  annotationProcessor("edu.ucr.cs.riple.annotator:annotator-scanner:1.3.16-SNAPSHOT")
  implementation("edu.ucr.cs.riple.annotator:annotation-util:1.3.16-SNAPSHOT")
  compileOnly("com.google.code.findbugs:jsr305:3.0.2")
  compileOnly("com.uber.nullaway:nullaway-annotations:0.12.4-SNAPSHOT")
}

val scannerPath = rootProject.projectDir.resolve("annotator-out/scanner.xml").path
val nullawayPath = rootProject.projectDir.resolve("annotator-out/nullaway.xml").path

tasks.withType<JavaCompile>().configureEach {
  if (System.getProperty("errorprone.disable") == "true") {
    options.errorprone.disableAllChecks = true
    return@configureEach
  }

  if (!name.contains("test", ignoreCase = true)) {
    options.errorprone.disableAllChecks = true
    options.errorprone.disableAllWarnings = true
    options.errorprone {
      check("NullAway", CheckSeverity.ERROR)
      check("AnnotatorScanner", CheckSeverity.ERROR)
      option("NullAway:AnnotatedPackages", "com.ibm.wala.shrike")
      option("NullAway:SerializeFixMetadata", "true")
      option("NullAway:FixSerializationConfigPath", nullawayPath)
      option("AnnotatorScanner:ConfigPath", scannerPath)
    }
  }

  options.compilerArgs.addAll(listOf("-Xmaxerrs", "100000", "-Xmaxwarns", "100000"))
}
