const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_quran_1";
const BOB_UID = "bob_quran_2";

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

function sampleBookmark(uid) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    surahNumber: 67,
    surahName: "Al-Mulk",
    ayahNumber: 12,
    label: "Murojaah malam",
    lastRead: false,
    clientUpdatedAt: Date.now() - 5000,
    createdAt: past,
    updatedAt: past,
  };
}

function sampleTarget(uid) {
  const now = Date.now();
  const past = new Date(now - 5000);
  return {
    userId: uid,
    surahNumber: 67,
    surahName: "Al-Mulk",
    startAyah: 1,
    endAyah: 15,
    durationDays: 7,
    startDateMillis: now - 86400000,
    dueDateMillis: now + 6 * 86400000,
    reminderHour: 5,
    reminderMinute: 30,
    reminderEnabled: true,
    passedAyahsCsv: "1,2,3",
    completed: false,
    clientUpdatedAt: now - 5000,
    createdAt: past,
    updatedAt: past,
  };
}

function sampleEvaluation(uid) {
  const now = Date.now();
  const past = new Date(now - 5000);
  return {
    userId: uid,
    targetId: "target_1",
    surahNumber: 67,
    surahName: "Al-Mulk",
    ayahNumber: 1,
    reciterId: "ar.alafasy",
    accuracyLetters: true,
    accuracyMad: true,
    accuracyFluency: true,
    status: "LULUS",
    note: "Bacaan lancar",
    durationMs: 14500,
    clientUpdatedAt: now - 5000,
    createdAt: past,
    updatedAt: past,
  };
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_1").set(sampleBookmark(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("targets").doc("t_1").set(sampleTarget(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("evaluations").doc("e_1").set(sampleEvaluation(ALICE_UID))
  );
});

test("Owner can create, list, partially update, and delete bookmarks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_67_12");

  await assertSucceeds(ref.set(sampleBookmark(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());

  await assertSucceeds(
    ref.update({
      label: "Catatan diperbarui",
      clientUpdatedAt: Date.now() - 1000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_ghost").set({
      ...sampleBookmark(ALICE_UID),
      id: "bm_ghost",
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(ref.delete());
});

test("Owner can create and update hafalan target; rejects invalid range and future timestamp", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("targets").doc("target_1");

  await assertSucceeds(ref.set(sampleTarget(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("targets").get());

  await assertSucceeds(
    ref.update({
      passedAyahsCsv: "1,2,3,4",
      clientUpdatedAt: Date.now() - 1000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // endAyah < startAyah rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("targets").doc("target_bad").set({
      ...sampleTarget(ALICE_UID),
      startAyah: 10,
      endAyah: 5,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("targets").doc("target_future").set({
      ...sampleTarget(ALICE_UID),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can create evaluation; invalid enum status rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("evaluations").doc("eval_1");

  await assertSucceeds(ref.set(sampleEvaluation(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("evaluations").get());

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("evaluations").doc("eval_bad").set({
      ...sampleEvaluation(ALICE_UID),
      status: "INVALID_STATUS",
    })
  );
});

test("Cross-user access is strictly denied across all subcollections", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const bobDb = context.firestore();
    await bobDb.collection("users").doc(BOB_UID).collection("bookmarks").doc("b1").set(sampleBookmark(BOB_UID));
    await bobDb.collection("users").doc(BOB_UID).collection("targets").doc("t1").set(sampleTarget(BOB_UID));
    await bobDb.collection("users").doc(BOB_UID).collection("evaluations").doc("e1").set(sampleEvaluation(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("bookmarks").doc("b1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("bookmarks").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("targets").doc("t1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("targets").doc("t1").delete());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("evaluations").doc("e1").get());
});
