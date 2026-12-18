package com.ninin.tokokita

import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.ninin.tokokita.data.CartStore
import com.ninin.tokokita.ui.main.MainActivity
import com.ninin.tokokita.util.CheckoutValidator
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI test end-to-end alur belanja:
 * Katalog -> Detail -> Keranjang -> Checkout (validasi) -> Sukses -> Katalog.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class CheckoutFlowTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Before
    fun setUp() {
        CartStore.cart.clear()
    }

    @Test
    fun alurBelanjaLengkap() {
        // 1. Pilih produk pertama (Keripik Tempe Pedas) dan tambahkan ke keranjang
        onView(withId(R.id.rvProducts)).perform(
            RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(0, click())
        )
        onView(withId(R.id.btnAddToCart)).perform(click())
        pressBack()

        // 2. Buka keranjang, cek total = Rp15.000 + ongkir Rp10.000
        onView(withId(R.id.fabCart)).perform(click())
        onView(withId(R.id.tvTotal)).check(matches(withText("Rp 25.000")))
        onView(withId(R.id.btnCheckout)).perform(click())

        // 3. Tekan bayar dengan form kosong -> muncul pesan error
        onView(withId(R.id.btnPay)).perform(click())
        onView(withId(R.id.tilName)).check(matches(hasInputError(CheckoutValidator.MSG_NAME)))
        onView(withId(R.id.tilPhone)).check(matches(hasInputError(CheckoutValidator.MSG_PHONE)))
        onView(withId(R.id.tvPaymentError)).check(matches(isDisplayed()))

        // 4. Isi form dengan benar -> error hilang
        onView(withId(R.id.etName)).perform(typeText("Ninin Sapto"), closeSoftKeyboard())
        onView(withId(R.id.tilName)).check(matches(hasNoInputError()))
        onView(withId(R.id.etPhone)).perform(typeText("081234567890"), closeSoftKeyboard())
        onView(withId(R.id.etAddress)).perform(typeText("Jl. Kampus Unsia No. 1, Jakarta"), closeSoftKeyboard())
        onView(withId(R.id.rbEwallet)).perform(scrollTo(), click())
        onView(withId(R.id.btnPay)).perform(click())

        // 5. Layar sukses tampil dan keranjang dikosongkan
        onView(withId(R.id.tvSuccessTitle)).check(matches(isDisplayed()))
        onView(withId(R.id.tvPayment)).check(matches(withText("E-Wallet (QRIS)")))
        assertTrue(CartStore.cart.isEmpty())

        // 6. Kembali ke katalog
        onView(withId(R.id.btnContinue)).perform(click())
        onView(withId(R.id.rvProducts)).check(matches(isDisplayed()))
        onView(withId(R.id.fabCart)).check(matches(withText("Keranjang")))
    }
}
