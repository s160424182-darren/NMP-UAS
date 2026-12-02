package com.google.uas_nmp

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.google.uas_nmp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerToggle: ActionBarDrawerToggle
    val fragments: ArrayList<Fragment> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.topAppBar)
        drawerToggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.topAppBar,
            R.string.drawer_open,
            R.string.drawer_close
        )
        binding.drawerLayout.addDrawerListener(drawerToggle)
        drawerToggle.syncState()

        fragments.add(HomeFragment())
        fragments.add(ExploreFragment())
        fragments.add(ProfileFragment())
        binding.viewPager.adapter = ViewPagerAdapter(this, fragments)

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.bottomNav.selectedItemId = binding.bottomNav.menu.getItem(position).itemId
                binding.topAppBar.title = when (position) {
                    0 -> "SisaRasa"
                    1 -> "Explore Paket"
                    2 -> "Profil Saya"
                    else -> "SisaRasa"
                }
                val drawerMenuId = when (position) {
                    0 -> R.id.drawerHome
                    1 -> R.id.drawerExplore
                    2 -> R.id.drawerProfile
                    else -> R.id.drawerHome
                }
                binding.navView.setCheckedItem(drawerMenuId)
                updateDrawerHeader()
            }
        })

        binding.bottomNav.setOnItemSelectedListener {
            binding.viewPager.currentItem = when (it.itemId) {
                R.id.itemHome -> 0
                R.id.itemExplore -> 1
                R.id.itemProfile -> 2
                else -> 0
            }
            true
        }

        binding.navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.drawerHome -> navigateToTab(0)
                R.id.drawerExplore -> navigateToTab(1)
                R.id.drawerProfile -> navigateToTab(2)
                R.id.drawerAddOffer -> startActivity(Intent(this, AddOfferActivity::class.java))
                R.id.drawerAbout -> showAboutDialog()
                R.id.drawerLogout -> showLogoutDialog()
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        updateDrawerHeader()
    }

    fun updateDrawerHeader() {
        val headerView = binding.navView.getHeaderView(0)
        headerView.findViewById<TextView>(R.id.txtDrawerName).text = Config.currentUserName
        headerView.findViewById<TextView>(R.id.txtDrawerEmail).text = Config.currentUserEmail
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Tentang SisaRasa")
            .setMessage("SisaRasa adalah aplikasi Food Rescue untuk menyelamatkan makanan surplus berkualitas dari UMKM dan kantin sekitar dengan harga hemat.")
            .setPositiveButton("Tutup") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Logout")
            .setMessage("Keluar dari akun ${Config.currentUserName}?")
            .setPositiveButton("Logout") { dialog, _ ->
                Config.currentUserId = 0
                Config.currentUserName = "Guest"
                Config.currentUserEmail = ""
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    fun navigateToTab(index: Int) {
        binding.viewPager.currentItem = index
    }
}