const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_jawir";
const ADMIN_TOKEN = { email: "jawirjago0@gmail.com", email_verified: true };
const SPOOF_ADMIN_TOKEN = { email: "jawirjago0@gmail.com", email_verified: false };
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any online collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("tournaments").get());
  await assertFails(unauth.collection("leaderboards").get());
  await assertFails(unauth.collection("online_rooms").where("status", "==", "waiting").get());
  await assertFails(unauth.collection("announcements").where("active", "==", true).get());
  await assertFails(unauth.collection("system_config").doc("global").get());
  await assertFails(unauth.collection("admin_logs").get());
});

test("Admin role requires verified jawirjago0@gmail.com email claim", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", SPOOF_ADMIN_TOKEN).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, ADMIN_TOKEN).firestore();
  const now = new Date(Date.now() - 2000);

  const cupData = {
    title: "BZONE Cup #1",
    format: "swiss",
    timeControl: "5+3",
    status: "open",
    maxPlayers: 32,
    registeredCount: 0,
    startInfo: "Sabtu 20:00 WIB",
    prizeLabel: "Trofi Juara",
    featured: true,
    createdBy: "spoof_uid",
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(spoofDb.collection("tournaments").doc("cup_1").set(cupData));
  await assertFails(aliceDb.collection("tournaments").doc("cup_1").set({ ...cupData, createdBy: ALICE_UID }));
  await assertSucceeds(adminDb.collection("tournaments").doc("cup_1").set({ ...cupData, createdBy: ADMIN_UID }));
  await assertFails(spoofDb.collection("users").get());
  await assertFails(aliceDb.collection("users").get());
  await assertSucceeds(adminDb.collection("users").get());
});

test("User profile protects moderation fields and email PII", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, ADMIN_TOKEN).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      eloRating: 1200,
      trophiesWon: 0,
      wins: 0,
      losses: 0,
      draws: 0,
      badge: "none",
      accountStatus: "active",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read Alice's private profile (with email)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  // Alice cannot boost her own Elo or badge
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ eloRating: 2500, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ badge: "champion", updatedAt: new Date(Date.now() - 500) }));
  // Admin can adjust Elo, badge, and ban user
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      eloRating: 1350,
      badge: "vip",
      accountStatus: "banned",
      banReason: "Fair play review",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Banned player is blocked server-side from creating/joining rooms and cups", async () => {
  const now = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      eloRating: 1200,
      trophiesWon: 0,
      wins: 0,
      losses: 0,
      draws: 0,
      badge: "none",
      accountStatus: "banned",
      banReason: "Violation",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("tournaments").doc("cup_open").set({
      title: "Open Cup",
      format: "swiss",
      timeControl: "5+0",
      status: "open",
      maxPlayers: 16,
      registeredCount: 0,
      startInfo: "Minggu",
      prizeLabel: "Badge",
      featured: false,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("online_rooms").doc("room_b").set({
      hostUid: BOB_UID,
      hostName: "Bob",
      fen: START_FEN,
      moveCount: 0,
      turn: "w",
      status: "waiting",
      timeControl: "5+0",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("tournaments").doc("cup_open").collection("entries").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      eloRating: 1200,
      joinedAt: now,
    })
  );
});

test("Online room lifecycle: create, join, move, resign, and admin close", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, ADMIN_TOKEN).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("online_rooms").doc("room_1").set({
      hostUid: ALICE_UID,
      hostName: "Alice",
      fen: START_FEN,
      moveCount: 0,
      turn: "w",
      status: "waiting",
      timeControl: "5+3",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered waiting query & spectator room list both succeed for signed-in users
  await assertSucceeds(aliceDb.collection("online_rooms").where("status", "==", "waiting").get());
  await assertSucceeds(bobDb.collection("online_rooms").get());
  // Admin can list all rooms
  await assertSucceeds(adminDb.collection("online_rooms").get());

  // Bob joins waiting room
  await assertSucceeds(
    bobDb.collection("online_rooms").doc("room_1").update({
      guestUid: BOB_UID,
      guestName: "Bob",
      status: "playing",
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Wrong turn (Bob moves on White's turn) rejected
  await assertFails(
    bobDb.collection("online_rooms").doc("room_1").update({
      fen: START_FEN,
      lastMoveUci: "e7e5",
      moveCount: 1,
      turn: "w",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Alice moves on White's turn
  await assertSucceeds(
    aliceDb.collection("online_rooms").doc("room_1").update({
      fen: "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1",
      lastMoveUci: "e2e4",
      moveCount: 1,
      turn: "b",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Admin can force-close room
  await assertSucceeds(
    adminDb.collection("online_rooms").doc("room_1").update({
      status: "finished",
      endReason: "admin_closed",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("System config, announcements, and append-only audit logs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, ADMIN_TOKEN).firestore();
  const now = new Date(Date.now() - 2000);

  // System config
  await assertSucceeds(
    adminDb.collection("system_config").doc("global").set({
      maintenanceMode: false,
      maintenanceMessage: "",
      allowRoomCreation: true,
      allowCupRegistration: true,
      featuredBannerText: "Musim Perdana BZONE Cup!",
      defaultStartingElo: 1200,
      minAppVersion: "14.0",
      updatedBy: ADMIN_UID,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("system_config").doc("global").get());
  await assertFails(
    aliceDb.collection("system_config").doc("global").update({ maintenanceMode: true, updatedAt: now })
  );

  // Announcements
  await assertSucceeds(
    adminDb.collection("announcements").doc("ann_active").set({
      title: "Update V14.0",
      body: "Online Cup & Admin Panel aktif.",
      category: "update",
      pinned: true,
      active: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("announcements").doc("ann_draft").set({
      title: "Draft",
      body: "Belum tayang.",
      category: "info",
      pinned: false,
      active: false,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("announcements").where("active", "==", true).get());
  await assertFails(aliceDb.collection("announcements").get());

  // Audit logs (admin create/read only, immutable!)
  await assertSucceeds(
    adminDb.collection("admin_logs").doc("log_1").set({
      actorUid: ADMIN_UID,
      actorEmail: "jawirjago0@gmail.com",
      action: "CONFIG_UPDATE",
      targetCollection: "system_config",
      targetId: "global",
      detail: "Set featured banner",
      createdAt: now,
    })
  );
  await assertFails(aliceDb.collection("admin_logs").get());
  await assertFails(adminDb.collection("admin_logs").doc("log_1").update({ detail: "tampered" }));
  await assertFails(adminDb.collection("admin_logs").doc("log_1").delete());
});

test("Future timestamp rejected on create", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, ADMIN_TOKEN).firestore();
  const future = new Date(Date.now() + 60000);
  await assertFails(
    adminDb.collection("admin_logs").doc("log_future").set({
      actorUid: ADMIN_UID,
      actorEmail: "jawirjago0@gmail.com",
      action: "TEST",
      targetCollection: "system_config",
      targetId: "global",
      detail: "Future timestamp attempt",
      createdAt: future,
    })
  );
});

test("V15: room chat, draw offers, pairings, reports, inbox, and cloud save", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, ADMIN_TOKEN).firestore();
  const now = new Date(Date.now() - 3000);

  // Room + quick chat + draw offer/accept
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("online_rooms").doc("r_live").set({
      hostUid: ALICE_UID, hostName: "Alice",
      guestUid: BOB_UID, guestName: "Bob",
      fen: START_FEN, moveCount: 2, turn: "w", status: "playing",
      timeControl: "5+3", createdAt: now, updatedAt: now,
    });
  });
  await assertSucceeds(
    aliceDb.collection("online_rooms").doc("r_live").collection("messages").doc("m1").set({
      senderUid: ALICE_UID, senderName: "Alice", text: "Selamat main!", kind: "chat", createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("online_rooms").doc("r_live").update({ drawOfferBy: ALICE_UID, updatedAt: new Date(Date.now() - 1000) })
  );
  await assertSucceeds(
    bobDb.collection("online_rooms").doc("r_live").update({ status: "finished", endReason: "draw_agreement", drawOfferBy: "", updatedAt: new Date(Date.now() - 500) })
  );

  // Cup pairings (admin write, signed-in read)
  await assertSucceeds(
    adminDb.collection("tournaments").doc("cup_1").collection("pairings").doc("p1").set({
      roundNumber: 1, whiteUid: ALICE_UID, whiteName: "Alice",
      blackUid: BOB_UID, blackName: "Bob", result: "pending",
      createdAt: now, updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("tournaments").doc("cup_1").collection("pairings").get());
  await assertFails(
    aliceDb.collection("tournaments").doc("cup_1").collection("pairings").doc("p2").set({
      roundNumber: 1, whiteUid: ALICE_UID, whiteName: "Alice",
      blackUid: BOB_UID, blackName: "Bob", result: "white_win",
      createdAt: now, updatedAt: now,
    })
  );

  // Fair-play reports (player create open, only admin read/update)
  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      reporterUid: ALICE_UID, reporterName: "Alice",
      targetUid: BOB_UID, targetName: "Bob", roomId: "r_live",
      reason: "stalling", note: "Diam lama", status: "open",
      createdAt: now, updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("reports").get());
  await assertSucceeds(adminDb.collection("reports").get());

  // User inbox (admin send, owner read/mark read)
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("inbox").doc("in_1").set({
      title: "Selamat Juara!", body: "Kamu juara 1 BZONE Cup.", category: "award",
      read: false, sentBy: ADMIN_UID, createdAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("inbox").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("inbox").doc("in_1").update({ read: true }));

  // Cloud save progress (owner only)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cloud_save").doc("progress").set({
      completedStoryChaptersCsv: "ch_01_warkop",
      characterBondCsv: "cmd_kang_warkop=80",
      offlineElo: 1320,
      offlineTrophies: 2,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cloud_save").doc("progress").get());
});

