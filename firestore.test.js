const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_gizli_01";
const BOB_UID = "bob_gizli_02";
const CHARLIE_UID = "charlie_gizli_03";
const ADMIN_UID = "admin_gizli_99";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowPast(ms = 2000) {
  return new Date(Date.now() - ms);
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("confessions").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("stories").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("users").where("visibility", "==", "public").get());
  await assertFails(
    unauthDb.collection("confessions").doc("c1").set({
      userId: ALICE_UID,
      authorName: "Anonim",
      authorAvatarEmoji: "💜",
      authorLevel: 1,
      authorRank: "Yeni Üye",
      anonymousPost: true,
      title: "Test",
      content: "İçerik",
      category: "Gizli Sırlar",
      mood: "Duygusal",
      moodEmoji: "🥹",
      paidContent: false,
      priceTry: 0,
      likesCount: 0,
      commentsCount: 0,
      tipsGemsTotal: 0,
      visibility: "public",
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );
});

test("User profile create, partial update, anti-escalation, and owner-only private state", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const t = nowPast(5000);

  // Valid create matching Kotlin GizliRepository
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "elif_gizli",
      displayName: "Elif",
      bio: "Hikâyeler ve sırlar",
      avatarEmoji: "🦋",
      level: 1,
      xp: 0,
      rankTitle: "Yeni Üye",
      badges: ["İlk 1000 Üye"],
      followersCount: 0,
      followingCount: 0,
      subscribersCount: 0,
      gemsBalance: 250,
      totalEarningsTry: 0,
      postsCount: 0,
      confessionsCount: 0,
      storiesCount: 0,
      premiumActive: false,
      creatorMode: false,
      subscriptionPriceTry: 99,
      profileTheme: "purple_dream",
      verified: false,
      visibility: "public",
      createdAt: t,
      updatedAt: t,
    })
  );

  // Reject self-verification / privilege escalation on create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      username: "bob_fake",
      displayName: "Bob",
      level: 1,
      xp: 0,
      rankTitle: "Yeni Üye",
      gemsBalance: 100,
      profileTheme: "purple_dream",
      verified: true,
      visibility: "public",
      createdAt: t,
      updatedAt: t,
    })
  );

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Yeni biyografi",
      profileTheme: "diamond",
      updatedAt: nowPast(1000),
    })
  );

  // Owner cannot self-verify on update or inject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      verified: true,
      updatedAt: nowPast(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: nowPast(500),
    })
  );

  // Private settings strictly owner-only (PII / Privacy isolation)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("settings").set({
      userId: ALICE_UID,
      whoCanMessage: "everyone",
      whoCanAnonMessage: "everyone",
      whoCanSeeProfile: "everyone",
      whoCanSeePosts: "everyone",
      whoCanFollow: "everyone",
      showOnlineStatus: true,
      showReadReceipts: true,
      defaultAnonymous: true,
      storyPrivacy: "everyone",
      twoFactorEnabled: false,
      completedQuests: [],
      savedConfessionIds: [],
      unlockedConfessionIds: [],
      subscribedCreatorIds: [],
      followedUserIds: [],
      blockedUserIds: [],
      createdAt: t,
      updatedAt: t,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("private").doc("settings").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("private").get()
  );
});

test("Confessions: filtered query succeeds, unfiltered fails, engagement works, cross-user hijack fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const t = nowPast(5000);

  await assertSucceeds(
    aliceDb.collection("confessions").doc("conf_1").set({
      userId: ALICE_UID,
      authorName: "Anonim",
      authorAvatarEmoji: "💜",
      authorLevel: 12,
      authorRank: "Anlatıcı",
      anonymousPost: true,
      title: "Yıllardır sakladığım sır",
      content: "Kimseye anlatamadığım bir gece hikâyesi...",
      previewTeaser: "Bunu yıllardır kimseye anlatamadım...",
      category: "Gizli Sırlar",
      mood: "Duygusal",
      moodEmoji: "🥹",
      ageRange: "18-24",
      hashtags: ["#gizlisırlar", "#geceitirafları"],
      hideLocation: true,
      commentsEnabled: true,
      messagesEnabled: true,
      paidContent: true,
      priceTry: 49,
      likesCount: 0,
      commentsCount: 0,
      tipsGemsTotal: 0,
      savesCount: 0,
      sharesCount: 0,
      visibility: "public",
      createdAt: t,
      updatedAt: t,
    })
  );

  // Reject future timestamp tampering
  await assertFails(
    aliceDb.collection("confessions").doc("conf_future").set({
      userId: ALICE_UID,
      authorName: "Anonim",
      authorAvatarEmoji: "💜",
      authorLevel: 1,
      authorRank: "Yeni Üye",
      anonymousPost: true,
      title: "Future",
      content: "Future post",
      category: "Aşk",
      mood: "Sevgi",
      moodEmoji: "💜",
      paidContent: false,
      priceTry: 0,
      likesCount: 0,
      commentsCount: 0,
      tipsGemsTotal: 0,
      visibility: "public",
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Filtered community feed query succeeds; unfiltered query fails
  await assertSucceeds(bobDb.collection("confessions").where("visibility", "==", "public").get());
  await assertFails(bobDb.collection("confessions").get());

  // Bob can like/tip public confession, cannot rewrite title/content
  await assertSucceeds(
    bobDb.collection("confessions").doc("conf_1").update({
      likesCount: 1,
      tipsGemsTotal: 50,
      updatedAt: nowPast(1000),
    })
  );
  await assertFails(
    bobDb.collection("confessions").doc("conf_1").update({
      title: "Hijacked",
      updatedAt: nowPast(1000),
    })
  );

  // Comments subcollection
  await assertSucceeds(
    bobDb.collection("confessions").doc("conf_1").collection("comments").doc("com_1").set({
      userId: BOB_UID,
      confessionId: "conf_1",
      authorName: "Anonim",
      authorAvatarEmoji: "✨",
      anonymousComment: true,
      text: "Çok etkileyici bir paylaşım 💜",
      moodEmoji: "💜",
      likesCount: 0,
      awardedGems: 0,
      visibility: "public",
      createdAt: nowPast(1000),
      updatedAt: nowPast(1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("confessions").doc("conf_1").collection("comments").where("visibility", "==", "public").get()
  );
});

test("Conversations and Messages enforce strict participant isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const t = nowPast(4000);

  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_ab").set({
      participantUids: [ALICE_UID, BOB_UID],
      senderUid: ALICE_UID,
      recipientUid: BOB_UID,
      peerName: "Gizli Ziyaretçi",
      peerAvatarEmoji: "🤫",
      channelTab: "anonymous",
      anonymousThread: true,
      lastMessage: "Sana gizli bir mesajım var",
      unreadCount: 1,
      pinned: false,
      disappearingMode: false,
      onlineStatus: true,
      createdAt: t,
      updatedAt: t,
    })
  );

  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_ab").collection("messages").doc("msg_1").set({
      senderUid: ALICE_UID,
      participantUids: [ALICE_UID, BOB_UID],
      text: "Sana gizli bir mesajım var",
      messageType: "anon",
      ephemeralSeconds: 0,
      viewed: false,
      createdAt: t,
      updatedAt: t,
    })
  );

  // Participants can query with array-contains
  await assertSucceeds(
    bobDb.collection("conversations").where("participantUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("conversations").doc("conv_ab").collection("messages")
      .where("participantUids", "array-contains", BOB_UID).get()
  );

  // Outsider Charlie is completely blocked
  await assertFails(charlieDb.collection("conversations").doc("conv_ab").get());
  await assertFails(charlieDb.collection("conversations").get());
  await assertFails(
    charlieDb.collection("conversations").doc("conv_ab").collection("messages").doc("msg_1").get()
  );
});

test("Admin email spoofing rejected when email_verified is false; verified admin succeeds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "zozgun0011@gmail.com",
    email_verified: false,
  }).firestore();
  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "zozgun0011@gmail.com",
    email_verified: true,
  }).firestore();
  const t = nowPast(4000);

  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      userId: ALICE_UID,
      targetId: "conf_1",
      targetType: "confession",
      reason: "spam",
      details: "Spam içerik",
      status: "pending",
      createdAt: t,
      updatedAt: t,
    })
  );

  // Spoofed unverified admin email MUST fail
  await assertFails(spoofedAdminDb.collection("reports").doc("rep_1").get());
  await assertFails(
    spoofedAdminDb.collection("reports").doc("rep_1").update({
      status: "resolved",
      updatedAt: nowPast(1000),
    })
  );

  // Verified admin succeeds
  await assertSucceeds(verifiedAdminDb.collection("reports").doc("rep_1").get());
  await assertSucceeds(
    verifiedAdminDb.collection("reports").doc("rep_1").update({
      status: "resolved",
      updatedAt: nowPast(1000),
    })
  );
});

test("Live rooms enforce terminal state lock once ended", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const t = nowPast(4000);

  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("room_1").set({
      hostUserId: ALICE_UID,
      hostName: "@elif",
      title: "Gece İtirafları",
      topic: "Gece Sohbeti",
      emoji: "🎙️",
      listenersCount: 1,
      status: "live",
      visibility: "public",
      createdAt: t,
      updatedAt: t,
    })
  );

  // Bob can join (update listener count)
  await assertSucceeds(
    bobDb.collection("live_rooms").doc("room_1").update({
      listenersCount: 2,
      updatedAt: nowPast(2000),
    })
  );

  // Host ends room
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("room_1").update({
      status: "ended",
      updatedAt: nowPast(1500),
    })
  );

  // Once ended, non-admin cannot reopen or modify
  await assertFails(
    aliceDb.collection("live_rooms").doc("room_1").update({
      status: "live",
      updatedAt: nowPast(1000),
    })
  );
});
