package no.digdir.fdk.parserservice.extract.dataset

import no.digdir.fdk.model.ContactPoint
import no.digdir.fdk.model.EuDataTheme
import no.digdir.fdk.model.Eurovoc
import no.digdir.fdk.model.LegalResource
import no.digdir.fdk.model.LocalizedStrings
import no.digdir.fdk.model.LosNode
import no.digdir.fdk.model.Organization
import no.digdir.fdk.model.ReferenceDataCode
import no.digdir.fdk.model.ResourceType
import no.digdir.fdk.model.UriWithLabelAndType
import no.digdir.fdk.model.dataset.Dataset
import no.digdir.fdk.model.dataset.DatasetType
import no.digdir.fdk.model.dataset.Distribution
import no.digdir.fdk.model.dataset.InSeries
import no.digdir.fdk.model.dataset.QualifiedAttribution
import no.digdir.fdk.model.dataset.Subject
import no.digdir.fdk.parserservice.parser.dataset.DcatApNoV1Parser
import no.digdir.fdk.parserservice.parser.dataset.DcatApNoV2Parser
import no.digdir.fdk.parserservice.parser.dataset.DcatApNoV3Parser
import no.digdir.fdk.parserservice.parser.dataset.HvdDcatApNoParser
import org.apache.jena.rdf.model.ModelFactory
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import java.io.StringReader
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@Tag("unit")
class DatasetExtractionTest {
    @Nested
    internal inner class V1 {
        val datasetIRI = "https://testdirektoratet.no/model/dataset/0"
        val fdkId = "a1c680ca-62d7-34d5-aa4c-d39b5db033ae"
        val parser = DcatApNoV1Parser()

        @Test
        fun extractsTitleAndDescriptionCorrectly() {
            val turtle =
                """
                @prefix dct:   <http://purl.org/dc/terms/> .
                @prefix dcat:  <http://www.w3.org/ns/dcat#> .
                @prefix foaf:  <http://xmlns.com/foaf/0.1/> .
                @prefix xsd:   <http://www.w3.org/2001/XMLSchema#> .

                <http://test.fellesdatakatalog.digdir.no/datasets/a1c680ca-62d7-34d5-aa4c-d39b5db033ae>
                    a                  dcat:CatalogRecord ;
                    dct:identifier     "a1c680ca-62d7-34d5-aa4c-d39b5db033ae" ;
                    foaf:primaryTopic  <https://testdirektoratet.no/model/dataset/0> .

                <https://testdirektoratet.no/model/dataset/0>
                    a                         dcat:Dataset ;
                    dct:title                 "title nb"@nb , "title nn"@nn , "title en"@en , "title no"@no ;
                    dct:description           "description nb"@nb , "description nn"@nn , "description en"@en , "description no"@no .
                """.trimIndent()

            val expectedTitle =
                LocalizedStrings().also { title ->
                    title.nb = "title nb"
                    title.nn = "title nn"
                    title.en = "title en"
                    title.no = "title no"
                }

            val expectedDescription =
                LocalizedStrings().also { description ->
                    description.nb = "description nb"
                    description.nn = "description nn"
                    description.en = "description en"
                    description.no = "description no"
                }

            val expected =
                Dataset().also { dataset ->
                    dataset.id = "a1c680ca-62d7-34d5-aa4c-d39b5db033ae"
                    dataset.uri = "https://testdirektoratet.no/model/dataset/0"
                    dataset.title = expectedTitle
                    dataset.descriptionFormatted = expectedDescription
                    dataset.description = expectedDescription
                    dataset.type = ResourceType.datasets
                }

            val m = ModelFactory.createDefaultModel()
            m.read(StringReader(turtle), null, "TURTLE")
            val result = parser.parse(m, datasetIRI, fdkId)

            assertEquals(expected, result)
        }

        @Test
        fun descriptionExtractHandlesFormatting() {
            val turtle =
                """
                @prefix dct:   <http://purl.org/dc/terms/> .
                @prefix dcat:  <http://www.w3.org/ns/dcat#> .
                @prefix foaf:  <http://xmlns.com/foaf/0.1/> .
                @prefix xsd:   <http://www.w3.org/2001/XMLSchema#> .

                <http://test.fellesdatakatalog.digdir.no/datasets/a1c680ca-62d7-34d5-aa4c-d39b5db033ae>
                    a                  dcat:CatalogRecord ;
                    dct:identifier     "a1c680ca-62d7-34d5-aa4c-d39b5db033ae" ;
                    foaf:primaryTopic  <https://testdirektoratet.no/model/dataset/0> .

                <https://testdirektoratet.no/model/dataset/0>
                    a                         dcat:Dataset ;
                    dct:description           "<div>description</div>"@nb .
                """.trimIndent()

            val expectedFormattedDescription =
                LocalizedStrings().also { description ->
                    description.nb = "<div>description</div>"
                }

            val expectedDescription =
                LocalizedStrings().also { description ->
                    description.nb = "description"
                }

            val expected =
                Dataset().also { dataset ->
                    dataset.id = "a1c680ca-62d7-34d5-aa4c-d39b5db033ae"
                    dataset.uri = "https://testdirektoratet.no/model/dataset/0"
                    dataset.descriptionFormatted = expectedFormattedDescription
                    dataset.description = expectedDescription
                    dataset.type = ResourceType.datasets
                }

            val m = ModelFactory.createDefaultModel()
            m.read(StringReader(turtle), null, "TURTLE")
            val result = parser.parse(m, datasetIRI, fdkId)

            assertEquals(expected, result)
        }

        @Test
        fun extractBooleansSuppliedByHarvestToFDK() {
            val turtle =
                """
                @prefix dct:   <http://purl.org/dc/terms/> .
                @prefix dcat:  <http://www.w3.org/ns/dcat#> .
                @prefix foaf:  <http://xmlns.com/foaf/0.1/> .
                @prefix xsd:   <http://www.w3.org/2001/XMLSchema#> .
                @prefix fdk:   <https://raw.githubusercontent.com/Informasjonsforvaltning/fdk-reasoning-service/main/src/main/resources/ontology/fdk.owl#> .

                <http://test.fellesdatakatalog.digdir.no/datasets/a1c680ca-62d7-34d5-aa4c-d39b5db033ae>
                    a                  dcat:CatalogRecord ;
                    dct:identifier     "a1c680ca-62d7-34d5-aa4c-d39b5db033ae" ;
                    foaf:primaryTopic  <https://testdirektoratet.no/model/dataset/0> .

                <https://testdirektoratet.no/model/dataset/0>
                    a                               dcat:Dataset ;
                    fdk:isOpenData                  'true'^^xsd:boolean ;
                    fdk:isAuthoritative             'true'^^xsd:boolean ;
                    fdk:isRelatedToTransportportal  'true'^^xsd:boolean .
                """.trimIndent()

            val expected =
                Dataset().also { dataset ->
                    dataset.id = "a1c680ca-62d7-34d5-aa4c-d39b5db033ae"
                    dataset.uri = "https://testdirektoratet.no/model/dataset/0"
                    dataset.isRelatedToTransportportal = true
                    dataset.isAuthoritative = true
                    dataset.isOpenData = true
                    dataset.type = ResourceType.datasets
                }

            val m = ModelFactory.createDefaultModel()
            m.read(StringReader(turtle), null, "TURTLE")
            val result = parser.parse(m, datasetIRI, fdkId)

            assertEquals(expected, result)
        }

        @Test
        fun extractModifiedAndIssued() {
            val turtle =
                """
                @prefix dct:   <http://purl.org/dc/terms/> .
                @prefix dcat:  <http://www.w3.org/ns/dcat#> .
                @prefix foaf:  <http://xmlns.com/foaf/0.1/> .
                @prefix xsd:   <http://www.w3.org/2001/XMLSchema#> .

                <http://test.fellesdatakatalog.digdir.no/datasets/a1c680ca-62d7-34d5-aa4c-d39b5db033ae>
                    a                  dcat:CatalogRecord ;
                    dct:identifier     "a1c680ca-62d7-34d5-aa4c-d39b5db033ae" ;
                    foaf:primaryTopic  <https://testdirektoratet.no/model/dataset/0> .

                <https://testdirektoratet.no/model/dataset/0>
                    a                  dcat:Dataset ;
                    dct:issued         "2018-01-11T10:50:10.111Z"^^xsd:dateTime ;
                    dct:modified       "2020-02-22T12:52:20.222Z"^^xsd:dateTime .
                """.trimIndent()

            val expected =
                Dataset().also { dataset ->
                    dataset.id = "a1c680ca-62d7-34d5-aa4c-d39b5db033ae"
                    dataset.uri = "https://testdirektoratet.no/model/dataset/0"
                    dataset.issued = "2018-01-11T10:50:10.111Z"
                    dataset.modified = "2020-02-22T12:52:20.222Z"
                    dataset.type = ResourceType.datasets
                }

            val m = ModelFactory.createDefaultModel()
            m.read(StringReader(turtle), null, "TURTLE")
            val result = parser.parse(m, datasetIRI, fdkId)

            assertEquals(expected, result)
        }

        @Test
        fun extractDctAndAdmsIdentifiers() {
            val turtle =
                """
                @prefix dct:   <http://purl.org/dc/terms/> .
                @prefix dcat:  <http://www.w3.org/ns/dcat#> .
                @prefix foaf:  <http://xmlns.com/foaf/0.1/> .
                @prefix adms:  <http://www.w3.org/ns/adms#> .

                <http://test.fellesdatakatalog.digdir.no/datasets/a1c680ca-62d7-34d5-aa4c-d39b5db033ae>
                    a                  dcat:CatalogRecord ;
                    dct:identifier     "a1c680ca-62d7-34d5-aa4c-d39b5db033ae" ;
                    foaf:primaryTopic  <https://testdirektoratet.no/model/dataset/0> .

                <https://testdirektoratet.no/model/dataset/0>
                    a                  dcat:Dataset ;
                    dct:identifier     <https://dct-uri.no> , "dct-string" ;
                    adms:identifier    <https://adms-uri.no> , "adms-string" .
                """.trimIndent()

            val expectedDCT = listOf("dct-string", "https://dct-uri.no")
            val expectedADMS = listOf("adms-string", "https://adms-uri.no")

            val m = ModelFactory.createDefaultModel()
            m.read(StringReader(turtle), null, "TURTLE")
            val result = parser.parse(m, datasetIRI, fdkId)

            assertEquals(expectedDCT, result.identifier?.map { it.toString() }?.sorted())
            assertEquals(expectedADMS, result.admsIdentifier?.map { it.toString() }?.sorted())
        }

        @Test
        fun extractPagesAndLandingPages() {
            val turtle =
                """
                @prefix dct:   <http://purl.org/dc/terms/> .
                @prefix dcat:  <http://www.w3.org/ns/dcat#> .
                @prefix foaf:  <http://xmlns.com/foaf/0.1/> .

                <http://test.fellesdatakatalog.digdir.no/datasets/a1c680ca-62d7-34d5-aa4c-d39b5db033ae>
                    a                  dcat:CatalogRecord ;
                    dct:identifier     "a1c680ca-62d7-34d5-aa4c-d39b5db033ae" ;
                    foaf:primaryTopic  <https://testdirektoratet.no/model/dataset/0> .

                <https://testdirektoratet.no/model/dataset/0>
                    a                  dcat:Dataset ;
                    foaf:page          <https://page0.no> , <https://page1.no> ;
                    dcat:landingPage   <https://landing0.no> , <https://landing1.no> .
                """.trimIndent()

            val expectedPage = listOf("https://page0.no", "https://page1.no")
            val expectedLandingPage = listOf("https://landing0.no", "https://landing1.no")

            val m = ModelFactory.createDefaultModel()
            m.read(StringReader(turtle), null, "TURTLE")
            val result = parser.parse(m, datasetIRI, fdkId)

            assertEquals(expectedPage, result.page?.map { it.toString() }?.sorted())
            assertEquals(expectedLandingPage, result.landingPage?.map { it.toString() }?.sorted())
        }

        @Test
        fun extractKeywords() {
            val turtle =
                """
                @prefix dct:   <http://purl.org/dc/terms/> .
                @prefix dcat:  <http://www.w3.org/ns/dcat#> .
                @prefix foaf:  <http://xmlns.com/foaf/0.1/> .

                <http://test.fellesdatakatalog.digdir.no/datasets/a1c680ca-62d7-34d5-aa4c-d39b5db033ae>
                    a                  dcat:CatalogRecord ;
                    dct:identifier     "a1c680ca-62d7-34d5-aa4c-d39b5db033ae" ;
                    foaf:primaryTopic  <https://testdirektoratet.no/model/dataset/0> .

                <https://testdirektoratet.no/model/dataset/0>
                    a                  dcat:Dataset ;
                    dcat:keyword       "keyword0"@en , "keyword1"@en , "keyword2"@nn .
                """.trimIndent()

            val expectedKeywords =
                listOf(
                    LocalizedStrings().also { it.en = "keyword0" },
                    LocalizedStrings().also { it.en = "keyword1" },
                    LocalizedStrings().also { it.nn = "keyword2" },
                )

            val m = ModelFactory.createDefaultModel()
            m.read(StringReader(turtle), null, "TURTLE")
            val result = parser.parse(m, datasetIRI, fdkId)

            assertEquals(3, result.keyword.size)
            assertTrue { result.keyword.containsAll(expectedKeywords) }
        }

        @Test
        fun extractThemes() {
            val turtle =
                """
                @prefix dct:   <http://purl.org/dc/terms/> .
                @prefix dcat:  <http://www.w3.org/ns/dcat#> .
                @prefix foaf:  <http://xmlns.com/foaf/0.1/> .
                @prefix skos:   <http://www.w3.org/2004/02/skos/core#> .

                <http://test.fellesdatakatalog.digdir.no/datasets/a1c680ca-62d7-34d5-aa4c-d39b5db033ae>
                    a                  dcat:CatalogRecord ;
                    dct:identifier     "a1c680ca-62d7-34d5-aa4c-d39b5db033ae" ;
                    foaf:primaryTopic  <https://testdirektoratet.no/model/dataset/0> .

                <https://testdirektoratet.no/model/dataset/0>
                    a                  dcat:Dataset ;
                    dcat:theme         <http://publications.europa.eu/resource/authority/data-theme/TECH> ,
                                       <http://eurovoc.europa.eu/1338> , <https://psi.norge.no/los/tema/naring> .

                <http://publications.europa.eu/resource/authority/data-theme/TECH>
                    skos:prefLabel	"Vitskap og teknologi"@nn ;
                    skos:prefLabel	"Science and technology"@en ;
                    skos:prefLabel	"Vitenskap og teknologi"@nb ;
                    skos:prefLabel	"Vitenskap og teknologi"@no .

                <http://eurovoc.europa.eu/1338>
                    skos:prefLabel  "India"@en ;
                    <https://fellesdatakatalog.digdir.no/ontology/internal/themePath> "8367/1338" .

                <https://psi.norge.no/los/tema/naring>
                    skos:prefLabel     "Business"@en , "Næring"@nb , "Næring"@nn ;
                    <https://fellesdatakatalog.digdir.no/ontology/internal/themePath> "naring" .
                """.trimIndent()

            val expectedUris =
                listOf(
                    "http://eurovoc.europa.eu/1338",
                    "http://publications.europa.eu/resource/authority/data-theme/TECH",
                    "https://psi.norge.no/los/tema/naring",
                )
            val expectedDataTheme =
                listOf(
                    EuDataTheme().also { theme ->
                        theme.uri = "http://publications.europa.eu/resource/authority/data-theme/TECH"
                        theme.code = "TECH"
                        theme.title =
                            LocalizedStrings().also { title ->
                                title.no = "Vitenskap og teknologi"
                                title.nb = "Vitenskap og teknologi"
                                title.nn = "Vitskap og teknologi"
                                title.en = "Science and technology"
                            }
                    },
                )
            val expectedLos =
                listOf(
                    LosNode().also { theme ->
                        theme.uri = "https://psi.norge.no/los/tema/naring"
                        theme.code = "naring"
                        theme.losPaths = listOf("naring")
                        theme.isTema = true
                        theme.name =
                            LocalizedStrings().also { name ->
                                name.nb = "Næring"
                                name.nn = "Næring"
                                name.en = "Business"
                            }
                    },
                )
            val expectedEurovoc =
                listOf(
                    Eurovoc().also { theme ->
                        theme.uri = "http://eurovoc.europa.eu/1338"
                        theme.code = "1338"
                        theme.eurovocPaths = listOf("8367/1338")
                        theme.label =
                            LocalizedStrings().also { label ->
                                label.en = "India"
                            }
                    },
                )

            val m = ModelFactory.createDefaultModel()
            m.read(StringReader(turtle), null, "TURTLE")
            val result = parser.parse(m, datasetIRI, fdkId)

            assertEquals(expectedUris, result.themeUris?.map { it.toString() }?.sorted())
            assertEquals(expectedDataTheme, result.theme)
            assertEquals(expectedLos, result.losTheme)
            assertEquals(expectedEurovoc, result.eurovocThemes)
        }

        @Test
        fun extractTypeFrequencyProvenanceAndSpatial() {
            val turtle =
                """
                @prefix dct:   <http://purl.org/dc/terms/> .
                @prefix dcat:  <http://www.w3.org/ns/dcat#> .
                @prefix foaf:  <http://xmlns.com/foaf/0.1/> .
                @prefix skos:   <http://www.w3.org/2004/02/skos/core#> .
                @prefix at:    <http://publications.europa.eu/ontology/authority/> .
                @prefix dc:   <http://purl.org/dc/elements/1.1/> .

                <http://test.fellesdatakatalog.digdir.no/datasets/a1c680ca-62d7-34d5-aa4c-d39b5db033ae>
                    a                  dcat:CatalogRecord ;
                    dct:identifier     "a1c680ca-62d7-34d5-aa4c-d39b5db033ae" ;
                    foaf:primaryTopic  <https://testdirektoratet.no/model/dataset/0> .

                <https://testdirektoratet.no/model/dataset/0>
                    a                      dcat:Dataset ;
                    dct:spatial            <https://data.geonorge.no/administrativeEnheter/fylke/id/34> ;
                    dct:provenance         <http://data.brreg.no/datakatalog/provinens/nasjonal> ;
                    dct:accrualPeriodicity <http://publications.europa.eu/resource/authority/frequency/ANNUAL> ;
                    dct:type               <http://publications.europa.eu/resource/authority/dataset-type/TEST_DATA> ,
                                           <http://publications.europa.eu/resource/authority/dataset-type/CODE_LIST> ,
                                           <https://data.norge.no/vocabulary/high-value-dataset-type#eu-hvd> .

                <https://data.geonorge.no/administrativeEnheter/fylke/id/34>
                    a               dct:Location;
                    dct:identifier  "34";
                    dct:title       "Innlandet" .

                <http://data.brreg.no/datakatalog/provinens/nasjonal>
                    a                  skos:Concept;
                    at:authority-code      "NASJONAL";
                    skos:prefLabel     "Autoritativ kilde"@nn , "Autoritativ kilde"@nb , "Authoritativ source"@en .

                <http://publications.europa.eu/resource/authority/frequency/ANNUAL>
                    dc:identifier  "ANNUAL";
                    skos:prefLabel  "annual"@en , "årleg"@nn , "årlig"@nb , "årlig"@no .

                <http://publications.europa.eu/resource/authority/dataset-type/TEST_DATA>
                    dc:identifier   "TEST_DATA" ;
                    skos:prefLabel  "Testdata"@nn , "Test data"@en , "Testdata"@no , "Testdata"@nb .

                <http://publications.europa.eu/resource/authority/dataset-type/CODE_LIST>
                    skos:prefLabel  "Kodeliste"@nb .

                <https://data.norge.no/vocabulary/high-value-dataset-type#eu-hvd>
                    dct:identifier  "https://data.norge.no/vocabulary/high-value-dataset-type#eu-hvd" ;
                    skos:prefLabel  "Datasett av høg verdi (EU)"@nn , "High-value dataset (EU)"@en , "Datasett av høy verdi (EU)"@nb .
                """.trimIndent()

            val expectedSpatial =
                listOf(
                    ReferenceDataCode().apply {
                        uri = "https://data.geonorge.no/administrativeEnheter/fylke/id/34"
                        code = "34"
                        prefLabel =
                            LocalizedStrings().apply {
                                no = "Innlandet"
                            }
                    },
                )

            val expectedProvenance =
                ReferenceDataCode().apply {
                    uri = "http://data.brreg.no/datakatalog/provinens/nasjonal"
                    code = "NASJONAL"
                    prefLabel =
                        LocalizedStrings().apply {
                            nb = "Autoritativ kilde"
                            nn = "Autoritativ kilde"
                            en = "Authoritativ source"
                        }
                }

            val expectedFrequency =
                ReferenceDataCode().apply {
                    uri = "http://publications.europa.eu/resource/authority/frequency/ANNUAL"
                    code = "ANNUAL"
                    prefLabel =
                        LocalizedStrings().apply {
                            no = "årlig"
                            nb = "årlig"
                            nn = "årleg"
                            en = "annual"
                        }
                }

            val expectedType =
                ReferenceDataCode().apply {
                    uri = "http://publications.europa.eu/resource/authority/dataset-type/TEST_DATA"
                    code = "TEST_DATA"
                    prefLabel =
                        LocalizedStrings().apply {
                            no = "Testdata"
                            nb = "Testdata"
                            nn = "Testdata"
                            en = "Test data"
                        }
                }

            val expectedCodeListType =
                ReferenceDataCode().apply {
                    uri = "http://publications.europa.eu/resource/authority/dataset-type/CODE_LIST"
                    code = "CODE_LIST"
                    prefLabel =
                        LocalizedStrings().apply {
                            nb = "Kodeliste"
                        }
                }

            val expectedHighValueType =
                ReferenceDataCode().apply {
                    uri = "https://data.norge.no/vocabulary/high-value-dataset-type#eu-hvd"
                    code = "eu-hvd"
                    prefLabel =
                        LocalizedStrings().apply {
                            nb = "Datasett av høy verdi (EU)"
                            nn = "Datasett av høg verdi (EU)"
                            en = "High-value dataset (EU)"
                        }
                }

            val m = ModelFactory.createDefaultModel()
            m.read(StringReader(turtle), null, "TURTLE")
            val result = parser.parse(m, datasetIRI, fdkId)

            assertEquals(expectedSpatial, result.spatial)
            assertEquals(expectedProvenance, result.provenance)
            assertEquals(expectedFrequency, result.accrualPeriodicity)
            assertEquals(setOf(expectedType, expectedCodeListType, expectedHighValueType), result.dctType?.toSet())
        }

        @Test
        fun extractWasGeneratedBy() {
            val turtle =
                """
                @prefix dct:   <http://purl.org/dc/terms/> .
                @prefix dcat:  <http://www.w3.org/ns/dcat#> .
                @prefix foaf:  <http://xmlns.com/foaf/0.1/> .
                @prefix skos:  <http://www.w3.org/2004/02/skos/core#> .
                @prefix prov:  <http://www.w3.org/ns/prov#> .

                <http://test.fellesdatakatalog.digdir.no/datasets/a1c680ca-62d7-34d5-aa4c-d39b5db033ae>
                    a                  dcat:CatalogRecord ;
                    dct:identifier     "a1c680ca-62d7-34d5-aa4c-d39b5db033ae" ;
                    foaf:primaryTopic  <https://testdirektoratet.no/model/dataset/0> .

                <https://testdirektoratet.no/model/dataset/0>
                    a                    dcat:Dataset ;
                    prov:wasGeneratedBy  <https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user> ,
                                         <https://data.norge.no/vocabulary/provenance-activity-type#ai-creation> .

                <https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user>
                    dct:identifier  "https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user" ;
                    skos:prefLabel  "innhenting fra brukeren"@nb , "innhenting frå brukaren"@nn , "collecting from the user"@en .
                """.trimIndent()

            val expected =
                setOf(
                    ReferenceDataCode().apply {
                        uri = "https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user"
                        code = "collecting-from-user"
                        prefLabel =
                            LocalizedStrings().apply {
                                nb = "innhenting fra brukeren"
                                nn = "innhenting frå brukaren"
                                en = "collecting from the user"
                            }
                    },
                    ReferenceDataCode().apply {
                        uri = "https://data.norge.no/vocabulary/provenance-activity-type#ai-creation"
                        code = "ai-creation"
                    },
                )

            val m = ModelFactory.createDefaultModel()
            m.read(StringReader(turtle), null, "TURTLE")
            val result = parser.parse(m, datasetIRI, fdkId)

            assertEquals(expected, result.wasGeneratedBy?.toSet())
        }

        @Test
        fun extractsDatasetIgnoresSkolemizedURIs() {
            val turtle =
                """
                @prefix dcat:   <http://www.w3.org/ns/dcat#> .
                @prefix dct:    <http://purl.org/dc/terms/> .
                @prefix foaf:   <http://xmlns.com/foaf/0.1/> .
                @prefix vcard:  <http://www.w3.org/2006/vcard/ns#> .

                <https://data.norge.no/node/1702/.well-known/skolem/85cc8fc2-774d-3e54-8f93-deede7d8e9a9>
                    a               vcard:Organization;
                    vcard:hasEmail  <mailto:opendata@stavanger.kommune.no> .

                <https://data.norge.no/node/1702/.well-known/skolem/c4d02116-eee3-3e6f-80b5-c986f1cc6aba>
                    a                dcat:Distribution;
                    dct:description  "Tilgjengelig i JSON-format"@nb;
                    dct:license      <http://publications.europa.eu/resource/authority/licence/NLOD_2_0>;
                    dcat:accessURL   <https://open.stavanger.kommune.no/dataset/stoy-havn-og-cruise>;
                    dcat:mediaType   <https://www.iana.org/assignments/media-types/application/vnd.geo+json> .


                <http://test.fellesdatakatalog.digdir.no/datasets/a1c680ca-62d7-34d5-aa4c-d39b5db033ae>
                    a                  dcat:CatalogRecord ;
                    dct:identifier     "a1c680ca-62d7-34d5-aa4c-d39b5db033ae" ;
                    foaf:primaryTopic  <https://testdirektoratet.no/model/dataset/0> .
                
                <https://testdirektoratet.no/model/dataset/0>
                    a                       dcat:Dataset;
                    dct:title               "Støy havn og cruise"@nb;
                    dcat:contactPoint       <https://data.norge.no/node/1702/.well-known/skolem/85cc8fc2-774d-3e54-8f93-deede7d8e9a9> ;
                    dcat:distribution       <https://data.norge.no/node/1702/.well-known/skolem/c4d02116-eee3-3e6f-80b5-c986f1cc6aba> .
                """.trimIndent()

            val expectedDistribution =
                Distribution().apply {
                    description = LocalizedStrings().apply { nb = "Tilgjengelig i JSON-format" }
                    accessURL = listOf("https://open.stavanger.kommune.no/dataset/stoy-havn-og-cruise")
                    license =
                        listOf(UriWithLabelAndType().apply { uri = "http://publications.europa.eu/resource/authority/licence/NLOD_2_0" })
                }

            val expected =
                Dataset().apply {
                    id = "a1c680ca-62d7-34d5-aa4c-d39b5db033ae"
                    uri = "https://testdirektoratet.no/model/dataset/0"
                    title = LocalizedStrings().apply { nb = "Støy havn og cruise" }
                    distribution = listOf(expectedDistribution)
                    contactPoint = listOf(ContactPoint().apply { email = "opendata@stavanger.kommune.no" })
                    type = ResourceType.datasets
                }

            val m = ModelFactory.createDefaultModel()
            m.read(StringReader(turtle), null, "TURTLE")
            val result = parser.parse(m, datasetIRI, fdkId)

            assertEquals(expected, result)
        }
    }

    @Nested
    internal inner class V2 {
        val parser = DcatApNoV2Parser()
        val datasetIRI = "https://testdirektoratet.no/model/series/0"
        val fdkId = "b1c680cb-62d7-34d5-bb4c-d39b5db033be"

        @Test
        fun extractDatasetSeries() {
            val turtle =
                """
                @prefix dct:   <http://purl.org/dc/terms/> .
                @prefix dcat:  <http://www.w3.org/ns/dcat#> .
                @prefix foaf:  <http://xmlns.com/foaf/0.1/> .
                @prefix xsd:   <http://www.w3.org/2001/XMLSchema#> .

                <http://test.fellesdatakatalog.digdir.no/datasets/b1c680cb-62d7-34d5-bb4c-d39b5db033be>
                    a                  dcat:CatalogRecord ;
                    dct:identifier     "b1c680cb-62d7-34d5-bb4c-d39b5db033be" ;
                    foaf:primaryTopic  <https://testdirektoratet.no/model/series/0> .

                <https://testdirektoratet.no/model/dataset/0>
                    a               dcat:Dataset .

                <https://testdirektoratet.no/model/dataset/1>
                    a               dcat:Dataset ;
                    dcat:prev       <https://testdirektoratet.no/model/dataset/0> .

                <https://testdirektoratet.no/model/series/0>
                    a               dcat:Dataset , dcat:DatasetSeries ;
                    dcat:last       <https://testdirektoratet.no/model/dataset/1> .
                """.trimIndent()

            val expected =
                Dataset().also { dataset ->
                    dataset.id = "b1c680cb-62d7-34d5-bb4c-d39b5db033be"
                    dataset.uri = "https://testdirektoratet.no/model/series/0"
                    dataset.last = "https://testdirektoratet.no/model/dataset/1"
                    dataset.datasetsInSeries =
                        listOf("https://testdirektoratet.no/model/dataset/1", "https://testdirektoratet.no/model/dataset/0")
                    dataset.type = ResourceType.datasets
                    dataset.specializedType = DatasetType.datasetSeries
                }

            val m = ModelFactory.createDefaultModel()
            m.read(StringReader(turtle), null, "TURTLE")
            val result = parser.parse(m, datasetIRI, fdkId)

            assertEquals(expected, result)
        }
    }

    @Nested
    inner class DcatApNoV3 {
        val parser = DcatApNoV3Parser()
        val datasetIRI = "https://testdirektoratet.no/dataset/v3-test"
        val fdkId = "v3-test-fdk-id"

        @Test
        fun `parser extracts DCAT-AP-NO v3 dataset`() {
            val turtle =
                """
                @prefix dcat: <http://www.w3.org/ns/dcat#> .
                @prefix dct: <http://purl.org/dc/terms/> .
                @prefix foaf: <http://xmlns.com/foaf/0.1/> .
                @prefix vcard: <http://www.w3.org/2006/vcard/ns#> .
                @prefix xsd: <http://www.w3.org/2001/XMLSchema#> .
                @prefix skos: <http://www.w3.org/2004/02/skos/core#> .
                @prefix prov: <http://www.w3.org/ns/prov#> .
                @prefix dqv: <http://www.w3.org/ns/dqv#> .
                @prefix cpsvno: <https://data.norge.no/vocabulary/cpsvno#> .
                @prefix eli: <http://data.europa.eu/eli/ontology#> .
                @prefix adms: <http://www.w3.org/ns/adms#> .

                <http://test.fellesdatakatalog.digdir.no/datasets/$fdkId>
                    a dcat:CatalogRecord ;
                    dct:identifier "$fdkId" ;
                    foaf:primaryTopic <$datasetIRI> .

                <$datasetIRI>
                    a dcat:Dataset ;
                    dct:title "V3 Dataset"@nb , "V3 Dataset"@en ;
                    dct:description "A test dataset for DCAT-AP-NO v3.0"@nb ;
                    dct:publisher <https://organization-catalog.fellesdatakatalog.digdir.no/organizations/991825827> ;
                    dcat:theme <http://publications.europa.eu/resource/authority/data-theme/GOVE> ;
                    dcat:contactPoint [ vcard:fn "Testkontakt"@nb ; vcard:hasEmail <mailto:test@digdir.no> ] ;

                    dct:subject <https://example.org/concept/test> ;
                    dct:spatial <http://publications.europa.eu/resource/authority/country/NOR> ;
                    dcat:keyword "v3"@nb ;
                    dct:temporal [ dcat:startDate "2024-01-01"^^xsd:date ; dcat:endDate "2024-12-31"^^xsd:date ] ;
                    dct:accessRights <http://publications.europa.eu/resource/authority/access-right/PUBLIC> ;

                    prov:qualifiedAttribution [ prov:agent <https://example.org/contributor> ] ;
                    dcat:prev <https://example.org/dataset/v2> ;
                    dcat:inSeries <https://example.org/series/version-history> .

                <https://organization-catalog.fellesdatakatalog.digdir.no/organizations/991825827>
                    a foaf:Agent ;
                    dct:identifier "991825827" ;
                    foaf:name "Digitaliseringsdirektoratet"@nb .

                <https://example.org/dist/v3>
                    a dcat:Distribution ;
                    dcat:accessURL <https://example.org/data> .

                <https://example.org/sample>
                    a dcat:Distribution ;
                    dcat:accessURL <https://example.org/sample-data> .

                <https://example.org/series/version-history>
                    a dcat:DatasetSeries ;
                    dct:title "Version History"@en .
                """.trimIndent()

            val model = ModelFactory.createDefaultModel()
            model.read(StringReader(turtle), null, "TURTLE")

            val result = parser.parse(model, datasetIRI, fdkId)

            assertEquals("V3 Dataset", result.title?.nb)
            assertEquals("A test dataset for DCAT-AP-NO v3.0", result.description?.nb)
            assertEquals(listOf("http://publications.europa.eu/resource/authority/data-theme/GOVE"), result.themeUris)

            assertEquals(
                listOf(
                    ContactPoint().apply {
                        formattedName = LocalizedStrings().apply { nb = "Testkontakt" }
                        fullname = "Testkontakt"
                        email = "test@digdir.no"
                    },
                ),
                result.contactPoint,
            )

            assertEquals(listOf(Subject().apply { uri = "https://example.org/concept/test" }), result.subject)
            assertEquals(
                listOf(ReferenceDataCode().apply { uri = "http://publications.europa.eu/resource/authority/country/NOR" }),
                result.spatial,
            )
            assertEquals(listOf(LocalizedStrings().apply { nb = "v3" }), result.keyword)

            assertEquals("2024-01-01", result.temporal?.first()?.startDate)
            assertEquals("2024-12-31", result.temporal?.first()?.endDate)

            assertEquals(
                listOf(QualifiedAttribution().apply { agent = Organization().apply { uri = "https://example.org/contributor" } }),
                result.qualifiedAttributions,
            )

            assertEquals("https://example.org/dataset/v2", result.prev)
            assertEquals(
                InSeries().apply {
                    uri = "https://example.org/series/version-history"
                    title = LocalizedStrings().apply { en = "Version History" }
                },
                result.inSeries,
            )
        }
    }

    @Nested
    inner class HVD {
        val parser = HvdDcatApNoParser()
        val datasetIRI = "https://testdirektoratet.no/dataset/hvd-test"
        val fdkId = "hvd-test-fdk-id"

        @Test
        fun `parser extracts DCAT-AP-NO v3 dataset`() {
            val turtle =
                """
                @prefix dcat: <http://www.w3.org/ns/dcat#> .
                @prefix dct: <http://purl.org/dc/terms/> .
                @prefix foaf: <http://xmlns.com/foaf/0.1/> .
                @prefix dc:   <http://purl.org/dc/elements/1.1/>
                @prefix skos: <http://www.w3.org/2004/02/skos/core#> .
                @prefix dcatap: <http://data.europa.eu/r5r/> .

                <http://test.fellesdatakatalog.digdir.no/datasets/$fdkId>
                    a dcat:CatalogRecord ;
                    dct:identifier "$fdkId" ;
                    foaf:primaryTopic <$datasetIRI> .

                <$datasetIRI>
                    a dcat:Dataset ;
                    dct:title                       "High value dataset"@en ;
                    dct:description                 "A test dataset for HVD-DCAT-AP-NO"@en ;
                    dcatap:hvdCategory              <http://data.europa.eu/bna/c_a9135398> ;
                    dcatap:applicableLegislation    <http://data.europa.eu/eli/reg_impl/2023/138/oj> ;
                    dcat:distribution               <$datasetIRI/distribution> .

                <$datasetIRI/distribution>
                    a                               dcat:Distribution;
                    dct:description                 "HVD distribution"@en ;
                    dcatap:applicableLegislation    <http://data.europa.eu/eli/reg_impl/2023/138/oj> .

                <http://data.europa.eu/bna/c_a9135398>
                    dc:identifier  "c_a9135398";
                    skos:inScheme   <http://data.europa.eu/bna/asd487ae75> ;
                    skos:prefLabel  "Companies and company ownership"@en .
                """.trimIndent()

            val model = ModelFactory.createDefaultModel()
            model.read(StringReader(turtle), null, "TURTLE")

            val result = parser.parse(model, datasetIRI, fdkId)

            assertEquals("High value dataset", result.title?.en)
            assertEquals("A test dataset for HVD-DCAT-AP-NO", result.description?.en)
            assertEquals(
                listOf(LegalResource().apply { uri = "http://data.europa.eu/eli/reg_impl/2023/138/oj" }),
                result.applicableLegislation,
            )

            assertEquals(
                listOf(
                    ReferenceDataCode().apply {
                        uri = "http://data.europa.eu/bna/c_a9135398"
                        code = "c_a9135398"
                        prefLabel = LocalizedStrings().apply { en = "Companies and company ownership" }
                    },
                ),
                result.hvdCategory,
            )

            assertEquals(
                listOf(
                    Distribution().apply {
                        uri = "https://testdirektoratet.no/dataset/hvd-test/distribution"
                        description = LocalizedStrings().apply { en = "HVD distribution" }
                        applicableLegislation = listOf(LegalResource().apply { uri = "http://data.europa.eu/eli/reg_impl/2023/138/oj" })
                    },
                ),
                result.distribution,
            )
        }
    }
}
