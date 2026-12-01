const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_hr_123";
const BOB_UID = "bob_hr_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts) {
  return {
    userId: uid,
    fullName: "Kishan Yogesh",
    discipline: "Human Resource",
    experienceYears: "Up to 1+ Year (Full-Time, Excl. Intern/Apprentice)",
    qualification: "MBA (HR) / Post-Graduation",
    categoryNotes: "Regular 0-1+ yr PSU HR roles",
    activeExamFocus: "BHEL_ET_HR_2026",
    targetPsus: "BHEL, CWC, CONCOR, NTPC, ONGC, IOCL, CIL",
    dailyGoalMinutes: 90,
    currentStreak: 7,
    longestStreak: 7,
    lastActiveDate: "2026-11-25",
    recentActiveDates: ["2026-11-23", "2026-11-24", "2026-11-25"],
    briefingEnabled: true,
    briefingHour: 8,
    briefingMinute: 0,
    jobAlertsEnabled: true,
    lockedExamId: "exam_bhel_et_hr_2026",
    lockedExamTitle: "Bharat Heavy Electricals Limited (BHEL) — Executive Trainee (HR)",
    lockedExamCohortKey: "BHEL_ET_HR_2026",
    lockedExamPattern: "240 Qs | 240 Marks | 150m | -0.25 Neg",
    lockedExamNegativeMarking: 0.25,
    lockedExamTargetScore: "178 / 240",
    lockedExamQuestionCount: 240,
    lockedExamDurationMinutes: 150,
    totalXp: 420,
    level: 3,
    earnedBadges: ["EXAM_LOCKED", "STREAK_7"],
    updatedAtMillis: Date.now() - 1000,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validTopic(uid, ts) {
  return {
    userId: uid,
    domain: "Labour Codes & Legislation",
    title: "Industrial Relations Code 2020 — Standing Orders & Layoff",
    examTag: "BHEL_ET_HR_2026",
    weightageTag: "HIGH",
    status: "IN_PROGRESS",
    confidence: 3,
    revisionCount: 1,
    lastStudiedDate: "2026-11-25",
    masteryXpAwarded: false,
    updatedAtMillis: Date.now() - 1000,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validMockTest(uid, ts) {
  return {
    userId: uid,
    title: "BHEL ET-HR CBT Mock #1",
    examBlueprint: "LOCKED_EXAM",
    domain: "HRM & Strategic HR",
    totalQuestions: 20,
    correctCount: 16,
    wrongCount: 3,
    skippedCount: 1,
    negativePenalty: 0.75,
    netScore: 15.25,
    accuracyPercent: 84.2,
    durationSeconds: 720,
    weakTopics: ["Job Evaluation"],
    notes: "Strong speed in Labour Codes",
    dateKey: "2026-11-25",
    weekKey: "2026-W48",
    updatedAtMillis: Date.now() - 1000,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validAppliedExam(uid, ts) {
  return {
    userId: uid,
    organization: "Bharat Heavy Electricals Limited (BHEL)",
    postTitle: "Executive Trainee (HR) — 2026–27",
    examDate: "2027-01-20",
    applicationRef: "BHEL2026HR0042",
    stage: "APPLIED",
    patternSummary: "240 Qs | 240 Marks | 150m | -0.25 Neg",
    targetScore: "178 / 240",
    negativeMarking: 0.25,
    totalQuestions: 240,
    durationMinutes: 150,
    cohortKey: "BHEL_ET_HR_2026",
    locked: true,
    notes: "Primary Maharatna target",
    updatedAtMillis: Date.now() - 1000,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validWeeklySprint(uid, ts) {
  return {
    userId: uid,
    weekKey: "2026-W48",
    weekLabel: "This Week (2026-W48)",
    xpEarned: 280,
    mocksCompleted: 3,
    lessonsCompleted: 4,
    avgAccuracy: 78.5,
    bestAccuracy: 88.0,
    activeDays: 5,
    updatedAtMillis: Date.now() - 1000,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validFlashcard(uid, ts) {
  return {
    userId: uid,
    topicId: "ir_code_2020",
    topicTitle: "Industrial Relations Code 2020",
    domain: "Labour Codes & Legislation",
    front: "Standing Orders worker threshold under IR Code 2020?",
    back: "300 workers (raised from 100 under the 1946 Act).",
    tag: "STATUTORY",
    savedAtMillis: Date.now() - 1000,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validJobAlertReminder(uid, ts) {
  return {
    userId: uid,
    organization: "BHEL",
    roleTitle: "Executive Trainee (HR)",
    deadlineDate: "2026-12-10",
    remindAtMillis: Date.now() + 86400000,
    reminderLabel: "24h Before",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validCustomJobAlert(uid, ts) {
  return {
    userId: uid,
    organization: "GAIL (India) Limited",
    shortOrg: "GAIL",
    psuCategory: "Maharatna",
    roleTitle: "Senior Officer (HR — E2)",
    vacanciesLabel: "16 HR Posts",
    payScale: "₹60,000–₹1,80,000 (E2)",
    deadlineDate: "2026-12-28",
    experienceRequired: "0–1+ Yr Full-Time PG/MBA HR",
    portalHint: "https://gailonline.com",
    syllabusOverlap: "Core HR + 4 Labour Codes + Aptitude",
    advtRef: "GAIL/HR/2026-08",
    updatedAtMillis: Date.now() - 1000,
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

test("Unauthenticated users cannot read or write any user path", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("customJobAlerts").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("difficultFlashcards").get());
});

test("Owner can create, read, and partially update UserProfile; shadow & future-timestamp writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currentStreak: 8,
      longestStreak: 8,
      totalXp: 470,
      updatedAtMillis: Date.now(),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost/shadow field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Future Time",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user access is completely blocked across all 8 synced collections", async () => {
  const ts = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfile(BOB_UID, ts));
    await db.collection("users").doc(BOB_UID).collection("syllabusTopics").doc("t1").set(validTopic(BOB_UID, ts));
    await db.collection("users").doc(BOB_UID).collection("mockTests").doc("m1").set(validMockTest(BOB_UID, ts));
    await db.collection("users").doc(BOB_UID).collection("appliedExams").doc("e1").set(validAppliedExam(BOB_UID, ts));
    await db.collection("users").doc(BOB_UID).collection("weeklySprints").doc("2026-W48").set(validWeeklySprint(BOB_UID, ts));
    await db.collection("users").doc(BOB_UID).collection("difficultFlashcards").doc("c1").set(validFlashcard(BOB_UID, ts));
    await db.collection("users").doc(BOB_UID).collection("jobAlertReminders").doc("r1").set(validJobAlertReminder(BOB_UID, ts));
    await db.collection("users").doc(BOB_UID).collection("customJobAlerts").doc("a1").set(validCustomJobAlert(BOB_UID, ts));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("syllabusTopics").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("mockTests").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("appliedExams").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("weeklySprints").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("difficultFlashcards").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("jobAlertReminders").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("customJobAlerts").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("customJobAlerts").doc("a1").delete());
});

test("Owner CRUD succeeds across all subcollections including BHEL, flashcards, reminders, and custom alerts", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  // Syllabus topics
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("syllabusTopics").doc("labour_ir_code_2020").set(validTopic(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("syllabusTopics").doc("labour_ir_code_2020").update({
      status: "COVERED",
      confidence: 5,
      masteryXpAwarded: true,
      updatedAtMillis: Date.now(),
      updatedAt: updated,
    })
  );

  // Reject extra 'id' field on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("syllabusTopics").doc("bad_topic").set({
      id: "bad_topic",
      ...validTopic(ALICE_UID, created),
    })
  );

  // Mock tests
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mockTests").doc("mock_bhel_1").set(validMockTest(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("mockTests").get());

  // Applied exams
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("appliedExams").doc("exam_bhel_et_hr_2026").set(validAppliedExam(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("appliedExams").doc("exam_bhel_et_hr_2026").update({
      stage: "ADMIT_CARD",
      updatedAtMillis: Date.now(),
      updatedAt: updated,
    })
  );

  // Weekly sprints
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("weeklySprints").doc("2026-W48").set(validWeeklySprint(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("weeklySprints").doc("2026-W48").update({
      xpEarned: 350,
      updatedAtMillis: Date.now(),
      updatedAt: updated,
    })
  );

  // Difficult flashcards
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("difficultFlashcards").doc("fc_ir_1").set(validFlashcard(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("difficultFlashcards").doc("fc_ir_1").delete()
  );

  // Job alert reminders
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("jobAlertReminders").doc("psu_alert_bhel_et_hr_2026").set(validJobAlertReminder(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("jobAlertReminders").doc("psu_alert_bhel_et_hr_2026").delete()
  );

  // Custom job alerts
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customJobAlerts").doc("custom_alert_gail_1").set(validCustomJobAlert(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customJobAlerts").doc("custom_alert_gail_1").update({
      vacanciesLabel: "20 HR Posts",
      updatedAtMillis: Date.now(),
      updatedAt: updated,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customJobAlerts").doc("custom_alert_gail_1").delete()
  );
});
