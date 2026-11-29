package com.google.uas_nmp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.uas_nmp.databinding.ActivityAddOfferBinding
class AddOfferActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddOfferBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddOfferBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // TODO (Anggota 2): Setup Spinner, RadioButton, CheckBox, DatePickerDialog, Volley POST add_offer.php
    }
}