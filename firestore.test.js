const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const CHARLIE_UID = "charlie_uid_003";
const DB_ID = "ai-studio-android-fluxpart-a60ab837-df5c-4f14-a00b-6b91386920e1";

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

function makeRoomPayload(hostUid, roomCode, gameId = "chess", maxPlayers = 2) {
  const now = new Date(Date.now() - 1000);
  return {
    roomCode,
    hostUid,
    gameId,
    status: "waiting",
    maxPlayers,
    memberUids: [hostUid],
    players: [
      {
        uid: hostUid,
        name: "Alice",
        avatarIndex: 0,
        micEnabled: false,
      },
    ],
    gameStateJson: "{}",
    turnUid: hostUid,
    version: 0,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users cannot read or write /users or /rooms", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore(DB_ID);
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Anon",
      avatarIndex: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(unauthDb.collection("rooms").doc("FLUX99").get());
  await assertFails(unauthDb.collection("rooms").get());
  await assertFails(unauthDb.collection("rooms").doc("FLUX99").set(makeRoomPayload(ALICE_UID, "FLUX99")));
});

test("User profile /users/{uid} enforces strict ownership and schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DB_ID);
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DB_ID);
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Alice",
      avatarIndex: 2,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Pro",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Hijack",
      avatarIndex: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Immutable createdAt mutation denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Rooms: create, scoped list, cross-network join by roomCode, member update, host-only delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DB_ID);
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DB_ID);
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore(DB_ID);

  const payload = makeRoomPayload(ALICE_UID, "ROOM42", "uno", 2);
  await assertSucceeds(aliceDb.collection("rooms").doc("ROOM42").set(payload));

  // Unscoped list fails even for signed-in users; scoped where('memberUids', 'array-contains', uid) succeeds
  await assertFails(bobDb.collection("rooms").get());
  await assertSucceeds(aliceDb.collection("rooms").where("memberUids", "array-contains", ALICE_UID).get());

  // Bob looks up ROOM42 by roomCode and joins while waiting and under maxPlayers
  const roomSnap = await assertSucceeds(bobDb.collection("rooms").doc("ROOM42").get());
  const existing = roomSnap.data();
  await assertSucceeds(
    bobDb.collection("rooms").doc("ROOM42").update({
      memberUids: [...existing.memberUids, BOB_UID],
      players: [
        ...existing.players,
        { uid: BOB_UID, name: "Bob", avatarIndex: 1, micEnabled: true },
      ],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Charlie cannot join now because room is at maxPlayers (2)
  await assertFails(
    charlieDb.collection("rooms").doc("ROOM42").update({
      memberUids: [ALICE_UID, BOB_UID, CHARLIE_UID],
      players: [
        ...existing.players,
        { uid: BOB_UID, name: "Bob", avatarIndex: 1, micEnabled: true },
        { uid: CHARLIE_UID, name: "Charlie", avatarIndex: 3, micEnabled: false },
      ],
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Host Alice starts game and Bob plays a turn
  await assertSucceeds(
    aliceDb.collection("rooms").doc("ROOM42").update({
      status: "playing",
      gameStateJson: "{\"step\":1}",
      turnUid: BOB_UID,
      version: 1,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc("ROOM42").update({
      gameStateJson: "{\"step\":2}",
      turnUid: ALICE_UID,
      version: 2,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Non-host Bob cannot delete room; host Alice can
  await assertFails(bobDb.collection("rooms").doc("ROOM42").delete());
  await assertSucceeds(aliceDb.collection("rooms").doc("ROOM42").delete());
});

test("Rooms allow poker gameId and reject unknown gameId", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DB_ID);
  await assertSucceeds(aliceDb.collection("rooms").doc("POKER1").set(makeRoomPayload(ALICE_UID, "POKER1", "poker", 6)));
  await assertFails(aliceDb.collection("rooms").doc("BADGM1").set(makeRoomPayload(ALICE_UID, "BADGM1", "unknown_game", 4)));
});

test("PlayerIds lookup allows exact get only, blocks list, and enforces owner write", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DB_ID);
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DB_ID);
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("playerIds").doc("48291").set({
      uniqueId: "48291",
      uid: ALICE_UID,
      nickname: "Alice",
      avatarIndex: 1,
      rankTier: "kesatria",
      rankLevel: 5,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("playerIds").doc("FP-AAAA11").set({
      uniqueId: "FP-AAAA11",
      uid: ALICE_UID,
      nickname: "Alice",
      avatarIndex: 1,
      rankTier: "kesatria",
      rankLevel: 5,
      updatedAt: now,
    })
  );
  await assertSucceeds(bobDb.collection("playerIds").doc("48291").get());
  await assertFails(bobDb.collection("playerIds").get());
  await assertFails(
    bobDb.collection("playerIds").doc("48291").update({
      nickname: "Hijack",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Friendships and room invites enforce sender/target isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DB_ID);
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DB_ID);
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore(DB_ID);
  const now = new Date(Date.now() - 1000);
  const pairId = `${ALICE_UID}_${BOB_UID}`;

  await assertSucceeds(
    aliceDb.collection("friendships").doc(pairId).set({
      pairId,
      uids: [ALICE_UID, BOB_UID],
      requesterUid: ALICE_UID,
      targetUid: BOB_UID,
      status: "pending",
      requesterName: "Alice",
      requesterUniqueId: "FP-AAAA11",
      requesterAvatar: 0,
      targetName: "Bob",
      targetUniqueId: "FP-BBBB22",
      targetAvatar: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Requester cannot self-accept; target Bob can accept
  await assertFails(
    aliceDb.collection("friendships").doc(pairId).update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    bobDb.collection("friendships").doc(pairId).update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(charlieDb.collection("friendships").doc(pairId).get());

  // Room invites
  await assertSucceeds(
    aliceDb.collection("roomInvites").doc("inv1").set({
      fromUid: ALICE_UID,
      toUid: BOB_UID,
      fromName: "Alice",
      fromUniqueId: "FP-AAAA11",
      fromAvatar: 0,
      roomCode: "ROOM99",
      gameId: "poker",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(charlieDb.collection("roomInvites").doc("inv1").get());
  await assertSucceeds(
    bobDb.collection("roomInvites").doc("inv1").update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Ranks allow signed-in leaderboard read, owner write, and immutable season history", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DB_ID);
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DB_ID);
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("ranks").doc(ALICE_UID).set({
      uid: ALICE_UID,
      nickname: "Alice",
      uniqueId: "48291",
      avatarIndex: 0,
      seasonId: "2026_S6",
      tier: "kesatria",
      level: 5,
      stars: 3,
      totalStars: 98,
      highestTier: "kesatria",
      highestLevel: 5,
      highestStars: 3,
      highestTotalStars: 98,
      wins: 12,
      losses: 3,
      winStreak: 2,
      lastResetFromSeasonId: "",
      pendingResetPopupJson: "",
      isOnline: true,
      lastSeenAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(bobDb.collection("ranks").get());
  await assertFails(
    bobDb.collection("ranks").doc(ALICE_UID).update({
      stars: 999,
      updatedAt: now,
    })
  );

  // History under /ranks/{uid}/history/{seasonId} is owner-create only (immutable)
  const histRef = aliceDb.collection("ranks").doc(ALICE_UID).collection("history").doc("2026_S5");
  await assertSucceeds(
    histRef.set({
      seasonId: "2026_S5",
      finalTier: "kesatria",
      finalLevel: 5,
      finalStars: 3,
      highestTier: "kesatria",
      highestLevel: 5,
      highestStars: 3,
      totalStars: 98,
      resetToTier: "jawara",
      resetToLevel: 3,
      resetToStars: 0,
      rewardCoins: 900,
      rewardBorder: "border_kesatria",
      rewardTitle: "Penjaga Kesatria",
      rewardSkin: "",
      endedAt: now,
    })
  );
  await assertFails(bobDb.collection("ranks").doc(ALICE_UID).collection("history").doc("2026_S5").get());
  await assertFails(histRef.update({ rewardCoins: 99999 }));
  await assertFails(histRef.delete());
});

