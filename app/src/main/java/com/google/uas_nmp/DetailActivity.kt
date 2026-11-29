package com.google.uas_nmp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.uas_nmp.databinding.ActivityDetailBinding
class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    companion object {
        const val EXTRA_OFFER_ID = "offer_id"
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val offerId = intent.getIntExtra(EXTRA_OFFER_ID, 0)
        // TODO (Anggota 3): Setup CollapsingToolbar, TabLayout, Volley get_offer_detail.php, Implicit Intent (Share/WA/Maps)
    }
}