package com.cashoped.ui.history

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.databinding.FragmentHistoryBinding
import com.cashoped.model.Transaction
import com.cashoped.model.TransactionStatus
import com.cashoped.utils.CsvExporter
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private val app by lazy { requireActivity().application as CashopedApp }

    private lateinit var adapter: TransactionAdapter
    private var currentTransactions: List<Transaction> = emptyList()
    private var observeJob: Job? = null

    private val statusTabs = listOf(
        null to R.string.history_tab_all,
        TransactionStatus.SUCCESS.name to R.string.history_tab_success,
        TransactionStatus.PENDING.name to R.string.history_tab_pending,
        TransactionStatus.FAILED.name to R.string.history_tab_failed
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = TransactionAdapter(emptyList()) { tx ->
            val intent = Intent(requireContext(), TransactionDetailActivity::class.java)
                .putExtra(TransactionDetailActivity.EXTRA_TX_ID, tx.id)
            startActivity(intent)
        }
        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = adapter

        statusTabs.forEach { pair ->
            binding.tabLayoutHistory.addTab(binding.tabLayoutHistory.newTab().setText(pair.second))
        }

        binding.tabLayoutHistory.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val status = statusTabs[tab?.position ?: 0].first
                observeHistory(status)
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) = Unit
            override fun onTabReselected(tab: TabLayout.Tab?) = Unit
        })

        binding.swipeHistory.setOnRefreshListener { syncRemoteHistory() }
        binding.btnExportCsv.setOnClickListener { exportCsv() }

        observeHistory(null)
        syncRemoteHistory()
    }

    private fun observeHistory(status: String?) {
        observeJob?.cancel()
        observeJob = viewLifecycleOwner.lifecycleScope.launch {
            val flow = if (status == null) {
                app.topupRepository.observeAllTransactions()
            } else {
                app.topupRepository.observeTransactionsByStatus(status)
            }
            flow.collectLatest { items ->
                currentTransactions = items
                adapter.submitList(items)
                binding.layoutEmptyHistory.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
                binding.rvHistory.visibility = if (items.isEmpty()) View.GONE else View.VISIBLE
            }
        }
    }

    private fun syncRemoteHistory() {
        viewLifecycleOwner.lifecycleScope.launch {
            app.topupRepository.syncTransactionsFromBackend()
            binding.swipeHistory.isRefreshing = false
        }
    }

    private fun exportCsv() {
        val result = CsvExporter.exportTransactions(requireContext(), currentTransactions)
        result.onSuccess { path ->
            Toast.makeText(requireContext(), getString(R.string.history_exported, path), Toast.LENGTH_LONG).show()
        }.onFailure {
            Toast.makeText(requireContext(), R.string.error_generic, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        observeJob?.cancel()
        super.onDestroyView()
        _binding = null
    }
}
