package dev.dariel.localmusic.core.media

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.dariel.localmusic.core.model.AudioPermissionState
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface AudioPermissionManager {
    val state: Flow<AudioPermissionState>
    val requiredPermission: String
    fun refresh(shouldShowRationale: Boolean = false)
}

@Singleton
class AndroidAudioPermissionManager @Inject constructor(
    @ApplicationContext private val context: Context,
) : AudioPermissionManager {
    private val mutableState = MutableStateFlow(resolveState(false))
    override val state = mutableState.asStateFlow()

    override val requiredPermission: String
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    override fun refresh(shouldShowRationale: Boolean) {
        mutableState.value = resolveState(shouldShowRationale)
    }

    private fun resolveState(shouldShowRationale: Boolean): AudioPermissionState = when {
        ContextCompat.checkSelfPermission(context, requiredPermission) == PackageManager.PERMISSION_GRANTED ->
            AudioPermissionState.Granted
        shouldShowRationale -> AudioPermissionState.NeedsRationale
        else -> AudioPermissionState.Denied
    }
}

