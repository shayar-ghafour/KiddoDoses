package com.gibrsoz.kiddodose.data

import com.gibrsoz.kiddodose.data.model.DrugDataset
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsBytes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okio.ByteString.Companion.toByteString

/** Dataset schema the app understands. Remote files declaring a higher schema are ignored. */
const val APP_DATASET_SCHEMA = 1

/**
 * Remote host for manifest.json: the public KiddoDoses GitHub repo, raw file
 * serving (plan §10.3, decided: GitHub). Staged with tools/make_manifest.py
 * and uploaded to remote/. NOTE: this must be the manifest, not drugs.json —
 * pointing it at the dataset produces "bad manifest: fields [sha256, url,
 * size] are required". If blank, checks report [UpdateOutcome.NotConfigured].
 */
const val DEFAULT_MANIFEST_URL =
    "https://raw.githubusercontent.com/shayar-ghafour/KiddoDoses/master/remote/manifest.json"

/** Shared HttpClient; the engine (OkHttp/Darwin) resolves per platform from Gradle. */
fun createHttpClient(): HttpClient = HttpClient {}

/** Disk persistence for the cached remote dataset (implemented by [AppPrefs]). */
interface DatasetDiskStore {
    suspend fun readCached(): StoredDataset?
    suspend fun writeCached(json: String, version: String, updatedAtMs: Long, changelog: String)
    suspend fun clearCached()
}

data class StoredDataset(
    val json: String,
    val version: String,
    val updatedAtMs: Long,
    val changelog: String
)

/** Remote manifest pinning a dataset release (plan §7.2). */
@Serializable
data class DatasetManifest(
    val datasetVersion: String,
    val sha256: String,
    val url: String,
    val size: Long,
    val minAppSchema: Int = 1,
    val changelog: String = ""
)

/** Outcome of one update check. A rejected update always keeps the working dataset. */
sealed interface UpdateOutcome {
    data object NotConfigured : UpdateOutcome
    data object UpToDate : UpdateOutcome
    data class Updated(val version: String, val drugCount: Int) : UpdateOutcome
    data class Ignored(val reason: String) : UpdateOutcome
    data class Rejected(val reason: String) : UpdateOutcome
}

/** UI-facing update-check state for Settings. */
sealed interface UpdateStatus {
    data object Idle : UpdateStatus
    data object Checking : UpdateStatus
    data class Finished(val outcome: UpdateOutcome) : UpdateStatus
}

/** Versioned dataset display for Settings (§7.3). */
data class DatasetInfo(
    val version: String,
    val drugCount: Int,
    /** Null when showing the bundled file (never cached). */
    val updatedAtMs: Long?,
    val changelog: String
) {
    val isCached: Boolean get() = updatedAtMs != null
}

/** Dotted numeric comparison: negative if a < b, zero if equal, positive if a > b. */
internal fun compareDatasetVersions(a: String, b: String): Int {
    val pa = a.split(".").map { it.toIntOrNull() ?: 0 }
    val pb = b.split(".").map { it.toIntOrNull() ?: 0 }
    for (i in 0 until maxOf(pa.size, pb.size)) {
        val diff = pa.getOrElse(i) { 0 } - pb.getOrElse(i) { 0 }
        if (diff != 0) return diff
    }
    return 0
}

internal fun isVersionNewer(current: String, candidate: String): Boolean =
    compareDatasetVersions(candidate, current) > 0

/** Lowercase hex SHA-256 of the exact payload bytes (hash-pinned per §7.3). */
internal fun sha256Hex(bytes: ByteArray): String = bytes.toByteString().sha256().hex()

/** The manifest pins both hash and size; both must match before parsing. */
internal fun verifyPayload(bytes: ByteArray, expectedSha256: String, expectedSize: Long): Boolean {
    if (bytes.size.toLong() != expectedSize) return false
    return sha256Hex(bytes).equals(expectedSha256.trim(), ignoreCase = true)
}

private val lenientJson = Json { ignoreUnknownKeys = true; explicitNulls = false }

/** Machine-readable audit: reference *daily* dose (mg/kg/day) per drug id (plan §8). */
private val referenceDailyMgPerKg: Map<String, Pair<Double, Double>> = mapOf(
    "vancomycin" to (40.0 to 60.0),
    "erythromycin_125" to (50.0 to 50.0),
    "erythromycin_250" to (50.0 to 50.0),
    "keflex_125" to (25.0 to 50.0),
    "keflex_250" to (25.0 to 50.0),
    "bactrim" to (8.0 to 8.0),
    "cefodox" to (10.0 to 10.0),
    "amoxil_125" to (20.0 to 45.0),
    "amoxil_250" to (20.0 to 45.0),
    "coamoxiclav_312" to (25.0 to 45.0),
    "coamoxiclav_457" to (25.0 to 45.0),
    "ceftriaxone" to (50.0 to 100.0),
    "suprax" to (8.0 to 8.0),
    "amikacin_100" to (15.0 to 20.0),
    "amikacin_500" to (15.0 to 20.0),
    "garamycin" to (6.0 to 7.5),
    "adol_125" to (60.0 to 60.0),
    "adol_250" to (60.0 to 60.0)
)

/**
 * Kotlin mirror of tools/validate_drugs.py (§3.1 schema + §8 clinical lint).
 * Returns the error list; empty means the dataset is safe to swap in.
 * Never throws on hostile input — unparsable JSON is an error, not a crash.
 */
fun validateDatasetJson(json: String, appSchema: Int = APP_DATASET_SCHEMA): List<String> {
    val errors = mutableListOf<String>()
    val dataset: DrugDataset = try {
        lenientJson.decodeFromString(DrugDataset.serializer(), json)
    } catch (e: Exception) {
        return listOf("invalid JSON: ${e.message}")
    }
    if (dataset.schemaVersion > appSchema) {
        return listOf("unsupported schemaVersion ${dataset.schemaVersion} (app understands $appSchema)")
    }
    if (dataset.drugs.isEmpty()) errors += "drugs must be a non-empty array"
    val seenIds = mutableSetOf<String>()
    val seenGenericConc = mutableMapOf<String, String>()
    for (d in dataset.drugs) {
        val where = "drug id=${d.id}"
        if (d.id.isBlank()) {
            errors += "missing id"
            continue
        }
        if (!seenIds.add(d.id)) errors += "$where: duplicate id"
        if (d.generic.isBlank()) errors += "$where: missing generic"
        if (!d.source.url.startsWith("https://")) {
            errors += "$where: source.url is required and must be https://"
        }
        val conc = d.concentration
        if (conc.amountUnit !in setOf("mg", "g", "unit")) {
            errors += "$where: bad amountUnit '${conc.amountUnit}'"
        }
        if (conc.volumeUnit !in setOf("ml", "cc")) {
            errors += "$where: bad volumeUnit '${conc.volumeUnit}'"
        }
        if (conc.amount <= 0.0 || conc.volume <= 0.0) {
            errors += "$where: concentration amount/volume must be > 0"
        }
        val concKey = listOf(d.generic, conc.amount.toString(), conc.amountUnit,
            conc.volume.toString(), conc.volumeUnit).joinToString("|")
        val other = seenGenericConc[concKey]
        if (other != null) {
            errors += "$where: duplicate generic+concentration with $other"
        } else {
            seenGenericConc[concKey] = d.id
        }
        val dosing = d.dosing
        val bands = d.ageBands
        if (dosing != null) {
            if (dosing.basis != "PER_DAY" && dosing.basis != "PER_DOSE") {
                errors += "$where: dosing.basis is required and must be PER_DAY or PER_DOSE"
            }
            val mg = dosing.mgPerKg
            if (mg == null) {
                errors += "$where: dosing.mgPerKg is required"
            } else {
                if (mg.min <= 0.0) errors += "$where: dosing.mgPerKg.min must be > 0"
                if (mg.max != null && mg.max < mg.min) {
                    errors += "$where: dosing.mgPerKg.max < min"
                }
            }
            if (dosing.allowedIntervals.isEmpty()) {
                errors += "$where: dosing.allowedIntervals must be non-empty"
            } else {
                if (dosing.allowedIntervals.any { it <= 0 || it > 24 }) {
                    errors += "$where: allowedIntervals entries must be hours 1..24"
                }
                if (dosing.defaultInterval !in dosing.allowedIntervals) {
                    errors += "$where: defaultInterval must be a member of allowedIntervals"
                }
            }
            for ((name, cap) in listOf("maxPerDose" to dosing.maxPerDose,
                "maxPerDay" to dosing.maxPerDay, "maxPerKgPerDay" to dosing.maxPerKgPerDay)) {
                if (cap != null && cap <= 0.0) errors += "$where: dosing.$name must be > 0"
            }
            if (dosing.basis == "PER_DAY") {
                val ref = referenceDailyMgPerKg[d.id]
                val hi = mg?.max ?: mg?.min
                if (ref != null && mg != null && hi != null) {
                    if (hi > 1.5 * ref.second) {
                        errors += "$where: implied daily max $hi exceeds 1.5x reference (${ref.second})"
                    }
                    if (mg.min < 0.5 * ref.first) {
                        errors += "$where: implied daily min ${mg.min} below 0.5x reference (${ref.first})"
                    }
                }
                // No allowed interval may produce a per-dose figure above maxPerDose (10 kg probe).
                val mpd = dosing.maxPerDose
                if (mpd != null && hi != null) {
                    for (h in dosing.allowedIntervals) {
                        if (hi * h / 24.0 * 10.0 > mpd) {
                            errors += "$where: interval q${h}h exceeds maxPerDose at 10 kg"
                        }
                    }
                }
            }
        } else if (bands == null) {
            // Fixed-dose only: without weight or age dosing, an mg/ml concentration is
            // meaningless — fixed entries must use unit-based concentrations (nystatin).
            if (conc.amountUnit != "unit") {
                errors += "$where: fixed-dose entries must use unit-based concentrations"
            }
        }
        if (bands != null) {
            if (bands.isEmpty()) {
                errors += "$where: ageBands must be non-empty when present"
            } else {
                var prevTo: Int? = null
                var prevDose: Double? = null
                bands.forEachIndexed { j, b ->
                    if (b.fromMonths < 0) errors += "$where ageBands[$j]: fromMonths must be >= 0"
                    if (b.toMonths != null && b.toMonths <= b.fromMonths) {
                        errors += "$where ageBands[$j]: toMonths must be null or > fromMonths"
                    }
                    if (prevTo != null && b.fromMonths != prevTo) {
                        errors += "$where ageBands[$j]: gap/overlap (from ${b.fromMonths} != prev to $prevTo)"
                    }
                    if (prevDose != null && b.doseMl < prevDose) {
                        errors += "$where ageBands[$j]: doseMl decreases"
                    }
                    prevDose = b.doseMl
                    prevTo = b.toMonths
                    if (j == bands.lastIndex && b.toMonths != null && b.toMonths < 144) {
                        errors += "$where ageBands[$j]: final band should be open-ended"
                    }
                }
            }
        }
    }
    return errors
}

/** Relative display label for Settings (§7.3), e.g. "updated 2 days ago". */
internal fun relativeTimeLabel(nowMs: Long, thenMs: Long): String {
    val diffMs = nowMs - thenMs
    if (diffMs < 0) return "just now"
    val minutes = diffMs / 60_000
    if (minutes < 1) return "just now"
    if (minutes < 60) return "$minutes min ago"
    val hours = minutes / 60
    if (hours < 24) return if (hours == 1L) "1 hour ago" else "$hours hours ago"
    val days = hours / 24
    if (days < 30) return if (days == 1L) "1 day ago" else "$days days ago"
    val months = days / 30
    return if (months == 1L) "1 month ago" else "$months months ago"
}

/**
 * Offline-first remote dataset updater (plan §7): bundled → cached → remote.
 * Never replaces a working dataset with one that fails validation — any failure
 * keeps the current dataset and reports [UpdateOutcome.Rejected].
 */
class DatasetUpdater(
    private val client: HttpClient,
    private val store: DatasetDiskStore,
    private val manifestUrl: String = DEFAULT_MANIFEST_URL,
    private val appSchema: Int = APP_DATASET_SCHEMA,
    private val bundledLoader: suspend () -> DrugDataset = ::loadBundledDataset
) {
    private val _status = MutableStateFlow<UpdateStatus>(UpdateStatus.Idle)
    val status: StateFlow<UpdateStatus> = _status.asStateFlow()

    private val _dataset = MutableStateFlow<DrugDataset?>(null)
    val dataset: StateFlow<DrugDataset?> = _dataset.asStateFlow()

    private val _info = MutableStateFlow<DatasetInfo?>(null)
    val info: StateFlow<DatasetInfo?> = _info.asStateFlow()

    /** Cached dataset if present, else the bundled fallback. Emits into [dataset]/[info]. */
    suspend fun loadInitial() {
        val cached = try {
            store.readCached()
        } catch (_: Exception) {
            null
        }
        if (cached != null) {
            try {
                val parsed = parseDataset(cached.json)
                _dataset.value = parsed
                _info.value = DatasetInfo(
                    version = cached.version,
                    drugCount = parsed.drugs.size,
                    updatedAtMs = cached.updatedAtMs,
                    changelog = cached.changelog
                )
                return
            } catch (_: Exception) {
                // Corrupt cache: fall through to bundled (and drop the bad row lazily).
            }
        }
        val bundled = bundledLoader()
        _dataset.value = bundled
        _info.value = DatasetInfo(
            version = bundled.datasetVersion,
            drugCount = bundled.drugs.size,
            updatedAtMs = null,
            changelog = ""
        )
    }

    /** Background check per §7.2: manifest → compare → download → hash → size → validate → swap. */
    suspend fun checkForUpdates(): UpdateOutcome {
        if (manifestUrl.isBlank()) {
            val outcome = UpdateOutcome.NotConfigured
            _status.value = UpdateStatus.Finished(outcome)
            return outcome
        }
        _status.value = UpdateStatus.Checking
        val outcome = runCheck()
        _status.value = UpdateStatus.Finished(outcome)
        return outcome
    }

    private suspend fun runCheck(): UpdateOutcome {
        val manifestBytes = try {
            client.get(manifestUrl).bodyAsBytes()
        } catch (e: Exception) {
            return UpdateOutcome.Rejected("manifest fetch failed: ${e.message}")
        }
        val manifest: DatasetManifest = try {
            lenientJson.decodeFromString(DatasetManifest.serializer(), manifestBytes.decodeToString())
        } catch (e: Exception) {
            return UpdateOutcome.Rejected("bad manifest: ${e.message}")
        }
        if (manifest.minAppSchema > appSchema) {
            return UpdateOutcome.Ignored(
                "dataset needs app schema ${manifest.minAppSchema} (app has $appSchema)"
            )
        }
        val current = _info.value?.version
            ?: return UpdateOutcome.Rejected("no current dataset loaded")
        if (!isVersionNewer(current, manifest.datasetVersion)) return UpdateOutcome.UpToDate
        val payload = try {
            client.get(manifest.url).bodyAsBytes()
        } catch (e: Exception) {
            return UpdateOutcome.Rejected("download failed: ${e.message}")
        }
        if (!verifyPayload(payload, manifest.sha256, manifest.size)) {
            return UpdateOutcome.Rejected("hash or size mismatch — keeping current dataset")
        }
        val text = try {
            payload.decodeToString()
        } catch (e: Exception) {
            return UpdateOutcome.Rejected("bad payload encoding: ${e.message}")
        }
        val parsed: DrugDataset = try {
            parseDataset(text)
        } catch (e: Exception) {
            return UpdateOutcome.Rejected("unparsable dataset: ${e.message}")
        }
        if (parsed.schemaVersion > appSchema) {
            return UpdateOutcome.Ignored(
                "dataset schema ${parsed.schemaVersion} newer than app schema $appSchema"
            )
        }
        val errors = validateDatasetJson(text, appSchema)
        if (errors.isNotEmpty()) {
            return UpdateOutcome.Rejected("validation failed: ${errors.first()}")
        }
        return try {
            store.writeCached(text, manifest.datasetVersion, platformNowMillis(), manifest.changelog)
            _dataset.value = parsed
            _info.value = DatasetInfo(
                version = manifest.datasetVersion,
                drugCount = parsed.drugs.size,
                updatedAtMs = platformNowMillis(),
                changelog = manifest.changelog
            )
            UpdateOutcome.Updated(manifest.datasetVersion, parsed.drugs.size)
        } catch (e: Exception) {
            UpdateOutcome.Rejected("cache write failed: ${e.message}")
        }
    }

    /** Drop the cached remote file and return to the bundled dataset (§7.3). */
    suspend fun revertToBundled() {
        try {
            store.clearCached()
        } catch (_: Exception) {
            // Best effort; still swap the in-memory dataset back.
        }
        val bundled = bundledLoader()
        _dataset.value = bundled
        _info.value = DatasetInfo(
            version = bundled.datasetVersion,
            drugCount = bundled.drugs.size,
            updatedAtMs = null,
            changelog = ""
        )
        _status.value = UpdateStatus.Finished(UpdateOutcome.UpToDate)
    }
}
