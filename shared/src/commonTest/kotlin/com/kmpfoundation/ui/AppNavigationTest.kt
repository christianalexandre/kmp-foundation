package com.kmpfoundation.ui

import androidx.compose.material3.Text
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.kmpfoundation.core.testing.FakeDeviceScanner
import com.kmpfoundation.di.initKoin
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppNavigationTest {

    private val scanner = FakeDeviceScanner()

    @BeforeTest
    fun setUp() = initKoin(deviceScanner = scanner)

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun theRootHasNoWayBack() = runComposeUiTest {
        openAppWithOneDevice()

        onNodeWithText("Voltar").assertDoesNotExist()
    }

    @Test
    fun theDetailHostsTheNativeSurfaceAndComesBack() = runComposeUiTest {
        openAppWithOneDevice()

        onNodeWithText("Câmera A").performClick()
        waitForIdle()
        onNodeWithText("nativo a").assertIsDisplayed()

        onNodeWithText("Voltar").performClick()
        waitForIdle()
        onNodeWithText("Câmera A").assertIsDisplayed()
    }

    /** A rota só leva o id: o nome na tela prova que o repositório é o mesmo da lista. */
    @Test
    fun settingsOpenOnTopOfTheDetailAndFindTheDevice() = runComposeUiTest {
        openAppWithOneDevice()

        onNodeWithText("Câmera A").performClick()
        waitForIdle()
        onNodeWithText("Abrir ajustes").performClick()
        waitForIdle()
        onNodeWithText("Câmera A").assertIsDisplayed()

        onNodeWithText("Voltar").performClick()
        waitForIdle()
        onNodeWithText("nativo a").assertIsDisplayed()
    }

    private fun ComposeUiTest.openAppWithOneDevice() {
        setContent { App(devicePreview = { id, modifier -> Text("nativo $id", modifier) }) }
        onNodeWithText("Buscar dispositivos").performClick()
        waitForIdle()
        scanner.emit("a", "Câmera A")
        waitForIdle()
    }
}
