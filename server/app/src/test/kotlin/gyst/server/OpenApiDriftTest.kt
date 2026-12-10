package gyst.server

import gyst.contract.HealthResponse
import gyst.contract.PingDto
import gyst.contract.TokenResponse
import gyst.contract.UpsertPingRequest
import kotlinx.serialization.descriptors.SerialDescriptor
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

class OpenApiDriftTest {
    private val contractDescriptors: Map<String, SerialDescriptor> =
        mapOf(
            "HealthResponse" to HealthResponse.serializer().descriptor,
            "TokenResponse" to TokenResponse.serializer().descriptor,
            "PingDto" to PingDto.serializer().descriptor,
            "UpsertPingRequest" to UpsertPingRequest.serializer().descriptor,
        )

    @Test
    fun `contracts openapi yaml matches Kotlin contract DTOs`() {
        val specFile = findOpenApiFile()
        assertTrue(specFile.exists(), "Missing contracts/openapi.yaml at ${specFile.absolutePath}")
        val yaml = specFile.readText()
        val schemas = parseSchemaProperties(yaml)

        assertEquals(
            contractDescriptors.keys,
            schemas.keys,
            "Schema names in contracts/openapi.yaml drifted from :contract DTOs. " +
                "Update contracts/openapi.yaml and run `just codegen`.",
        )

        contractDescriptors.forEach { (name, descriptor) ->
            val kotlinFields = (0 until descriptor.elementsCount).map {
                descriptor.getElementName(it)
            }.toSet()
            val yamlFields = schemas.getValue(name)
            assertEquals(
                kotlinFields,
                yamlFields,
                "Properties of $name in contracts/openapi.yaml drifted from :contract. " +
                    "Update contracts/openapi.yaml and run `just codegen`.",
            )
        }
    }

    private fun findOpenApiFile(): File {
        var dir: File? = File(System.getProperty("user.dir"))
        while (dir != null) {
            val candidate = File(dir, "contracts/openapi.yaml")
            if (candidate.exists()) return candidate
            dir = dir.parentFile
        }
        return File("contracts/openapi.yaml")
    }

    private fun parseSchemaProperties(yaml: String): Map<String, Set<String>> {
        val result = linkedMapOf<String, MutableSet<String>>()
        var inSchemas = false
        var currentSchema: String? = null
        var inProperties = false

        for (rawLine in yaml.lines()) {
            val line = rawLine.trimEnd()
            if (line.isBlank() || line.trimStart().startsWith("#")) continue

            if (line == "  schemas:") {
                inSchemas = true
                continue
            }
            if (!inSchemas) continue

            if (!line.startsWith("  ")) break

            val schemaMatch = Regex("^    ([A-Za-z0-9_]+):$").matchEntire(line)
            if (schemaMatch != null) {
                currentSchema = schemaMatch.groupValues[1]
                result[currentSchema] = linkedSetOf()
                inProperties = false
                continue
            }

            if (line == "      properties:") {
                inProperties = true
                continue
            }
            if (Regex("^      [a-zA-Z0-9_]+:").containsMatchIn(line)) {
                inProperties = false
                continue
            }

            if (inProperties && currentSchema != null) {
                val propMatch = Regex("^        ([A-Za-z0-9_]+):$").matchEntire(line)
                if (propMatch != null) {
                    result.getValue(currentSchema).add(propMatch.groupValues[1])
                }
            }
        }
        return result
    }
}
