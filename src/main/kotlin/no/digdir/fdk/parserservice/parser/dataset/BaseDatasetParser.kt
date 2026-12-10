package no.digdir.fdk.parserservice.parser.dataset

import no.digdir.fdk.model.ResourceType
import no.digdir.fdk.model.dataset.Dataset
import no.digdir.fdk.parserservice.extract.dataset.extractListOfQualifiedAttributions
import no.digdir.fdk.parserservice.extract.dataset.extractListOfQualityAnnotations
import no.digdir.fdk.parserservice.extract.dataset.extractListOfReferences
import no.digdir.fdk.parserservice.extract.dataset.extractListOfSubjects
import no.digdir.fdk.parserservice.extract.descriptionHtmlCleaner
import no.digdir.fdk.parserservice.extract.extractCatalogData
import no.digdir.fdk.parserservice.extract.extractEuDataTheme
import no.digdir.fdk.parserservice.extract.extractEurovoc
import no.digdir.fdk.parserservice.extract.extractListOfContactPoints
import no.digdir.fdk.parserservice.extract.extractListOfLegalResources
import no.digdir.fdk.parserservice.extract.extractListOfReferenceDataCodes
import no.digdir.fdk.parserservice.extract.extractListOfStandards
import no.digdir.fdk.parserservice.extract.extractListOfStrings
import no.digdir.fdk.parserservice.extract.extractListOfTemporal
import no.digdir.fdk.parserservice.extract.extractListOfUriWithLabel
import no.digdir.fdk.parserservice.extract.extractLocalizedStringList
import no.digdir.fdk.parserservice.extract.extractLocalizedStrings
import no.digdir.fdk.parserservice.extract.extractLosNode
import no.digdir.fdk.parserservice.extract.extractOrganization
import no.digdir.fdk.parserservice.extract.extractReferenceDataCode
import no.digdir.fdk.parserservice.extract.extractStringValue
import no.digdir.fdk.parserservice.extract.isEuDataThemeURI
import no.digdir.fdk.parserservice.extract.isEurovocURI
import no.digdir.fdk.parserservice.extract.isLosURI
import no.digdir.fdk.parserservice.extract.isSkolemizedURI
import no.digdir.fdk.parserservice.extract.listResources
import no.digdir.fdk.parserservice.parser.DatasetParserStrategy
import no.digdir.fdk.parserservice.vocabulary.ADMS
import no.digdir.fdk.parserservice.vocabulary.DCATAP
import no.digdir.fdk.parserservice.vocabulary.EUAT
import no.digdir.fdk.parserservice.vocabulary.PROV
import org.apache.jena.rdf.model.Resource
import org.apache.jena.sparql.vocabulary.FOAF
import org.apache.jena.vocabulary.DCAT
import org.apache.jena.vocabulary.DCTerms
import org.apache.jena.vocabulary.DC_11
import org.apache.jena.vocabulary.SKOS

/**
 * Abstract base class for DCAT-AP dataset parsers.
 *
 * This class provides common functionality for parsing DCAT-AP datasets
 * and serves as a foundation for version-specific implementations.
 * It handles the extraction of common dataset properties that are shared
 * across different DCAT-AP versions.
 *
 * Subclasses must implement the abstract methods to provide version-specific
 * configuration and parsing logic.
 *
 * @author FDK Team
 * @version 1.0.0
 * @since 1.0.0
 * @see DatasetParserStrategy
 * @see DcatApNoV1Parser
 */
abstract class BaseDatasetParser : DatasetParserStrategy {
    /**
     * Gets the default language for this parser version.
     *
     * @return The default language code (e.g., "no", "en")
     */
    protected abstract fun getDefaultLanguage(): String

    /**
     * Gets the version string for this parser.
     *
     * @return The version string (e.g., "1.1")
     */
    protected abstract fun getVersion(): String

    /**
     * Gets the source format identifier for this parser.
     *
     * @return The source format (e.g., "DCAT-AP-NO")
     */
    protected abstract fun getSourceFormat(): String

    /**
     * Gets a list of acceptable RDF types for harvested datasets.
     *
     * @return List of acceptable RDF types (e.g., [DCAT.Dataset])
     */
    protected abstract fun getAcceptableTypes(): List<Resource>

    /**
     * Adds common dataset values to the builder that are shared across all versions.
     *
     * This method extracts and sets common properties such as title, description,
     * publisher, themes, and other metadata that are consistent across DCAT-AP versions.
     *
     * @param datasetResource The RDF resource representing the dataset
     */
    protected fun Dataset.Builder.addCommonDatasetValues(datasetResource: Resource) {
        val formattedDescription = datasetResource.extractLocalizedStrings(DCTerms.description)

        setUri(datasetResource.uri)
        setCatalog(datasetResource.extractCatalogData(DCAT.dataset))

        setTitle(datasetResource.extractLocalizedStrings(DCTerms.title))
        setDescriptionFormatted(formattedDescription)
        setDescription(formattedDescription?.descriptionHtmlCleaner())
        setPublisher(datasetResource.extractOrganization(DCTerms.publisher))
        setIdentifier(datasetResource.extractListOfStrings(DCTerms.identifier))
        setAdmsIdentifier(datasetResource.extractListOfStrings(ADMS.identifier))
        setModified(datasetResource.extractStringValue(DCTerms.modified))
        setIssued(datasetResource.extractStringValue(DCTerms.issued))
        setLandingPage(datasetResource.extractListOfStrings(DCAT.landingPage))
        setPage(datasetResource.extractListOfStrings(FOAF.page))
        setAccessRights(datasetResource.extractReferenceDataCode(DCTerms.accessRights, DC_11.identifier, SKOS.prefLabel))
        setLanguage(datasetResource.extractListOfReferenceDataCodes(DCTerms.language, EUAT.authorityCode, SKOS.prefLabel))
        setKeyword(datasetResource.extractLocalizedStringList(DCAT.keyword))
        setReferences(datasetResource.extractListOfReferences())

        setContactPoint(datasetResource.extractListOfContactPoints())

        val themeResources =
            datasetResource
                .listResources(DCAT.theme)
                ?.filter { it.isURIResource && !isSkolemizedURI(it.uri) }
                ?.takeIf { it.isNotEmpty() }

        setThemeUris(themeResources?.map { it.uri })
        setTheme(themeResources?.filter { isEuDataThemeURI(it.uri) }?.mapNotNull { it.extractEuDataTheme() }?.takeIf { it.isNotEmpty() })
        setLosTheme(themeResources?.filter { isLosURI(it.uri) }?.mapNotNull { it.extractLosNode() }?.takeIf { it.isNotEmpty() })
        setEurovocThemes(themeResources?.filter { isEurovocURI(it.uri) }?.mapNotNull { it.extractEurovoc() }?.takeIf { it.isNotEmpty() })

        setAccrualPeriodicity(datasetResource.extractReferenceDataCode(DCTerms.accrualPeriodicity, DC_11.identifier, SKOS.prefLabel))
        setDctType(datasetResource.extractListOfReferenceDataCodes(DCTerms.type, DC_11.identifier, listOf("/", "#"), SKOS.prefLabel))
        setProvenance(datasetResource.extractReferenceDataCode(DCTerms.provenance, EUAT.authorityCode, SKOS.prefLabel))
        setWasGeneratedBy(
            datasetResource.extractListOfReferenceDataCodes(PROV.wasGeneratedBy, DC_11.identifier, listOf("#"), SKOS.prefLabel),
        )
        setSpatial(datasetResource.extractListOfReferenceDataCodes(DCTerms.spatial, DCTerms.identifier, DCTerms.title))
        setConformsTo(datasetResource.extractListOfStandards())
        setSubject(datasetResource.extractListOfSubjects())

        setType(ResourceType.datasets)
    }

    /**
     * Adds V3-specific dataset values to the builder.
     *
     * This method extracts and sets properties that are specific to DCAT-AP-NO v3.0,
     * including DCAT 3.0 temporal properties, quality annotations and applicable legislation.
     *
     * @param datasetResource The RDF resource representing the dataset
     */
    protected fun Dataset.Builder.addCommonV3DatasetValues(datasetResource: Resource) {
        setTemporal(datasetResource.extractListOfTemporal(DCTerms.temporal, DCAT.startDate, DCAT.endDate))

        setQualifiedAttributions(datasetResource.extractListOfQualifiedAttributions())
        setApplicableLegislation(datasetResource.extractListOfLegalResources(DCATAP.applicableLegislation))
        setQualityAnnotations(datasetResource.extractListOfQualityAnnotations())
    }
}
