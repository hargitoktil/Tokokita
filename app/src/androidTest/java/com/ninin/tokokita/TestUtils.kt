package com.ninin.tokokita

import android.view.View
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.matcher.BoundedMatcher
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import com.google.android.material.textfield.TextInputLayout
import org.hamcrest.Description
import org.hamcrest.Matcher

/** Matcher: TextInputLayout menampilkan pesan error tertentu. */
fun hasInputError(expected: String): Matcher<View> =
    object : BoundedMatcher<View, TextInputLayout>(TextInputLayout::class.java) {
        override fun describeTo(description: Description) {
            description.appendText("TextInputLayout dengan error: $expected")
        }

        override fun matchesSafely(item: TextInputLayout) = item.error?.toString() == expected
    }

/** Matcher: TextInputLayout tidak menampilkan error. */
fun hasNoInputError(): Matcher<View> =
    object : BoundedMatcher<View, TextInputLayout>(TextInputLayout::class.java) {
        override fun describeTo(description: Description) {
            description.appendText("TextInputLayout tanpa error")
        }

        override fun matchesSafely(item: TextInputLayout) = item.error == null
    }

/** ViewAction: klik view anak (mis. tombol +) di dalam item RecyclerView. */
fun clickChild(id: Int): ViewAction = object : ViewAction {
    override fun getConstraints(): Matcher<View> = isDisplayed()
    override fun getDescription() = "klik view anak dengan id $id"
    override fun perform(uiController: UiController, view: View) {
        view.findViewById<View>(id).performClick()
        uiController.loopMainThreadUntilIdle()
    }
}
