package com.google.uas_nmp

object Config {
    // Emulator: "http://10.0.2.2/UAS-nmp/"
    // HP Fisik (1 Wi-Fi): "http://<IP_LAPTOP>/UAS-nmp/"
    const val BASE_URL = "http://10.45.130.172/UAS-nmp/"

    // Session sederhana untuk user yang sedang login (tanpa library tambahan)
    var currentUserId: Int = 1
    var currentUserName: String = "Guest"
    var currentUserEmail: String = "guest@ubaya.ac.id"
}
