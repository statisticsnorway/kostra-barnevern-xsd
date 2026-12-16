package no.ssb.kostra.barnevern.convert

import com.fasterxml.jackson.annotation.JsonInclude
import tools.jackson.core.JsonGenerator
import tools.jackson.core.JsonParser
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.SerializationContext
import tools.jackson.databind.ValueDeserializer
import tools.jackson.databind.ValueSerializer
import tools.jackson.dataformat.xml.XmlMapper
import tools.jackson.databind.module.SimpleModule
import tools.jackson.module.kotlin.KotlinFeature
import tools.jackson.module.kotlin.KotlinModule
import tools.jackson.module.jakarta.xmlbind.JakartaXmlBindAnnotationModule
import no.ssb.kostra.barnevern.xsd.KostraAvgiverType
import no.ssb.kostra.barnevern.xsd.KostraBarnevernType
import no.ssb.kostra.barnevern.xsd.KostraIndividType
import java.time.LocalDate

object KostraBarnevernConverter {
    private val kotlinModule: KotlinModule = KotlinModule.Builder()
        .configure(KotlinFeature.StrictNullChecks, false)
        // needed, else it will break for null https://github.com/FasterXML/jackson-module-kotlin/issues/130#issuecomment-546625625
        .configure(KotlinFeature.NullIsSameAsDefault, true)
        .build()

    private val localDateModule = SimpleModule("LocalDateModule")
        .addSerializer(LocalDate::class.java, object : ValueSerializer<LocalDate>() {
            override fun serialize(value: LocalDate, generator: JsonGenerator, context: SerializationContext) {
                generator.writeString(value.toString())
            }
        })
        .addDeserializer(LocalDate::class.java, object : ValueDeserializer<LocalDate>() {
            override fun deserialize(parser: JsonParser, context: DeserializationContext): LocalDate =
                LocalDate.parse(parser.getString())
        })

    @JvmStatic
    val XML_MAPPER = XmlMapper.builder()
        .changeDefaultPropertyInclusion {
            JsonInclude.Value.construct(JsonInclude.Include.NON_EMPTY, JsonInclude.Include.NON_EMPTY)
        }
        .addModule(kotlinModule)
        .addModule(localDateModule)
        .addModule(JakartaXmlBindAnnotationModule())
        .enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        .build()

    @Suppress("unused")
    @JvmStatic
    fun unmarshallXml(xml: String): KostraBarnevernType =
        XML_MAPPER.readValue(xml, KostraBarnevernType::class.java)

    @JvmStatic
    fun marshallInstance(barnevernType: KostraBarnevernType): String =
        XML_MAPPER.writeValueAsString(barnevernType)

    @JvmStatic
    fun marshallInstance(avgiverType: KostraAvgiverType): String =
        XML_MAPPER.writeValueAsString(avgiverType)

    @JvmStatic
    fun marshallInstance(individType: KostraIndividType): String =
        XML_MAPPER.writeValueAsString(individType)
}