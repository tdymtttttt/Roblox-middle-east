const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_me_101";
const BOB_UID = "bob_me_202";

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

function validProfilePayload(uid, ts) {
  return {
    userId: uid,
    displayName: "طارق العتيبي",
    handle: "@tariq_riyadh",
    preferredRegion: "riyadh",
    localizationMode: "ar_msa",
    contentFilterLevel: "unrestricted",
    chatFreedomEnabled: true,
    voiceChatEnabled: true,
    dailySpendLimit: 500,
    meCoins: 2400,
    equippedAccessory: "none",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validExperiencePayload(ownerId, visibility, ts) {
  return {
    ownerId,
    ownerName: "Nosniy ME",
    title: "RIVALS الشرق الأوسط",
    description: "أقوى مواجهات FPS على خادم الرياض بسرعة استجابة فائقة.",
    category: "FPS",
    serverRegion: "riyadh",
    visibility,
    ratingLabel: "محتوى: ذات مستوى بسيط • +5",
    likePercent: 93,
    activePlayers: 111500,
    visitsCount: 2700000,
    voiceEnabled: true,
    unfilteredChat: true,
    featured: true,
    bannerKey: "rivals",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("experiences").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("moments").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("chat_messages").where("scope", "==", "regional").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, ts)));
});

test("User profile is strictly isolated to owner and validates partial updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  // Partial update of region, dialect, and optional birthDate/gender succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredRegion: "dubai",
      localizationMode: "ar_gulf",
      birthDate: "2004-05-12",
      gender: "male",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt overwrite, ghost field, or invalid region
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredRegion: "tokyo",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Friends and Inventory subcollections enforce owner isolation and reject @DocumentId id key", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc("friend_lesley").set({
      userId: ALICE_UID,
      friendHandle: "@laterSk8r1",
      displayName: "Lesley",
      presenceStatus: "playing",
      currentExperience: "Grow a Garden",
      serverRegion: "dubai",
      trusted: true,
      avatarTheme: "emerald",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("friends").get()
  );

  // Reject extra `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc("friend_bad").set({
      id: "friend_bad",
      userId: ALICE_UID,
      friendHandle: "@bad",
      displayName: "Bad",
      presenceStatus: "online",
      currentExperience: "Online",
      serverRegion: "riyadh",
      trusted: false,
      avatarTheme: "blue",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot list or mutate Alice's friends
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("friends").get());

  // Inventory create & equip toggle
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("inventory").doc("item_tiger_hat").set({
      userId: ALICE_UID,
      itemKey: "tiger_hat",
      titleAr: "قبعة النمر الأبله",
      priceCoins: 100,
      equipped: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Experiences enforce query alignment, owner control, and safe visit increment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("experiences").doc("exp_rivals").set(validExperiencePayload(ALICE_UID, "public", ts))
  );
  await assertSucceeds(
    aliceDb.collection("experiences").doc("exp_private").set(validExperiencePayload(ALICE_UID, "private", ts))
  );

  // Filtered query for public experiences succeeds
  await assertSucceeds(
    bobDb.collection("experiences").where("visibility", "==", "public").get()
  );

  // Unfiltered query on experiences fails (Bob cannot list Alice's private experiences)
  await assertFails(bobDb.collection("experiences").get());

  // Bob can join/increment visits by +1 on public experience
  await assertSucceeds(
    bobDb.collection("experiences").doc("exp_rivals").update({
      activePlayers: 111501,
      visitsCount: 2700001,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot hijack title or jump visits by 1000
  await assertFails(
    bobDb.collection("experiences").doc("exp_rivals").update({
      title: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("experiences").doc("exp_rivals").update({
      visitsCount: 9999999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Moments and Regional Chat enforce sender/author integrity and scoped queries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("moments").doc("moment_1").set({
      authorId: ALICE_UID,
      authorName: "QuizzicalNemesis",
      verifiedAuthor: true,
      caption: "قضاء الوقت برفقة الأصدقاء المقرّبين",
      speechBubble: "إنه أمر رائع!",
      experienceId: "exp_rivals",
      experienceTitle: "[القوارب] Backpacking",
      serverRegion: "riyadh",
      visibility: "public",
      likesCount: 1200,
      commentsCount: 345,
      sharesCount: 56,
      sceneTheme: "campfire",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    bobDb.collection("moments").where("visibility", "==", "public").get()
  );

  // Bob can like by +1
  await assertSucceeds(
    bobDb.collection("moments").doc("moment_1").update({
      likesCount: 1201,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Chat message in regional channel
  await assertSucceeds(
    aliceDb.collection("chat_messages").doc("msg_1").set({
      senderId: ALICE_UID,
      senderName: "طارق",
      channelId: "me_riyadh",
      scope: "regional",
      serverRegion: "riyadh",
      text: "أهلاً بالجميع في سيرفر الرياض!",
      participantUids: [],
      createdAt: ts,
    })
  );

  await assertSucceeds(
    bobDb.collection("chat_messages").where("scope", "==", "regional").where("channelId", "==", "me_riyadh").get()
  );

  // Bob cannot spoof Alice's senderId or delete Alice's message
  await assertFails(
    bobDb.collection("chat_messages").doc("msg_spoof").set({
      senderId: ALICE_UID,
      senderName: "Fake",
      channelId: "me_riyadh",
      scope: "regional",
      serverRegion: "riyadh",
      text: "Spoof",
      participantUids: [],
      createdAt: ts,
    })
  );
  await assertFails(bobDb.collection("chat_messages").doc("msg_1").delete());
});
