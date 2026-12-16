package no.ssb.kostra.barnevern.xsd

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import no.ssb.kostra.barnevern.KostraValidationUtils.INDIVID_XSD_RESOURCE
import no.ssb.kostra.barnevern.KostraValidationUtils.getSchemaValidator
import no.ssb.kostra.barnevern.xsd.XsdTestUtils.EMPTY_PRESISERING_ERROR
import no.ssb.kostra.barnevern.xsd.XsdTestUtils.TOO_LONG_PRESISERING_ERROR
import no.ssb.kostra.barnevern.xsd.XsdTestUtils.buildIndividXml
import org.xml.sax.SAXException

class MelderTypeTest : BehaviorSpec({

    Given("misc Melder XML") {

        /** make sure it's possible to make a valid test XML */
        When("valid XML, expect no exceptions") {
            shouldNotThrowAny {
                getSchemaValidator().validate(
                    buildXmlInTest(
                        "<Melder Kode=\"1\"><Presisering>~Presisering~</Presisering></Melder>"
                    ).toStreamSource()
                )
            }
        }

        listOf(
            /** Kode */
            TestCase(
                "missing Kode",
                "<Melder><Presisering>~Presisering~</Presisering></Melder>",
                "cvc-complex-type.4: Attribute 'Kode' must appear on element 'Melder'."
            ),
            TestCase(
                "empty Kode",
                "<Melder Kode=\"\"><Presisering>~Presisering~</Presisering></Melder>",
                "cvc-minLength-valid: Value '' with length = '0' is not facet-valid with respect to " +
                        "minLength '1' for type '#AnonType_KodeMelderType'."
            ),
            TestCase(
                "invalid Kode",
                "<Melder Kode=\"42\"><Presisering>~Presisering~</Presisering></Melder>",
                "cvc-enumeration-valid: Value '42' is not facet-valid with respect to enumeration " +
                        "'[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25]'. " +
                        "It must be a value from the enumeration."
            ),

            /** Presisering */
            TestCase(
                "empty Presisering",
                "<Melder Kode=\"1\"><Presisering></Presisering></Melder>",
                EMPTY_PRESISERING_ERROR
            ),
            TestCase(
                "too long Presisering",
                "<Melder Kode=\"1\"><Presisering>${"a".repeat(1001)}</Presisering></Melder>",
                TOO_LONG_PRESISERING_ERROR
            )
        ).forEach { (description, partialXml, expectedError) ->
            When(description) {
                val thrown = shouldThrow<SAXException> {
                    getSchemaValidator(INDIVID_XSD_RESOURCE).validate(buildXmlInTest(partialXml).toStreamSource())
                }

                Then("thrown should be as expected") {
                    thrown.message shouldBe expectedError
                }
            }
        }
    }
}) {
    companion object {
        private fun buildXmlInTest(melderXml: String): String = buildIndividXml(
            "<Melding Id=\"42\" StartDato=\"2022-11-14\">" +
                    melderXml +
                    "</Melding>"
        )
    }
}
