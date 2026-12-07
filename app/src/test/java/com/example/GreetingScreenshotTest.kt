package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.UserProfile
import com.example.manager.ApkInfo
import com.example.ui.components.HeaderBar
import com.example.ui.dialogs.EditIdCardModalDialog
import com.example.ui.dialogs.IdCardModalDialog
import com.example.ui.dialogs.ShareApkModalDialog
import com.example.ui.theme.GuiaAlertaTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    composeTestRule.setContent {
      GuiaAlertaTheme {
        HeaderBar(
          isFlashlightOn = false,
          onToggleFlashlight = {},
          onOpenIdCard = {},
          onOpenCalmingGuide = {},
          onOpenSirenTool = {},
          onOpenConfig = {},
          onOpenProfile = {}
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }

  @Test
  fun id_card_screenshot() {
    val sampleProfile = UserProfile(
      name = "Lucas Mendes",
      condition = "Autismo (TEA)",
      documentNumber = "123.456.789-00",
      birthDate = "12/05/1998",
      cidCode = "F84.0",
      bloodType = "O+",
      allergies = "Dipirona",
      medicalNotes = "Em caso de crise sensorial, levar a local calmo e não tocar sem autorização.",
      guardianName = "Maria Mendes (Mãe)",
      guardianPhone = "+55 11 98765-4321",
      badgeTheme = "indigo",
      badgeSymbol = "puzzle"
    )

    composeTestRule.setContent {
      GuiaAlertaTheme {
        IdCardModalDialog(
          userProfile = sampleProfile,
          onSpeakCard = {},
          onOpenConfigureCard = {},
          onDismiss = {}
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/id_card_dialog.png")
  }

  @Test
  fun edit_id_card_screenshot() {
    val sampleProfile = UserProfile(
      name = "Lucas Mendes",
      condition = "Autismo (TEA)",
      documentNumber = "123.456.789-00",
      birthDate = "12/05/1998",
      cidCode = "F84.0",
      bloodType = "O+",
      allergies = "Dipirona",
      medicalNotes = "Em caso de crise sensorial, levar a local calmo e não tocar sem autorização.",
      guardianName = "Maria Mendes (Mãe)",
      guardianPhone = "+55 11 98765-4321",
      badgeTheme = "emerald",
      badgeSymbol = "sunflower"
    )

    composeTestRule.setContent {
      GuiaAlertaTheme {
        EditIdCardModalDialog(
          userProfile = sampleProfile,
          onSaveIdCard = { _, _, _, _, _, _, _, _, _, _, _, _ -> },
          onDismiss = {}
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/edit_id_card_dialog.png")
  }

  @Test
  fun share_apk_dialog_screenshot() {
    val sampleApkInfo = ApkInfo(
      appName = "GuiaAlerta",
      packageName = "com.example",
      versionName = "1.0.0",
      versionCode = 1L,
      fileSizeBytes = 18874368L,
      formattedSize = "18.0 MB",
      sourcePath = "/data/app/GuiaAlerta.apk",
      isAvailable = true
    )

    composeTestRule.setContent {
      GuiaAlertaTheme {
        ShareApkModalDialog(
          apkInfo = sampleApkInfo,
          isPreparing = false,
          onShareApk = {},
          onShareInstructions = {},
          onDismiss = {}
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/share_apk_dialog.png")
  }
}

