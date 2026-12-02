package com.google.uas_nmp

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import com.google.gson.Gson
import com.google.uas_nmp.databinding.ActivityDetailBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private var offerId: Int = 0
    private var currentOffer: Offer? = null

    companion object {
        const val EXTRA_OFFER_ID = "EXTRA_OFFER_ID"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Detail Paket"

        offerId = intent.getIntExtra(EXTRA_OFFER_ID, 0)
        if (offerId == 0) {
            offerId = intent.getIntExtra("offer_id", 0)
        }

        binding.btnClaim.setOnClickListener {
            val offer = currentOffer
            if (offer == null) {
                Toast.makeText(this, "Data paket belum dimuat", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!offer.is_available) {
                Snackbar.make(binding.rootDetail, "Maaf, paket ini sudah habis", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Konfirmasi Klaim Paket")
                .setMessage("Klaim \"${offer.title}\" seharga Rp ${offer.price} dari ${offer.merchant_name}?")
                .setPositiveButton("Ya, Klaim") { dialog, _ ->
                    claimOffer(offer.id)
                    dialog.dismiss()
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .create()
                .show()
        }

        binding.btnWhatsapp.setOnClickListener {
            val offer = currentOffer ?: return@setOnClickListener
            var cleanPhone = offer.phone.replace("[^0-9]".toRegex(), "")
            if (cleanPhone.startsWith("0")) {
                cleanPhone = "62" + cleanPhone.substring(1)
            }
            val message = "Halo ${offer.merchant_name}, saya tertarik dengan paket SisaRasa: ${offer.title} (Rp ${offer.price}). Apakah masih tersedia?"
            val waUrl = "https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(message)}"
            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl))
            val chooser = Intent.createChooser(waIntent, "Hubungi via WhatsApp")
            startActivity(chooser)
        }

        binding.btnMaps.setOnClickListener {
            val offer = currentOffer ?: return@setOnClickListener
            val query = "${offer.merchant_name}, ${offer.address}"
            val mapUri = Uri.parse("geo:0,0?q=${Uri.encode(query)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)
            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                val webMapIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}")
                )
                startActivity(webMapIntent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (offerId > 0) {
            fetchOfferDetail()
        } else {
            Toast.makeText(this, "ID paket tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> onBackPressedDispatcher.onBackPressed()
            R.id.itemShare -> shareOffer()
        }
        return true
    }

    private fun shareOffer() {
        val offer = currentOffer
        if (offer == null) {
            Toast.makeText(this, "Data paket belum dimuat", Toast.LENGTH_SHORT).show()
            return
        }
        val shareText = "Yuk selamatkan makanan di SisaRasa!\n" +
                "Paket: ${offer.title}\n" +
                "Toko: ${offer.merchant_name}\n" +
                "Harga: Rp ${offer.price}\n" +
                "Lokasi: ${offer.address}\n" +
                "Berlaku sampai: ${offer.expired_date}"

        val sendIntent = Intent()
        sendIntent.action = Intent.ACTION_SEND
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareText)
        sendIntent.type = "text/plain"

        val shareIntent = Intent.createChooser(sendIntent, "Bagikan Paket SisaRasa")
        startActivity(shareIntent)
    }

    private fun fetchOfferDetail() {
        val q = Volley.newRequestQueue(this)
        val url = Config.BASE_URL + "get_offer_detail.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                Log.d("detail_api", response)
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        val dataObj = obj.getJSONObject("data")
                        val offer = Gson().fromJson(dataObj.toString(), Offer::class.java)
                        currentOffer = offer
                        bindOfferToUI(offer)
                    } else {
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Gagal parsing detail: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                Log.e("detail_api", error.toString())
                Toast.makeText(this, "Gagal konek ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = offerId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun bindOfferToUI(offer: Offer) {
        binding.collapsingToolbar.title = offer.title
        binding.txtMerchantDetail.text = offer.merchant_name
        binding.txtPriceDetail.text = "Rp ${offer.price}"

        if (!offer.is_available) {
            binding.btnClaim.isEnabled = false
            binding.btnClaim.text = "Paket Sudah Habis"
        } else {
            binding.btnClaim.isEnabled = true
            binding.btnClaim.text = "Klaim Paket Sekarang"
        }

        val halalLabel = if (offer.is_halal) "Halal" else "Non-Halal"
        val statusLabel = if (offer.is_available) "Tersedia" else "Habis"
        binding.txtMetaDetail.text = "${offer.category} • ${offer.pickup_method} • $halalLabel • $statusLabel"

        if (offer.image_url.isNotBlank()) {
            Picasso.get()
                .load(offer.image_url)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_close_clear_cancel)
                .into(binding.imgDetailHeader)
        } else {
            binding.imgDetailHeader.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        var itemLines = ""
        if (offer.items.isNotEmpty()) {
            offer.items.forEach { item ->
                itemLines += "• ${item.item_name} (${item.qty})\n"
            }
        } else {
            itemLines = "• Paket surprise sesuai ketersediaan harian toko.\n"
        }

        val infoContent = "Deskripsi Paket:\n${offer.description}\n\n" +
                "Isi Paket:\n$itemLines\n" +
                "Baik dikonsumsi sebelum: ${offer.expired_date}\n" +
                "Total Disukai: ${offer.num_likes} orang"

        val locationContent = "Mitra UMKM: ${offer.merchant_name}\n\n" +
                "Alamat Lengkap:\n${offer.address}\n\n" +
                "Nomor WhatsApp:\n+${offer.phone}\n\n" +
                "Metode Pengambilan: ${offer.pickup_method}\n\n" +
                "Klik tombol Lokasi atau WhatsApp di atas untuk menghubungi toko secara langsung."

        val termsContent = "Ketentuan Food Rescue SisaRasa:\n" +
                "1. Makanan merupakan surplus harian yang masih segar dan layak konsumsi.\n" +
                "2. Pengambilan (${offer.pickup_method}) wajib dilakukan sebelum tanggal ${offer.expired_date}.\n" +
                "3. Tunjukkan bukti klaim dari halaman Profil saat mengambil paket di lokasi toko.\n" +
                "4. Pembayaran dilakukan langsung sesuai kesepakatan dengan mitra UMKM."

        val frags: ArrayList<Fragment> = ArrayList()
        frags.add(DetailTabFragment.newInstance(infoContent))
        frags.add(DetailTabFragment.newInstance(locationContent))
        frags.add(DetailTabFragment.newInstance(termsContent))

        val adapter = ViewPagerAdapter(this, frags)
        binding.viewPagerTab.adapter = adapter
        binding.viewPagerTab.isUserInputEnabled = false

        binding.tabLayout.clearOnTabSelectedListeners()
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                binding.viewPagerTab.currentItem = tab!!.position
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun claimOffer(id: Int) {
        val q = Volley.newRequestQueue(this)
        val url = Config.BASE_URL + "claim_offer.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                Log.d("claim_api", response)
                try {
                    val obj = JSONObject(response)
                    val msg = obj.getString("message")
                    if (obj.getString("result") == "SUCCESS") {
                        currentOffer?.is_available = false
                        val halalLabel = if (currentOffer?.is_halal == true) "Halal" else "Non-Halal"
                        binding.txtMetaDetail.text = "${currentOffer?.category} • ${currentOffer?.pickup_method} • $halalLabel • Habis"
                        binding.btnClaim.isEnabled = false
                        binding.btnClaim.text = "Sudah Diklaim"
                    }
                    Snackbar.make(binding.rootDetail, msg, Snackbar.LENGTH_LONG).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            Response.ErrorListener { error ->
                Log.e("claim_api", error.toString())
                Snackbar.make(binding.rootDetail, "Gagal mengklaim paket", Snackbar.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = Config.currentUserId.toString()
                params["offer_id"] = id.toString()
                return params
            }
        }
        q.add(stringRequest)
    }
}