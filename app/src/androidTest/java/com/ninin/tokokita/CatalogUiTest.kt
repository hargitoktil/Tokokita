package com.ninin.tokokita

import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.clearText
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.espresso.matcher.ViewMatchers.hasDescendant
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.ninin.tokokita.data.CartStore
import com.ninin.tokokita.ui.detail.DetailActivity
import com.ninin.tokokita.ui.main.MainActivity
import org.hamcrest.Matchers.allOf
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI test (Espresso) untuk layar katalog: pencarian, filter kategori,
 * empty state, dan explicit intent ke DetailActivity.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class CatalogUiTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Before
    fun setUp() {
        Intents.init()
        CartStore.cart.clear()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun katalogAwal_menampilkanSemuaProduk() {
        onView(withId(R.id.rvProducts)).check(matches(isDisplayed()))
        onView(withId(R.id.tvResultCount)).check(matches(withText("10 produk ditemukan")))
    }

    @Test
    fun cariKopi_hanyaSatuHasil() {
        onView(withId(R.id.etSearch)).perform(typeText("kopi"), closeSoftKeyboard())
        onView(withId(R.id.tvResultCount)).check(matches(withText("1 produk ditemukan")))
        onView(withText("Kopi Gayo Arabika")).check(matches(isDisplayed()))
    }

    @Test
    fun pilihChipMinuman_tigaProduk() {
        onView(withText("Minuman")).perform(click())
        onView(withId(R.id.tvResultCount)).check(matches(withText("3 produk ditemukan")))
    }

    @Test
    fun kataKunciTidakAda_emptyStateDanReset() {
        onView(withId(R.id.etSearch)).perform(typeText("laptop"), closeSoftKeyboard())
        onView(withId(R.id.emptyState)).check(matches(isDisplayed()))

        onView(withId(R.id.btnResetFilter)).perform(click())
        onView(withId(R.id.tvResultCount)).check(matches(withText("10 produk ditemukan")))
    }

    @Test
    fun klikProduk_membukaDetailLewatExplicitIntent() {
        onView(withId(R.id.etSearch)).perform(clearText(), closeSoftKeyboard())
        onView(withId(R.id.rvProducts)).perform(
            RecyclerViewActions.actionOnItem<RecyclerView.ViewHolder>(
                hasDescendant(withText("Kopi Gayo Arabika")), click()
            )
        )
        // Memastikan intent yang dikirim menuju DetailActivity dengan extra id produk = 4
        intended(
            allOf(
                hasComponent(DetailActivity::class.java.name),
                hasExtra(DetailActivity.EXTRA_PRODUCT_ID, 4)
            )
        )
        onView(withId(R.id.tvPrice)).check(matches(withText("Rp 85.000")))
    }
}
