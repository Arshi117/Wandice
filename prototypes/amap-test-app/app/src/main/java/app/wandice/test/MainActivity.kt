package app.wandice.test

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.amap.api.maps.AMap
import com.amap.api.maps.AMapUtils
import com.amap.api.maps.CameraUpdateFactory
import com.amap.api.maps.MapView
import com.amap.api.maps.MapsInitializer
import com.amap.api.maps.model.CircleOptions
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.MarkerOptions
import com.amap.api.services.core.LatLonPoint
import com.amap.api.services.core.ServiceSettings
import com.amap.api.services.poisearch.PoiResultV2
import com.amap.api.services.poisearch.PoiSearchV2
import com.amap.api.services.poisearch.VisualSearchResult
import com.amap.api.services.core.PoiItemV2
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import kotlin.math.abs

/**
 * Throwaway test app (WD-26). Checks three things from architecture v1 section 5:
 * Amap's official map with our own pin and circle, one Amap nearby search
 * returning photo, rating and cost, and one swipeable card.
 */
private const val TAG = "WandiceTest"

// Start point: central Guilin (R-10). Amap uses GCJ-02; this point is already GCJ-02.
private val START = LatLng(25.2736, 110.2900)
private const val RADIUS_M = 3000

data class Place(
    val name: String,
    val type: String,
    val distanceM: Int,
    val rating: String,
    val cost: String,
    val photoUrl: String?,
)

class MainActivity : ComponentActivity() {
    private lateinit var mapView: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Amap requires the privacy notice to be shown and agreed before any SDK call.
        // The test app has no notice screen; the real app must show one first (terms 8.3).
        MapsInitializer.updatePrivacyShow(this, true, true)
        MapsInitializer.updatePrivacyAgree(this, true)
        ServiceSettings.updatePrivacyShow(this, true, true)
        ServiceSettings.updatePrivacyAgree(this, true)

        mapView = MapView(this)
        mapView.onCreate(savedInstanceState)
        setUpMap(mapView.map)

        setContent { TestScreen(mapView) }
    }

    private fun setUpMap(map: AMap) {
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(START, 13f))
        map.addMarker(MarkerOptions().position(START).title("起点"))
        map.addCircle(
            CircleOptions().center(START).radius(RADIUS_M.toDouble())
                .strokeColor(0xFF1B2A3F.toInt()).strokeWidth(4f)
                .fillColor(0x221B2A3F)
        )
    }

    override fun onResume() { super.onResume(); mapView.onResume() }
    override fun onPause() { super.onPause(); mapView.onPause() }
    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); mapView.onSaveInstanceState(outState) }
    override fun onDestroy() { super.onDestroy(); mapView.onDestroy() }
}

@Composable
fun TestScreen(mapView: MapView) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var places by remember { mutableStateOf<List<Place>>(emptyList()) }
    var index by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf("点「搜索」查起点 3 公里内的餐饮") }

    fun search() {
        status = "搜索中…"
        try {
            // 050000 = 餐饮服务 (food) in Amap's POI types.
            val query = PoiSearchV2.Query("", "050000", "")
            query.pageSize = 25
            query.showFields = PoiSearchV2.ShowFields(PoiSearchV2.ShowFields.ALL)
            val search = PoiSearchV2(context, query)
            search.bound = PoiSearchV2.SearchBound(LatLonPoint(START.latitude, START.longitude), RADIUS_M)
            search.setOnPoiSearchListener(object : PoiSearchV2.OnPoiSearchListener {
                override fun onPoiSearched(result: PoiResultV2?, code: Int) {
                    if (code != 1000 || result == null) {
                        status = "搜索失败，错误码 $code"
                        Log.w(TAG, "search failed: $code")
                        return
                    }
                    val list = result.pois.map { it.toPlace() }.shuffled()
                    val withPhoto = list.count { it.photoUrl != null }
                    val withRating = list.count { it.rating != "—" }
                    val withCost = list.count { it.cost != "—" }
                    status = "共 ${list.size} 个；有照片 $withPhoto，有评分 $withRating，有人均 $withCost"
                    Log.i(TAG, status)
                    places = list
                    index = 0
                }
                override fun onPoiItemSearched(item: PoiItemV2?, code: Int) {}
                override fun onVisualSearched(result: VisualSearchResult?, code: Int) {}
            })
            search.searchPOIAsyn()
        } catch (e: Exception) {
            status = "搜索出错：${e.message}"
            Log.e(TAG, "search error", e)
        }
    }

    Column(Modifier.fillMaxSize().background(Color(0xFFF3ECDF))) {
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxWidth().height(260.dp))
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(onClick = { search() }) { Text("搜索") }
            Text(status, fontSize = 13.sp, color = Color(0xFF1B2A3F))
        }
        Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            val place = places.getOrNull(index)
            if (place != null) {
                // dir -1 = next (swipe left), +1 = previous (swipe right).
                SwipeCard(
                    place, key = index,
                    canMove = { dir -> if (dir < 0) index < places.size - 1 else index > 0 },
                ) { dir ->
                    index += if (dir < 0) 1 else -1
                    Log.i(TAG, "swiped dir=$dir index=$index ${places[index].name}")
                }
            }
        }
    }
}

private fun PoiItemV2.toPlace(): Place {
    val biz = business
    val rating = biz?.getmRating()?.takeIf { it.isNotBlank() } ?: "—"
    val cost = biz?.getCost()?.takeIf { it.isNotBlank() } ?: "—"
    return Place(
        name = title ?: "",
        type = typeDes ?: "",
        distanceM = latLonPoint?.let {
            AMapUtils.calculateLineDistance(START, LatLng(it.latitude, it.longitude)).toInt()
        } ?: 0,
        rating = rating,
        cost = cost,
        photoUrl = photos?.firstOrNull()?.url,
    )
}

@Composable
fun SwipeCard(place: Place, key: Int, canMove: (Int) -> Boolean, onSwiped: (Int) -> Unit) {
    val offset = remember(key) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var photo by remember(key) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(key) {
        val url = place.photoUrl ?: return@LaunchedEffect
        Log.i(TAG, "photo url scheme: " + url.substringBefore(":"))
        photo = withContext(Dispatchers.IO) {
            runCatching { URL(url).openStream().use { BitmapFactory.decodeStream(it) } }.getOrNull()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(key) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            val dir = if (offset.value < 0) -1 else 1
                            Log.i(TAG, "drag end offset=${offset.value} dir=$dir")
                            if (abs(offset.value) > 250f && canMove(dir)) {
                                offset.animateTo(dir * 1500f)
                                onSwiped(dir)
                            } else {
                                offset.animateTo(0f)
                            }
                        }
                    },
                ) { _, drag -> scope.launch { offset.snapTo(offset.value + drag) } }
            }
            .pointerInput(key) {
                // Mouse wheel or touchpad on the emulator: scroll down/right = next card.
                awaitPointerEventScope {
                    var acc = 0f
                    var busy = false
                    while (true) {
                        val e = awaitPointerEvent()
                        if (e.type != PointerEventType.Scroll) continue
                        val d = e.changes.first().scrollDelta
                        acc += if (abs(d.x) >= abs(d.y)) d.x else d.y
                        e.changes.forEach { it.consume() }
                        if (abs(acc) >= 1f && !busy) {
                            val dir = if (acc > 0) -1 else 1
                            acc = 0f
                            if (canMove(dir)) { busy = true; scope.launch { offset.animateTo(dir * 1500f); onSwiped(dir) } }
                        }
                    }
                }
            }
            // Gestures are read above this line, in screen space; the card moves below it.
            // Reading them after the move made a slow drag cancel itself out.
            .graphicsLayer { translationX = offset.value; rotationZ = offset.value / 60f }
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFE8DFCF)),
    ) {
        val bmp = photo
        if (bmp != null) {
            Image(bmp.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(Color(0x66000000)).padding(16.dp),
        ) {
            val ink = if (bmp != null) Color.White else Color(0xFF1B2A3F)
            Text(place.name, color = ink, fontSize = 22.sp)
            Text(place.type, color = ink, fontSize = 13.sp)
            Text("${place.distanceM} 米 · ★ ${place.rating} · 人均 ${place.cost}", color = ink, fontSize = 13.sp)
            if (place.photoUrl == null) Text("（没有照片：这里会放类别插画）", color = ink, fontSize = 12.sp)
        }
    }
}
