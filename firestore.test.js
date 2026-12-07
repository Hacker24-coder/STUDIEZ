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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function futureDate(offsetMs = 60000) {
  return new Date(Date.now() + offsetMs);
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

// --- 1. Unauthenticated access denial ---
test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = pastDate();

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("exams").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("timetableDays").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("timetablePeriods").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("timetableEntries").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("focusSessions").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("t1")
      .set({
        userId: ALICE_UID,
        title: "Unauthorized task",
        subject: "MATH 204",
        dueDateLabel: "Today · 18:00",
        dueDateIso: "2026-12-07",
        priority: "HIGH",
        completed: false,
        createdAt: ts,
        updatedAt: ts,
      })
  );
});

// --- 2. User Profile CRUD & Security Guards ---
test("User profile: owner create, partial update, privilege escalation block, and PII isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  // Valid create mirroring Kotlin UserProfile payload
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Maya Chen",
      email: "maya.chen@icloud.com",
      themeName: "Charcoal",
      glassOpacity: 0.75,
      transitionStyle: "Fluid Slide & Fade",
      notificationsEnabled: true,
      notificationPromptShown: false,
      timerSoundEnabled: true,
      timerVibrationEnabled: true,
      taskRemindersEnabled: true,
      taskReminderLead: "1 day before",
      examRemindersEnabled: true,
      examReminderLead: "3 days before",
      rescheduledExamAlertsEnabled: true,
      premiumWaitlistJoined: false,
      planTier: "Free",
      weeklyTaskGoal: 18,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner get succeeds; listing /users is forbidden
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Cross-user PII read/update fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );

  // Valid partial update of preferences, Off-white theme, 0.0 glassOpacity, transitionStyle, timer signals, reminders, and waitlist succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Maya C.",
      themeName: "Off-white",
      glassOpacity: 0.0,
      transitionStyle: "Snappy Spring",
      notificationsEnabled: false,
      timerSoundEnabled: false,
      timerVibrationEnabled: true,
      taskRemindersEnabled: true,
      taskReminderLead: "2 days before",
      examRemindersEnabled: true,
      examReminderLead: "1 week before",
      rescheduledExamAlertsEnabled: false,
      premiumWaitlistJoined: true,
      updatedAt: pastDate(1000),
    })
  );

  // Invalid transitionStyle enum must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      transitionStyle: "Explode3D",
      updatedAt: pastDate(650),
    })
  );

  // Locked Premium theme must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      themeName: "Orange & Black",
      updatedAt: pastDate(600),
    })
  );

  // Privilege escalation (planTier -> Premium) must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      planTier: "Premium",
      updatedAt: pastDate(500),
    })
  );

  // Shadow update (ghost field) must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Out-of-bounds glassOpacity must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      glassOpacity: 1.5,
      updatedAt: pastDate(500),
    })
  );
});

// --- 3. StudyTask CRUD, Partial Updates & Bounds ---
test("StudyTask: create, toggle completion, edit, list, and reject invalid/cross-user writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  const taskRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("tasks")
    .doc("task_1");

  await assertSucceeds(
    taskRef.set({
      userId: ALICE_UID,
      title: "Linear Algebra Problem Set",
      subject: "MATH 204",
      dueDateLabel: "Today · 18:00",
      dueDateIso: "2026-12-07",
      priority: "HIGH",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List subcollection succeeds for owner, fails for Bob
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );

  // Toggle completion partial update succeeds
  await assertSucceeds(
    taskRef.update({
      completed: true,
      updatedAt: pastDate(2000),
    })
  );

  // Reject @DocumentId 'id' inside payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("task_bad_id")
      .set({
        id: "task_bad_id",
        userId: ALICE_UID,
        title: "Bad ID Field",
        subject: "CHEM 102",
        dueDateLabel: "Today",
        dueDateIso: "2026-12-07",
        priority: "MED",
        completed: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("task_future")
      .set({
        userId: ALICE_UID,
        title: "Future Task",
        subject: "CHEM 102",
        dueDateLabel: "Today",
        dueDateIso: "2026-12-07",
        priority: "MED",
        completed: false,
        createdAt: futureDate(),
        updatedAt: futureDate(),
      })
  );

  // Reject mutating immutable createdAt
  await assertFails(
    taskRef.update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject invalid priority enum
  await assertFails(
    taskRef.update({
      priority: "URGENT",
      updatedAt: pastDate(500),
    })
  );

  // Delete succeeds for owner, fails for Bob
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("task_1")
      .delete()
  );
  await assertSucceeds(taskRef.delete());
});

// --- 4. StudyExam CRUD & Validation ---
test("StudyExam: create, status update, cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  const examRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("exams")
    .doc("exam_1");

  await assertSucceeds(
    examRef.set({
      userId: ALICE_UID,
      courseCode: "CHEM 102",
      subject: "Organic Chemistry",
      examDateLabel: "Dec 11",
      examDateIso: "2026-12-11",
      timeAndRoom: "09:00 · Hall B",
      status: "IN_PROGRESS",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    examRef.update({
      status: "READY",
      updatedAt: pastDate(1000),
    })
  );

  await assertFails(
    examRef.update({
      status: "INVALID_STATE",
      updatedAt: pastDate(500),
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("exams").get()
  );
});

// --- 5. Timetable Days, Periods, Entries ---
test("Timetable days, periods, and entries CRUD and isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("timetableDays")
      .doc("day_mon")
      .set({
        userId: ALICE_UID,
        name: "Monday",
        shortLabel: "Mon",
        sortOrder: 0,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("timetablePeriods")
      .doc("p_1")
      .set({
        userId: ALICE_UID,
        label: "Period 1 · 08:30",
        shortCode: "P1",
        timeLabel: "08:30",
        sortOrder: 0,
        createdAt: created,
        updatedAt: created,
      })
  );

  const entryRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("timetableEntries")
    .doc("day_mon_p_1");

  await assertSucceeds(
    entryRef.set({
      userId: ALICE_UID,
      dayId: "day_mon",
      periodId: "p_1",
      subject: "Physics 101",
      room: "Rm 202",
      highlighted: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    entryRef.update({
      subject: "Organic Chem",
      room: "Rm 304",
      highlighted: true,
      updatedAt: pastDate(1000),
    })
  );

  // Cannot mutate dayId/periodId on existing entry
  await assertFails(
    entryRef.update({
      dayId: "day_tue",
      updatedAt: pastDate(500),
    })
  );

  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("timetableEntries")
      .get()
  );
});

// --- 6. Focus Sessions ---
test("FocusSession: create, list, delete, and disallow updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  const sessionRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("focusSessions")
    .doc("focus_1");

  await assertSucceeds(
    sessionRef.set({
      userId: ALICE_UID,
      label: "Deep Study Session",
      durationMinutes: 45,
      dateIso: "2026-12-07",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("focusSessions").get()
  );

  // Immutable session log: update is forbidden
  await assertFails(
    sessionRef.update({
      durationMinutes: 120,
      updatedAt: pastDate(500),
    })
  );

  // Duration out of bounds fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("focusSessions")
      .doc("focus_bad")
      .set({
        userId: ALICE_UID,
        label: "Too long",
        durationMinutes: 500,
        dateIso: "2026-12-07",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(sessionRef.delete());
});
