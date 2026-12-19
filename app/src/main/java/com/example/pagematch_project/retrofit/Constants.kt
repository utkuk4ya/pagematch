package com.example.pagematch_project.retrofit

import java.net.URI

object Constants {
    const val BASE_URL = "https://jsonkeeper.com/"
    const val BOOKS_URL = "https://jsonkeeper.com/b/J6B03"

    fun requireHttps(url: String): String {
        val uri = URI(url.trim())
        require(uri.scheme == "https" && !uri.host.isNullOrBlank() && uri.userInfo == null && uri.fragment == null) {
            "Set Constants.BOOKS_URL to the published HTTPS JSON address first."
        }
        return uri.toASCIIString()
    }
}
