const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_kera_123";
const BOB_UID = "bob_kera_456";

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

test("Unauthenticated user: cannot read or write any user profile, address, favourite, or booking", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bookings").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauth User",
      email: "unauth@example.com",
      defaultLocality: "Kochi",
      defaultDistrict: "Ernakulam",
      accessibilityMode: false,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated owner: valid UserProfile create, partial update, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Valid create (no @DocumentId id field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anjali Nair",
      email: "anjali@example.com",
      phone: "+919847000001",
      defaultLocality: "Edappally",
      defaultDistrict: "Ernakulam",
      accessibilityMode: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accessibilityMode: true,
      defaultLocality: "Kakkanad",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Saved addresses & favourites: owner CRUD works on empty/populated subcollections; cross-user fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Empty list query succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favourites").get()
  );

  // Add address
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("addresses")
      .doc("addr_home")
      .set({
        userId: ALICE_UID,
        label: "Home",
        addressLine: "14 Backwater Lane, Fort Kochi",
        locality: "Fort Kochi",
        district: "Ernakulam",
        pinCode: "682001",
        latitude: 9.9658,
        longitude: 76.2421,
        createdAt: now,
        updatedAt: now,
      })
  );

  // Add favourite
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("favourites")
      .doc("fav_w1")
      .set({
        userId: ALICE_UID,
        workerId: "worker_ekm_01",
        workerName: "Rajesh Menon",
        category: "Electricians",
        locality: "Edappally",
        createdAt: now,
      })
  );

  // Cross-user list denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("addresses").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("favourites").get()
  );
});

test("CloudBookings: lifecycle transitions, terminal state locking, and review submission", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 20000);

  const bookingRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("bookings")
    .doc("bk_001");

  await assertSucceeds(
    bookingRef.set({
      userId: ALICE_UID,
      bookingRef: "KL-2026-4812",
      verificationCode: "4812",
      serviceName: "AC Servicing",
      categoryName: "Appliance Services",
      workerId: "worker_ekm_04",
      workerName: "Suresh Babu",
      problemDescription: "Split AC cooling reduced in bedroom.",
      locality: "Kakkanad, Ernakulam",
      preferredDate: "2026-11-26",
      preferredTime: "10:00 AM",
      budgetInr: 600,
      estimatedTotalInr: 499,
      status: "REQUEST_SUBMITTED",
      urgentRequest: false,
      simulationMode: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Advance status to COMPLETED
  await assertSucceeds(
    bookingRef.update({
      status: "COMPLETED",
      estimatedTotalInr: 499,
      updatedAt: new Date(Date.now() - 5000),
    })
  );

  // Terminal state lock: cannot change status after COMPLETED
  await assertFails(
    bookingRef.update({
      status: "REQUEST_SUBMITTED",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Customer review after COMPLETED is allowed
  await assertSucceeds(
    bookingRef.update({
      customerReview: "Punctual and neat demo simulation service.",
      customerRating: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bookings")
      .doc("bk_future")
      .set({
        userId: ALICE_UID,
        bookingRef: "KL-2026-9999",
        verificationCode: "9999",
        serviceName: "Plumber",
        categoryName: "Home Services",
        workerId: "w_1",
        workerName: "Demo Worker",
        problemDescription: "Tap leak",
        locality: "Kochi",
        preferredDate: "2026-11-26",
        preferredTime: "11:00 AM",
        budgetInr: 250,
        estimatedTotalInr: 199,
        status: "REQUEST_SUBMITTED",
        urgentRequest: false,
        simulationMode: true,
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );

  // Cross-user booking read rejected
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bookings")
      .doc("bk_001")
      .get()
  );
});
