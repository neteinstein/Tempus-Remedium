package org.mariacf.tempusremedium.android

import android.app.Application
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mariacf.tempusremedium.core.ReferenceFixtures
import org.mariacf.tempusremedium.core.data.InMemoryDocumentStorage
import org.mariacf.tempusremedium.core.data.MedicationRepository
import org.mariacf.tempusremedium.core.model.AppData
import org.mariacf.tempusremedium.ui.App
import org.mariacf.tempusremedium.ui.AppViewModel
import org.mariacf.tempusremedium.ui.PlatformUi
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.time.Clock
import kotlin.time.Instant

/** Números de Emergência: from the bottom of Hoje to the dialer, with the number typed in. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "pt-rPT-w360dp-h760dp", application = Application::class)
class EmergencyNumbersTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val dialed = mutableListOf<String>()

    private fun show(data: AppData) {
        val repository = MedicationRepository(InMemoryDocumentStorage(MedicationRepository.json.encodeToString(AppData.serializer(), data)))
        runBlocking { repository.load() }
        val instant = ReferenceFixtures.now.toInstant(TimeZone.UTC)
        val clock =
            object : Clock {
                override fun now(): Instant = instant
            }
        composeRule.setContent {
            val viewModel = remember { AppViewModel(repository, clock) { TimeZone.UTC } }
            App(repository = repository, viewModel = viewModel, platform = PlatformUi(dial = { dialed += it }))
        }
        composeRule.waitForIdle()
    }

    @Test
    fun theButtonAtTheBottomOfHojeOpensTheNumbersAndDialsOne() {
        show(ReferenceFixtures.data)
        composeRule.onNodeWithText("Números de Emergência").performScrollTo().performClick()
        composeRule.onNodeWithText("Contactos úteis do SNS").assertExists()
        composeRule.onNodeWithText("Ligar 112").performClick()
        composeRule.onNodeWithText("800 250 250").performScrollTo().performClick()
        composeRule.onNodeWithText("Outras linhas úteis").performScrollTo().assertExists()
        composeRule.onNodeWithText("1414").performScrollTo().performClick()
        assertEquals(listOf("tel:112", "tel:800250250", "tel:1414"), dialed)

        composeRule.onNodeWithContentDescription("Voltar").performClick()
        composeRule.onNodeWithText("Contactos úteis do SNS").assertDoesNotExist()
        composeRule.onNodeWithText("Números de Emergência").assertExists()
    }

    @Test
    fun theButtonIsThereWithNoMedications() {
        show(AppData())
        composeRule.onNodeWithText("Números de Emergência").performScrollTo().performClick()
        composeRule.onNodeWithText("SNS 24 · 808 24 24 24").performClick()
        assertEquals(listOf("tel:808242424"), dialed)
    }

    @Test
    fun opensTheDialerWithTheNumberTypedIn() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        assertTrue(activity.openDialer("tel:112"))
        val started = shadowOf(activity).nextStartedActivity
        assertEquals(Intent.ACTION_DIAL, started.action)
        assertEquals("tel:112", started.dataString)
    }

    @Test
    fun saysSoWhenNothingCanDial() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(application).checkActivities(true)
        assertFalse(application.openDialer("tel:112"))
    }
}
