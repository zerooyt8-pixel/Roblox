const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_ken_001";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const BOOTSTRAP_ADMIN_UID = "admin_bootstrap_999";
const OWNER_KEY_DIGEST = "baeff8258e375fd8c56d70a98fb42e55c550ae422be6194a9f7369de50fb95e8";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("app_config").doc("global").get());
  await assertFails(unauthDb.collection("access_keys").doc("KEY-24H-AAA").get());
  await assertFails(unauthDb.collection("device_activations").where("userId", "==", ALICE_UID).get());
  await assertFails(
    unauthDb.collection("security_events").doc("evt_1").set({
      userId: ALICE_UID,
      ownerUid: "",
      observerUids: [],
      deviceId: "dev_1",
      deviceModel: "Pixel",
      severity: "WARNING",
      eventType: "TAMPER",
      details: "Test",
      acknowledged: false,
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner admin claim succeeds only with exact SHA-256 digest and rejects wrong digest or list scraping", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Wrong digest rejected
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      userId: ALICE_UID,
      keyDigest: "0000000000000000000000000000000000000000000000000000000000000000",
      deviceModel: "Pixel 8",
      createdAt: now,
    })
  );

  // Valid SHA-256 owner key digest succeeds
  await assertSucceeds(
    ownerDb.collection("admins").doc(OWNER_UID).set({
      userId: OWNER_UID,
      keyDigest: OWNER_KEY_DIGEST,
      deviceModel: "Samsung S24",
      createdAt: now,
    })
  );

  // Cannot list admins or read another admin doc
  await assertFails(aliceDb.collection("admins").get());
  await assertFails(aliceDb.collection("admins").doc(OWNER_UID).get());
});

test("AppConfig global toggle: owner can create/update keylessEnabled, regular user can only get", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Claim owner first
  await assertSucceeds(
    ownerDb.collection("admins").doc(OWNER_UID).set({
      userId: OWNER_UID,
      keyDigest: OWNER_KEY_DIGEST,
      deviceModel: "Pixel 9",
      createdAt: now,
    })
  );

  // Regular user cannot create/update app_config/global
  await assertFails(
    aliceDb.collection("app_config").doc("global").set({
      keylessEnabled: true,
      ownerUid: ALICE_UID,
      adminUids: [ALICE_UID],
      updatedAt: now,
    })
  );

  // Owner creates app_config/global
  await assertSucceeds(
    ownerDb.collection("app_config").doc("global").set({
      keylessEnabled: true,
      ownerUid: OWNER_UID,
      adminUids: [OWNER_UID],
      updatedAt: now,
    })
  );

  // Regular user can get app_config/global to check keyless mode
  await assertSucceeds(aliceDb.collection("app_config").doc("global").get());

  // Regular user cannot update keylessEnabled
  await assertFails(
    aliceDb.collection("app_config").doc("global").update({
      keylessEnabled: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Access keys: owner creates keys for all tiers; regular user can redeem once by ID but cannot tamper duration or list all keys", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    ownerDb.collection("admins").doc(OWNER_UID).set({
      userId: OWNER_UID,
      keyDigest: OWNER_KEY_DIGEST,
      deviceModel: "OwnerDevice",
      createdAt: now,
    })
  );

  // Owner creates 24hours key
  await assertSucceeds(
    ownerDb.collection("access_keys").doc("KEY-24H-1001").set({
      tier: "24hours",
      durationMillis: 86400000,
      createdByUid: OWNER_UID,
      ownerUid: OWNER_UID,
      observerUids: [OWNER_UID],
      maxUses: 1,
      useCount: 0,
      revoked: false,
      expiresAt: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Regular user cannot create keys
  await assertFails(
    aliceDb.collection("access_keys").doc("KEY-FAKE-1").set({
      tier: "Lifetime",
      durationMillis: 0,
      createdByUid: ALICE_UID,
      ownerUid: "",
      observerUids: [],
      maxUses: 1,
      useCount: 0,
      revoked: false,
      expiresAt: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Regular user can get specific key doc by ID
  await assertSucceeds(aliceDb.collection("access_keys").doc("KEY-24H-1001").get());

  // Regular user CANNOT list unfiltered keys
  await assertFails(aliceDb.collection("access_keys").get());

  // Tampered future expiration beyond durationMillis is rejected
  await assertFails(
    aliceDb.collection("access_keys").doc("KEY-24H-1001").update({
      redeemedByUid: ALICE_UID,
      redeemedDeviceId: "dev_alice_1",
      redeemedDeviceModel: "Pixel 7",
      useCount: 1,
      expiresAt: Date.now() + 86400000 * 30,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid redemption by Alice succeeds
  await assertSucceeds(
    aliceDb.collection("access_keys").doc("KEY-24H-1001").update({
      redeemedByUid: ALICE_UID,
      redeemedDeviceId: "dev_alice_1",
      redeemedDeviceModel: "Pixel 7",
      useCount: 1,
      expiresAt: Date.now() + 86400000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot hijack Alice's already redeemed key
  await assertFails(
    bobDb.collection("access_keys").doc("KEY-24H-1001").update({
      redeemedByUid: BOB_UID,
      redeemedDeviceId: "dev_bob_1",
      redeemedDeviceModel: "Moto G",
      useCount: 1,
      expiresAt: Date.now() + 86400000,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Owner lists keys using observerUids filter
  await assertSucceeds(
    ownerDb.collection("access_keys").where("observerUids", "array-contains", OWNER_UID).get()
  );
});

test("Device activations and security events: user scoped writes, owner global visibility, spoofed admin rejected", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "johnangac21@gmail.com",
    email_verified: false,
  }).firestore();
  const realBootstrapDb = testEnv.authenticatedContext(BOOTSTRAP_ADMIN_UID, {
    email: "johnangac21@gmail.com",
    email_verified: true,
  }).firestore();

  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    ownerDb.collection("admins").doc(OWNER_UID).set({
      userId: OWNER_UID,
      keyDigest: OWNER_KEY_DIGEST,
      deviceModel: "OwnerPhone",
      createdAt: now,
    })
  );

  const activationId = `${ALICE_UID}_dev_alice_1`;
  await assertSucceeds(
    aliceDb.collection("device_activations").doc(activationId).set({
      userId: ALICE_UID,
      ownerUid: OWNER_UID,
      observerUids: [OWNER_UID],
      deviceId: "dev_alice_1",
      deviceModel: "Pixel 7",
      manufacturer: "Google",
      androidVersion: "14",
      appSignatureSha256: "abc123def456",
      keyId: "KEY-24H-1001",
      tier: "24hours",
      active: true,
      tamperFlagged: false,
      tamperSummary: "Verified",
      expiresAtMillis: Date.now() + 86400000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("device_activations").doc(`${ALICE_UID}_future`).set({
      userId: ALICE_UID,
      ownerUid: OWNER_UID,
      observerUids: [OWNER_UID],
      deviceId: "future",
      deviceModel: "Pixel 7",
      manufacturer: "Google",
      androidVersion: "14",
      appSignatureSha256: "abc123",
      keyId: "KEY-24H-1001",
      tier: "24hours",
      active: true,
      tamperFlagged: false,
      tamperSummary: "OK",
      expiresAtMillis: 0,
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Alice reports security event
  await assertSucceeds(
    aliceDb.collection("security_events").doc("evt_alice_1").set({
      userId: ALICE_UID,
      ownerUid: OWNER_UID,
      observerUids: [OWNER_UID],
      deviceId: "dev_alice_1",
      deviceModel: "Pixel 7",
      severity: "CRITICAL",
      eventType: "DEBUGGER_DETECTED",
      details: "TracerPid non-zero detected",
      acknowledged: false,
      createdAt: now,
    })
  );

  // Bob cannot read Alice's device activation or list all security events
  await assertFails(bobDb.collection("device_activations").doc(activationId).get());
  await assertFails(bobDb.collection("security_events").get());

  // Spoofed unverified admin email cannot list global records
  await assertFails(spoofedAdminDb.collection("device_activations").get());

  // Owner queries global device activations and security events via observerUids
  await assertSucceeds(
    ownerDb.collection("device_activations").where("observerUids", "array-contains", OWNER_UID).get()
  );
  await assertSucceeds(
    ownerDb.collection("security_events").where("observerUids", "array-contains", OWNER_UID).get()
  );

  // Owner can acknowledge security event
  await assertSucceeds(
    ownerDb.collection("security_events").doc("evt_alice_1").update({
      acknowledged: true,
    })
  );

  // Verified bootstrapped admin can list unfiltered
  await assertSucceeds(realBootstrapDb.collection("device_activations").get());
});

test("User-scoped roblox_profiles subcollection enforces strict user isolation and schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("roblox_profiles").doc("rbx_12345").set({
      robloxUserId: 12345,
      username: "hazem",
      displayName: "hazem",
      avatarUrl: "https://tr.rbxcdn.com/headshot.png",
      fullAvatarUrl: "https://tr.rbxcdn.com/full.png",
      verified: true,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("roblox_profiles").get()
  );

  // @DocumentId 'id' rejected inside stored payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("roblox_profiles").doc("rbx_999").set({
      id: "rbx_999",
      robloxUserId: 999,
      username: "bad",
      displayName: "bad",
      avatarUrl: "",
      fullAvatarUrl: "",
      verified: false,
      active: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot access Alice's roblox profiles
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("roblox_profiles").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("roblox_profiles").doc("rbx_12345").delete()
  );
});

test("12hours hashed access keys, access_logs, and transaction_logs enforce validation and owner-only visibility", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    ownerDb.collection("admins").doc(OWNER_UID).set({
      userId: OWNER_UID,
      keyDigest: OWNER_KEY_DIGEST,
      deviceModel: "OwnerDevice",
      createdAt: now,
    })
  );

  // 12hours hashed key with keyHint
  const hashedDocId = "a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2";
  await assertSucceeds(
    ownerDb.collection("access_keys").doc(hashedDocId).set({
      tier: "12hours",
      durationMillis: 43200000,
      keyHint: "KEN-12H-XXXX",
      createdByUid: OWNER_UID,
      ownerUid: OWNER_UID,
      observerUids: [OWNER_UID],
      maxUses: 1,
      useCount: 0,
      revoked: false,
      expiresAt: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice logs own access event & transaction log
  await assertSucceeds(
    aliceDb.collection("access_logs").doc("log_alice_1").set({
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      ownerUid: OWNER_UID,
      observerUids: [OWNER_UID],
      deviceId: "dev_alice_1",
      deviceModel: "Pixel 8",
      action: "KEY_REDEEM",
      details: "Redeemed 12hours key",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("transaction_logs").doc("tx_alice_1").set({
      userId: ALICE_UID,
      ownerUid: OWNER_UID,
      observerUids: [OWNER_UID],
      itemId: 505,
      itemName: "Roblox Cap",
      itemType: "Hat",
      priceText: "Free",
      status: "FREE_CLAIMED",
      externalUrl: "https://www.roblox.com/catalog/505",
      createdAt: now,
    })
  );

  // Access logs & transaction logs are immutable
  await assertFails(
    aliceDb.collection("access_logs").doc("log_alice_1").update({ details: "tampered" })
  );
  await assertFails(bobDb.collection("transaction_logs").doc("tx_alice_1").get());

  // Owner monitors logs globally via observerUids
  await assertSucceeds(
    ownerDb.collection("access_logs").where("observerUids", "array-contains", OWNER_UID).get()
  );
  await assertSucceeds(
    ownerDb.collection("transaction_logs").where("observerUids", "array-contains", OWNER_UID).get()
  );
});

test("Inventory, outfits, following, and Moments enforce ownership, valid sources, and bounded counters", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Inventory rejects invalid ownershipSource
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("inventory").doc("item_505").set({
      assetId: 505,
      name: "Roblox Cap",
      creatorName: "Roblox",
      category: "Hats",
      itemType: "Hat",
      priceText: "Free",
      imageUrl: "https://tr.rbxcdn.com/cap.png",
      ownershipSource: "PURCHASED",
      equipped: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("inventory").doc("item_505").set({
      assetId: 505,
      name: "Roblox Cap",
      creatorName: "Roblox",
      category: "Hats",
      itemType: "Hat",
      priceText: "Free",
      imageUrl: "https://tr.rbxcdn.com/cap.png",
      ownershipSource: "FREE_CLAIM",
      equipped: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("outfits").doc("outfit_1").set({
      name: "Street Studio",
      bodyStyle: "default",
      animationKey: "idle",
      spawnEffectKey: "none",
      wornItemIds: [505],
      previewAvatarUrl: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("following").doc("creator_alice").set({
      creatorKey: "creator_alice",
      creatorName: "Alice",
      creatorHandle: "@alice",
      avatarUrl: "",
      createdAt: now,
    })
  );

  // Bob cannot modify Alice's inventory
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("inventory").doc("item_505").get()
  );

  // Moment rejects unsafe javascript/http videoUrl
  await assertFails(
    aliceDb.collection("moments").doc("mom_bad").set({
      authorUid: ALICE_UID,
      authorName: "Alice",
      authorHandle: "@alice",
      authorAvatarUrl: "",
      creatorKey: "creator_alice",
      title: "Bad clip",
      caption: "Unsafe URL",
      videoUrl: "http://insecure.example/video.mp4",
      thumbnailUrl: "",
      sourceType: "URL",
      durationMs: 12000,
      reactionCount: 0,
      commentCount: 0,
      shareCount: 0,
      viewCount: 0,
      trendingScore: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid HTTPS Moment succeeds
  await assertSucceeds(
    aliceDb.collection("moments").doc("mom_1").set({
      authorUid: ALICE_UID,
      authorName: "Alice",
      authorHandle: "@alice",
      authorAvatarUrl: "",
      creatorKey: "creator_alice",
      title: "Obby Run",
      caption: "Speedrunning stage 5!",
      videoUrl: "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
      thumbnailUrl: "",
      sourceType: "URL",
      durationMs: 15000,
      reactionCount: 0,
      commentCount: 0,
      shareCount: 0,
      viewCount: 0,
      trendingScore: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can react (+1) & comment on Alice's Moment
  await assertSucceeds(
    bobDb.collection("moments").doc("mom_1").collection("reactions").doc(BOB_UID).set({
      userId: BOB_UID,
      emoji: "FIRE",
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("moments").doc("mom_1").update({
      reactionCount: 1,
      trendingScore: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot jump reactionCount by +100 or overwrite videoUrl
  await assertFails(
    bobDb.collection("moments").doc("mom_1").update({
      reactionCount: 100,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    bobDb.collection("moments").doc("mom_1").collection("comments").doc("c_1").set({
      authorUid: BOB_UID,
      authorName: "Bob",
      authorAvatarUrl: "",
      text: "Clean jump!",
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("moments").doc("mom_1").delete());
});

