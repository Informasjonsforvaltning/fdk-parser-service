package no.digdir.fdk.parserservice.extract.dataset

import no.digdir.fdk.model.ReferenceDataCode
import no.digdir.fdk.parserservice.extract.extractListOfReferenceDataCodes
import no.digdir.fdk.parserservice.extract.extractLocalizedStrings
import no.digdir.fdk.parserservice.extract.extractURIStringValue
import no.digdir.fdk.parserservice.extract.listResources
import no.digdir.fdk.parserservice.vocabulary.PROV
import org.apache.jena.rdf.model.Resource
import org.apache.jena.vocabulary.DCTerms
import org.apache.jena.vocabulary.SKOS

/**
 * Extracts prov:wasGeneratedBy as values from the provenance-activity-type vocabulary, using the URI fragment as code.
 */
fun Resource.extractProvenanceActivityTypes(): List<ReferenceDataCode>? =
    extractListOfReferenceDataCodes(PROV.wasGeneratedBy, "#", SKOS.prefLabel)

/**
 * Extracts prov:wasGeneratedBy as generic prov:Activity resources, without assuming a controlled vocabulary.
 */
fun Resource.extractListOfActivities(): List<ReferenceDataCode>? = listResources(PROV.wasGeneratedBy)
    ?.mapNotNull { it.buildActivity() }
    ?.takeIf { it.isNotEmpty() }

private fun Resource.buildActivity(): ReferenceDataCode? {
    val uri = extractURIStringValue()
    val label = extractLocalizedStrings(SKOS.prefLabel) ?: extractLocalizedStrings(DCTerms.title)

    return if (uri == null && label == null) {
        null
    } else {
        ReferenceDataCode
            .newBuilder()
            .setUri(uri)
            .setCode(uri?.split("/", "#")?.lastOrNull()?.takeIf { it.isNotBlank() && it != uri })
            .setPrefLabel(label)
            .build()
    }
}
