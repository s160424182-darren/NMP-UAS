package com.google.uas_nmp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.uas_nmp.databinding.FragmentHomeBinding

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

        val goToExplore = View.OnClickListener {
            (requireActivity() as MainActivity).navigateToTab(1)
        }

        binding.btnExploreNow.setOnClickListener(goToExplore)
        binding.btnCatBakery.setOnClickListener(goToExplore)
        binding.btnCatHeavy.setOnClickListener(goToExplore)
        binding.btnCatDrink.setOnClickListener(goToExplore)
        binding.btnCatSnack.setOnClickListener(goToExplore)
    }

    override fun onResume() {
        super.onResume()
        updateGreeting()
    }

    private fun updateGreeting() {
        binding.txtGreeting.text = "Halo, ${Config.currentUserName}!"
    }
}