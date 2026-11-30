const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_nexus_123";
const BOB_UID = "bob_nexus_456";
const ADMIN_EMAIL = "gkyadav0491@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Aarav",
    avatarKey: "kuro",
    language: "en",
    experienceLevel: "beginner",
    preferredModes: ["yoga", "fitness"],
    preferredDurationMin: 20,
    selectedCharacterId: "kuro",
    totalXp: 0,
    completedSessionsCount: 0,
    dailyCheckIn: "steady",
    onboardingDone: true,
    darkMode: true,
    reducedMotion: false,
    remindersEnabled: false,
    avoidMovements: "",
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated users cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("support_requests").get());
  await assertFails(unauthDb.collection("app_config").doc("global").get());
});

test("User profile create, partial update, shadow field rejection, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update succeeds while preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 120,
      completedSessionsCount: 2,
      language: "hi",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow update with unknown field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read & write fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: ts }));
});

test("Subcollections: sessions, routines, planner, tasks, characters, progress enforce ownership and schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Sessions
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_1").set({
      title: "Mobility Flow",
      category: "yoga",
      durationMin: 15,
      xpAwarded: 50,
      notes: "Felt relaxed",
      completedAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("sessions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sessions").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_bad").set({
      id: "sess_bad",
      title: "Has forbidden id field",
      category: "yoga",
      durationMin: 15,
      xpAwarded: 50,
      completedAt: ts,
      updatedAt: ts,
    })
  );

  // Routines
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("routines").doc("rout_1").set({
      title: "Gentle Starter Week",
      description: "Balanced yoga and rest",
      sessionItems: [{ title: "Mobility Flow", category: "yoga", durationMin: 15, restDay: false }],
      preferredDays: ["MON", "WED", "FRI"],
      aiGenerated: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("routines").doc("rout_1").update({
      title: "Edited Routine",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Weekly planner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("planner").doc("plan_mon").set({
      dayOfWeek: "MON",
      title: "Reset & Restore",
      category: "recovery",
      durationMin: 12,
      restDay: false,
      completed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("planner").doc("plan_mon").update({
      dayOfWeek: "TUE",
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Daily tasks & terminal state locking
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").set({
      title: "Take a movement break",
      description: "5 minutes gentle stretch",
      category: "recovery",
      estimatedMin: 5,
      status: "pending",
      xpReward: 25,
      dateKey: "2026-11-28",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      status: "completed",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Once completed, cannot revert status
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      status: "pending",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Characters
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("characters").doc("kuro").set({
      characterKey: "kuro",
      unlocked: true,
      evolutionStage: 1,
      selected: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("characters").doc("kuro").update({
      evolutionStage: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Progress ledger
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("prog_1").set({
      activityType: "session_complete",
      label: "Completed Mobility Flow",
      xpDelta: 50,
      rankSnapshot: "Seed",
      createdAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("prog_1").update({
      xpDelta: 999,
    })
  );
});

test("Support requests and Admin RBAC enforce ownership, query filters, and verified email", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const verifiedAdminDb = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 5000);

  // Alice creates support ticket
  await assertSucceeds(
    aliceDb.collection("support_requests").doc("req_1").set({
      userId: ALICE_UID,
      subject: "Need help with planner",
      message: "How do I move a rest day?",
      category: "support",
      status: "open",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice filtered query succeeds; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("support_requests").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("support_requests").get());

  // Spoofed unverified admin email MUST fail admin operations
  await assertFails(spoofedAdminDb.collection("support_requests").get());
  await assertFails(
    spoofedAdminDb.collection("app_config").doc("global").set({
      aiCoachEnabled: true,
      characterViewer3dEnabled: true,
      featuredBannerNote: "Spoof",
      updatedAt: ts,
    })
  );

  // Verified admin succeeds
  await assertSucceeds(verifiedAdminDb.collection("support_requests").get());
  await assertSucceeds(
    verifiedAdminDb.collection("support_requests").doc("req_1").update({
      status: "resolved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    verifiedAdminDb.collection("app_config").doc("global").set({
      aiCoachEnabled: true,
      characterViewer3dEnabled: true,
      featuredBannerNote: "Welcome to Nexus Season 1",
      updatedAt: ts,
    })
  );
  // Signed-in user can read global config but cannot write it
  await assertSucceeds(aliceDb.collection("app_config").doc("global").get());
  await assertFails(
    aliceDb.collection("app_config").doc("global").update({
      aiCoachEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Global leaderboard enforces public query filter, owner stats sync, and +1 peer kudos only", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Unauthenticated cannot read or write leaderboard
  await assertFails(unauthDb.collection("leaderboard").where("publicEntry", "==", true).get());
  await assertFails(unauthDb.collection("leaderboard").doc(ALICE_UID).get());

  // Alice creates her own public leaderboard entry
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav",
      avatarKey: "kuro",
      rankName: "Explorer",
      totalXp: 210,
      completedSessionsCount: 4,
      kudosCount: 0,
      publicEntry: true,
      updatedAt: ts,
    })
  );

  // Filtered list query succeeds; unfiltered collection dump fails
  await assertSucceeds(bobDb.collection("leaderboard").where("publicEntry", "==", true).get());
  await assertFails(bobDb.collection("leaderboard").get());

  // Alice updates her own XP/rank cleanly (without changing kudosCount)
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      totalXp: 260,
      completedSessionsCount: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice cannot self-inflate kudosCount
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      kudosCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob can send +1 peer kudos to Alice
  await assertSucceeds(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      kudosCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot jump kudos by +5 or tamper with Alice's XP/name
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      kudosCount: 6,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      totalXp: 99999,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Community chat enforces channel allowlist, authorship, +1 cheers, and owner-only delete", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Unauthenticated cannot read or post
  await assertFails(unauthDb.collection("community_messages").where("channel", "==", "general").get());

  // Alice posts valid message in 'general' channel
  await assertSucceeds(
    aliceDb.collection("community_messages").doc("msg_1").set({
      userId: ALICE_UID,
      displayName: "Aarav",
      avatarKey: "kuro",
      rankName: "Explorer",
      channel: "general",
      text: "Finished Shadow Monarch Day 1! Great morning rhythm.",
      cheersCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Invalid channel is rejected
  await assertFails(
    aliceDb.collection("community_messages").doc("msg_bad_chan").set({
      userId: ALICE_UID,
      displayName: "Aarav",
      avatarKey: "kuro",
      rankName: "Explorer",
      channel: "secret_room",
      text: "Nope",
      cheersCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Spoofed userId is rejected
  await assertFails(
    bobDb.collection("community_messages").doc("msg_spoof").set({
      userId: ALICE_UID,
      displayName: "Spoof",
      avatarKey: "kuro",
      rankName: "Seed",
      channel: "general",
      text: "Impersonation attempt",
      cheersCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob reads channel messages and cheers +1
  await assertSucceeds(bobDb.collection("community_messages").where("channel", "==", "general").get());
  await assertSucceeds(
    bobDb.collection("community_messages").doc("msg_1").update({
      cheersCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot edit Alice's text or delete Alice's message
  await assertFails(
    bobDb.collection("community_messages").doc("msg_1").update({
      text: "Hijacked message",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("community_messages").doc("msg_1").delete());

  // Alice can delete her own message
  await assertSucceeds(aliceDb.collection("community_messages").doc("msg_1").delete());
});

test("Body metrics and profile fitness goals enforce owner isolation and numeric bounds", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));

  // Valid fitness goals & body settings update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      heightCm: 175.5,
      targetWeightKg: 70.0,
      fitnessGoal: "build_strength",
      goalSummary: "Train 4x weekly with balanced recovery",
      weeklySessionsGoal: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid fitnessGoal enum fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fitnessGoal: "extreme_crash_diet",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Out-of-bounds height fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      heightCm: 400,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner creates valid body_metrics entry
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("body_metrics").doc("bm_1").set({
      weightKg: 72.4,
      heightCm: 175.5,
      bmi: 23.5,
      dateKey: "2026-11-28",
      note: "Morning check-in",
      recordedAt: ts,
      updatedAt: ts,
    })
  );

  // Owner lists and deletes own body_metrics
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("body_metrics").get());

  // Unauthenticated and cross-user access fail
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("body_metrics").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("body_metrics").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("body_metrics").doc("bm_1").delete());

  // Out-of-bounds weight fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("body_metrics").doc("bm_bad").set({
      weightKg: 10,
      heightCm: 175,
      bmi: 3.3,
      dateKey: "2026-11-28",
      note: "",
      recordedAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("body_metrics").doc("bm_1").delete());
});

test("Daily check-in streak date history enforces owner access and list size bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));

  // Owner updates dailyCheckIn with valid lastCheckInDateKey and checkInDates list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyCheckIn: "steady",
      lastCheckInDateKey: "2026-11-29",
      checkInDates: ["2026-11-27", "2026-11-28", "2026-11-29"],
      totalXp: 15,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Oversized checkInDates (>120 items) is rejected
  const oversized = Array.from({ length: 125 }, (_, i) => `2026-01-${String((i % 28) + 1).padStart(2, "0")}`);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      checkInDates: oversized,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user write to Alice's checkInDates is rejected
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      lastCheckInDateKey: "2026-11-29",
      checkInDates: ["2026-11-29"],
      updatedAt: new Date(Date.now() - 500),
    })
  );
});



