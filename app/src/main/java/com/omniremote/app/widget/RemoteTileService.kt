package com.omniremote.app.widget

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.annotation.RequiresApi
import com.omniremote.app.data.RemoteSender
import com.omniremote.app.data.Target

/** Quick Settings tile that fires the TV's Power key. */
@RequiresApi(Build.VERSION_CODES.N)
class RemoteTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = Tile.STATE_INACTIVE
            label = getString(com.omniremote.app.R.string.tile_name)
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val ok = RemoteSender.sendPower(this, Target.TV)
        Toast.makeText(
            this,
            if (ok) "TV power sent" else "Lock a TV pack in OmniRemote first",
            Toast.LENGTH_SHORT,
        ).show()
    }
}
