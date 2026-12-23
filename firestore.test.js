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

test("RojRockstar allows teacher publish and blocks student publish", async () => {
  await seedTeacherAndStudent();
  const s1Db = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const tDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const now = pastDate();

  await assertFails(
    s1Db.collection("rojRockstars").doc("rr_fake").set({
      classId: CLASS_ID,
      authorUid: STUDENT_UID,
      authorName: "Student One",
      studentNames: "Student One",
      badgeTitle: "Roj Rockstar",
      reason: "Fake award",
      reactionCount: 0,
      createdAt: now,
    })
  );

  await assertSucceeds(
    tDb.collection("rojRockstars").doc("rr_1").set({
      classId: CLASS_ID,
      authorUid: TEACHER_UID,
      authorName: "Class Teacher",
      studentNames: "Student One, Student Two",
      badgeTitle: "Super Helper",
      reason: "Helped everyone during science lab!",
      reactionCount: 0,
      createdAt: now,
    })
  );

  await assertSucceeds(s1Db.collection("rojRockstars").where("classId", "==", CLASS_ID).get());
  await assertSucceeds(s1Db.collection("rojRockstars").doc("rr_1").update({ reactionCount: 1 }));
  await assertFails(s1Db.collection("rojRockstars").doc("rr_1").delete());
});

test("ChatGroups and messages enforce whisper privacy on the server", async () => {
  await seedTeacherAndStudent();
  const s1Db = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const s2Db = testEnv.authenticatedContext(STUDENT2_UID).firestore();
  const s3Uid = "student_three";
  const s3Db = testEnv.authenticatedContext(s3Uid).firestore();
  const tDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const now = pastDate();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("classRoster").doc(s3Uid).set({
      userId: s3Uid,
      displayName: "Student Three",
      role: "student",
      classId: CLASS_ID,
      createdAt: now,
      updatedAt: now,
    });
  });

  await assertSucceeds(
    s1Db.collection("chatGroups").doc("grp_1").set({
      classId: CLASS_ID,
      name: "Science Club",
      description: "Lab notes and cool quizzes",
      emoji: "🔬",
      themeKey: "rose",
      isDefault: false,
      createdBy: STUDENT_UID,
      lastPreview: "Group created",
      createdAt: now,
      lastAt: now,
    })
  );

  // Public message
  await assertSucceeds(
    s1Db.collection("chatGroups").doc("grp_1").collection("messages").doc("m_pub").set({
      classId: CLASS_ID,
      groupId: "grp_1",
      senderUid: STUDENT_UID,
      senderName: "Student One",
      senderRole: "student",
      kind: "text",
      text: "Hello everyone!",
      isWhisper: false,
      deleted: false,
      createdAt: now,
    })
  );

  // Private whisper from s1 -> s2
  await assertSucceeds(
    s1Db.collection("chatGroups").doc("grp_1").collection("messages").doc("m_wh").set({
      classId: CLASS_ID,
      groupId: "grp_1",
      senderUid: STUDENT_UID,
      senderName: "Student One",
      senderRole: "student",
      kind: "whisper",
      text: "Secret study tip!",
      isWhisper: true,
      whisperTargetUid: STUDENT2_UID,
      whisperTargetName: "Student Two",
      deleted: false,
      createdAt: now,
    })
  );

  // Recipient and teacher can read whisper; Student Three cannot!
  await assertSucceeds(s2Db.collection("chatGroups").doc("grp_1").collection("messages").doc("m_wh").get());
  await assertSucceeds(tDb.collection("chatGroups").doc("grp_1").collection("messages").doc("m_wh").get());
  await assertFails(s3Db.collection("chatGroups").doc("grp_1").collection("messages").doc("m_wh").get());

  // Public list succeeds for Student Three
  await assertSucceeds(
    s3Db.collection("chatGroups").doc("grp_1").collection("messages")
      .where("classId", "==", CLASS_ID)
      .where("isWhisper", "==", false)
      .get()
  );

  // Student Three cannot run unfiltered list on messages (protects whispers)
  await assertFails(
    s3Db.collection("chatGroups").doc("grp_1").collection("messages")
      .where("classId", "==", CLASS_ID)
      .get()
  );
});

test("QuizScores enforces owner creation and valid range", async () => {
  await seedTeacherAndStudent();
  const s1Db = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    s1Db.collection("quizScores").doc("qs_1").set({
      classId: CLASS_ID,
      userId: STUDENT_UID,
      displayName: "Student One",
      score: 4,
      total: 5,
      createdAt: now,
    })
  );

  await assertFails(
    s1Db.collection("quizScores").doc("qs_bad").set({
      classId: CLASS_ID,
      userId: STUDENT_UID,
      displayName: "Student One",
      score: 9,
      total: 5,
      createdAt: now,
    })
  );

  await assertSucceeds(s1Db.collection("quizScores").where("classId", "==", CLASS_ID).get());
});

