package com.raul.showstream

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.raul.showstream.data.SeriesRepository
import com.raul.showstream.data.SessionManager
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShowStreamUiTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private var scenario: ActivityScenario<MainActivity>? = null

    @Before
    fun prepareApp() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        // Empiezo cada prueba sin sesión ni catálogo guardado.
        SessionManager(context).clearSession()

        runBlocking {
            SeriesRepository(context).clearSeries()
        }

        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun closeApp() {
        scenario?.close()
    }

    @Test
    fun loginValidoAbreLista() {
        loginWithValidCredentials()

        // Cerrar sesión solo aparece en la pantalla del catálogo.
        composeRule
            .onNodeWithText("Cerrar sesión")
            .assertIsDisplayed()
    }

    @Test
    fun seleccionarSerieAbreDetalle() {
        loginWithValidCredentials()

        composeRule.waitUntil(timeoutMillis = 60_000) {
            composeRule
                .onAllNodesWithText("Under the Dome")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeRule
            .onNodeWithText("Under the Dome")
            .performClick()

        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule
                .onAllNodesWithText("Volver")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // Compruebo que se abrió la ficha de la serie seleccionada.
        composeRule
            .onNodeWithText("Under the Dome")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Volver")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Descripción")
            .assertExists()
    }

    private fun loginWithValidCredentials() {
        composeRule.waitUntil(timeoutMillis = 30_000) {
            composeRule
                .onAllNodesWithText("Iniciar sesión")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeRule
            .onNode(hasSetTextAction() and hasText("Email"))
            .performTextInput("admin@lasalle.es")

        composeRule
            .onNode(hasSetTextAction() and hasText("Contraseña"))
            .performTextInput("admin1234")

        composeRule
            .onNodeWithText("Iniciar sesión")
            .performClick()

        composeRule.waitUntil(timeoutMillis = 60_000) {
            composeRule
                .onAllNodesWithText("Cerrar sesión")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }
}