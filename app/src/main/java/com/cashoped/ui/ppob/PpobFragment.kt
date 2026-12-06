package com.cashoped.ui.ppob

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.databinding.FragmentPpobBinding
import com.cashoped.model.Product
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PpobFragment : Fragment() {

    private var _binding: FragmentPpobBinding? = null
    private val binding get() = _binding!!
    private val app by lazy { requireActivity().application as CashopedApp }

    private lateinit var adapter: PpobAdapter
    private var currentProducts: List<Product> = emptyList()
    private var currentQuery: String = ""
    private var observeJob: Job? = null

    private val categories = listOf(
        "PULSA" to R.string.ppob_tab_pulsa,
        "DATA" to R.string.ppob_tab_data,
        "PLN" to R.string.ppob_tab_pln,
        "PDAM" to R.string.ppob_tab_pdam,
        "TV_INTERNET" to R.string.ppob_tab_internet,
        "EMONEY" to R.string.ppob_tab_emoney,
        "VOUCHER" to R.string.ppob_tab_voucher,
        "BANK" to R.string.ppob_tab_bank
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPpobBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PpobAdapter(emptyList()) { product ->
            val intent = Intent(requireContext(), PpobDetailActivity::class.java)
                .putExtra(PpobDetailActivity.EXTRA_CATEGORY, product.category)
                .putExtra(PpobDetailActivity.EXTRA_SKU, product.sku)
            startActivity(intent)
        }
        binding.rvPpobProducts.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPpobProducts.adapter = adapter

        val initialCategory = arguments?.getString(ARG_CATEGORY) ?: "PULSA"
        var initialTabIndex = 0
        categories.forEachIndexed { index, pair ->
            binding.tabLayoutPpob.addTab(binding.tabLayoutPpob.newTab().setText(pair.second))
            if (pair.first == initialCategory) initialTabIndex = index
        }

        binding.tabLayoutPpob.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val idx = tab?.position ?: 0
                observeCategory(categories[idx].first)
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) = Unit
            override fun onTabReselected(tab: TabLayout.Tab?) = Unit
        })

        binding.etSearchPpob.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentQuery = s?.toString().orEmpty()
                renderFiltered()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        binding.tabLayoutPpob.getTabAt(initialTabIndex)?.select()
        observeCategory(categories[initialTabIndex].first)
    }

    private fun observeCategory(category: String) {
        observeJob?.cancel()
        observeJob = viewLifecycleOwner.lifecycleScope.launch {
            app.ppobRepository.observeByCategory(category).collectLatest { products ->
                currentProducts = products
                renderFiltered()
            }
        }
    }

    private fun renderFiltered() {
        val filtered = currentProducts.filter {
            currentQuery.isBlank() ||
                it.name.contains(currentQuery, ignoreCase = true) ||
                it.brand.contains(currentQuery, ignoreCase = true)
        }
        adapter.submitList(filtered)
        binding.tvEmptyPpob.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.rvPpobProducts.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        observeJob?.cancel()
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_CATEGORY = "arg_category"

        fun newInstance(category: String): PpobFragment {
            return PpobFragment().apply {
                arguments = Bundle().apply { putString(ARG_CATEGORY, category) }
            }
        }
    }
}
