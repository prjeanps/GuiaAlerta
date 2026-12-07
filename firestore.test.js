const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: cannot read or write any user settings or subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice",
      condition: "Baixa Visão",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("contacts").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("phrases").get());
});

test("Authenticated owner: valid UserSettings create and partial update succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      name: "Alice Silva",
      condition: "Autismo (TEA)",
      voiceVolume: 0.9,
      vibrationIntensity: "strong",
      highContrast: false,
      flashlightAlertEnabled: true,
      sirenSoundEnabled: true,
      medicalNotes: "Levar para local silencioso",
      bloodType: "O+",
      allergies: "Dipirona",
      guardianName: "Carlos",
      guardianPhone: "+5511999999999",
      buttonSize: "large",
      buttonModel: "high_contrast",
      buttonShape: "pill",
      documentNumber: "123.456.789-00",
      birthDate: "01/01/1995",
      cidCode: "F84.0",
      badgeTheme: "indigo",
      badgeSymbol: "puzzle",
      accessPinHash: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update on settings preserves createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      buttonSize: "grid",
      buttonModel: "gradient",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mutating createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid buttonModel enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      buttonModel: "neon_invalid",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      buttonSize: "compact",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's settings, contacts, phrases, or logs", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice",
      condition: "Baixa Visão",
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(ALICE_UID).collection("contacts").doc("c1").set({
      userId: ALICE_UID,
      name: "Mãe",
      phone: "11999998888",
      createdAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ name: "Hijacked", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("contacts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("contacts").doc("c1").delete());
  await assertFails(bobDb.collection("users").get());
});

test("Authenticated owner: contacts, phrases, and alert_logs CRUD with strict schema parity", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Contacts
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("contacts").doc("contact_1").set({
      userId: ALICE_UID,
      name: "Carlos Silva",
      phone: "+5511988887777",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("contacts").get()
  );
  // Reject contact with extra @DocumentId 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("contacts").doc("contact_2").set({
      id: "contact_2",
      userId: ALICE_UID,
      name: "Extra",
      phone: "123",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Phrases
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("phrases").doc("phrase_1").set({
      userId: ALICE_UID,
      category: "Comunicação",
      title: "Preciso de água",
      spokenText: "Por favor, preciso de um copo de água.",
      iconName: "chat",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("phrases").get()
  );

  // Alert logs (with and without optional lat/lng)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alert_logs").doc("log_1").set({
      userId: ALICE_UID,
      alertType: "SOS",
      timestamp: Date.now() - 1000,
      formattedDateTime: "24/11/2026 08:30:00",
      latitude: -23.5505,
      longitude: -46.6333,
      summary: "Alerta SOS acionado",
      createdAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alert_logs").doc("log_2").set({
      userId: ALICE_UID,
      alertType: "TRAVESSIA",
      timestamp: Date.now() - 500,
      formattedDateTime: "24/11/2026 08:31:00",
      summary: "Travessia solicitada",
      createdAt: created,
    })
  );
  // Alert logs are immutable (no update)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("alert_logs").doc("log_1").update({
      summary: "Tampered",
    })
  );
});
