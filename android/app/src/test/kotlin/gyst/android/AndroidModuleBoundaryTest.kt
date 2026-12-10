package gyst.android

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.jupiter.api.Test

class AndroidModuleBoundaryTest {
    @Test
    fun `android capability modules expose only their Module entry point publicly`() {
        val files =
            Konsist
                .scopeFromProject()
                .files
                .filter { it.path.contains("/android/modules/") && !it.path.contains("/src/test/") }
                .filterNot { it.name.endsWith("Module") }

        val msg = "Non-entry-point declaration in Android module must be internal or private."
        files.forEach { file ->
            file.classes(includeNested = false).assertTrue(additionalMessage = msg) {
                it.hasInternalModifier || it.hasPrivateModifier
            }
            file.objects(includeNested = false).assertTrue(additionalMessage = msg) {
                it.hasInternalModifier || it.hasPrivateModifier
            }
            file.functions(includeNested = false).assertTrue(additionalMessage = msg) {
                it.hasInternalModifier || it.hasPrivateModifier
            }
        }
    }

    @Test
    fun `android capability modules do not import other capability modules`() {
        val moduleRegex = Regex("""gyst\.android\.modules\.([^.]+)""")

        Konsist
            .scopeFromProject()
            .files
            .filter { it.path.contains("/android/modules/") }
            .assertTrue(
                additionalMessage =
                "Android capability modules must not import another capability module directly.",
            ) { file ->
                val ownModule = moduleRegex.find(file.packagee?.name.orEmpty())?.groupValues?.get(1)
                if (ownModule == null) {
                    true
                } else {
                    file.imports.none { imp ->
                        val imported = moduleRegex.find(imp.name)?.groupValues?.get(1)
                        imported != null && imported != ownModule
                    }
                }
            }
    }
}
