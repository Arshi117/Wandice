package app.wandice.places

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import app.wandice.core.GeoPoint
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds

/** Where the phone was, and how long ago. */
class Fix(
    val point: GeoPoint,
    val age: Duration,
)

/** The phone's own position. Tests use a fake. */
interface Locator {
    fun allowed(): Boolean

    fun last(): Fix?

    /** The position now, first a quick one and then better ones; ends after about half a minute. */
    fun fixes(): Flow<GeoPoint>
}

/** Permission for an approximate position is enough. */
val locationPermissions =
    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)

/** Android's own location service, not Google's, which phones sold in mainland China lack (A-08). */
@SuppressLint("MissingPermission") // Asked in allowed(), which every caller checks first.
class PhoneLocator(
    private val context: Context,
) : Locator {
    private val manager = context.getSystemService(LocationManager::class.java)

    override fun allowed(): Boolean =
        locationPermissions.any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

    override fun last(): Fix? =
        providers()
            .mapNotNull { orNull { manager.getLastKnownLocation(it) } }
            .maxByOrNull { it.elapsedRealtimeNanos }
            ?.let { location ->
                location.point()?.let {
                    Fix(it, (SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos).nanoseconds)
                }
            }

    override fun fixes(): Flow<GeoPoint> =
        channelFlow {
            var best = Float.MAX_VALUE
            for (provider in providers()) {
                launch {
                    val location = current(provider) ?: return@launch
                    val point = location.point() ?: return@launch
                    if (location.accuracy <= best) {
                        best = location.accuracy
                        send(point)
                    }
                }
            }
        }

    private fun providers() = manager.getProviders(true) - LocationManager.PASSIVE_PROVIDER

    private suspend fun current(provider: String): Location? =
        suspendCancellableCoroutine { waiting ->
            val signal = CancellationSignal()
            waiting.invokeOnCancellation { signal.cancel() }
            val asked =
                orNull {
                    LocationManagerCompat.getCurrentLocation(
                        manager,
                        provider,
                        signal,
                        ContextCompat.getMainExecutor(context),
                    ) { if (waiting.isActive) waiting.resume(it) }
                }
            if (asked == null && waiting.isActive) waiting.resume(null)
        }

    /** Some providers need the exact-position permission, which the user may have refused. */
    private fun <T> orNull(ask: () -> T): T? =
        try {
            ask()
        } catch (_: SecurityException) {
            null
        }

    private fun Location.point(): GeoPoint? =
        try {
            GeoPoint(latitude, longitude)
        } catch (_: IllegalArgumentException) {
            null
        }
}
