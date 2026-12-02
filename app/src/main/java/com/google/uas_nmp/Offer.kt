package com.google.uas_nmp

data class Offer(
    var id: Int,
    var title: String,
    var merchant_name: String,
    var category: String,
    var pickup_method: String,
    var is_halal: Boolean,
    var is_available: Boolean,
    var price: Int,
    var expired_date: String,
    var description: String,
    var address: String,
    var phone: String,
    var image_url: String,
    var num_likes: Int,
    var items: ArrayList<OfferItem> = ArrayList()
)
