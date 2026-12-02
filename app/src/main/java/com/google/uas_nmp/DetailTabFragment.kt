package com.google.uas_nmp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.uas_nmp.databinding.FragmentDetailTabBinding
private const val ARG_CONTENT = "content"
class DetailTabFragment : Fragment() {
    private var contentText: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            contentText = it.getString(ARG_CONTENT)
        }
    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentDetailTabBinding.inflate(inflater, container, false)
        binding.txtContent.text = contentText ?: "-"
        return binding.root
    }
    companion object {
        @JvmStatic
        fun newInstance(content: String) =
            DetailTabFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CONTENT, content)
                }
            }
    }
}