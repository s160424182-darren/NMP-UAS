package com.google.uas_nmp

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.uas_nmp.databinding.CardOfferBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class OfferAdapter(
    private var offers: ArrayList<Offer>,
    private val context: Context
) : RecyclerView.Adapter<OfferAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CardOfferBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CardOfferBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val currentOffer = offers[position]

        val halalLabel = if (currentOffer.is_halal) "Halal" else "Non-Halal"
        val statusLabel = if (currentOffer.is_available) "Tersedia" else "Habis"

        holder.binding.txtMeta.text = "${currentOffer.category} • ${currentOffer.pickup_method} • $halalLabel • $statusLabel"
        holder.binding.txtTitle.text = currentOffer.title
        holder.binding.txtMerchant.text = currentOffer.merchant_name
        holder.binding.txtPrice.text = "Rp ${currentOffer.price}"
        holder.binding.btnLikes.text = "${currentOffer.num_likes} LIKES"

        if (currentOffer.image_url.isNotBlank()) {
            Picasso.get()
                .load(currentOffer.image_url)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_close_clear_cancel)
                .into(holder.binding.imgOffer)
        } else {
            holder.binding.imgOffer.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.binding.btnLikes.setOnClickListener {
            val url = Config.BASE_URL + "set_likes.php"

            val stringRequest = object : StringRequest(
                Request.Method.POST, url,
                Response.Listener { response ->
                    try {
                        val jsonObject = JSONObject(response)
                        if (jsonObject.getString("result") == "SUCCESS") {
                            currentOffer.num_likes++
                            holder.binding.btnLikes.text = "${currentOffer.num_likes} LIKES"
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                },
                Response.ErrorListener { error ->
                    Toast.makeText(context, "Gagal Like: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            ) {
                override fun getParams(): MutableMap<String, String> {
                    val params = HashMap<String, String>()
                    params["id"] = currentOffer.id.toString()
                    return params
                }
            }

            Volley.newRequestQueue(context).add(stringRequest)
        }

        holder.binding.root.setOnClickListener {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra("EXTRA_OFFER_ID", currentOffer.id)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return offers.size
    }
}
