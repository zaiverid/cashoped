package com.cashoped.ui.payment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.cashoped.data.CatalogSeed
import com.cashoped.databinding.BottomSheetConfirmOrderBinding
import com.cashoped.model.PaymentMethod
import com.cashoped.utils.CurrencyFormatter
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class ConfirmOrderBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetConfirmOrderBinding? = null
    private val binding get() = _binding!!

    private var onConfirmListener: ((PaymentMethod) -> Unit)? = null

    fun setOnConfirmListener(listener: (PaymentMethod) -> Unit) {
        onConfirmListener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetConfirmOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val productName = arguments?.getString(ARG_PRODUCT_NAME).orEmpty()
        val targetLabel = arguments?.getString(ARG_TARGET_LABEL).orEmpty()
        val baseTotal = arguments?.getLong(ARG_BASE_TOTAL) ?: 0L

        binding.tvSheetProduct.text = productName
        binding.tvSheetTarget.text = targetLabel

        val adapter = PaymentMethodAdapter(CatalogSeed.paymentMethods) { method ->
            binding.tvSheetTotal.text = CurrencyFormatter.formatIdr(baseTotal + method.fee)
        }
        binding.rvSheetPaymentMethods.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSheetPaymentMethods.adapter = adapter
        binding.tvSheetTotal.text = CurrencyFormatter.formatIdr(baseTotal + adapter.getSelected().fee)

        binding.btnSheetConfirm.setOnClickListener {
            onConfirmListener?.invoke(adapter.getSelected())
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PRODUCT_NAME = "arg_product_name"
        private const val ARG_TARGET_LABEL = "arg_target_label"
        private const val ARG_BASE_TOTAL = "arg_base_total"

        fun newInstance(productName: String, targetLabel: String, baseTotal: Long): ConfirmOrderBottomSheet {
            return ConfirmOrderBottomSheet().apply {
                arguments = Bundle().apply {
                    putString(ARG_PRODUCT_NAME, productName)
                    putString(ARG_TARGET_LABEL, targetLabel)
                    putLong(ARG_BASE_TOTAL, baseTotal)
                }
            }
        }
    }
}
