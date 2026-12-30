// SPDX-FileCopyrightText: 2026 UltimateTunes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetunes.buildlogic

private val VERSION = Regex("""(\d+)\.(\d+)\.(\d+)""")

/** Google Play's (and therefore Android's practical) upper bound for a version code. */
private const val MAX_VERSION_CODE = 2_100_000_000L

/** The two-digit slot of MINOR, PATCH and the last number. */
private const val SLOT = 100

/** Keeps every version above the release candidates there were until December 2026. */
private const val FINAL = 99

/**
 * The Android version code of [version], the content of the repository's `VERSION` file
 * (`MAJOR.MINOR.PATCH`), so it never depends on dates or the machine:
 * `(MAJOR*10000 + MINOR*100 + PATCH)*100 + 99`. Same formula as `tools/version-code.sh`:
 * `1.0.0` -> 1000099.
 *
 * @throws IllegalArgumentException if [version] is not of that form or does not fit.
 */
fun versionCodeOf(version: String): Int {
    val match = requireNotNull(VERSION.matchEntire(version)) {
        "VERSION must be MAJOR.MINOR.PATCH: '$version'"
    }
    val (major, minor, patch) = match.destructured
    require(minor.toInt() < SLOT && patch.toInt() < SLOT) {
        "MINOR and PATCH must be below $SLOT: '$version'"
    }
    val base = major.toLong() * SLOT * SLOT + minor.toLong() * SLOT + patch.toLong()
    val code = base * SLOT + FINAL
    require(code <= MAX_VERSION_CODE) { "The version code of '$version' is too large" }
    return code.toInt()
}
