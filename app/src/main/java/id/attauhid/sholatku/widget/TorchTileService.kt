package id.attauhid.sholatku.widget

import android.content.Context
import android.graphics.drawable.Icon
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import id.attauhid.sholatku.R

/**
 * Ubin Quick Settings “Senter”: menyalakan/mematikan lampu kilat kamera
 * lewat CameraManager.setTorchMode — tidak memerlukan izin CAMERA.
 * Keadaan terakhir disimpan agar ubin tetap sinkron saat panel dibuka lagi
 * (perubahan dari aplikasi lain di luar ubin ini dapat membuatnya tak sinkron
 * sesaat; ketukan berikutnya akan menyelaraskannya).
 */
class TorchTileService : TileService() {

    private val prefs by lazy {
        getSharedPreferences("pengingat_sholat", Context.MODE_PRIVATE)
    }

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        val cm = getSystemService(CameraManager::class.java) ?: return
        val cameraId = runCatching {
            cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull() ?: return
        val next = !prefs.getBoolean(KEY_ON, false)
        val success = runCatching { cm.setTorchMode(cameraId, next) }.isSuccess
        if (success) {
            prefs.edit().putBoolean(KEY_ON, next).apply()
        }
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val on = prefs.getBoolean(KEY_ON, false)
        tile.label = "Senter"
        tile.state = if (on) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.icon = Icon.createWithResource(this, R.drawable.ic_qs_torch)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (on) "Aktif" else "Nonaktif"
        }
        tile.contentDescription = if (on) "Senter aktif. Ketuk untuk mematikan." else "Senter nonaktif. Ketuk untuk menyalakan."
        tile.updateTile()
    }

    private companion object {
        const val KEY_ON = "torch_on"
    }
}
