const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_UID = "student_one";
const STUDENT2_UID = "student_two";
const TEACHER_UID = "teacher_one";
const ADMIN_EMAIL = "harshdtiwari479@gmail.com";
const CLASS_ID = "class_7_rose";
const VALID_CODE_HASH = "a".repeat(64);

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

async function seedTeacherAndStudent() {
  const now = pastDate(5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("teachers").doc(TEACHER_UID).set({
      userId: TEACHER_UID,
      teacherName: "Class Teacher",
      codeHash: VALID_CODE_HASH,
      createdAt: now,
    });
    await db.collection("classRoster").doc(TEACHER_UID).set({
      userId: TEACHER_UID,
      displayName: "Class Teacher",
      role: "teacher",
      classId: CLASS_ID,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("classRoster").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Student One",
      role: "student",
      classId: CLASS_ID,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("classRoster").doc(STUDENT2_UID).set({
      userId: STUDENT2_UID,
      displayName: "Student Two",
      role: "student",
      classId: CLASS_ID,
      createdAt: now,
      updatedAt: now,
    });
  });
}

test("Unauthenticated users cannot read or write any RoseVerse collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("announcements").where("classId", "==", CLASS_ID).get());
  await assertFails(db.collection("memories").where("classId", "==", CLASS_ID).get());
  await assertFails(db.collection("spotlights").where("classId", "==", CLASS_ID).get());
  await assertFails(db.collection("classRoster").where("classId", "==", CLASS_ID).get());
  await assertFails(db.collection("users").doc(STUDENT_UID).get());
});

test("Student cannot self-assign teacher role or read teacherCodes", async () => {
  const studentDb = testEnv.authenticatedContext(STUDENT_UID, { email: "s@example.com", email_verified: true }).firestore();
  const now = pastDate();

  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Student One",
      role: "teacher",
      classId: CLASS_ID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    studentDb.collection("teachers").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      teacherName: "Fake Teacher",
      codeHash: VALID_CODE_HASH,
      createdAt: now,
    })
  );

  await assertFails(studentDb.collection("teacherCodes").get());

  // Legitimate student signup succeeds
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Student One",
      role: "student",
      classId: CLASS_ID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Role escalation on update is forbidden
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      role: "teacher",
      updatedAt: pastDate(500),
    })
  );
});

test("Verified teacher invite code enables server-side teacher creation", async () => {
  const adminDb = testEnv.authenticatedContext("owner_admin", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = pastDate();
  await assertSucceeds(
    adminDb.collection("teacherCodes").doc(VALID_CODE_HASH).set({
      label: "Primary Faculty",
      active: true,
      createdBy: "owner_admin",
      createdAt: now,
    })
  );

  const teacherDb = testEnv.authenticatedContext(TEACHER_UID, { email: "t@example.com", email_verified: true }).firestore();
  await assertSucceeds(
    teacherDb.collection("teachers").doc(TEACHER_UID).set({
      userId: TEACHER_UID,
      teacherName: "Class Teacher",
      codeHash: VALID_CODE_HASH,
      createdAt: now,
    })
  );
  await assertSucceeds(
    teacherDb.collection("users").doc(TEACHER_UID).set({
      userId: TEACHER_UID,
      displayName: "Class Teacher",
      role: "teacher",
      classId: CLASS_ID,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Spoofed unverified admin email is denied", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  await assertFails(
    spoofDb.collection("teacherCodes").doc(VALID_CODE_HASH).set({
      label: "Spoof",
      active: true,
      createdBy: "spoof",
      createdAt: pastDate(),
    })
  );
});

test("Private PII doc is strictly owner-only", async () => {
  await seedTeacherAndStudent();
  const s1 = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const t1 = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const s2 = testEnv.authenticatedContext(STUDENT2_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    s1.collection("users").doc(STUDENT_UID).collection("private").doc("info").set({
      userId: STUDENT_UID,
      dob: "2014-05-12",
      email: "s1@example.com",
      consentAccepted: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(s2.collection("users").doc(STUDENT_UID).collection("private").doc("info").get());
  await assertFails(t1.collection("users").doc(STUDENT_UID).collection("private").doc("info").get());
});

test("Teacher creates announcements, spotlights, and private reports; students respect isolation", async () => {
  await seedTeacherAndStudent();
  const tDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const s1Db = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const s2Db = testEnv.authenticatedContext(STUDENT2_UID).firestore();
  const now = pastDate();

  // Teacher announcement
  await assertSucceeds(
    tDb.collection("announcements").doc("ann_1").set({
      classId: CLASS_ID,
      authorUid: TEACHER_UID,
      authorName: "Class Teacher",
      title: "Welcome Notice",
      body: "Please bring notebooks tomorrow #Class7Rose",
      category: "Important",
      pinned: true,
      mentionedUids: [STUDENT_UID],
      hashtags: ["class7rose"],
      reactionCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student cannot publish announcement
  await assertFails(
    s1Db.collection("announcements").doc("ann_fake").set({
      classId: CLASS_ID,
      authorUid: STUDENT_UID,
      authorName: "Student One",
      title: "Fake Notice",
      body: "Should fail",
      category: "General",
      pinned: false,
      mentionedUids: [],
      hashtags: [],
      reactionCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Class member can list with classId filter
  await assertSucceeds(s1Db.collection("announcements").where("classId", "==", CLASS_ID).get());
  // Unfiltered list fails
  await assertFails(s1Db.collection("announcements").get());

  // Teacher Spotlight
  await assertSucceeds(
    tDb.collection("spotlights").doc("spot_1").set({
      classId: CLASS_ID,
      authorUid: TEACHER_UID,
      authorName: "Class Teacher",
      achievementType: "Star of the Week",
      achievementTitle: "Curious Learner",
      message: "Wonderful participation this week!",
      weekLabel: "Week 51 • Dec 2026",
      mentionedUids: [STUDENT_UID],
      mentionedNames: ["Student One"],
      hashtags: ["class7rose", "creativestar"],
      reactionCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Monthly Report private to intended student
  await assertSucceeds(
    tDb.collection("reports").doc("rep_1").set({
      classId: CLASS_ID,
      studentUid: STUDENT_UID,
      studentName: "Student One",
      teacherUid: TEACHER_UID,
      teacherName: "Class Teacher",
      monthLabel: "December 2026",
      teacherMessage: "Keep up the great curiosity!",
      shared: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(s1Db.collection("reports").doc("rep_1").get());
  await assertSucceeds(s1Db.collection("reports").where("classId", "==", CLASS_ID).where("studentUid", "==", STUDENT_UID).get());
  await assertFails(s2Db.collection("reports").doc("rep_1").get());
  await assertFails(s2Db.collection("reports").where("classId", "==", CLASS_ID).get());
});

test("Memory submissions enforce pending status and teacher moderation", async () => {
  await seedTeacherAndStudent();
  const s1Db = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const tDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    s1Db.collection("memorySubmissions").doc("sub_1").set({
      classId: CLASS_ID,
      submitterUid: STUDENT_UID,
      submitterName: "Student One",
      caption: "Group craft day",
      category: "Activities",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student cannot self-approve
  await assertFails(
    s1Db.collection("memorySubmissions").doc("sub_1").update({
      status: "approved",
      updatedAt: pastDate(500),
    })
  );

  // Teacher can approve
  await assertSucceeds(
    tDb.collection("memorySubmissions").doc("sub_1").update({
      status: "approved",
      updatedAt: pastDate(500),
    })
  );
});
