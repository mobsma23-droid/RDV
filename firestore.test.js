const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_alice";
const CUSTOMER_UID = "customer_bob";
const OTHER_UID = "other_charlie";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validBusinessPayload(ownerId = OWNER_UID, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    ownerId,
    bookingCode: "LAGOON01",
    name: "Salon Lagoon",
    businessType: "salon",
    whatsappNumber: "57000000",
    openHour: 9,
    closeHour: 18,
    closedSun: true,
    published: true,
    services: [
      { id: "s1", name: "Women's cut", durationMin: 45, price: 600 },
    ],
    staff: [{ id: "p1", name: "Priya" }],
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validBookingPayload(customerId = CUSTOMER_UID, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    businessId: "biz_lagoon",
    businessName: "Salon Lagoon",
    businessOwnerId: OWNER_UID,
    customerId,
    serviceId: "s1",
    serviceName: "Women's cut",
    servicePrice: 600,
    staffId: "p1",
    staffName: "Priya",
    date: "2026-12-10",
    time: "10:00",
    durationMin: 45,
    customerName: "Bob",
    customerPhone: "57123456",
    status: "booked",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validBusySlotPayload(customerId = CUSTOMER_UID, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    businessId: "biz_lagoon",
    businessOwnerId: OWNER_UID,
    customerId,
    staffId: "p1",
    date: "2026-12-10",
    time: "10:00",
    durationMin: 45,
    status: "booked",
    active: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("businesses").where("published", "==", true).get());
  await assertFails(unauthDb.collection("businesses").doc("biz_lagoon").set(validBusinessPayload()));
  await assertFails(unauthDb.collection("bookings").where("customerId", "==", CUSTOMER_UID).get());
  await assertFails(unauthDb.collection("bookings").doc("bk_1").set(validBookingPayload()));
});

test("Owner can create, update, and manage private PIN config; non-owner cannot mutate or read PIN", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const customerDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();

  await assertSucceeds(
    ownerDb.collection("businesses").doc("biz_lagoon").set(validBusinessPayload())
  );

  // Owner updates business settings and services
  await assertSucceeds(
    ownerDb.collection("businesses").doc("biz_lagoon").update({
      name: "Salon Lagoon Studio",
      depositNote: "Juice optional",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow update with extra ghost key must fail
  await assertFails(
    ownerDb.collection("businesses").doc("biz_lagoon").update({
      name: "Hijacked",
      isVerified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Non-owner cannot update business
  await assertFails(
    customerDb.collection("businesses").doc("biz_lagoon").update({
      name: "Bob Salon",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner can store private PIN; customer cannot read or write it
  await assertSucceeds(
    ownerDb.collection("businesses").doc("biz_lagoon").collection("private").doc("pin_config").set({
      ownerId: OWNER_UID,
      pin: "1234",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    customerDb.collection("businesses").doc("biz_lagoon").collection("private").doc("pin_config").get()
  );
  await assertFails(
    customerDb.collection("businesses").doc("biz_lagoon").collection("private").doc("pin_config").set({
      ownerId: CUSTOMER_UID,
      pin: "0000",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Customer can discover published businesses, view active busy slots, and place atomic booking", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const customerDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  await assertSucceeds(
    ownerDb.collection("businesses").doc("biz_lagoon").set(validBusinessPayload())
  );

  // Published query & bookingCode query succeed; unfiltered query fails if unpublished docs could exist
  await assertSucceeds(
    customerDb.collection("businesses").where("published", "==", true).get()
  );
  await assertSucceeds(
    customerDb.collection("businesses").where("bookingCode", "==", "LAGOON01").where("published", "==", true).get()
  );
  await assertFails(customerDb.collection("businesses").get());

  // Standalone busy_slot without paired booking must fail (existsAfter guard)
  await assertFails(
    customerDb.collection("businesses").doc("biz_lagoon").collection("busy_slots").doc("bk_1").set(
      validBusySlotPayload()
    )
  );

  // Atomic batch write creating booking + busy_slot succeeds
  const batch = customerDb.batch();
  batch.set(customerDb.collection("bookings").doc("bk_1"), validBookingPayload());
  batch.set(
    customerDb.collection("businesses").doc("biz_lagoon").collection("busy_slots").doc("bk_1"),
    validBusySlotPayload()
  );
  await assertSucceeds(batch.commit());

  // Other customer can query active busy_slots (no PII), but CANNOT read booking PII
  await assertSucceeds(
    otherDb.collection("businesses").doc("biz_lagoon").collection("busy_slots").where("active", "==", true).get()
  );
  await assertFails(otherDb.collection("bookings").doc("bk_1").get());
  await assertFails(otherDb.collection("bookings").get());

  // Customer can query own bookings
  await assertSucceeds(
    customerDb.collection("bookings").where("customerId", "==", CUSTOMER_UID).get()
  );
  // Owner can query business bookings
  await assertSucceeds(
    ownerDb.collection("bookings").where("businessOwnerId", "==", OWNER_UID).get()
  );
});

test("Status transitions: customer can only cancel booked; owner can mark done/noshow/reopen", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const customerDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();

  await assertSucceeds(
    ownerDb.collection("businesses").doc("biz_lagoon").set(validBusinessPayload())
  );

  const batch = customerDb.batch();
  batch.set(customerDb.collection("bookings").doc("bk_1"), validBookingPayload());
  batch.set(
    customerDb.collection("businesses").doc("biz_lagoon").collection("busy_slots").doc("bk_1"),
    validBusySlotPayload()
  );
  await assertSucceeds(batch.commit());

  // Customer cannot mark booking done
  await assertFails(
    customerDb.collection("bookings").doc("bk_1").update({
      status: "done",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Customer can cancel own booked appointment atomically
  const cancelBatch = customerDb.batch();
  cancelBatch.update(customerDb.collection("bookings").doc("bk_1"), {
    status: "cancelled",
    updatedAt: new Date(Date.now() - 400),
  });
  cancelBatch.update(
    customerDb.collection("businesses").doc("biz_lagoon").collection("busy_slots").doc("bk_1"),
    {
      status: "cancelled",
      active: false,
      updatedAt: new Date(Date.now() - 400),
    }
  );
  await assertSucceeds(cancelBatch.commit());

  // Owner can reopen or mark done
  const reopenBatch = ownerDb.batch();
  reopenBatch.update(ownerDb.collection("bookings").doc("bk_1"), {
    status: "booked",
    updatedAt: new Date(Date.now() - 300),
  });
  reopenBatch.update(
    ownerDb.collection("businesses").doc("biz_lagoon").collection("busy_slots").doc("bk_1"),
    {
      status: "booked",
      active: true,
      updatedAt: new Date(Date.now() - 300),
    }
  );
  await assertSucceeds(reopenBatch.commit());
});

test("Rejects future timestamps, spoofed ownerId, or extra @DocumentId id field", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const customerDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();

  await assertSucceeds(
    ownerDb.collection("businesses").doc("biz_lagoon").set(validBusinessPayload())
  );

  // Future timestamp rejected
  await assertFails(
    ownerDb.collection("businesses").doc("biz_bad_ts").set(
      validBusinessPayload(OWNER_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Spoofed ownerId rejected
  await assertFails(
    customerDb.collection("businesses").doc("biz_spoof").set(validBusinessPayload(OWNER_UID))
  );

  // Extra id field rejected
  await assertFails(
    ownerDb.collection("businesses").doc("biz_extra_id").set(
      validBusinessPayload(OWNER_UID, { id: "biz_extra_id" })
    )
  );
});

test("Multi-admin isolation: each admin only accesses their own private workspace and bookings", async () => {
  const adminADb = testEnv.authenticatedContext("admin_a").firestore();
  const adminBDb = testEnv.authenticatedContext("admin_b").firestore();
  const customerDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();

  // Admin A creates an unpublished private business and sets its PIN
  await assertSucceeds(
    adminADb.collection("businesses").doc("biz_a").set(
      validBusinessPayload("admin_a", { bookingCode: "ADMINA01", published: false })
    )
  );
  await assertSucceeds(
    adminADb.collection("businesses").doc("biz_a").collection("private").doc("pin_config").set({
      ownerId: "admin_a",
      pin: "1111",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin B creates their own published business and sets its PIN
  await assertSucceeds(
    adminBDb.collection("businesses").doc("biz_b").set(
      validBusinessPayload("admin_b", { bookingCode: "ADMINB01", published: true })
    )
  );
  await assertSucceeds(
    adminBDb.collection("businesses").doc("biz_b").collection("private").doc("pin_config").set({
      ownerId: "admin_b",
      pin: "2222",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin A can query own businesses (including unpublished)
  await assertSucceeds(
    adminADb.collection("businesses").where("ownerId", "==", "admin_a").get()
  );
  // Admin B CANNOT read, list, update, or delete Admin A's private business or PIN
  await assertFails(adminBDb.collection("businesses").doc("biz_a").get());
  await assertFails(
    adminBDb.collection("businesses").where("ownerId", "==", "admin_a").get()
  );
  await assertFails(
    adminBDb.collection("businesses").doc("biz_a").collection("private").doc("pin_config").get()
  );
  await assertFails(
    adminBDb.collection("businesses").doc("biz_a").delete()
  );
  await assertFails(
    adminBDb.collection("businesses").doc("biz_b").update({
      ownerId: "admin_a",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Customer books with Admin B; Admin A CANNOT read or query Admin B's bookings
  const batch = customerDb.batch();
  batch.set(
    customerDb.collection("bookings").doc("bk_admin_b"),
    validBookingPayload(CUSTOMER_UID, { businessId: "biz_b", businessOwnerId: "admin_b" })
  );
  batch.set(
    customerDb.collection("businesses").doc("biz_b").collection("busy_slots").doc("bk_admin_b"),
    validBusySlotPayload(CUSTOMER_UID, { businessId: "biz_b", businessOwnerId: "admin_b" })
  );
  await assertSucceeds(batch.commit());

  await assertSucceeds(
    adminBDb.collection("bookings").where("businessOwnerId", "==", "admin_b").get()
  );
  await assertFails(adminADb.collection("bookings").doc("bk_admin_b").get());
  await assertFails(
    adminADb.collection("bookings").where("businessOwnerId", "==", "admin_b").get()
  );
});

test("Automated WhatsApp settings and booking delivery status updates follow strict role rules", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const customerDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  await assertSucceeds(
    ownerDb.collection("businesses").doc("biz_wa").set(
      validBusinessPayload(OWNER_UID, {
        bookingCode: "WHATS01",
        autoConfirmWhatsApp: true,
        autoReminderWhatsApp: true,
        reminderLeadHours: 24,
        whatsappTemplateConfirm: "booking_confirmation",
        whatsappTemplateReminder: "appointment_reminder",
        whatsappLanguageCode: "en_US",
      })
    )
  );

  // Invalid reminder lead hours (>72) rejected
  await assertFails(
    ownerDb.collection("businesses").doc("biz_wa").update({
      reminderLeadHours: 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const batch = customerDb.batch();
  batch.set(
    customerDb.collection("bookings").doc("bk_wa"),
    validBookingPayload(CUSTOMER_UID, {
      businessId: "biz_wa",
      confirmationStatus: "pending",
      reminderStatus: "pending",
    })
  );
  batch.set(
    customerDb.collection("businesses").doc("biz_wa").collection("busy_slots").doc("bk_wa"),
    validBusySlotPayload(CUSTOMER_UID, { businessId: "biz_wa" })
  );
  await assertSucceeds(batch.commit());

  // Customer can record automated confirmation delivery status without changing appointment status
  await assertSucceeds(
    customerDb.collection("bookings").doc("bk_wa").update({
      confirmationStatus: "sent",
      confirmationSentAt: new Date(Date.now() - 400),
      lastWhatsAppError: "",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Customer cannot set invalid delivery status or mutate someone else's booking
  await assertFails(
    customerDb.collection("bookings").doc("bk_wa").update({
      confirmationStatus: "hacked_status",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    otherDb.collection("bookings").doc("bk_wa").update({
      reminderStatus: "sent",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Owner can mark reminder as scheduled and sent
  await assertSucceeds(
    ownerDb.collection("bookings").doc("bk_wa").update({
      reminderStatus: "scheduled",
      reminderScheduledFor: Date.now() + 86400000,
      updatedAt: new Date(Date.now() - 250),
    })
  );
  await assertSucceeds(
    ownerDb.collection("bookings").doc("bk_wa").update({
      reminderStatus: "sent",
      reminderSentAt: new Date(Date.now() - 200),
      reminderScheduledFor: 0,
      lastWhatsAppError: "",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});


