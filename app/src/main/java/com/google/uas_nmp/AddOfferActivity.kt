package com.google.uas_nmp

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.uas_nmp.databinding.ActivityAddOfferBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddOfferActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddOfferBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddOfferBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinner()
        setupDatePicker()

        binding.btnCancel.setOnClickListener {
            finish()
        }

        binding.btnSubmit.setOnClickListener {
            submitData()
        }

        setSupportActionBar(binding.toolbarAddOffer)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnPreviewImage.setOnClickListener {
            val url = binding.edtImageUrl.text.toString().trim()
            if (url.isEmpty()) {
                Toast.makeText(this, "Masukkan URL gambar dulu", Toast.LENGTH_SHORT).show()
            } else {
                binding.imgPreview.visibility = View.VISIBLE
                Picasso.get()
                    .load(url)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_close_clear_cancel)
                    .into(binding.imgPreview)
            }
        }
    }

    private fun setupSpinner() {
        val categories = arrayOf("Bakery", "Makanan Berat", "Minuman", "Snack")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        binding.spinnerCategory.adapter = adapter
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun setupDatePicker() {
        binding.edtDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                this,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(selectedYear, selectedMonth, selectedDay)

                    val displayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    binding.edtDate.setText(displayFormat.format(selectedDate.time))
                },
                year, month, day
            )
            datePickerDialog.show()
        }
    }

    private fun submitData() {
        val title = binding.edtTitle.text.toString().trim()
        val merchant = binding.edtMerchant.text.toString().trim()
        val priceStr = binding.edtPrice.text.toString().trim()
        val date = binding.edtDate.text.toString().trim()
        val address = binding.edtAddress.text.toString().trim()
        val phone = binding.edtPhone.text.toString().trim()
        val imageUrl = binding.edtImageUrl.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()
        val pickupMethod = if (binding.radioPickup.isChecked) "Pickup" else "Delivery"
        val isHalal = binding.chkHalal.isChecked
        val isAvailable = binding.chkTersedia.isChecked
        val description = binding.edtDescription.text.toString().trim()
        val items = binding.edtItems.text.toString().trim()
        val finalDescription = if (description.isEmpty()) "Paket makanan segar layak konsumsi." else description

        if (title.isEmpty() || merchant.isEmpty() || priceStr.isEmpty() || date.isEmpty() || address.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Judul, Toko, Harga, Tanggal, Alamat, dan No. HP wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val finalImageUrl = if (imageUrl.isEmpty()) {
            "https://picsum.photos/seed/sisarasa/600/400"
        } else {
            imageUrl
        }

        val url = Config.BASE_URL + "add_offer.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                try {
                    val jsonObject = JSONObject(response)
                    if (jsonObject.getString("result") == "SUCCESS") {
                        Toast.makeText(this, "Berhasil menambah data!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Gagal: " + jsonObject.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error parsing: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                Toast.makeText(this, "Koneksi Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["title"] = title
                params["merchant_name"] = merchant
                params["price"] = priceStr
                params["expired_date"] = date
                params["address"] = address
                params["phone"] = phone
                params["image_url"] = finalImageUrl
                params["category"] = category
                params["pickup_method"] = pickupMethod
                params["is_halal"] = if (isHalal) "1" else "0"
                params["is_available"] = if (isAvailable) "1" else "0"
                params["description"] = finalDescription
                params["items"] = items
                return params
            }
        }

        Volley.newRequestQueue(this).add(stringRequest)
    }
}
