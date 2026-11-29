package com.takenakadx.handsfreecards

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.takenakadx.handsfreecards.anki.FlashCardsContract
import com.takenakadx.handsfreecards.review.Phase
import com.takenakadx.handsfreecards.review.ReviewViewModel
import com.takenakadx.handsfreecards.ui.MainScreen
import com.takenakadx.handsfreecards.ui.PermissionState
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: ReviewViewModel by viewModels()
    private var permissionState by mutableStateOf(PermissionState())

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            refreshPermissions()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshPermissions()

        // 学習中は画面を消さない（ボタンをいつでも押せるように）
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { s ->
                    val active = s.phase != Phase.IDLE && s.phase != Phase.FINISHED
                    if (active) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                }
            }
        }

        setContent {
            MaterialTheme {
                MainScreen(
                    viewModel = viewModel,
                    permissions = permissionState,
                    onRequestPermissions = {
                        permissionLauncher.launch(arrayOf(FlashCardsContract.READ_WRITE_PERMISSION))
                    },
                    onRequestMic = {
                        permissionLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissions()
    }

    override fun onStop() {
        super.onStop()
        // 画面が見えないところで勝手に進まないよう、アプリを離れたら学習を止める
        if (!isChangingConfigurations) viewModel.stop()
    }

    // 音量ボタン: 短押しは指を離したとき、長押しは押し続けたときに動く（両方を区別するため）
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (!isVolumeKey(keyCode) || !viewModel.volumeKeysActive) return super.onKeyDown(keyCode, event)
        // 学習中は音量を変えない
        if (event.repeatCount == 0) event.startTracking()
        return true
    }

    override fun onKeyLongPress(keyCode: Int, event: KeyEvent): Boolean {
        if (!isVolumeKey(keyCode) || !viewModel.volumeKeysActive) return super.onKeyLongPress(keyCode, event)
        if (viewModel.onVolumeLongPress(up = keyCode == KeyEvent.KEYCODE_VOLUME_UP)) vibrate()
        return true
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (!isVolumeKey(keyCode) || !viewModel.volumeKeysActive) return super.onKeyUp(keyCode, event)
        // 長押しの後に離したときは isCanceled になる
        if (event.isTracking && !event.isCanceled) {
            if (viewModel.onVolumeKey(up = keyCode == KeyEvent.KEYCODE_VOLUME_UP)) vibrate()
        }
        return true
    }

    private fun isVolumeKey(keyCode: Int) =
        keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN

    private fun vibrate() {
        window.decorView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }

    private fun refreshPermissions() {
        val next = PermissionState(
            ankiInstalled = viewModel.isAnkiDroidInstalled,
            ankiGranted = granted(FlashCardsContract.READ_WRITE_PERMISSION),
            micGranted = granted(Manifest.permission.RECORD_AUDIO),
        )
        val becameReady = next.allReady && !permissionState.allReady
        permissionState = next
        if (becameReady) viewModel.loadDecks()
    }

    private fun granted(permission: String) =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
}
