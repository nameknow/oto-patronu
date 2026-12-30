package com.otopatronu.data

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.otopatronu.components.CarSilhouetteCanvas
import com.otopatronu.theme.OtoColors
import java.util.concurrent.ConcurrentHashMap

object CarAssetRegistry {
    private val bitmapCache = ConcurrentHashMap<String, ImageBitmap>()
    private val missingAssets = ConcurrentHashMap.newKeySet<String>()

    fun carAssetKey(car: CarInstance): String {
        val num = car.specId.substringAfterLast('_', "1").toIntOrNull() ?: 1
        val upperHalf = num >= 7
        return when (car.segment) {
            VehicleSegment.KLASIK -> if (upperHalf) "car_klasik_124" else "car_klasik_sahin"
            VehicleSegment.EKONOMI -> if (upperHalf) "car_eko_modern" else "car_eko_clio"
            VehicleSegment.AILE_SEDAN -> if (upperHalf) "car_sedan_exec" else "car_sedan_aile"
            VehicleSegment.SUV -> if (upperHalf) "car_suv_lux" else "car_suv_compact"
            VehicleSegment.HAFIF_TICARI -> if (upperHalf) "car_ticari_pikap" else "car_ticari_doblo"
            VehicleSegment.SPOR_LUKS -> if (upperHalf) "car_spor_super" else "car_spor_coupe"
        }
    }

    fun stageAssetKey(level: Int): String = "stage_${level.coerceIn(1, 5)}"

    fun drawableResId(context: Context, key: String): Int =
        context.resources.getIdentifier(key, "drawable", context.packageName)

    fun loadEmbeddedAsset(context: Context, key: String): ImageBitmap? {
        bitmapCache[key]?.let { return it }
        if (missingAssets.contains(key)) return null
        return runCatching {
            val b64Text = context.assets.open("img/$key.webp.b64").bufferedReader().use { it.readText().trim() }
            val bytes = Base64.decode(b64Text, Base64.DEFAULT)
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            bmp.asImageBitmap().also { bitmapCache[key] = it }
        }.getOrElse {
            missingAssets.add(key)
            null
        }
    }
}

@Composable
fun CarPhotoBox(
    car: CarInstance,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val key = remember(car.specId, car.segment) { CarAssetRegistry.carAssetKey(car) }
    val resId = remember(key) { CarAssetRegistry.drawableResId(context, key) }
    val embedded = remember(key, resId) {
        if (resId == 0) CarAssetRegistry.loadEmbeddedAsset(context, key) else null
    }

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(OtoColors.Elevated, OtoColors.Surface))
        ),
        contentAlignment = Alignment.Center
    ) {
        when {
            resId != 0 -> Image(
                painter = painterResource(id = resId),
                contentDescription = "${car.brand} ${car.model}",
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
            embedded != null -> Image(
                bitmap = embedded,
                contentDescription = "${car.brand} ${car.model}",
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
            else -> CarSilhouetteCanvas(
                segment = car.segment,
                paintColorHex = car.colorHex,
                hasSportPackage = car.hasSportPackage,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun ShowroomPhotoBox(
    level: Int,
    modifier: Modifier = Modifier,
    fallback: @Composable () -> Unit
) {
    val context = LocalContext.current
    val key = remember(level) { CarAssetRegistry.stageAssetKey(level) }
    val resId = remember(key) { CarAssetRegistry.drawableResId(context, key) }
    val embedded = remember(key, resId) {
        if (resId == 0) {
            CarAssetRegistry.loadEmbeddedAsset(context, key)
                ?: CarAssetRegistry.loadEmbeddedAsset(context, "stage_1")
        } else null
    }

    Box(modifier = modifier) {
        when {
            resId != 0 -> Image(
                painter = painterResource(id = resId),
                contentDescription = "Galeri Seviye $level",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            embedded != null -> Image(
                bitmap = embedded,
                contentDescription = "Galeri Seviye $level",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            else -> fallback()
        }
    }
}
