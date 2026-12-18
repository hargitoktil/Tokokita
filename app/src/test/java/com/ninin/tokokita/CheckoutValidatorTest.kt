package com.ninin.tokokita

import com.ninin.tokokita.util.CheckoutField
import com.ninin.tokokita.util.CheckoutValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit test untuk aturan validasi form checkout. */
class CheckoutValidatorTest {

    @Test
    fun dataLengkap_valid() {
        val result = CheckoutValidator.validate(
            "Ninin Sapto", "081234567890", "Jl. Merdeka No. 10, Jakarta", true
        )
        assertTrue(result.isValid)
    }

    @Test
    fun semuaKosong_empatError() {
        val result = CheckoutValidator.validate("", "", "", false)
        assertFalse(result.isValid)
        assertEquals(
            setOf(CheckoutField.NAME, CheckoutField.PHONE, CheckoutField.ADDRESS, CheckoutField.PAYMENT),
            result.errors.keys
        )
    }

    @Test
    fun namaTerlaluPendek_error() {
        val result = CheckoutValidator.validate("Ab", "081234567890", "Jl. Merdeka No. 10", true)
        assertEquals(CheckoutValidator.MSG_NAME, result.errors[CheckoutField.NAME])
    }

    @Test
    fun formatNomorHp_diterima() {
        assertTrue(CheckoutValidator.isValidPhone("081234567890"))
        assertTrue(CheckoutValidator.isValidPhone("+6281234567890"))
        assertTrue(CheckoutValidator.isValidPhone("6281234567890"))
        assertTrue(CheckoutValidator.isValidPhone("0812-3456-7890"))
    }

    @Test
    fun formatNomorHp_ditolak() {
        assertFalse(CheckoutValidator.isValidPhone("12345"))
        assertFalse(CheckoutValidator.isValidPhone("0212345678"))   // telepon rumah
        assertFalse(CheckoutValidator.isValidPhone("08abc1234567"))
        assertFalse(CheckoutValidator.isValidPhone("08123456789012345"))
    }

    @Test
    fun alamatPendek_error() {
        val result = CheckoutValidator.validate("Ninin", "081234567890", "Jl. A", true)
        assertEquals(CheckoutValidator.MSG_ADDRESS, result.errors[CheckoutField.ADDRESS])
    }
}
