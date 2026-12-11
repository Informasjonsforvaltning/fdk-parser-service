package no.digdir.fdk.parserservice.extract.dataset

import no.digdir.fdk.model.LocalizedStrings
import no.digdir.fdk.model.ReferenceDataCode
import no.digdir.fdk.parserservice.parser.dataset.DcatApNoV1Parser
import no.digdir.fdk.parserservice.parser.dataset.DcatApNoV2Parser
import no.digdir.fdk.parserservice.parser.dataset.DcatApNoV3Parser
import no.digdir.fdk.parserservice.parser.dataset.HvdDcatApNoParser
import no.digdir.fdk.parserservice.parser.dataset.MobilityDcatApV3Parser
import org.apache.jena.rdf.model.Model
import org.apache.jena.rdf.model.ModelFactory
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import java.io.StringReader
import kotlin.test.assertEquals
import kotlin.test.assertNull

@Tag("unit")
class ExtractDatasetWasGeneratedBy {
    private val datasetIRI = "https://testdirektoratet.no/model/dataset/0"
    private val fdkId = "a1c680ca-62d7-34d5-aa4c-d39b5db033ae"

    private val userCollection =
        LocalizedStrings().apply {
            nb = "innhenting fra brukeren"
            nn = "innhenting frå brukaren"
            en = "collecting from the user"
        }

    private val vocabularyValue =
        ReferenceDataCode().apply {
            uri = "https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user"
            code = "collecting-from-user"
            prefLabel = userCollection
        }

    private val genericValues =
        setOf(
            ReferenceDataCode().apply {
                uri = "https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user"
                code = "collecting-from-user"
                prefLabel = userCollection
            },
            ReferenceDataCode().apply {
                prefLabel = LocalizedStrings().apply { nb = "Spørreundersøkelse" }
            },
        )

    private fun model(extraTriples: String = "", prefixes: String = ""): Model {
        val turtle =
            """
            @prefix dct:      <http://purl.org/dc/terms/> .
            @prefix dcat:     <http://www.w3.org/ns/dcat#> .
            @prefix dcatap:   <http://data.europa.eu/r5r/> .
            @prefix skos:     <http://www.w3.org/2004/02/skos/core#> .
            @prefix prov:     <http://www.w3.org/ns/prov#> .
            @prefix foaf:     <http://xmlns.com/foaf/0.1/> .
            $prefixes

            <http://test.fellesdatakatalog.digdir.no/datasets/$fdkId>
                a                  dcat:CatalogRecord ;
                dct:identifier     "$fdkId" ;
                foaf:primaryTopic  <$datasetIRI> .

            <$datasetIRI>
                a                    dcat:Dataset ;
                $extraTriples
                prov:wasGeneratedBy  <https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user> ,
                                     [ a prov:Activity ; dct:title "Spørreundersøkelse"@nb ] .

            <https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user>
                a               prov:Activity ;
                dct:identifier  "https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user" ;
                skos:prefLabel  "innhenting fra brukeren"@nb , "innhenting frå brukaren"@nn , "collecting from the user"@en .
            """.trimIndent()

        val m = ModelFactory.createDefaultModel()
        m.read(StringReader(turtle), null, "TURTLE")
        return m
    }

    @Test
    fun extractProvenanceActivityTypesUsesFragmentAsCode() {
        val dataset = model().getResource(datasetIRI)

        assertEquals(listOf(vocabularyValue), dataset.extractProvenanceActivityTypes())
    }

    @Test
    fun extractListOfActivitiesKeepsUriAndLabel() {
        val dataset = model().getResource(datasetIRI)

        assertEquals(genericValues, dataset.extractListOfActivities()?.toSet())
    }

    @Test
    fun dcatApNoV1IgnoresWasGeneratedBy() {
        assertNull(DcatApNoV1Parser().parse(model(), datasetIRI, fdkId).wasGeneratedBy)
    }

    @Test
    fun dcatApNoV2ExtractsGenericActivities() {
        assertEquals(genericValues, DcatApNoV2Parser().parse(model(), datasetIRI, fdkId).wasGeneratedBy?.toSet())
    }

    @Test
    fun dcatApNoV3ExtractsProvenanceActivityTypes() {
        assertEquals(listOf(vocabularyValue), DcatApNoV3Parser().parse(model(), datasetIRI, fdkId).wasGeneratedBy)
    }

    @Test
    fun hvdExtractsProvenanceActivityTypes() {
        val m =
            model(
                """
                dcatap:hvdCategory         <http://data.europa.eu/bna/c_ac64a52d> ;
                dcatap:applicableLegislation <http://data.europa.eu/eli/reg_impl/2023/138/oj> ;
                """.trimIndent(),
            )

        assertEquals(listOf(vocabularyValue), HvdDcatApNoParser().parse(m, datasetIRI, fdkId).wasGeneratedBy)
    }

    @Test
    fun mobilityExtractsGenericActivities() {
        val m =
            model(
                "mobilitydcatap:mobilityTheme <https://w3id.org/mobilitydcat-ap/mobility-theme/road-network> ;",
                "@prefix mobilitydcatap: <https://w3id.org/mobilitydcat-ap#> .",
            )

        assertEquals(genericValues, MobilityDcatApV3Parser().parse(m, datasetIRI, fdkId).wasGeneratedBy?.toSet())
    }
}
