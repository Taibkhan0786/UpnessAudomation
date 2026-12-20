const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE = "alice_uid_1";
const BOB = "bob_uid_2";
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const past = (ms = 2000) => new Date(Date.now() - ms);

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

test("Unauthenticated user is denied access to all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE).collection("businesses").get());
  await assertFails(db.collection("users").doc(ALICE).collection("leads").get());
  await assertFails(
    db.collection("users").doc(ALICE).collection("businesses").doc("b1").set({
      userId: ALICE,
      name: "Hack",
      type: "salon",
      language: "Hinglish",
      createdAt: past(),
      updatedAt: past(),
    })
  );
});

test("Owner can create, update, query, and delete business; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const created = past(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("businesses").doc("biz_1").set({
      userId: ALICE,
      name: "Glow Studio",
      type: "salon",
      city: "Mumbai",
      language: "Hinglish",
      bookingEnabled: true,
      autopilotEnabled: false,
      aiContentPillars: ["Bridal looks", "Hair care"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject ghost field on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("businesses").doc("biz_2").set({
      userId: ALICE,
      name: "Ghost Biz",
      type: "salon",
      language: "Hinglish",
      id: "biz_2",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid type enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("businesses").doc("biz_3").set({
      userId: ALICE,
      name: "Bad Type",
      type: "spaceship",
      language: "English",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("businesses").doc("biz_1").update({
      city: "Pune",
      autopilotEnabled: true,
      updatedAt: past(1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("businesses").doc("biz_1").update({
      createdAt: past(500),
      updatedAt: past(500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("businesses").doc("biz_1").update({
      city: "Delhi",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE).collection("businesses").doc("biz_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE).collection("businesses").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE).collection("businesses").doc("biz_1").update({
      name: "Hijacked",
      updatedAt: past(500),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE).collection("businesses").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE).collection("businesses").doc("biz_1").delete());
});

test("Leads, appointments, orders, prescriptions, notes, content, research, audience, autopilotRuns CRUD & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const ts = past(5000);
  const root = aliceDb.collection("users").doc(ALICE);

  // Lead
  await assertSucceeds(root.collection("leads").doc("l1").set({
    userId: ALICE, businessId: "biz_1", name: "Priya", phone: "9876543210",
    source: "Instagram", status: "new", aiScore: 84, aiReason: "High intent",
    aiFollowup: "Namaste Priya!", createdAt: ts, updatedAt: ts,
  }));
  await assertSucceeds(root.collection("leads").where("businessId", "==", "biz_1").get());
  await assertSucceeds(root.collection("leads").doc("l1").update({ status: "contacted", updatedAt: past(500) }));
  await assertFails(root.collection("leads").doc("l1").update({ businessId: "biz_2", updatedAt: past(500) }));
  await assertFails(bobDb.collection("users").doc(ALICE).collection("leads").doc("l1").get());

  // Appointment
  await assertSucceeds(root.collection("appointments").doc("a1").set({
    userId: ALICE, businessId: "biz_1", customerName: "Ananya", customerPhone: "9876543210",
    service: "Hair Spa", dateLabel: "2026-12-20", slotTime: "10:00",
    status: "booked", source: "app", createdAt: ts, updatedAt: ts,
  }));
  await assertSucceeds(root.collection("appointments").where("businessId", "==", "biz_1").get());

  // Order
  await assertSucceeds(root.collection("orders").doc("o1").set({
    userId: ALICE, businessId: "biz_1", customerName: "Rohan", items: "Facial combo",
    amount: 1499.5, status: "pending", paymentStatus: "unpaid", createdAt: ts, updatedAt: ts,
  }));
  await assertFails(root.collection("orders").doc("o2").set({
    userId: ALICE, businessId: "biz_1", customerName: "Neg", items: "Bad",
    amount: -10, status: "pending", paymentStatus: "unpaid", createdAt: ts, updatedAt: ts,
  }));

  // Prescription
  await assertSucceeds(root.collection("prescriptions").doc("p1").set({
    userId: ALICE, businessId: "biz_1", patientName: "Amit", age: 34,
    gender: "Male", diagnosis: "Viral fever", medicinesText: "Paracetamol 500mg",
    createdAt: ts, updatedAt: ts,
  }));

  // Note
  await assertSucceeds(root.collection("notes").doc("n1").set({
    userId: ALICE, businessId: "biz_1", body: "Prefers morning slots", pinned: true,
    createdAt: ts, updatedAt: ts,
  }));

  // Content
  await assertSucceeds(root.collection("content").doc("c1").set({
    userId: ALICE, businessId: "biz_1", title: "Bridal glow reel", platform: "Instagram Reels",
    durationSec: 30, hook: "Stop scrolling!", cta: "Book now", status: "draft",
    hashtags: ["#bridal"], scenesText: ["Visual | VO | Caption"], createdAt: ts, updatedAt: ts,
  }));

  // Research
  await assertSucceeds(root.collection("research").doc("r1").set({
    userId: ALICE, businessId: "biz_1", topic: "Festive offers",
    trendsText: ["Short reels"], ideasText: ["Before/after"], keywords: ["salon near me"],
    createdAt: ts, updatedAt: ts,
  }));

  // Audience
  await assertSucceeds(root.collection("audience").doc("au1").set({
    userId: ALICE, businessId: "biz_1", platform: "instagram", followers: 1250,
    createdAt: ts, updatedAt: ts,
  }));

  // AutopilotRun
  await assertSucceeds(root.collection("autopilotRuns").doc("run1").set({
    userId: ALICE, businessId: "biz_1", status: "completed",
    stepsText: ["Research updated", "Reel script created"], summary: "All steps done.",
    createdAt: ts, updatedAt: ts,
  }));
});
