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
const ADMIN_EMAIL = "monapawan1982@gmail.com";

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("syllabus_chapters").get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .get()
  );
});

test("Student profile: owner create, partial update, cross-user denial, shadow-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Sharma",
      classLevel: 10,
      dailyGoalMinutes: 60,
      totalStudyMinutes: 120,
      streakDays: 3,
      lastStudyDate: "2026-12-18",
      preferredLanguage: "Hinglish",
      completedChapterIds: ["c10_math_1"],
      weakTopics: ["Trigonometric Identities"],
      strongTopics: ["Real Numbers"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds while preserving createdAt & userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      classLevel: 9,
      preferredLanguage: "Hindi",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow field or @DocumentId 'id' rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt change rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User subcollections (notes, study_plans, test_attempts, doubts) enforce owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Notes create & partial update
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("note_1")
      .set({
        userId: ALICE_UID,
        chapterId: "c10_sci_1",
        subject: "Science",
        title: "Chemical Equations",
        content: "Balanced chemical equations obey conservation of mass.",
        noteType: "NOTE",
        createdAt: now,
        updatedAt: now,
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("note_1")
      .update({
        content: "Updated notes on redox reactions.",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Study plan create & toggle completion
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("study_plans")
      .doc("plan_1")
      .set({
        userId: ALICE_UID,
        title: "Revise Quadratic Equations",
        subject: "Mathematics",
        chapterId: "c10_math_4",
        scheduledDate: "2026-12-18",
        scheduledTime: "06:00 PM",
        durationMinutes: 45,
        taskType: "REVISION",
        completed: false,
        createdAt: now,
        updatedAt: now,
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("study_plans")
      .doc("plan_1")
      .update({
        completed: true,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Test attempt create
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("test_attempts")
      .doc("attempt_1")
      .set({
        userId: ALICE_UID,
        testTitle: "Class 10 Science Ch 1 Test",
        category: "Chapter-wise",
        classLevel: 10,
        subject: "Science",
        chapterId: "c10_sci_1",
        totalMarks: 20,
        obtainedMarks: 16,
        percentage: 80.0,
        correctCount: 8,
        incorrectCount: 2,
        weakTopics: ["Rancidity"],
        suggestedChapters: ["Chemical Reactions and Equations"],
        summaryText: "Strong fundamentals; review oxidation examples.",
        createdAt: now,
        updatedAt: now,
      })
  );

  // Doubt create
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("doubts")
      .doc("doubt_1")
      .set({
        userId: ALICE_UID,
        questionText: "Why is respiration considered an exothermic reaction?",
        subject: "Science",
        classLevel: 10,
        solutionText: "Glucose combines with oxygen in cells to release energy.",
        hasImage: false,
        createdAt: now,
        updatedAt: now,
      })
  );

  // Bob cannot list or read Alice's subcollections
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("study_plans").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("test_attempts").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("doubts").get()
  );
});

test("Admin syllabus chapters: signed-in read allowed, non-admin and spoofed email rejected, verified admin allowed", async () => {
  const now = new Date(Date.now() - 5000);
  const payload = {
    classLevel: 10,
    subject: "Mathematics",
    subDiscipline: "",
    chapterNumber: 1,
    title: "Real Numbers (Updated NCERT)",
    introduction: "Fundamental Theorem of Arithmetic and irrational numbers.",
    topicsSummary: "Prime factorization, HCF/LCM, irrationality proofs.",
    importantFormulas: ["HCF(a,b) x LCM(a,b) = a x b"],
    importantDefinitions: ["Fundamental Theorem of Arithmetic"],
    revisionNotes: "Euclid's division lemma is rationalized; focus on FTA.",
    latestNcert: true,
    updatedByUid: "admin_1",
    createdAt: now,
    updatedAt: now,
  };

  // Normal student cannot write
  const studentDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    studentDb
      .collection("syllabus_chapters")
      .doc("c10_math_1")
      .set({ ...payload, updatedByUid: ALICE_UID })
  );

  // Email spoofing test (email_verified: false) MUST fail
  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_1", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
  await assertFails(
    spoofAdminDb
      .collection("syllabus_chapters")
      .doc("c10_math_1")
      .set({ ...payload, updatedByUid: "spoof_1" })
  );

  // Verified admin succeeds
  const adminDb = testEnv
    .authenticatedContext("admin_1", {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(
    adminDb.collection("syllabus_chapters").doc("c10_math_1").set(payload)
  );

  // Signed-in student can list & read
  await assertSucceeds(studentDb.collection("syllabus_chapters").get());
  await assertSucceeds(
    studentDb.collection("syllabus_chapters").doc("c10_math_1").get()
  );
});
