package com.gibrsoz.kiddodose.data

import com.gibrsoz.kiddodose.data.model.DrugDataset
import kiddodose.shared.generated.resources.Res

/** Reads the bundled drugs.json from composeResources (unconditional offline fallback). */
suspend fun loadBundledDataset(): DrugDataset {
    val bytes = Res.readBytes("files/drugs.json")
    return parseDataset(bytes.decodeToString())
}
