package com.bruma.app.ui.home

import com.bruma.app.engine.YouTubeSearch

/**
 * Llave para reconocer la misma canción aunque el enlace venga distinto
 * (youtu.be, m.youtube.com, "?si=…" al final, etc.).
 */
fun mediaKey(url: String?): String? {
    if (url.isNullOrBlank()) return null
    YouTubeSearch.idOf(url)?.let { return "yt:$it" }
    var u =
        url
            .trim()
            .substringBefore('#')
            .replace(Regex("^https?://(www\\.|m\\.)?", RegexOption.IGNORE_CASE), "")
    // En SoundCloud lo que va después de "?" es solo rastreo; en otros sitios puede importar.
    if (u.startsWith("soundcloud.com", ignoreCase = true) || u.startsWith("on.soundcloud.com", ignoreCase = true)) {
        u = u.substringBefore('?')
    }
    return u.trimEnd('/').lowercase()
}

/** Lo que ya tienes en la biblioteca y lo que ya está en cola, separado en audio y vídeo. */
data class Owned(
    val audio: Set<String> = emptySet(),
    val video: Set<String> = emptySet(),
    val queuedAudio: Set<String> = emptySet(),
    val queuedVideo: Set<String> = emptySet(),
) {
    /** Ya está en la biblioteca en ese tipo (audio o vídeo). */
    fun has(
        url: String?,
        video: Boolean,
    ): Boolean {
        val k = mediaKey(url) ?: return false
        return k in (if (video) this.video else audio)
    }

    /** Ya se está descargando (o espera en la cola) en ese tipo. */
    fun queued(
        url: String?,
        video: Boolean,
    ): Boolean {
        val k = mediaKey(url) ?: return false
        return k in (if (video) queuedVideo else queuedAudio)
    }

    fun repeated(
        url: String?,
        video: Boolean,
    ) = has(url, video) || queued(url, video)

    /** Para la marca "Descargada" en los resultados: cuenta audio o vídeo. */
    fun any(url: String?): Boolean {
        val k = mediaKey(url) ?: return false
        return k in audio || k in video
    }
}
