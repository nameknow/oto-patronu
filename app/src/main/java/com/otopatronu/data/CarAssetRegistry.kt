package com.otopatronu.data

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otopatronu.components.CarSilhouetteCanvas
import com.otopatronu.theme.OtoColors
import java.util.concurrent.ConcurrentHashMap

object CarAssetRegistry {
    const val MENTOR_NECMI_ASSET_KEY = "avatar_necmi"

    private val bitmapCache = ConcurrentHashMap<String, ImageBitmap>()
    private val missingAssets = ConcurrentHashMap.newKeySet<String>()

    fun bodyStyleFor(car: CarInstance): VehicleBodyStyle =
        CarCatalog.byId(car.specId)?.bodyStyle ?: defaultBodyStyleForSegment(car.segment)

    fun defaultBodyStyleForSegment(segment: VehicleSegment): VehicleBodyStyle = when (segment) {
        VehicleSegment.KLASIK -> VehicleBodyStyle.KLASIK_KUTU
        VehicleSegment.EKONOMI -> VehicleBodyStyle.HATCHBACK_YENI
        VehicleSegment.AILE_SEDAN -> VehicleBodyStyle.SEDAN_AILE
        VehicleSegment.SUV -> VehicleBodyStyle.SUV_COMPACT
        VehicleSegment.HAFIF_TICARI -> VehicleBodyStyle.PANELVAN
        VehicleSegment.SPOR_LUKS -> VehicleBodyStyle.COUPE
    }

    fun primaryAssetKey(bodyStyle: VehicleBodyStyle): String = when (bodyStyle) {
        VehicleBodyStyle.KLASIK_KUTU -> "car_klasik_sahin"
        VehicleBodyStyle.KLASIK_YUVARLAK -> "car_klasik_124"
        VehicleBodyStyle.HATCHBACK_ESKI -> "car_eko_clio"
        VehicleBodyStyle.HATCHBACK_YENI -> "car_eko_modern"
        VehicleBodyStyle.HATCHBACK_SPOR -> "car_hatch_sport"
        VehicleBodyStyle.SEDAN_KOMPAKT -> "car_sedan_kompakt"
        VehicleBodyStyle.SEDAN_AILE -> "car_sedan_aile"
        VehicleBodyStyle.SEDAN_EXEC -> "car_sedan_exec"
        VehicleBodyStyle.SUV_CROSSOVER -> "car_suv_crossover"
        VehicleBodyStyle.SUV_COMPACT -> "car_suv_compact"
        VehicleBodyStyle.SUV_LUX -> "car_suv_lux"
        VehicleBodyStyle.PANELVAN_KOMPAKT -> "car_ticari_fiorino"
        VehicleBodyStyle.PANELVAN -> "car_ticari_doblo"
        VehicleBodyStyle.PIKAP -> "car_ticari_pikap"
        VehicleBodyStyle.COUPE -> "car_spor_coupe"
        VehicleBodyStyle.SUPERCAR -> "car_spor_super"
    }

    fun fallbackAssetKey(bodyStyle: VehicleBodyStyle): String = when (bodyStyle) {
        VehicleBodyStyle.HATCHBACK_SPOR -> "car_eko_modern"
        VehicleBodyStyle.SEDAN_KOMPAKT -> "car_sedan_aile"
        VehicleBodyStyle.SUV_CROSSOVER -> "car_suv_compact"
        VehicleBodyStyle.PANELVAN_KOMPAKT -> "car_ticari_doblo"
        else -> primaryAssetKey(bodyStyle)
    }

    fun carAssetKey(spec: CarSpec): String = primaryAssetKey(spec.bodyStyle)

    fun carAssetKey(car: CarInstance): String = primaryAssetKey(bodyStyleFor(car))

    fun carFallbackAssetKey(spec: CarSpec): String = fallbackAssetKey(spec.bodyStyle)

    fun carFallbackAssetKey(car: CarInstance): String = fallbackAssetKey(bodyStyleFor(car))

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

    fun cachedAsset(key: String): ImageBitmap? = bitmapCache[key]

    fun loadCarAsset(context: Context, car: CarInstance): ImageBitmap? {
        val style = bodyStyleFor(car)
        val primary = primaryAssetKey(style)
        val fallback = fallbackAssetKey(style)
        return loadEmbeddedAsset(context, primary)
            ?: if (fallback != primary) loadEmbeddedAsset(context, fallback) else null
    }
}

@Composable
fun rememberAsyncEmbeddedAsset(
    primaryKey: String,
    fallbackKey: String? = null
): ImageBitmap? {
    val context = LocalContext.current
    val cached = remember(primaryKey, fallbackKey) {
        CarAssetRegistry.cachedAsset(primaryKey)
            ?: fallbackKey?.let { CarAssetRegistry.cachedAsset(it) }
    }
    val state = androidx.compose.runtime.produceState(
        initialValue = cached,
        key1 = primaryKey,
        key2 = fallbackKey
    ) {
        if (value == null) {
            value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                CarAssetRegistry.loadEmbeddedAsset(context, primaryKey)
                    ?: fallbackKey?.takeIf { it != primaryKey }?.let {
                        CarAssetRegistry.loadEmbeddedAsset(context, it)
                    }
            }
        }
    }
    return state.value
}

private val StudioBackdrop = Brush.radialGradient(
    colors = listOf(Color(0xFF232A35), Color(0xFF1B2028), Color(0xFF101318))
)

@Composable
fun CarPhotoBox(
    car: CarInstance,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    showColorBadge: Boolean = false,
    colorBadgeAlignment: Alignment = Alignment.TopStart
) {
    val context = LocalContext.current
    val style = remember(car.specId, car.segment) { CarAssetRegistry.bodyStyleFor(car) }
    val primaryKey = remember(style) { CarAssetRegistry.primaryAssetKey(style) }
    val fallbackKey = remember(style) { CarAssetRegistry.fallbackAssetKey(style) }
    val resId = remember(primaryKey, fallbackKey) {
        CarAssetRegistry.drawableResId(context, primaryKey).takeIf { it != 0 }
            ?: CarAssetRegistry.drawableResId(context, fallbackKey)
    }
    val embedded = if (resId == 0) {
        rememberAsyncEmbeddedAsset(primaryKey, fallbackKey)
    } else null

    Box(
        modifier = modifier.background(StudioBackdrop),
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

        if (showColorBadge) {
            PaintColorBadge(
                colorHex = car.colorHex,
                colorName = car.colorName,
                modifier = Modifier
                    .align(colorBadgeAlignment)
                    .padding(5.dp)
            )
        }
    }
}

@Composable
fun PaintColorBadge(
    colorHex: Long,
    colorName: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xD6101318))
            .border(0.75.dp, OtoColors.Border.copy(alpha = 0.9f), RoundedCornerShape(6.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(Color(colorHex))
                .border(0.75.dp, Color.White.copy(alpha = 0.6f), CircleShape)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = colorName,
            style = MaterialTheme.typography.labelSmall.copy(
                color = OtoColors.TextPrimary,
                fontSize = 8.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
    val embedded = if (resId == 0) {
        rememberAsyncEmbeddedAsset(key, "stage_1")
    } else null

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
