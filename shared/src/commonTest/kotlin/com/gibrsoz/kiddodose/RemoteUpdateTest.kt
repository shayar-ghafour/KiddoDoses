package com.gibrsoz.kiddodose

import com.gibrsoz.kiddodose.data.DatasetDiskStore
import com.gibrsoz.kiddodose.data.DatasetManifest
import com.gibrsoz.kiddodose.data.DatasetUpdater
import com.gibrsoz.kiddodose.data.StoredDataset
import com.gibrsoz.kiddodose.data.UpdateOutcome
import com.gibrsoz.kiddodose.data.UpdateStatus
import com.gibrsoz.kiddodose.data.compareDatasetVersions
import com.gibrsoz.kiddodose.data.isVersionNewer
import com.gibrsoz.kiddodose.data.parseDataset
import com.gibrsoz.kiddodose.data.relativeTimeLabel
import com.gibrsoz.kiddodose.data.sha256Hex
import com.gibrsoz.kiddodose.data.validateDatasetJson
import com.gibrsoz.kiddodose.data.verifyPayload
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RemoteUpdateTest {

    private class FakeStore : DatasetDiskStore {
        var row: StoredDataset? = null
        override suspend fun readCached(): StoredDataset? = row
        override suspend fun writeCached(json: String, version: String, updatedAtMs: Long, changelog: String) {
            row = StoredDataset(json, version, updatedAtMs, changelog)
        }
        override suspend fun clearCached() {
            row = null
        }
    }

    private fun vancoJson(version: String): String = """
    {
      "schemaVersion": 1,
      "datasetVersion": "$version",
      "generated": "2026-12-13",
      "drugs": [
        {
          "id": "vanco",
          "generic": "Vancomycin",
          "brand": null,
          "category": "INJECTION",
          "form": "VIAL",
          "route": "IV infusion",
          "frequency": "Every 8 hours",
          "concentration": {"amount": 500.0, "amountUnit": "mg", "volume": 5.0, "volumeUnit": "cc"},
          "dosing": {"basis": "PER_DAY", "mgPerKg": {"min": 40.0, "max": 60.0},
                     "allowedIntervals": [8], "defaultInterval": 8,
                     "maxPerDose": 1000.0, "maxPerDay": 2000.0, "maxPerKgPerDay": 60.0},
          "indications": [{"label": "Standard", "mgPerKg": {"min": 40.0, "max": 60.0}, "default": true}],
          "ageBands": null,
          "source": {"title": "WMC", "url": "https://iris.who.int/handle/10665/44309",
                     "reviewed": "2026-12-12", "reviewer": "medic"},
          "notes": null,
          "dilution": null
        },
        {
          "id": "zinc",
          "generic": "Zinc Sulfate",
          "brand": null,
          "category": "SYRUP",
          "form": "SYRUP",
          "route": "Oral",
          "frequency": "Once daily",
          "concentration": {"amount": 10.0, "amountUnit": "mg", "volume": 5.0, "volumeUnit": "ml"},
          "dosing": null,
          "indications": [],
          "ageBands": [
            {"label": "Under 6 months", "fromMonths": 0, "toMonths": 6, "doseMl": 5.0},
            {"label": "6 months and over", "fromMonths": 6, "toMonths": null, "doseMl": 10.0}
          ],
          "source": {"title": "WPB", "url": "https://iris.who.int/handle/10665/44774",
                     "reviewed": "2026-12-12", "reviewer": "medic"},
          "notes": null,
          "dilution": null
        }
      ]
    }
    """.trimIndent()

    private val oldJson = vancoJson("2026.12.12")
    private val newJson = vancoJson("2026.12.13")

    private fun updater(
        store: FakeStore,
        manifest: DatasetManifest?,
        payload: ByteArray,
        manifestUrl: String = "https://example.com/manifest.json"
    ): DatasetUpdater {
        val client = HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    when (request.url.encodedPath) {
                        "/manifest.json" -> {
                            val m = manifest ?: error("no manifest configured")
                            respond(
                                Json.encodeToString(DatasetManifest.serializer(), m),
                                headers = headersOf(HttpHeaders.ContentType, "application/json")
                            )
                        }
                        "/drugs.json" -> respond(payload)
                        else -> error("unexpected request ${request.url}")
                    }
                }
            }
        }
        return DatasetUpdater(
            client = client,
            store = store,
            manifestUrl = manifestUrl,
            bundledLoader = { parseDataset(oldJson) }
        )
    }

    private fun manifestFor(payload: ByteArray, version: String = "2026.12.13"): DatasetManifest =
        DatasetManifest(
            datasetVersion = version,
            sha256 = sha256Hex(payload),
            url = "https://example.com/drugs.json",
            size = payload.size.toLong(),
            minAppSchema = 1,
            changelog = "test changelog"
        )

    @Test
    fun versionCompare_ordersDottedVersions() = runTest {
        assertTrue(compareDatasetVersions("2026.12.12", "2026.12.13") < 0)
        assertEquals(0, compareDatasetVersions("2026.12.12", "2026.12.12"))
        assertTrue(compareDatasetVersions("2026.12.13", "2026.12.12") > 0)
        assertTrue(compareDatasetVersions("2026.9", "2026.12.1") < 0)
        assertTrue(isVersionNewer("2026.12.12", "2026.12.13"))
        assertFalse(isVersionNewer("2026.12.13", "2026.12.13"))
        assertFalse(isVersionNewer("2026.12.13", "2026.12.12"))
    }

    @Test
    fun verifyPayload_acceptsExactBytesOnly() = runTest {
        val bytes = newJson.encodeToByteArray()
        val sha = sha256Hex(bytes)
        assertEquals(64, sha.length)
        assertTrue(verifyPayload(bytes, sha, bytes.size.toLong()))
        assertTrue(verifyPayload(bytes, sha.uppercase(), bytes.size.toLong()))
        val tampered = bytes.copyOf().also { it[10] = (it[10] + 1).toByte() }
        assertFalse(verifyPayload(tampered, sha, tampered.size.toLong()))
        assertFalse(verifyPayload(bytes, sha, bytes.size.toLong() + 1))
    }

    @Test
    fun validateDataset_acceptsValidSample() = runTest {
        assertEquals(emptyList(), validateDatasetJson(newJson))
    }

    @Test
    fun validateDataset_rejectsBadRows() = runTest {
        val noHttps = newJson.replace(
            "https://iris.who.int/handle/10665/44309", "http://example.com/x")
        assertTrue(validateDatasetJson(noHttps).any { it.contains("https") })

        val badBasis = newJson.replace("\"basis\": \"PER_DAY\"", "\"basis\": \"PER_YEAR\"")
        assertTrue(validateDatasetJson(badBasis).any { it.contains("basis") })

        val emptyIntervals = newJson.replace("\"allowedIntervals\": [8]", "\"allowedIntervals\": []")
        assertTrue(validateDatasetJson(emptyIntervals).any { it.contains("allowedIntervals") })

        val dupId = newJson.replace("\"id\": \"zinc\"", "\"id\": \"vanco\"")
        assertTrue(validateDatasetJson(dupId).any { it.contains("duplicate id") })

        val futureSchema = newJson.replace("\"schemaVersion\": 1", "\"schemaVersion\": 2")
        assertTrue(validateDatasetJson(futureSchema).any { it.contains("schema") })

        val fixedMg = """
        {"schemaVersion": 1, "datasetVersion": "x", "generated": "x", "drugs": [{
          "id": "tonic", "generic": "Tonic", "category": "SYRUP", "form": "SYRUP",
          "route": "Oral", "frequency": "Daily",
          "concentration": {"amount": 1.0, "amountUnit": "mg", "volume": 1.0, "volumeUnit": "ml"},
          "dosing": null, "indications": [], "ageBands": null,
          "source": {"title": "t", "url": "https://example.com/", "reviewed": "", "reviewer": ""},
          "notes": null, "dilution": null }]}
        """.trimIndent()
        assertTrue(validateDatasetJson(fixedMg).any { it.contains("fixed-dose") })

        val overdose = newJson.replace(
            "\"id\": \"vanco\"", "\"id\": \"vancomycin\"")
            .replace("\"min\": 40.0, \"max\": 60.0", "\"min\": 40.0, \"max\": 100.0")
        assertTrue(validateDatasetJson(overdose).any { it.contains("1.5x") })
    }

    @Test
    fun check_newerValid_swapsAndCaches() = runTest {
        val store = FakeStore()
        store.row = StoredDataset(oldJson, "2026.12.12", 0L, "")
        val payload = newJson.encodeToByteArray()
        val u = updater(store, manifestFor(payload), payload)
        u.loadInitial()
        assertEquals("2026.12.12", u.info.value?.version)

        val outcome = u.checkForUpdates()
        assertEquals(UpdateOutcome.Updated("2026.12.13", 2), outcome)
        assertEquals("2026.12.13", u.dataset.value?.datasetVersion)
        assertEquals("2026.12.13", store.row?.version)
        assertEquals("test changelog", store.row?.changelog)
        assertEquals("2026.12.13", u.info.value?.version)
        assertEquals(2, u.info.value?.drugCount)
        assertTrue(u.status.value is UpdateStatus.Finished)
    }

    @Test
    fun check_tamperedHash_rejectedAndKeepsCurrent() = runTest {
        val store = FakeStore()
        store.row = StoredDataset(oldJson, "2026.12.12", 0L, "")
        val payload = newJson.encodeToByteArray()
        val badManifest = manifestFor(payload).copy(sha256 = sha256Hex("something else".encodeToByteArray()))
        val u = updater(store, badManifest, payload)
        u.loadInitial()

        val outcome = u.checkForUpdates()
        assertTrue(outcome is UpdateOutcome.Rejected)
        assertTrue(outcome.reason.contains("hash"))
        assertEquals("2026.12.12", u.dataset.value?.datasetVersion)
        assertEquals("2026.12.12", store.row?.version)
    }

    @Test
    fun check_sameVersion_isUpToDate() = runTest {
        val store = FakeStore()
        store.row = StoredDataset(newJson, "2026.12.13", 0L, "")
        val payload = newJson.encodeToByteArray()
        val u = updater(store, manifestFor(payload, "2026.12.13"), payload)
        u.loadInitial()

        assertEquals(UpdateOutcome.UpToDate, u.checkForUpdates())
        assertEquals("2026.12.13", u.dataset.value?.datasetVersion)
    }

    @Test
    fun check_minAppSchemaTooNew_isIgnored() = runTest {
        val store = FakeStore()
        store.row = StoredDataset(oldJson, "2026.12.12", 0L, "")
        val payload = newJson.encodeToByteArray()
        val manifest = manifestFor(payload).copy(minAppSchema = 99)
        val u = updater(store, manifest, payload)
        u.loadInitial()

        val outcome = u.checkForUpdates()
        assertTrue(outcome is UpdateOutcome.Ignored)
        assertEquals("2026.12.12", u.dataset.value?.datasetVersion)
        // Never downloaded: the cached row is untouched.
        assertEquals("2026.12.12", store.row?.version)
    }

    @Test
    fun check_manifestShapedLikeDataset_isRejectedNotCrashing() = runTest {
        val store = FakeStore()
        store.row = StoredDataset(oldJson, "2026.12.12", 0L, "")
        // Regression: the manifest URL once pointed at drugs.json itself.
        // Missing sha256/url/size must reject cleanly and keep the dataset.
        val client = HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    when (request.url.encodedPath) {
                        "/manifest.json" -> respond(oldJson)
                        else -> error("unexpected request ${request.url}")
                    }
                }
            }
        }
        val u = DatasetUpdater(client, store,
            manifestUrl = "https://example.com/manifest.json",
            bundledLoader = { parseDataset(oldJson) })
        u.loadInitial()

        val outcome = u.checkForUpdates()
        assertTrue(outcome is UpdateOutcome.Rejected)
        assertTrue(outcome.reason.contains("bad manifest"))
        assertEquals("2026.12.12", u.dataset.value?.datasetVersion)
    }

    @Test
    fun check_blankManifestUrl_reportsNotConfigured() = runTest {
        val store = FakeStore()
        val exploding = HttpClient(MockEngine) {
            engine { addHandler { error("must not hit network") } }
        }
        val u = DatasetUpdater(exploding, store, manifestUrl = "",
            bundledLoader = { parseDataset(oldJson) })
        u.loadInitial()
        assertEquals(UpdateOutcome.NotConfigured, u.checkForUpdates())
    }

    @Test
    fun revert_clearsCacheAndRestoresBundled() = runTest {
        val store = FakeStore()
        store.row = StoredDataset(newJson, "2026.12.13", 123L, "x")
        val u = updater(store, null, ByteArray(0))
        u.loadInitial()
        assertEquals("2026.12.13", u.info.value?.version)

        u.revertToBundled()
        assertEquals(null, store.row)
        assertEquals("2026.12.12", u.dataset.value?.datasetVersion)
        assertEquals(false, u.info.value?.isCached)
    }

    @Test
    fun relativeTime_formats() = runTest {
        val now = 1_700_000_000_000L
        assertEquals("just now", relativeTimeLabel(now, now))
        assertEquals("just now", relativeTimeLabel(now, now - 30_000))
        assertEquals("just now", relativeTimeLabel(now, now + 60_000))
        assertEquals("5 min ago", relativeTimeLabel(now, now - 5 * 60_000))
        assertEquals("1 hour ago", relativeTimeLabel(now, now - 3_600_000))
        assertEquals("3 hours ago", relativeTimeLabel(now, now - 3 * 3_600_000))
        assertEquals("1 day ago", relativeTimeLabel(now, now - 24 * 3_600_000))
        assertEquals("2 days ago", relativeTimeLabel(now, now - 2 * 24 * 3_600_000))
        assertEquals("2 months ago", relativeTimeLabel(now, now - 60L * 24 * 3_600_000))
    }
}
