package com.google.uas_nmp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.uas_nmp.databinding.ActivityLoginBinding
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private var isRegisterMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSwitchMode.setOnClickListener {
            clear()
            toggleMode(!isRegisterMode)
        }

        binding.btnLogin.setOnClickListener {
            if (isRegisterMode) {
                doRegister()
            } else {
                doLogin()
            }
        }
    }

    private fun toggleMode(register: Boolean) {
        isRegisterMode = register
        if (isRegisterMode) {
            binding.txtSubtitle.text = "Daftar akun baru SisaRasa"
            binding.textInputLayoutFullname.visibility = View.VISIBLE
            binding.textInputLayoutPhone.visibility = View.VISIBLE
            binding.btnLogin.text = "REGISTER"
            binding.btnSwitchMode.text = "Sudah punya akun? Login"
        } else {
            binding.txtSubtitle.text = "Masuk ke akun SisaRasa"
            binding.textInputLayoutFullname.visibility = View.GONE
            binding.textInputLayoutPhone.visibility = View.GONE
            binding.btnLogin.text = "LOGIN"
            binding.btnSwitchMode.text = "Belum punya akun? Daftar"
        }
    }

    private fun doLogin() {
        val email = binding.txtEmail.text.toString().trim()
        val password = binding.txtPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnLogin.isEnabled = false
        val q = Volley.newRequestQueue(this)
        val url = Config.BASE_URL + "login.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                binding.btnLogin.isEnabled = true
                Log.d("login_api", response)
                val obj = JSONObject(response)
                if (obj.getString("result") == "SUCCESS") {
                    val user = obj.getJSONObject("data")
                    Config.currentUserId = user.getInt("id")
                    Config.currentUserName = user.getString("fullname")
                    Config.currentUserEmail = user.getString("email")

                    Toast.makeText(this, "Selamat datang, ${Config.currentUserName}", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                binding.btnLogin.isEnabled = true
                Log.e("login_api", error.toString())
                Toast.makeText(this, "Gagal konek ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["email"] = email
                params["password"] = password
                return params
            }
        }
        q.add(stringRequest)
    }
    private fun clear() {
        binding.txtFullname.setText("")
        binding.txtPhone.setText("")
        binding.txtEmail.setText("")
        binding.txtPassword.setText("")
    }
    private fun doRegister() {
        val fullname = binding.txtFullname.text.toString().trim()
        val phone = binding.txtPhone.text.toString().trim()
        val email = binding.txtEmail.text.toString().trim()
        val password = binding.txtPassword.text.toString().trim()

        if (fullname.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnLogin.isEnabled = false
        val q = Volley.newRequestQueue(this)
        val url = Config.BASE_URL + "register.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                binding.btnLogin.isEnabled = true
                Log.d("register_api", response)
                val obj = JSONObject(response)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, "Registrasi berhasil, silakan login", Toast.LENGTH_SHORT).show()
                    binding.txtPassword.setText("")
                    toggleMode(false)
                } else {
                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                binding.btnLogin.isEnabled = true
                Log.e("register_api", error.toString())
                Toast.makeText(this, "Gagal konek ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["fullname"] = fullname
                params["email"] = email
                params["password"] = password
                params["phone"] = phone
                return params
            }
        }
        q.add(stringRequest)
    }
}