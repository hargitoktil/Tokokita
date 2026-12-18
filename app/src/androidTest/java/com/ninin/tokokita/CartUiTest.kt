package com.ninin.tokokita

import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.swipeLeft
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ninin.tokokita.data.CartStore
import com.ninin.tokokita.data.ProductRepository
import com.ninin.tokokita.ui.cart.CartActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** UI test keranjang: total & ongkir, tombol +, swipe hapus, dan Undo. */
@RunWith(AndroidJUnit4::class)
class CartUiTest {

    private lateinit var scenario: ActivityScenario<CartActivity>

    @Before
    fun setUp() {
        CartStore.cart.clear()
        CartStore.cart.add(ProductRepository.getById(1)!!, 2) // 2 x Rp15.000
        scenario = ActivityScenario.launch(CartActivity::class.java)
    }

    @After
    fun tearDown() {
        scenario.close()
        CartStore.cart.clear()
    }

    @Test
    fun menampilkanTotalDenganOngkir() {
        onView(withId(R.id.tvSubtotal)).check(matches(withText("Rp 30.000")))
        onView(withId(R.id.tvShipping)).check(matches(withText("Rp 10.000")))
        onView(withId(R.id.tvTotal)).check(matches(withText("Rp 40.000")))
    }

    @Test
    fun tombolTambah_memperbaruiTotal() {
        onView(withId(R.id.rvCart)).perform(
            RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(0, clickChild(R.id.btnPlus))
        )
        onView(withId(R.id.tvSubtotal)).check(matches(withText("Rp 45.000")))
        assertEquals(3, CartStore.cart.totalQuantity)
    }

    @Test
    fun swipeHapus_laluUndo() {
        onView(withId(R.id.rvCart)).perform(
            RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(0, swipeLeft())
        )
        onView(withId(R.id.emptyState)).check(matches(isDisplayed()))

        onView(withText("Batal")).perform(click())
        onView(withId(R.id.rvCart)).check(matches(isDisplayed()))
        assertEquals(2, CartStore.cart.totalQuantity)
    }
}
