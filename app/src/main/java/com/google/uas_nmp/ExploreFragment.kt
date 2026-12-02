package com.google.uas_nmp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.uas_nmp.databinding.FragmentExploreBinding
import org.json.JSONObject
import android.text.Editable
import android.text.TextWatcher

class ExploreFragment : Fragment() {
    private var allOffers: ArrayList<Offer> = ArrayList()
    var offers: ArrayList<Offer> = ArrayList()
    private lateinit var binding: FragmentExploreBinding
    private lateinit var offerAdapter: OfferAdapter
    private val categories = arrayOf("Semua", "Bakery", "Makanan Berat", "Minuman", "Snack")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentExploreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.fabAdd.setOnClickListener {
            val intent = Intent(requireActivity(), AddOfferActivity::class.java)
            startActivity(intent)
        }

        setupSpinner()
        setupSearch()
        setupRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        val targetIndex = categories.indexOf(Config.selectedCategory)
        if (targetIndex >= 0 && binding.spinnerCategory.selectedItemPosition != targetIndex) {
            binding.spinnerCategory.setSelection(targetIndex)
        }
        fetchOffers()
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories)
        binding.spinnerCategory.adapter = adapter
        binding.spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                Config.selectedCategory = categories[position]
                filterOffers()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupRecyclerView() {
        binding.recOffers.layoutManager = LinearLayoutManager(requireContext())
        offerAdapter = OfferAdapter(offers, requireContext())
        binding.recOffers.adapter = offerAdapter
    }

    private fun setupSearch() {
        binding.txtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterOffers()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterOffers() {
        val selected = binding.spinnerCategory.selectedItem?.toString() ?: "Semua"
        val keyword = binding.txtSearch.text.toString().trim()

        offers.clear()
        for (offer in allOffers) {
            val matchCategory = selected == "Semua" || offer.category.equals(selected, ignoreCase = true)
            val matchKeyword = keyword.isEmpty() ||
                    offer.title.contains(keyword, ignoreCase = true) ||
                    offer.merchant_name.contains(keyword, ignoreCase = true)

            if (matchCategory && matchKeyword) {
                offers.add(offer)
            }
        }
        offerAdapter.notifyDataSetChanged()
    }

    private fun fetchOffers() {
        val url = Config.BASE_URL + "get_offers.php"

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            Response.Listener { response ->
                try {
                    val jsonObject = JSONObject(response)

                    if (jsonObject.getString("result") == "SUCCESS") {
                        val dataArrayString = jsonObject.getJSONArray("data").toString()
                        val listType = object : TypeToken<ArrayList<Offer>>() {}.type
                        val newOffers: ArrayList<Offer> = Gson().fromJson(dataArrayString, listType)

                        allOffers.clear()
                        allOffers.addAll(newOffers)
                        filterOffers()
                    } else {
                        Toast.makeText(requireContext(), "Gagal mengambil data", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "Error parsing JSON: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Toast.makeText(requireContext(), "Koneksi Error: Pastikan API nyala", Toast.LENGTH_LONG).show()
            }
        )

        Volley.newRequestQueue(requireContext()).add(stringRequest)
    }
}