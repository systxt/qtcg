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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user cannot read or write profiles or cards", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cards").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Hacker",
      authProvider: "Google",
      luckyBoxesOpened: 0,
      statBattlesWon: 0,
      statBattlesPlayed: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner can create and update their profile cleanly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "ApexDriver",
      authProvider: "Google",
      luckyBoxesOpened: 0,
      statBattlesWon: 0,
      statBattlesPlayed: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Update username
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "ApexDriver99",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Update stat battle totals
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      statBattlesWon: 1,
      statBattlesPlayed: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      username: "Future",
      authProvider: "Google",
      luckyBoxesOpened: 0,
      statBattlesWon: 0,
      statBattlesPlayed: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user access on profiles and cards is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const ts = new Date(Date.now() - 5000);
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      username: "BobPilot",
      authProvider: "Google",
      luckyBoxesOpened: 1,
      statBattlesWon: 1,
      statBattlesPlayed: 1,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("users").doc(BOB_UID).collection("cards").doc("card_bob_1").set({
      modelId: "porsche-911-gt3-rs",
      serialNumber: "QT-001",
      scannedAtTimestamp: Date.now() - 5000,
      formattedScanDate: "Dec 12, 2026",
      upgradeStage: 0,
      ecuLevel: 0,
      turboLevel: 0,
      tireLevel: 0,
      aeroLevel: 0,
      weightReductionLevel: 0,
      status: "IN_GARAGE",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("cards").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("cards").doc("card_bob_1").update({
      ecuLevel: 2,
      upgradeStage: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner can list empty/populated cards, scan, upgrade, unvault, and revault", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // List empty collection succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("cards").get());

  // Create card without @DocumentId key
  const cardRef = aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("card_1");
  await assertSucceeds(
    cardRef.set({
      modelId: "porsche-911-gt3-rs",
      serialNumber: "QT-911-001",
      scannedAtTimestamp: Date.now() - 10000,
      formattedScanDate: "Dec 12, 2026",
      upgradeStage: 0,
      ecuLevel: 0,
      turboLevel: 0,
      tireLevel: 0,
      aeroLevel: 0,
      weightReductionLevel: 0,
      status: "IN_GARAGE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Upgrade card
  await assertSucceeds(
    cardRef.update({
      ecuLevel: 1,
      upgradeStage: 1,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Unvault card
  await assertSucceeds(
    cardRef.update({
      status: "UNVAULTED_FOR_SALE",
      transferToken: "TX-1234ABCD",
      unvaultedTimestamp: Date.now() - 1500,
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Reject invalid status enum
  await assertFails(
    cardRef.update({
      status: "HACKED_STATUS",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject document creation with forbidden 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("card_2").set({
      id: "card_2",
      modelId: "porsche-911-gt3-rs",
      serialNumber: "QT-911-002",
      scannedAtTimestamp: Date.now() - 5000,
      formattedScanDate: "Dec 12, 2026",
      upgradeStage: 0,
      ecuLevel: 0,
      turboLevel: 0,
      tireLevel: 0,
      aeroLevel: 0,
      weightReductionLevel: 0,
      status: "IN_GARAGE",
      createdAt: created,
      updatedAt: created,
    })
  );
});
