const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const OWNER_UID = "owner_uid_999";
const OWNER_EMAIL = "sakina887317@gmail.com";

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

function ownerDb() {
  return testEnv
    .authenticatedContext(OWNER_UID, {
      email: OWNER_EMAIL,
      email_verified: true,
    })
    .firestore();
}

function spoofedOwnerDb() {
  return testEnv
    .authenticatedContext("spoof_uid", {
      email: OWNER_EMAIL,
      email_verified: false,
    })
    .firestore();
}

test("Unauthenticated user: denied across all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("tutorials").where("published", "==", true).get());
  await assertFails(db.collection("categories").where("active", "==", true).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("drawings").get());
  await assertFails(db.collection("reports").where("reporterUid", "==", ALICE_UID).get());
});

test("User profile: owner CRUD, cross-user isolation, and privilege escalation prevention", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice creates her own profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      preferredLanguage: "hi",
      drawingsCount: 0,
      tutorialsCompletedCount: 0,
      totalXp: 0,
      blocked: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice updates allowed fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Sharma",
      preferredLanguage: "en",
      drawingsCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / self-admin / self-unblock
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      blocked: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user isolation: Bob cannot read Alice's PII or list all users
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Private drawings & tutorial progress: strict user isolation and schema checks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Create drawing (no @DocumentId `id` key)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("drawings").doc("draw_1").set({
      userId: ALICE_UID,
      title: "MS Dhoni Sketch",
      tutorialId: "ms_dhoni",
      tutorialTitle: "MS Dhoni",
      status: "in_progress",
      strokesJson: "[]",
      strokeCount: 12,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject `id` field inside document body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("drawings").doc("draw_2").set({
      id: "draw_2",
      userId: ALICE_UID,
      title: "Invalid ID Field",
      status: "in_progress",
      strokesJson: "[]",
      strokeCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // List & update own drawing succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("drawings").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("drawings").doc("draw_1").update({
      status: "completed",
      strokeCount: 25,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot access Alice's drawings
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("drawings").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("drawings").doc("draw_1").get());

  // Progress subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("naruto").set({
      userId: ALICE_UID,
      tutorialId: "naruto",
      tutorialTitle: "Naruto",
      category: "Anime & Cartoon",
      difficulty: "beginner",
      currentStep: 3,
      totalSteps: 6,
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("progress").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("progress").get());
});

test("Admin security: email spoofing rejected, non-admin blocked, owner & delegated admin allowed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofDb = spoofedOwnerDb();
  const adminDb = ownerDb();
  const now = new Date(Date.now() - 1000);

  // Non-admin and spoofed unverified owner cannot write tutorials, categories, or admins
  const tutorialPayload = {
    titleEn: "Virat Kohli",
    titleHi: "विराट कोहली",
    category: "Indian Cricket",
    difficulty: "intermediate",
    published: true,
    stepsJson: "[]",
    createdBy: OWNER_UID,
    createdAt: now,
    updatedAt: now,
  };
  await assertFails(aliceDb.collection("tutorials").doc("kohli_custom").set(tutorialPayload));
  await assertFails(spoofDb.collection("tutorials").doc("kohli_custom").set(tutorialPayload));
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@example.com",
      grantedBy: ALICE_UID,
      createdAt: now,
    })
  );

  // Verified owner creates published and draft tutorials + category
  await assertSucceeds(adminDb.collection("tutorials").doc("kohli_custom").set(tutorialPayload));
  await assertSucceeds(
    adminDb.collection("tutorials").doc("draft_tut").set({
      ...tutorialPayload,
      published: false,
    })
  );
  await assertSucceeds(
    adminDb.collection("categories").doc("indian_cricket").set({
      nameEn: "Indian Cricket",
      nameHi: "भारतीय क्रिकेट",
      active: true,
      sortOrder: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Regular user can list ONLY published tutorials and active categories
  await assertSucceeds(aliceDb.collection("tutorials").where("published", "==", true).get());
  await assertFails(aliceDb.collection("tutorials").get());
  await assertFails(aliceDb.collection("tutorials").doc("draft_tut").get());
  await assertSucceeds(aliceDb.collection("categories").where("active", "==", true).get());

  // Owner grants admin to Alice, now Alice can list users and update tutorials
  await assertSucceeds(
    adminDb.collection("admins").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@example.com",
      grantedBy: OWNER_UID,
      createdAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").get());
  await assertSucceeds(
    aliceDb.collection("tutorials").doc("draft_tut").update({
      published: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Reports & App Settings: user submission and admin moderation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = ownerDb();
  const now = new Date(Date.now() - 1000);

  // Alice submits report
  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      reporterUid: ALICE_UID,
      targetType: "tutorial",
      targetId: "naruto",
      reason: "Step 3 arrow is unclear",
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice cannot resolve her own report or view Bob's reports
  await assertFails(
    aliceDb.collection("reports").doc("rep_1").update({
      status: "resolved",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("reports").doc("rep_1").get());
  await assertSucceeds(aliceDb.collection("reports").where("reporterUid", "==", ALICE_UID).get());

  // Owner reviews and resolves report
  await assertSucceeds(adminDb.collection("reports").get());
  await assertSucceeds(
    adminDb.collection("reports").doc("rep_1").update({
      status: "resolved",
      adminNote: "Fixed step 3 guide lines",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // App settings
  await assertSucceeds(
    adminDb.collection("app_settings").doc("global").set({
      announcementEn: "Welcome to M7 Sketch!",
      announcementHi: "M7 Sketch में आपका स्वागत है!",
      defaultDifficulty: "beginner",
      publicEnabled: true,
      updatedBy: OWNER_UID,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("app_settings").where("publicEnabled", "==", true).get());
  await assertFails(
    aliceDb.collection("app_settings").doc("global").update({
      announcementEn: "Hacked",
      updatedBy: ALICE_UID,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
