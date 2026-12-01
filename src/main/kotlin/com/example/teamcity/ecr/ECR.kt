package com.example.teamcity.ecr

import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.ecr.EcrClient
import software.amazon.awssdk.services.ecr.model.ListImagesRequest
import software.amazon.awssdk.services.ecr.model.TagStatus

/**
 * Mirrors the customer's ECR.kt: EcrClient is touched from the object's static
 * initializer, so a missing SDK jar fails with
 * NoClassDefFoundError: software/amazon/awssdk/services/ecr/EcrClient at ECR.<clinit>.
 */
object ECR {
    // Loads EcrClient during <clinit> without any network call.
    val knownRegions: Int = EcrClient.serviceMetadata().regions().size

    private var region: Region = Region.EU_WEST_1
    private val client: EcrClient by lazy { EcrClient.builder().region(region).build() }

    fun region(name: String): ECR = apply { region = Region.of(name) }

    /** Lists tagged images in [repository]. Needs AWS credentials and network access. */
    fun tags(repository: String): List<String> =
        client.listImagesPaginator(
            ListImagesRequest.builder()
                .repositoryName(repository)
                .filter { it.tagStatus(TagStatus.TAGGED) }
                .build()
        ).imageIds().mapNotNull { it.imageTag() }.sorted()
}

/**
 * Like the customer's DockerSteps.namesAndTags(): returns tags from ECR when [lookup]
 * is true, otherwise [fallback]. Either way ECR is initialized, so EcrClient is loaded.
 */
fun namesAndTags(repository: String, lookup: Boolean = false, fallback: List<String> = listOf("latest", "stable")): List<String> {
    println("EcrClient loaded OK (${ECR.knownRegions} regions known)")
    return if (lookup) ECR.tags(repository) else fallback
}
