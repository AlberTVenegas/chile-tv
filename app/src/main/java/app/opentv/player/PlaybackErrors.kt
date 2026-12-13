/*
 * This file is part of OpenTV.
 * Copyright (C) 2026 The OpenTV Contributors
 * Licensed under the GNU General Public License v3.0 or later.
 */
package app.opentv.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.PlaybackException
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import app.opentv.R
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Turns a [PlaybackException] into something a person can act on.
 *
 * "ERROR_CODE_IO_BAD_HTTP_STATUS" tells a user nothing. Worse, the habit of showing a raw
 * error code on screen is what led one player to *remove* its 403 display entirely as a
 * "fix" — hiding the symptom while the stream still failed. The right answer is to say what
 * probably went wrong and what to try.
 */
@OptIn(UnstableApi::class)
object PlaybackErrors {

    const val SIGNAL_UNAVAILABLE_MESSAGE = "Señal no disponible en este momento"

    fun describe(context: Context, error: PlaybackException): String {
        (error.cause as? HttpDataSource.InvalidResponseCodeException)?.let {
            return describeHttpStatus(it.responseCode)
        }
        if (error.cause is UnknownHostException) {
            return "Sin conexión a internet. Verifica la red e intenta nuevamente."
        }
        if (error.cause is SocketTimeoutException) {
            return SIGNAL_UNAVAILABLE_MESSAGE
        }

        return when (error.errorCode) {
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                SIGNAL_UNAVAILABLE_MESSAGE

            PlaybackException.ERROR_CODE_IO_INVALID_HTTP_CONTENT_TYPE ->
                SIGNAL_UNAVAILABLE_MESSAGE

            PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED -> unsupportedContainer(context)

            PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED,
            PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED ->
                SIGNAL_UNAVAILABLE_MESSAGE

            PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
            PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED ->
                "Este televisor no tiene decodificador para este formato de video."

            PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED ->
                "Este televisor no puede reproducir este formato de video."

            PlaybackException.ERROR_CODE_DRM_SCHEME_UNSUPPORTED,
            PlaybackException.ERROR_CODE_DRM_LICENSE_ACQUISITION_FAILED,
            PlaybackException.ERROR_CODE_DRM_CONTENT_ERROR,
            PlaybackException.ERROR_CODE_DRM_DISALLOWED_OPERATION,
            PlaybackException.ERROR_CODE_DRM_SYSTEM_ERROR,
            PlaybackException.ERROR_CODE_DRM_PROVISIONING_FAILED,
            PlaybackException.ERROR_CODE_DRM_DEVICE_REVOKED,
            PlaybackException.ERROR_CODE_DRM_LICENSE_EXPIRED,
            PlaybackException.ERROR_CODE_DRM_UNSPECIFIED ->
                "Este canal está protegido y no puede reproducirse en este equipo."

            PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW ->
                "Reconectando señal en vivo…"

            else -> SIGNAL_UNAVAILABLE_MESSAGE
        }
    }

    /**
     * Nothing recognised the stream, as a file or as HLS (#43). Said plainly, because VLC playing
     * the same address otherwise looks like an OpenTV bug with no way forward.
     */
    fun unsupportedContainer(context: Context): String =
        SIGNAL_UNAVAILABLE_MESSAGE

    fun describeHttpStatus(code: Int): String = when (code) {
        401 -> "Acceso rechazado por el servidor (401)."
        403, 404, 405, 410, 429, 451, in 500..599 -> SIGNAL_UNAVAILABLE_MESSAGE
        else -> "$SIGNAL_UNAVAILABLE_MESSAGE (HTTP $code)"
    }
}
