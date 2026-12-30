const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_jewel";
const ADMIN_EMAIL = "hmjewelbd@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validNoticePayload(now) {
  return {
    universityId: "ru",
    universityName: "University of Rajshahi",
    universityShort: "RU",
    title: "RU Admission Circular 2026-27",
    unit: "Unit A, B, C",
    category: "GENERAL",
    applicationStart: "2027-01-05",
    applicationDeadline: "2027-01-24",
    examDate: "2027-02-14",
    applicationFee: "BDT 1,320",
    eligibility: "SSC & HSC GPA total 7.00+",
    officialUrl: "https://admission.ru.ac.bd",
    sourceUrl: "https://admission-calendar.com/",
    summary: "Undergraduate admission test for RU.",
    status: "OPEN",
    createdAt: now,
    updatedAt: now,
  };
}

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

test("Public catalog: unauthenticated student can read notices, campuses, transport, contacts, but cannot write", async () => {
  const now = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("notices").doc("ru_2027").set(validNoticePayload(now));
    await db.collection("universities").doc("ru").set({
      name: "University of Rajshahi",
      shortName: "RU",
      city: "Rajshahi",
      category: "GENERAL",
      latitude: 24.3685,
      longitude: 88.6378,
      address: "Motihar, Rajshahi 6205",
      website: "https://admission.ru.ac.bd",
      departments: ["CSE | 4th Science Building | 24.3691,88.6384"],
      createdAt: now,
      updatedAt: now,
    });
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("notices").get());
  await assertSucceeds(unauthDb.collection("notices").doc("ru_2027").get());
  await assertSucceeds(unauthDb.collection("universities").get());
  await assertSucceeds(unauthDb.collection("transport_routes").get());
  await assertSucceeds(unauthDb.collection("emergency_contacts").get());

  await assertFails(unauthDb.collection("notices").doc("hack").set(validNoticePayload(now)));
  await assertFails(unauthDb.collection("notices").doc("ru_2027").delete());
});

test("Non-admin user cannot mutate catalog or list all users", async () => {
  const now = new Date(Date.now() - 10000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();

  await assertFails(aliceDb.collection("notices").doc("ru_2027").set(validNoticePayload(now)));
  await assertFails(aliceDb.collection("users").get());
});

test("Spoofed unverified admin email is rejected", async () => {
  const now = new Date(Date.now() - 10000);
  const spoofDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();

  await assertFails(spoofDb.collection("notices").doc("ru_2027").set(validNoticePayload(now)));
});

test("Super Admin can create, update, delete notices and manage users", async () => {
  const now = new Date(Date.now() - 10000);
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  await assertSucceeds(adminDb.collection("notices").doc("ru_2027").set(validNoticePayload(now)));
  await assertSucceeds(adminDb.collection("notices").doc("ru_2027").update({
    status: "CLOSING_SOON",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Reject ghost field / @DocumentId 'id' injection
  await assertFails(adminDb.collection("notices").doc("ru_bad").set({
    ...validNoticePayload(now),
    id: "ru_bad",
  }));

  // Reject tampered future timestamp
  await assertFails(adminDb.collection("notices").doc("ru_future").set(validNoticePayload(new Date(Date.now() + 60000))));

  // Manage users
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      role: "USER",
      banned: false,
      createdAt: now,
      updatedAt: now,
    });
  });
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).update({
    banned: true,
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("User profile self-registration prevents role escalation and isolates cross-user bookmarks", async () => {
  const now = new Date(Date.now() - 10000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  // Self-assigned ADMIN role must fail
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).set({
    uid: ALICE_UID,
    email: "alice@example.com",
    displayName: "Alice",
    role: "ADMIN",
    banned: false,
    createdAt: now,
    updatedAt: now,
  }));

  // Normal USER registration succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set({
    uid: ALICE_UID,
    email: "alice@example.com",
    displayName: "Alice",
    role: "USER",
    banned: false,
    createdAt: now,
    updatedAt: now,
  }));

  // Alice cannot update her own role
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    role: "ADMIN",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Bookmarks subcollection isolated
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("ru_2027").set({
    noticeId: "ru_2027",
    title: "RU Admission",
    universityShort: "RU",
    applicationDeadline: "2027-01-24",
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
});

test("Super Admin (case-insensitive email) can bootstrap ADMIN user profile and /admins record", async () => {
  const now = new Date(Date.now() - 10000);
  const superAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: "HMJewelBD@gmail.com", email_verified: true })
    .firestore();

  await assertSucceeds(superAdminDb.collection("users").doc(ADMIN_UID).set({
    uid: ADMIN_UID,
    email: "hmjewelbd@gmail.com",
    displayName: "HM Jewel",
    role: "ADMIN",
    banned: false,
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(superAdminDb.collection("admins").doc(ADMIN_UID).set({
    uid: ADMIN_UID,
    email: "hmjewelbd@gmail.com",
    addedBy: "hmjewelbd@gmail.com",
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(superAdminDb.collection("users").doc(ADMIN_UID).update({
    displayName: "Super Admin Jewel",
    email: "hmjewelbd@gmail.com",
    role: "ADMIN",
    banned: false,
    updatedAt: new Date(Date.now() - 1000),
  }));

  await assertSucceeds(superAdminDb.collection("notices").doc("ru_admin_test").set(validNoticePayload(now)));
});

