const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const ADMIN_EMAIL = "techguruwrs@gmail.com";
const STUDENT_EMAIL = "student@example.com";

function adminDb() {
  return testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
}

function unverifiedAdminDb() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
}

function studentDb() {
  return testEnv.authenticatedContext("student_uid", {
    email: STUDENT_EMAIL,
    email_verified: true,
  }).firestore();
}

function unauthDb() {
  return testEnv.unauthenticatedContext().firestore();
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

test("Public notices: unauthenticated students can read/list, cannot post/update/delete", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("notices").doc("notice_1").set({
      title: "Admission open: classes 9 to 12",
      body: "Monday to Saturday, 6 pm to 7 pm.",
      category: "Admission",
      authorEmail: ADMIN_EMAIL,
      pinned: true,
      createdAt: new Date(Date.now() - 10000),
      updatedAt: new Date(Date.now() - 10000),
    });
  });

  // Unauthenticated read & list match Kotlin repository query
  await assertSucceeds(unauthDb().collection("notices").doc("notice_1").get());
  await assertSucceeds(unauthDb().collection("notices").orderBy("createdAt", "desc").get());
  await assertSucceeds(studentDb().collection("notices").get());

  // Unauthenticated and non-admin write attempts must fail
  const now = new Date(Date.now() - 1000);
  const noticePayload = {
    title: "Fake notice",
    body: "Should be blocked",
    category: "General",
    authorEmail: ADMIN_EMAIL,
    pinned: false,
    createdAt: now,
    updatedAt: now,
  };
  await assertFails(unauthDb().collection("notices").doc("notice_2").set(noticePayload));
  await assertFails(studentDb().collection("notices").doc("notice_2").set(noticePayload));
  await assertFails(unauthDb().collection("notices").doc("notice_1").delete());
  await assertFails(studentDb().collection("notices").doc("notice_1").update({
    title: "Hijacked",
    updatedAt: now,
  }));
});

test("Admin email spoofing: unverified techguruwrs@gmail.com cannot post/delete notices or read enrolments", async () => {
  const now = new Date(Date.now() - 1000);
  await assertFails(unverifiedAdminDb().collection("notices").doc("n1").set({
    title: "Spoofed Notice",
    body: "Unverified email must be rejected",
    authorEmail: ADMIN_EMAIL,
    pinned: false,
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(unverifiedAdminDb().collection("enrolments").get());
});

test("Verified admin: can create, update, and delete notices; rejects ghost fields & future timestamps", async () => {
  const created = new Date(Date.now() - 5000);
  await assertSucceeds(adminDb().collection("notices").doc("n_ok").set({
    title: "New batch starting",
    body: "Class 10 IT 402 revision batch starts Monday.",
    category: "Batch",
    authorEmail: ADMIN_EMAIL,
    pinned: true,
    createdAt: created,
    updatedAt: created,
  }));

  // Partial update preserves createdAt and authorEmail
  await assertSucceeds(adminDb().collection("notices").doc("n_ok").update({
    title: "New batch starting Monday",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Reject immutable createdAt modification
  await assertFails(adminDb().collection("notices").doc("n_ok").update({
    createdAt: new Date(Date.now() - 1000),
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Reject @DocumentId `id` field or ghost field
  await assertFails(adminDb().collection("notices").doc("n_bad_id").set({
    id: "n_bad_id",
    title: "Bad ID",
    body: "Must not write id field",
    authorEmail: ADMIN_EMAIL,
    pinned: false,
    createdAt: created,
    updatedAt: created,
  }));

  // Reject future timestamp
  await assertFails(adminDb().collection("notices").doc("n_future").set({
    title: "Future notice",
    body: "Clock skew attack",
    authorEmail: ADMIN_EMAIL,
    pinned: false,
    createdAt: new Date(Date.now() + 60000),
    updatedAt: new Date(Date.now() + 60000),
  }));

  await assertSucceeds(adminDb().collection("notices").doc("n_ok").delete());
});

test("Student enrolments: unauthenticated student can create with parent consent; cannot read/list/update/delete", async () => {
  const now = new Date(Date.now() - 1000);
  const validEnrolment = {
    studentName: "Aarav Sharma",
    mobile: "9876543210",
    classLevel: "10",
    parentName: "Rajesh Sharma",
    parentConsent: true,
    note: "Interested in evening batch",
    status: "new",
    createdAt: now,
  };

  // Valid submission without login succeeds
  await assertSucceeds(unauthDb().collection("enrolments").doc("enr_1").set(validEnrolment));

  // Optional note omitted also succeeds
  const minimalEnrolment = {
    studentName: "Diya Verma",
    mobile: "9123456789",
    classLevel: "12",
    parentName: "Sunita Verma",
    parentConsent: true,
    status: "new",
    createdAt: now,
  };
  await assertSucceeds(unauthDb().collection("enrolments").doc("enr_2").set(minimalEnrolment));

  // Students (unauth or signed-in non-admin) CANNOT read, list, update, or delete ANY enrolment
  await assertFails(unauthDb().collection("enrolments").doc("enr_1").get());
  await assertFails(unauthDb().collection("enrolments").get());
  await assertFails(studentDb().collection("enrolments").doc("enr_1").get());
  await assertFails(studentDb().collection("enrolments").get());
  await assertFails(unauthDb().collection("enrolments").doc("enr_1").update({ status: "enrolled" }));
  await assertFails(studentDb().collection("enrolments").doc("enr_1").delete());

  // Verified admin CAN read, list, update status/note, and delete
  await assertSucceeds(adminDb().collection("enrolments").doc("enr_1").get());
  await assertSucceeds(adminDb().collection("enrolments").orderBy("createdAt", "desc").get());
  await assertSucceeds(adminDb().collection("enrolments").doc("enr_1").update({
    status: "contacted",
    note: "Called parent on WhatsApp",
  }));
  await assertSucceeds(adminDb().collection("enrolments").doc("enr_2").delete());
});

test("Student enrolments validation: rejects missing parent consent, bad mobile, invalid status, ghost fields, and id field", async () => {
  const now = new Date(Date.now() - 1000);
  const base = {
    studentName: "Aarav Sharma",
    mobile: "9876543210",
    classLevel: "10",
    parentName: "Rajesh Sharma",
    parentConsent: true,
    status: "new",
    createdAt: now,
  };

  await assertFails(unauthDb().collection("enrolments").doc("bad_consent").set({
    ...base,
    parentConsent: false,
  }));
  await assertFails(unauthDb().collection("enrolments").doc("bad_parent").set({
    ...base,
    parentName: "",
  }));
  await assertFails(unauthDb().collection("enrolments").doc("bad_mobile").set({
    ...base,
    mobile: "12345",
  }));
  await assertFails(unauthDb().collection("enrolments").doc("bad_class").set({
    ...base,
    classLevel: "8",
  }));
  await assertFails(unauthDb().collection("enrolments").doc("bad_status").set({
    ...base,
    status: "enrolled",
  }));
  await assertFails(unauthDb().collection("enrolments").doc("bad_ghost").set({
    ...base,
    isAdmin: true,
  }));
  await assertFails(unauthDb().collection("enrolments").doc("bad_id").set({
    ...base,
    id: "bad_id",
  }));
  await assertFails(unauthDb().collection("enrolments").doc("bad_future").set({
    ...base,
    createdAt: new Date(Date.now() + 60000),
  }));
});

test("Default deny: unknown collections are locked down", async () => {
  await assertFails(unauthDb().collection("secret").get());
  await assertFails(adminDb().collection("secret").doc("x").set({ a: 1 }));
});
