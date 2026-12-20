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
const ADMIN_EMAIL = "ambelaxmi7@gmail.com";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read catalog, config, or user data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("catalog").where("active", "==", true).get());
  await assertFails(unauthDb.collection("config").doc("platform").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
});

test("User profile isolation and safe bootstrap create/update", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Valid bootstrap payload matching AvOttRepository.ensureUserBootstrapped
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      phoneVerified: false,
      preferredLanguage: "English",
      preferredQuality: "AUTO",
      subtitlesEnabled: true,
      musicGenres: ["Cinematic", "Jazz"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user read/update denied (PII isolation)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: now })
  );

  // Owner cannot self-verify phone OTP
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ phoneVerified: true, updatedAt: now })
  );

  // Valid profile update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice M",
      preferredQuality: "1080P",
      subtitlesEnabled: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Entitlement rules prevent self-granting Premium or Download Pass", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Owner cannot create PREMIUM_ACTIVE entitlement directly
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("entitlement").doc("current").set({
      userId: ALICE_UID,
      planTier: "PREMIUM_ACTIVE",
      autoPayAuthorized: false,
      premiumPriceInr: 59,
      initialOfferDays: 60,
      trialDays: 7,
      firstChargeDay: 8,
      renewalCycleDays: 30,
      downloadPassActive: false,
      downloadPassPriceInr: 5,
      downloadPassDays: 30,
      updatedAt: now,
    })
  );

  // Owner CAN bootstrap FREE entitlement
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("entitlement").doc("current").set({
      userId: ALICE_UID,
      planTier: "FREE",
      autoPayAuthorized: false,
      premiumPriceInr: 59,
      initialOfferDays: 60,
      trialDays: 7,
      firstChargeDay: 8,
      renewalCycleDays: 30,
      downloadPassActive: false,
      downloadPassPriceInr: 5,
      downloadPassDays: 30,
      updatedAt: now,
    })
  );

  // Owner can toggle explicit AutoPay consent
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("entitlement").doc("current").update({
      autoPayAuthorized: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner CANNOT self-activate Download Pass
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("entitlement").doc("current").update({
      downloadPassActive: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Offline download creation is strictly gated behind active ₹5 Download Pass", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Bootstrap FREE entitlement with downloadPassActive=false
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("entitlement").doc("current").set({
      userId: ALICE_UID,
      planTier: "FREE",
      autoPayAuthorized: false,
      premiumPriceInr: 59,
      initialOfferDays: 60,
      trialDays: 7,
      firstChargeDay: 8,
      renewalCycleDays: 30,
      downloadPassActive: false,
      downloadPassPriceInr: 5,
      downloadPassDays: 30,
      updatedAt: now,
    })
  );

  const downloadPayload = {
    userId: ALICE_UID,
    catalogItemId: "mov_emerald_crown",
    title: "The Emerald Crown",
    contentType: "MOVIE",
    posterKey: "img_hero_emerald_crown",
    quality: "720P",
    status: "QUEUED",
    createdAt: now,
    updatedAt: now,
  };

  // Denied without Download Pass
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("downloads").doc("mov_emerald_crown").set(downloadPayload)
  );

  // Admin grants ₹5 Download Pass
  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("entitlement").doc("current").update({
      downloadPassActive: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Now download succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("downloads").doc("mov_emerald_crown").set(downloadPayload)
  );
});

test("Catalog & Admin email spoofing protection", async () => {
  const now = new Date(Date.now() - 2000);
  const catalogPayload = {
    title: "The Emerald Crown",
    type: "MOVIE",
    accessTier: "FREE",
    posterKey: "img_hero_emerald_crown",
    streamUrl: "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
    durationMinutes: 128,
    releaseYear: 2026,
    section: "Originals",
    downloadEligible: true,
    featured: true,
    active: true,
    createdAt: now,
    updatedAt: now,
  };

  // Spoofed unverified admin email MUST fail
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofDb.collection("catalog").doc("mov_test").set(catalogPayload));

  // Verified admin succeeds
  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  await assertSucceeds(adminDb.collection("catalog").doc("mov_test").set(catalogPayload));

  // Standard user can list ONLY active == true
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("catalog").where("active", "==", true).get());
  await assertFails(aliceDb.collection("catalog").get());
});

test("Watchlist, Support Tickets, and Payment Ledger rules match Kotlin", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Watchlist add
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("watchlist").doc("mov_emerald_crown").set({
      userId: ALICE_UID,
      catalogItemId: "mov_emerald_crown",
      title: "The Emerald Crown",
      contentType: "MOVIE",
      posterKey: "img_hero_emerald_crown",
      createdAt: now,
    })
  );

  // Payment order must start as PENDING_GATEWAY (cannot fake PAID)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_fake").set({
      userId: ALICE_UID,
      orderType: "PREMIUM_TRIAL",
      amountInr: 59,
      status: "PAID",
      autoPayAuthorized: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_real").set({
      userId: ALICE_UID,
      orderType: "PREMIUM_TRIAL",
      amountInr: 59,
      status: "PENDING_GATEWAY",
      autoPayAuthorized: true,
      notes: "Awaiting live gateway webhook",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Support ticket scoped query succeeds; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("support_tickets").doc("t1").set({
      userId: ALICE_UID,
      subject: "Playback help",
      message: "Checking resume sync behavior",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("support_tickets").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("support_tickets").get());
});
