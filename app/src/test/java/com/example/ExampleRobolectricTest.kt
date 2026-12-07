package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AlertEventLog
import com.example.data.EmergencyContact
import com.example.data.QuickPhrase
import com.example.data.UserProfile
import com.example.manager.AudioRecorderManager
import com.example.manager.ApkShareManager
import com.example.manager.BackupManager
import com.example.manager.PixPayloadGenerator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("GuiaAlerta", appName)
  }

  @Test
  fun `verify audio recorder helper class`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val manager = AudioRecorderManager(context)
    assertNotNull(manager)
    assertEquals(false, manager.isRecording.value)
    assertEquals(0, manager.recordingDurationSeconds.value)
  }

  @Test
  fun `verify backup manager export and parse`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val backupManager = BackupManager(context)

    val profile = UserProfile(
      name = "Maria Silva",
      condition = "Baixa Visão",
      medicalNotes = "Usa óculos de alta dioptria",
      bloodType = "O+",
      allergies = "Dipirona",
      guardianName = "Carlos Silva",
      guardianPhone = "+5511999999999",
      buttonSize = "compact",
      buttonModel = "high_contrast",
      buttonShape = "pill",
      documentNumber = "123.456.789-00",
      birthDate = "15/04/1990",
      cidCode = "H54.0",
      badgeTheme = "emerald",
      badgeSymbol = "sunflower"
    )
    val contacts = listOf(
      EmergencyContact(name = "Carlos", phone = "11999999999"),
      EmergencyContact(name = "Ana", phone = "11888888888")
    )
    val customPhrases = listOf(
      QuickPhrase(
        category = "Comunicação",
        title = "Preciso de água",
        spokenText = "Por favor, você poderia me fornecer um copo de água?",
        isCustom = true
      )
    )
    val logs = listOf(
      AlertEventLog(
        alertType = "SOS",
        formattedDateTime = "19/08/2026 16:20:00",
        latitude = -23.5505,
        longitude = -46.6333,
        summary = "Teste de Alerta SOS"
      )
    )

    val jsonString = backupManager.generateBackupJson(profile, contacts, customPhrases, logs)
    assertTrue(jsonString.contains("Maria Silva"))
    assertTrue(jsonString.contains("Carlos"))
    assertTrue(jsonString.contains("Preciso de água"))
    assertTrue(jsonString.contains("123.456.789-00"))
    assertTrue(jsonString.contains("H54.0"))
    assertTrue(jsonString.contains("emerald"))
    assertTrue(jsonString.contains("sunflower"))

    val parsedResult = backupManager.parseBackupJson(jsonString)
    assertTrue(parsedResult.isSuccess)

    val backupData = parsedResult.getOrThrow()
    assertNotNull(backupData.profile)
    assertEquals("Maria Silva", backupData.profile?.name)
    assertEquals("Baixa Visão", backupData.profile?.condition)
    assertEquals("O+", backupData.profile?.bloodType)
    assertEquals("compact", backupData.profile?.buttonSize)
    assertEquals("high_contrast", backupData.profile?.buttonModel)
    assertEquals("pill", backupData.profile?.buttonShape)
    assertEquals("123.456.789-00", backupData.profile?.documentNumber)
    assertEquals("15/04/1990", backupData.profile?.birthDate)
    assertEquals("H54.0", backupData.profile?.cidCode)
    assertEquals("emerald", backupData.profile?.badgeTheme)
    assertEquals("sunflower", backupData.profile?.badgeSymbol)
    assertEquals(2, backupData.contacts.size)
    assertEquals(1, backupData.customPhrases.size)
    assertEquals(1, backupData.alertLogs.size)
  }

  @Test
  fun `verify local snapshot creation and reading`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val backupManager = BackupManager(context)

    val profile = UserProfile(name = "João Santos")
    val json = backupManager.generateBackupJson(profile, emptyList(), emptyList(), emptyList())
    backupManager.saveLocalSnapshot(json)

    val loaded = backupManager.loadLocalSnapshot()
    assertNotNull(loaded)
    assertTrue(loaded!!.contains("João Santos"))

    val info = backupManager.getLocalSnapshotInfo()
    assertTrue(info.exists)
  }

  @Test
  fun `verify apk share manager info and preparation`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val apkShareManager = ApkShareManager(context)

    val info = apkShareManager.getApkInfo()
    assertNotNull(info)
    assertEquals("GuiaAlerta", info.appName)
    assertEquals(context.packageName, info.packageName)
    assertNotNull(info.versionName)
    assertNotNull(info.formattedSize)

    val result = apkShareManager.prepareApkForSharing()
    assertTrue(result.isSuccess)
    val apkFile = result.getOrThrow()
    assertNotNull(apkFile)
    assertTrue(apkFile.exists())
    assertEquals("GuiaAlerta.apk", apkFile.name)
  }

  @Test
  fun `verify apk share instructions text generation`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val apkShareManager = ApkShareManager(context)
    val shared = apkShareManager.shareInstallationInstructions()
    assertTrue(shared)
  }

  @Test
  fun `verify pix payload and qr bitmap generation for prjeanps89`() {
    val payloadFree = PixPayloadGenerator.generatePixPayload()
    assertTrue(payloadFree.contains("br.gov.bcb.pix"))
    assertTrue(payloadFree.contains("prjeanps89@gmail.com"))
    assertTrue(payloadFree.startsWith("000201"))
    assertTrue(payloadFree.contains("6304"))
    val withoutCrc = payloadFree.dropLast(4)
    val expectedCrc = PixPayloadGenerator.computeCrc16Ccitt(withoutCrc)
    assertEquals(expectedCrc, payloadFree.takeLast(4))

    val payloadWithAmount = PixPayloadGenerator.generatePixPayload(amount = 25.0)
    assertTrue(payloadWithAmount.contains("540525.00"))

    val qrBitmap = PixPayloadGenerator.generateQrCodeBitmap(payloadFree, sizePx = 256)
    assertNotNull(qrBitmap)
    assertEquals(256, qrBitmap!!.width)
    assertEquals(256, qrBitmap.height)
  }

  @Test
  fun `verify access pin hashing consistency across devices`() {
    val hash1 = PixPayloadGenerator.hashAccessPin("uid_abc", "1234")
    val hash2 = PixPayloadGenerator.hashAccessPin("uid_abc", " 1234 ")
    val hashBlank = PixPayloadGenerator.hashAccessPin("uid_abc", "")
    assertEquals(64, hash1.length)
    assertEquals(hash1, hash2)
    assertEquals("", hashBlank)
  }
}
