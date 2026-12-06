package com.cashoped.ui.payment

import android.content.Context
import android.text.InputFilter
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.cashoped.R
import com.cashoped.security.PinManager

object PinDialogHelper {

    fun showPinVerifyDialog(
        context: Context,
        pinManager: PinManager,
        onVerified: (rawPin: String) -> Unit
    ) {
        if (!pinManager.hasPin()) {
            showPinSetupDialog(context, pinManager) { newPin ->
                onVerified(newPin)
            }
            return
        }

        val input = createPinEditText(context)
        AlertDialog.Builder(context)
            .setTitle(R.string.pin_verify_title)
            .setMessage(R.string.pin_verify_subtitle)
            .setView(wrapInput(input))
            .setPositiveButton(R.string.action_confirm) { _, _ ->
                val pin = input.text?.toString().orEmpty()
                if (pinManager.verifyPin(pin)) {
                    onVerified(pin)
                } else {
                    Toast.makeText(context, R.string.pin_invalid, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    fun showPinSetupDialog(
        context: Context,
        pinManager: PinManager,
        onSaved: (newPin: String) -> Unit = {}
    ) {
        val input = createPinEditText(context)
        AlertDialog.Builder(context)
            .setTitle(R.string.pin_setup_title)
            .setMessage(R.string.pin_setup_subtitle)
            .setView(wrapInput(input))
            .setPositiveButton(R.string.action_save) { _, _ ->
                val pin = input.text?.toString().orEmpty()
                if (pinManager.setPin(pin)) {
                    Toast.makeText(context, R.string.pin_saved, Toast.LENGTH_SHORT).show()
                    onSaved(pin)
                } else {
                    Toast.makeText(context, R.string.pin_length_error, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    private fun createPinEditText(context: Context): EditText {
        return EditText(context).apply {
            hint = context.getString(R.string.pin_hint)
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            filters = arrayOf(InputFilter.LengthFilter(6))
        }
    }

    private fun wrapInput(editText: EditText): LinearLayout {
        return LinearLayout(editText.context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)
            addView(editText)
        }
    }
}
