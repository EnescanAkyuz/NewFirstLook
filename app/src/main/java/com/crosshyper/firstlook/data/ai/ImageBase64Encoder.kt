package com.crosshyper.firstlook.data.ai

import android.content.ContentResolver
import android.net.Uri
import android.util.Base64

object ImageBase64Encoder {

    /**
     * Uri'den byte[] okuyup base64'e çevirir.
     * Not: Gemini sample için mime_type image/jpeg kullanıyoruz.
     * Eğer kullanıcı png seçerse, burada jpeg'e dönüştürmek gerekebilir.
     */
    fun encodeToBase64(contentResolver: ContentResolver, uri: Uri): String {
        val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Görsel okunamadı")

        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}

