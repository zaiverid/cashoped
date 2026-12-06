package com.cashoped.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.auth.AuthResult
import com.cashoped.data.CatalogSeed
import com.cashoped.databinding.FragmentHomeBinding
import com.cashoped.model.Product
import com.cashoped.ui.notifications.NotificationsActivity
import com.cashoped.ui.payment.TopUpSaldoActivity
import com.cashoped.ui.ppob.PpobDetailActivity
import com.cashoped.ui.topup.GameDetailActivity
import com.cashoped.utils.CurrencyFormatter
import com.cashoped.utils.NetworkUtils
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val app by lazy { requireActivity().application as CashopedApp }

    private lateinit var popularAdapter: HorizontalProductAdapter
    private lateinit var newAdapter: HorizontalProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBanners()
        setupCategories()
        setupProductLists()
        setupListeners()
        observeLocalData()
        refreshDashboard(showSkeleton = true)
    }

    private fun setupBanners() {
        val banners = listOf(
            PromoBannerUi(
                titleResId = R.string.home_promo_game_title,
                descResId = R.string.home_promo_game_desc,
                imageResId = R.drawable.img_promo_game,
                isDarkOverlay = false,
                actionRoute = "GAME"
            ),
            PromoBannerUi(
                titleResId = R.string.home_promo_ppob_title,
                descResId = R.string.home_promo_ppob_desc,
                imageResId = R.drawable.img_promo_ppob,
                isDarkOverlay = true,
                actionRoute = "PPOB"
            )
        )
        binding.vpPromoBanners.adapter = PromoBannerAdapter(banners) { banner ->
            val act = activity as? MainActivity ?: return@PromoBannerAdapter
            if (banner.actionRoute == "GAME") {
                act.openTab(R.id.nav_topup)
            } else {
                act.openPpobWithCategory("PLN")
            }
        }
    }

    private fun setupCategories() {
        val categories = listOf(
            ServiceCategoryItem("GAME", R.string.cat_game, R.drawable.ic_gamepad_outlined),
            ServiceCategoryItem("PULSA", R.string.cat_pulsa_data, R.drawable.ic_phone_outlined),
            ServiceCategoryItem("PLN", R.string.cat_pln, R.drawable.ic_bolt_outlined),
            ServiceCategoryItem("PDAM", R.string.cat_pdam, R.drawable.ic_water_outlined),
            ServiceCategoryItem("TV_INTERNET", R.string.cat_tv_internet, R.drawable.ic_tv_outlined),
            ServiceCategoryItem("VOUCHER", R.string.cat_voucher, R.drawable.ic_voucher_outlined),
            ServiceCategoryItem("EMONEY", R.string.cat_emoney, R.drawable.ic_wallet_outlined),
            ServiceCategoryItem("BANK", R.string.cat_bank_transfer, R.drawable.ic_bank_outlined)
        )
        binding.rvCategories.layoutManager = GridLayoutManager(requireContext(), 4)
        binding.rvCategories.adapter = CategoryGridAdapter(categories) { item ->
            val act = activity as? MainActivity ?: return@CategoryGridAdapter
            if (item.code == "GAME") {
                act.openTab(R.id.nav_topup)
            } else {
                act.openPpobWithCategory(item.code)
            }
        }
    }

    private fun setupProductLists() {
        popularAdapter = HorizontalProductAdapter(emptyList()) { openProduct(it) }
        newAdapter = HorizontalProductAdapter(emptyList()) { openProduct(it) }

        binding.rvPopularProducts.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvPopularProducts.adapter = popularAdapter

        binding.rvNewProducts.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvNewProducts.adapter = newAdapter
    }

    private fun setupListeners() {
        binding.swipeRefreshHome.setOnRefreshListener { refreshDashboard(showSkeleton = false) }
        binding.errorHome.btnRetry.setOnClickListener { refreshDashboard(showSkeleton = true) }

        binding.btnQuickTopUpSaldo.setOnClickListener {
            startActivity(Intent(requireContext(), TopUpSaldoActivity::class.java))
        }
        binding.btnQuickTransfer.setOnClickListener {
            (activity as? MainActivity)?.openPpobWithCategory("BANK")
        }
        binding.btnQuickHistory.setOnClickListener {
            (activity as? MainActivity)?.openTab(R.id.nav_history)
        }
        binding.btnNotifications.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationsActivity::class.java))
        }
    }

    private fun observeLocalData() {
        viewLifecycleOwner.lifecycleScope.launch {
            app.authRepository.observeCurrentUser().collectLatest { user ->
                val displayName = user?.fullName ?: getString(R.string.app_name)
                binding.tvGreeting.text = getString(R.string.home_greeting, displayName)
                binding.tvBalanceAmount.text = CurrencyFormatter.formatIdr(user?.balance ?: 0L)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            app.topupRepository.observePopularProducts().collectLatest { products ->
                popularAdapter.submitList(products)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            app.topupRepository.observeNewProducts().collectLatest { products ->
                newAdapter.submitList(products)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            app.database.notificationDao().observeUnreadCount().collectLatest { count ->
                if (count > 0) {
                    binding.tvNotifBadge.text = count.coerceAtMost(99).toString()
                    binding.tvNotifBadge.visibility = View.VISIBLE
                } else {
                    binding.tvNotifBadge.visibility = View.GONE
                }
            }
        }
    }

    private fun refreshDashboard(showSkeleton: Boolean) {
        if (showSkeleton) {
            binding.skeletonHome.root.visibility = View.VISIBLE
            binding.scrollHomeContent.visibility = View.GONE
        }
        binding.errorHome.root.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            val online = NetworkUtils.isOnline(requireContext())
            if (!online) {
                binding.skeletonHome.root.visibility = View.GONE
                binding.scrollHomeContent.visibility = View.VISIBLE
                binding.swipeRefreshHome.isRefreshing = false
                binding.errorHome.tvErrorMessage.setText(R.string.error_network_offline)
                binding.errorHome.root.visibility = View.VISIBLE
                return@launch
            }

            val profileRes = app.authRepository.refreshProfileAndBalance()
            app.topupRepository.syncCatalogFromBackend()

            binding.skeletonHome.root.visibility = View.GONE
            binding.scrollHomeContent.visibility = View.VISIBLE
            binding.swipeRefreshHome.isRefreshing = false

            if (profileRes is AuthResult.Error && profileRes.message == "SESSION_EXPIRED") {
                binding.errorHome.tvErrorMessage.setText(R.string.error_session_expired)
                binding.errorHome.root.visibility = View.VISIBLE
            } else if (profileRes is AuthResult.Error && profileRes.isNetworkError) {
                binding.errorHome.tvErrorMessage.setText(R.string.error_network_offline)
                binding.errorHome.root.visibility = View.VISIBLE
            }
        }
    }

    private fun openProduct(product: Product) {
        if (product.category == "GAME") {
            val matchedGame = CatalogSeed.games.firstOrNull { it.brandKey == product.brand }
            val intent = Intent(requireContext(), GameDetailActivity::class.java)
                .putExtra(GameDetailActivity.EXTRA_GAME_ID, matchedGame?.id ?: "mlbb")
            startActivity(intent)
        } else {
            val intent = Intent(requireContext(), PpobDetailActivity::class.java)
                .putExtra(PpobDetailActivity.EXTRA_CATEGORY, product.category)
                .putExtra(PpobDetailActivity.EXTRA_SKU, product.sku)
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
