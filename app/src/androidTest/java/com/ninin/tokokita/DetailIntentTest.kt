package com.ninin.tokokita

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.Intents.intending
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasData
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.espresso.intent.matcher.IntentMatchers.hasType
import androidx.test.espresso.intent.matcher.UriMatchers.hasHost
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ninin.tokokita.data.CartStore
import com.ninin.tokokita.ui.detail.DetailActivity
import org.hamcrest.Matchers.`is`
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.not
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI test untuk DetailActivity: menerima extra, stepper jumlah,
 * hasil (setResult) dan implicit intent (share & WhatsApp) yang di-stub.
 */
@RunWith(AndroidJUnit4::class)
class DetailIntentTest {

    private lateinit var scenario: ActivityScenario<DetailActivity>

    @Before
    fun setUp() {
        Intents.init()
        CartStore.cart.clear()
        val intent = DetailActivity.newIntent(ApplicationProvider.getApplicationContext(), 2)
        scenario = ActivityScenario.launchActivityForResult(intent)
    }

    @After
    fun tearDown() {
        Intents.release()
        scenario.close()
    }

    @Test
    fun menampilkanProdukDariExtra() {
        onView(withId(R.id.tvName)).check(matches(withText("Sambal Bawang Botol")))
        onView(withId(R.id.tvPrice)).check(matches(withText("Rp 25.000")))
        onView(withId(R.id.btnMinus)).check(matches(not(isEnabled())))
    }

    @Test
    fun stepperJumlah_danTambahKeKeranjang_mengembalikanResult() {
        onView(withId(R.id.btnPlus)).perform(click(), click())
        onView(withId(R.id.tvQty)).check(matches(withText("3")))
        onView(withId(R.id.tvSubtotal)).check(matches(withText("Subtotal: Rp 75.000")))

        onView(withId(R.id.btnAddToCart)).perform(click())
        assertEquals(3, CartStore.cart.totalQuantity)

        scenario.onActivity { it.finish() }
        val result = scenario.result
        assertEquals(Activity.RESULT_OK, result.resultCode)
        assertEquals(3, result.resultData.getIntExtra(DetailActivity.EXTRA_ADDED_QTY, 0))
    }

    @Test
    fun tombolBagikan_mengirimImplicitIntentActionSend() {
        intending(hasAction(Intent.ACTION_CHOOSER))
            .respondWith(Instrumentation.ActivityResult(Activity.RESULT_OK, null))

        onView(withId(R.id.btnShare)).perform(click())

        intended(
            allOf(
                hasAction(Intent.ACTION_CHOOSER),
                hasExtra(`is`(Intent.EXTRA_INTENT), allOf(hasAction(Intent.ACTION_SEND), hasType("text/plain")))
            )
        )
    }

    @Test
    fun tombolChat_membukaWhatsAppLewatActionView() {
        intending(hasAction(Intent.ACTION_VIEW))
            .respondWith(Instrumentation.ActivityResult(Activity.RESULT_OK, null))

        onView(withId(R.id.btnChat)).perform(click())

        intended(allOf(hasAction(Intent.ACTION_VIEW), hasData(hasHost("wa.me"))))
    }
}
