package no.ssb.kostra.barnevern.xsd

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import no.ssb.kostra.barnevern.KostraValidationUtils.INDIVID_XSD_RESOURCE
import no.ssb.kostra.barnevern.KostraValidationUtils.getSchemaValidator
import no.ssb.kostra.barnevern.xsd.XsdTestUtils.buildIndividXml
import org.xml.sax.SAXException

class LovhjemmelTypeTest : BehaviorSpec({

    Given("misc Lovhjemmel XML") {

        /** make sure it's possible to make a valid test XML */
        When("valid XML, expect no exceptions") {
            shouldNotThrowAny {
                getSchemaValidator().validate(
                    buildXmlInTest(
                        "<Lovhjemmel Lov=\"BVL\" Kapittel=\"4\" Paragraf=\"8\" " +
                                "Bokstav=\"a\" Ledd=\"3\" Punktum=\"2\" />"
                    ).toStreamSource()
                )
            }
        }

        listOf(
            /** Lov */
            TestCase(
                "missing Lov",
                "<Lovhjemmel Kapittel=\"4\" Paragraf=\"8\" />",
                "cvc-complex-type.4: Attribute 'Lov' must appear on element 'Lovhjemmel'."
            ),
            TestCase(
                "empty Lov",
                "<Lovhjemmel Lov=\"\" Kapittel=\"4\" Paragraf=\"8\" />",
                "cvc-minLength-valid: Value '' with length = '0' is not facet-valid with respect to " +
                        "minLength '1' for type '#AnonType_LovLovhjemmelType'."
            ),
            TestCase(
                "too long Lov",
                "<Lovhjemmel Lov=\"${"a".repeat(101)}\" Kapittel=\"4\" Paragraf=\"8\" />",
                "cvc-maxLength-valid: Value '${"a".repeat(101)}' with length = '101' is not facet-valid " +
                        "with respect to maxLength '100' for type '#AnonType_LovLovhjemmelType'."
            ),

            /** Kapittel */
            TestCase(
                "missing Kapittel",
                "<Lovhjemmel Lov=\"BVL\" Paragraf=\"8\" />",
                "cvc-complex-type.4: Attribute 'Kapittel' must appear on element 'Lovhjemmel'."
            ),
            TestCase(
                "empty Kapittel",
                "<Lovhjemmel Lov=\"BVL\" Kapittel=\"\" Paragraf=\"8\" />",
                "cvc-minLength-valid: Value '' with length = '0' is not facet-valid with respect to " +
                        "minLength '1' for type '#AnonType_KapittelLovhjemmelType'."
            ),
            TestCase(
                "too long Kapittel",
                "<Lovhjemmel Lov=\"BVL\" Kapittel=\"123456\" Paragraf=\"8\" />",
                "cvc-maxLength-valid: Value '123456' with length = '6' is not facet-valid with respect to " +
                        "maxLength '5' for type '#AnonType_KapittelLovhjemmelType'."
            ),

            /** Paragraf */
            TestCase(
                "missing Paragraf",
                "<Lovhjemmel Lov=\"BVL\" Kapittel=\"4\" />",
                "cvc-complex-type.4: Attribute 'Paragraf' must appear on element 'Lovhjemmel'."
            ),
            TestCase(
                "empty Paragraf",
                "<Lovhjemmel Lov=\"BVL\" Kapittel=\"4\" Paragraf=\"\" />",
                "cvc-minLength-valid: Value '' with length = '0' is not facet-valid with respect to " +
                        "minLength '1' for type '#AnonType_ParagrafLovhjemmelType'."
            ),
            TestCase(
                "too long Paragraf",
                "<Lovhjemmel Lov=\"BVL\" Kapittel=\"4\" Paragraf=\"123456\" />",
                "cvc-maxLength-valid: Value '123456' with length = '6' is not facet-valid with respect to " +
                        "maxLength '5' for type '#AnonType_ParagrafLovhjemmelType'."
            ),

            /** Bokstav */
            TestCase(
                "too long Bokstav",
                "<Lovhjemmel Lov=\"BVL\" Kapittel=\"4\" Paragraf=\"8\" " +
                        "Bokstav=\"ab\" Ledd=\"3\" Punktum=\"2\" />",
                "cvc-maxLength-valid: Value 'ab' with length = '2' is not facet-valid with respect to " +
                        "maxLength '1' for type '#AnonType_BokstavLovhjemmelType'."
            ),

            /** Ledd */
            TestCase(
                "too long Ledd",
                "<Lovhjemmel Lov=\"BVL\" Kapittel=\"4\" Paragraf=\"8\" " +
                        "Bokstav=\"a\" Ledd=\"123456\" Punktum=\"2\" />",
                "cvc-maxLength-valid: Value '123456' with length = '6' is not facet-valid with respect to " +
                        "maxLength '5' for type '#AnonType_LeddLovhjemmelType'."
            ),

            /** Punktum */
            TestCase(
                "too long Punktum",
                "<Lovhjemmel Lov=\"BVL\" Kapittel=\"4\" Paragraf=\"8\" " +
                        "Bokstav=\"a\" Ledd=\"3\" Punktum=\"123456\" />",
                "cvc-maxLength-valid: Value '123456' with length = '6' is not facet-valid with respect to " +
                        "maxLength '5' for type '#AnonType_PunktumLovhjemmelType'."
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
        private fun buildXmlInTest(lovhjemmelXml: String) = buildIndividXml(
            "<Tiltak Id=\"42\" StartDato=\"2022-11-14\">" +
                    lovhjemmelXml +
                    "<Kategori Kode=\"1.1\"><Presisering>~Presisering~</Presisering></Kategori>" +
                    "</Tiltak>"
        )
    }
}
