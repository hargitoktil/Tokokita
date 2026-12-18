package com.ninin.tokokita.util

/** Field-field pada form checkout. */
enum class CheckoutField { NAME, PHONE, ADDRESS, PAYMENT }

/** Hasil validasi: kosong berarti valid. */
data class ValidationResult(val errors: Map<CheckoutField, String>) {
    val isValid: Boolean get() = errors.isEmpty()
}

/**
 * Validasi form checkout. Logika dipisah dari Activity agar bisa diuji dengan unit test.
 */
object CheckoutValidator {

    /** Nomor HP Indonesia: diawali 08 / 628 / +628, total 10–13 digit. */
    private val PHONE_REGEX = Regex("^(\\+62|62|0)8[1-9][0-9]{6,10}$")

    const val MSG_NAME = "Nama minimal 3 huruf"
    const val MSG_PHONE = "Nomor HP tidak valid (contoh: 081234567890)"
    const val MSG_ADDRESS = "Alamat minimal 10 karakter"
    const val MSG_PAYMENT = "Pilih metode pembayaran"

    fun validate(
        name: String,
        phone: String,
        address: String,
        paymentSelected: Boolean
    ): ValidationResult {
        val errors = linkedMapOf<CheckoutField, String>()
        if (name.trim().length < 3) errors[CheckoutField.NAME] = MSG_NAME
        if (!isValidPhone(phone)) errors[CheckoutField.PHONE] = MSG_PHONE
        if (address.trim().length < 10) errors[CheckoutField.ADDRESS] = MSG_ADDRESS
        if (!paymentSelected) errors[CheckoutField.PAYMENT] = MSG_PAYMENT
        return ValidationResult(errors)
    }

    fun isValidPhone(phone: String): Boolean =
        PHONE_REGEX.matches(phone.replace(" ", "").replace("-", ""))
}
