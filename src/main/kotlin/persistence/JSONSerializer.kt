package ie.setu.persistence

import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.kotlinModule
import java.io.File

/**
 * Saves and loads application data using JSON files.
 */

class JSONSerializer(
    private val file: File,
) : Serializer {
    private val mapper =
        JsonMapper
            .builder()
            .addModule(kotlinModule())
            .build()

    /**
     * Writes application data to a JSON file.
     */
    override fun write(obj: Any?) {
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, obj)
    }

    /**
     * Reads application data from a JSON file.
     */
    override fun <T> read(classType: Class<T>): T = mapper.readValue(file, classType)
}
