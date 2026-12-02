package com.google.uas_nmp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.uas_nmp.databinding.FragmentHomeBinding
import org.json.JSONObject

class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateGreeting()

        binding.btnExploreNow.setOnClickListener {
            openExploreWithCategory("Semua")
        }
        binding.btnCatBakery.setOnClickListener {
            openExploreWithCategory("Bakery")
        }
        binding.btnCatHeavy.setOnClickListener {
            openExploreWithCategory("Makanan Berat")
        }
        binding.btnCatDrink.setOnClickListener {
            openExploreWithCategory("Minuman")
        }
        binding.btnCatSnack.setOnClickListener {
            openExploreWithCategory("Snack")
        }
    }

    private fun openExploreWithCategory(category: String) {
        Config.selectedCategory = category
        (requireActivity() as MainActivity).navigateToTab(1)
    }

    override fun onResume() {
        super.onResume()
        updateGreeting()
        loadSavedCount()
    }

    private fun updateGreeting() {
        binding.txtGreeting.text = "Halo, ${Config.currentUserName}!"
    }
    private fun loadSavedCount() {
        if (Config.currentUserId <= 0) return
        val q = Volley.newRequestQueue(requireContext())
        val url = Config.BASE_URL + "get_profile.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        val total = obj.getJSONObject("data").getJSONArray("claims").length()
                        binding.txtInfoTitle.text = "Kontribusi Kamu: $total Paket Diselamatkan"
                        binding.txtInfoDesc.text = "Paket surplus umumnya tersedia pukul 16.00 - 21.00 WIB. Cek lokasi toko sebelum klaim."
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            Response.ErrorListener { }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = Config.currentUserId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }
}