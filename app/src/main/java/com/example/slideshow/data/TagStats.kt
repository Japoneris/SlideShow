package com.example.slideshow.data

/**
 * Tag counters shown in the tag settings.
 *
 * [onDeviceCount] and [orphanCount] stay null while the hashes of the images on
 * the device are unknown (still being computed, or no image loaded at all), so the
 * UI can say "checking" instead of reporting a wrong zero.
 */
data class TagStats(
    val taggedCount: Int,
    val onDeviceCount: Int? = null,
    val orphanCount: Int? = null
)

/**
 * Pure statistics over the hashes that carry a tag: how many of them match an
 * image present on the device, and how many are left over (a tag kept for a photo
 * that is no longer in the selected folders).
 *
 * [deviceHashes] is null while it is unavailable; a non-null but empty set means
 * the device genuinely has no matching image.
 */
fun tagStats(taggedHashes: Collection<String>, deviceHashes: Set<String>?): TagStats {
    if (deviceHashes == null) return TagStats(taggedHashes.size)
    val onDevice = taggedHashes.count { it in deviceHashes }
    return TagStats(
        taggedCount = taggedHashes.size,
        onDeviceCount = onDevice,
        orphanCount = taggedHashes.size - onDevice
    )
}
