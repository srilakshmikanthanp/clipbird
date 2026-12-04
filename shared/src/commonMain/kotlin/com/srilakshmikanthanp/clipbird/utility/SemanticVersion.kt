package com.srilakshmikanthanp.clipbird.utility

data class SemanticVersion(
  val major: Int,
  val minor: Int,
  val patch: Int,
) : Comparable<SemanticVersion> {
  init {
    require(major >= 0 && minor >= 0 && patch >= 0) { "Version components must be non-negative" }
  }

  override fun compareTo(other: SemanticVersion): Int = compareValuesBy(this, other, { it.major }, { it.minor }, { it.patch })

  override fun toString(): String = "$major.$minor.$patch"

  companion object {
    private val PATTERN = Regex("""^v?(\d+)\.(\d+)\.(\d+)$""")

    fun fromStringOrNull(value: String): SemanticVersion? = runCatching { fromString(value) }.getOrNull()

    fun fromString(value: String): SemanticVersion {
      val match = requireNotNull(PATTERN.matchEntire(value.trim())) { "Not a semantic version: $value" }
      val (major, minor, patch) = match.destructured.toList().map { requireNotNull(it.toIntOrNull()) { "Version component too large: $value" } }
      return SemanticVersion(major, minor, patch)
    }
  }
}
