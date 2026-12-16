package no.ssb.kostra.barnevern.xsd

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import no.ssb.kostra.barnevern.KostraValidationUtils.INDIVID_XSD_RESOURCE
import no.ssb.kostra.barnevern.KostraValidationUtils.getSchemaValidator
import no.ssb.kostra.barnevern.xsd.XsdTestUtils.EMPTY_DATE_ERROR
import no.ssb.kostra.barnevern.xsd.XsdTestUtils.EMPTY_ID_ERROR
import no.ssb.kostra.barnevern.xsd.XsdTestUtils.INVALID_DATE_ERROR
import no.ssb.kostra.barnevern.xsd.XsdTestUtils.TOO_LONG_ID_ERROR
import no.ssb.kostra.barnevern.xsd.XsdTestUtils.buildIndividXml
import org.xml.sax.SAXException

class FlyttingTypeTest : BehaviorSpec({

    Given("misc Flytting XML") {

        /** make sure it's possible to make a valid test XML */
        When("valid XML, expect no exceptions") {
            shouldNotThrowAny {
                getSchemaValidator().validate(
                    buildFlyttingXml(
                        "<Flytting Id=\"42\" SluttDato=\"2022-11-14\">"
                    ).toStreamSource()
                )
            }
        }

        listOf(
            /** Id */
            TestCase(
                "missing Id",
                "<Flytting SluttDato=\"2022-11-14\">",
                "cvc-complex-type.4: Attribute 'Id' must appear on element 'Flytting'."
            ),
            TestCase(
                "empty Id",
                "<Flytting Id=\"\" SluttDato=\"2022-11-14\">",
                EMPTY_ID_ERROR
            ),
            TestCase(
                "too long Id",
                "<Flytting Id=\"${"a".repeat(31)}\" SluttDato=\"2022-11-14\">",
                TOO_LONG_ID_ERROR
            ),

            /** SluttDato */
            TestCase(
                "missing SluttDato",
                "<Flytting Id=\"42\">",
                "cvc-complex-type.4: Attribute 'SluttDato' must appear on element 'Flytting'."
            ),
            TestCase(
                "empty SluttDato",
                "<Flytting Id=\"42\" SluttDato=\"\">",
                EMPTY_DATE_ERROR
            ),
            TestCase(
                "invalid SluttDato",
                "<Flytting Id=\"42\" SluttDato=\"2022\">",
                INVALID_DATE_ERROR
            )
        ).forEach { (description, partialXml, expectedError) ->
            When(description) {
                val thrown = shouldThrow<SAXException> {
                    getSchemaValidator().validate(buildFlyttingXml(partialXml).toStreamSource())
                }

                Then("thrown should be as expected") {
                    thrown.message shouldBe expectedError
                }
            }
        }

        listOf(
            /** Id */
            TestCase(
                "duplicate Id",
                buildFlyttingPartialXml("<Flytting Id=\"42\" SluttDato=\"2022-11-14\">") +
                        buildFlyttingPartialXml("<Flytting Id=\"42\" SluttDato=\"2022-11-14\">"),
                "cvc-identity-constraint.4.1: Duplicate unique value [42] declared for identity " +
                        "constraint \"FlyttingIdUnique\" of element \"Individ\"."
            )
        ).forEach { (description, partialXml, expectedError) ->
            When(description) {
                val thrown = shouldThrow<SAXException> {
                    getSchemaValidator(INDIVID_XSD_RESOURCE).validate(buildIndividXml(partialXml).toStreamSource())
                }

                Then("thrown should be as expected") {
                    thrown.message shouldBe expectedError
                }
            }
        }
    }
}) {
    companion object {
        private fun buildFlyttingXml(startTag: String) = buildIndividXml(buildFlyttingPartialXml(startTag))

        private fun buildFlyttingPartialXml(startTag: String) = startTag +
                "<ArsakFra Kode=\"1.1.1\" />" +
                "<FlyttingTil Kode=\"1\" />" +
                "</Flytting>"
    }
}