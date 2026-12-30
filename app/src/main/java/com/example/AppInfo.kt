package com.example

/**
 * Plain in-memory counter state held strictly in RAM.
 * Retained across configuration changes via [android.app.Activity.onRetainNonConfigurationInstance]
 * with zero disk, database, SharedPreferences, or Bundle writes.
 */
class CounterState(initialCount: Int = 0) {
  var count: Int = initialCount.coerceAtLeast(0)
    private set

  fun increment(): Int {
    if (count < Int.MAX_VALUE) {
      count += 1
    }
    return count
  }

  fun decrement(): Int {
    if (count > 0) {
      count -= 1
    }
    return count
  }

  fun reset(): Int {
    count = 0
    return count
  }
}

/**
 * Immutable snapshot of runtime application and device metadata.
 */
data class AppRuntimeInfo(
  val versionName: String,
  val versionCode: Long,
  val applicationId: String,
  val apiLevel: Int,
  val androidRelease: String,
  val buildType: String,
  val isDarkTheme: Boolean,
)

/**
 * Formats the version display consistently across the UI and unit tests.
 */
fun formatVersionName(rawVersionName: String?, versionCode: Long): String {
  val trimmed = rawVersionName?.trim().orEmpty()
  return if (trimmed.isNotEmpty()) trimmed else "v$versionCode"
}
