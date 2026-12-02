package com.google.uas_nmp

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.snackbar.Snackbar
import com.google.uas_nmp.databinding.FragmentProfileBinding
import org.json.JSONObject

class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.txtProfileName.text = Config.currentUserName
        binding.txtProfileEmail.text = Config.currentUserEmail
        binding.txtEditFullname.setText(Config.currentUserName)

        binding.btnUpdateProfile.setOnClickListener {
            updateProfile()
        }

        binding.btnCallCS.setOnClickListener {
            val dialIntent = Intent(Intent.ACTION_DIAL)
            dialIntent.data = Uri.parse("tel:0312981000")
            startActivity(dialIntent)
        }

        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Apakah kamu yakin ingin keluar dari akun ${Config.currentUserName}?")
                .setPositiveButton("Logout") { dialog, _ ->
                    Config.currentUserId = 0
                    Config.currentUserName = "Guest"
                    Config.currentUserEmail = ""

                    val intent = Intent(requireActivity(), LoginActivity::class.java)
                    startActivity(intent)
                    requireActivity().finish()
                    dialog.dismiss()
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .create()
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfile()
    }

    private fun loadProfile() {
        if (Config.currentUserId <= 0) return

        val q = Volley.newRequestQueue(requireContext())
        val url = Config.BASE_URL + "get_profile.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                Log.d("profile_api", response)
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        val user = obj.getJSONObject("data")
                        val fullname = user.getString("fullname")
                        val email = user.getString("email")
                        val phone = user.getString("phone")

                        Config.currentUserName = fullname
                        Config.currentUserEmail = email

                        binding.txtProfileName.text = fullname
                        binding.txtProfileEmail.text = email
                        binding.txtEditFullname.setText(fullname)
                        binding.txtEditPhone.setText(phone)

                        val claimsArr = user.getJSONArray("claims")
                        binding.txtProfileEmail.text = "$email • ${claimsArr.length()} paket diselamatkan"
                        if (claimsArr.length() == 0) {
                            binding.txtClaimHistory.text = "Belum ada paket yang diklaim."
                        } else {
                            var history = ""
                            for (i in 0 until claimsArr.length()) {
                                val c = claimsArr.getJSONObject(i)
                                history += "${i + 1}. ${c.getString("title")} - ${c.getString("merchant_name")}\n" +
                                        "   Rp ${c.getInt("price")} • ${c.getString("claimed_at")}\n\n"
                            }
                            binding.txtClaimHistory.text = history.trim()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            Response.ErrorListener { error ->
                Log.e("profile_api", error.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = Config.currentUserId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun updateProfile() {
        val fullname = binding.txtEditFullname.text.toString().trim()
        val phone = binding.txtEditPhone.text.toString().trim()

        if (fullname.isEmpty() || phone.isEmpty()) {
            Toast.makeText(requireContext(), "Nama lengkap dan nomor HP wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnUpdateProfile.isEnabled = false
        val q = Volley.newRequestQueue(requireContext())
        val url = Config.BASE_URL + "update_profile.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                binding.btnUpdateProfile.isEnabled = true
                Log.d("update_profile_api", response)
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        Config.currentUserName = fullname
                        binding.txtProfileName.text = fullname
                        Snackbar.make(binding.root, obj.getString("message"), Snackbar.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            Response.ErrorListener { error ->
                binding.btnUpdateProfile.isEnabled = true
                Log.e("update_profile_api", error.toString())
                Toast.makeText(requireContext(), "Gagal konek ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = Config.currentUserId.toString()
                params["fullname"] = fullname
                params["phone"] = phone
                return params
            }
        }
        q.add(stringRequest)
    }
}