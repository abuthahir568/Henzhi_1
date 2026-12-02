const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_farmer_123";
const BOB_UID = "bob_buyer_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validBagListingPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    farmName: "Murugan Poultry Farm",
    villageTown: "Thisaiyanvilai",
    district: "Tirunelveli",
    title: "10-Hen Siruvidai Mesh Bag Pack",
    category: "Hens Load & Bag",
    sellingMode: "BAG",
    breed: "Siruvidai",
    weightText: "18 kg / bag",
    ageText: "7 Months",
    qtyAvailable: 12,
    priceInr: 6500,
    priceUnit: "/ bag",
    birdsPerBag: 10,
    bagWeightKg: 18.0,
    bagType: "Breathable Mesh Bag",
    birdsPerLoad: 0,
    loadWeightKg: 0.0,
    loadVehicleType: "",
    transportIncluded: true,
    vaccineInfo: "RDV & Lasota Done",
    feedType: "Free-Range & Grains",
    description: "Healthy 10-bird farm packed breathable mesh bags ready for wholesale.",
    photoKeys: ["drawable:img_hen_load_bag", "drawable:img_hen_siruvidai"],
    distanceKm: 4.5,
    verifiedFarm: true,
    status: "ACTIVE",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validLoadBookingPayload(uid, listingId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    listingId,
    listingTitle: "Tata Ace Full Load - 120 Country Hens",
    farmName: "Vaigai Integrated Farm",
    sellingMode: "LOAD",
    quantity: 1,
    totalBirds: 120,
    totalWeightKg: 210.0,
    totalPriceInr: 72000,
    bookingUnit: "Load",
    pickupOrDelivery: "FARM_DELIVERY",
    status: "CONFIRMED",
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

test("Unauthenticated user cannot read or write listings, profiles, saved, or bookings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("listings").where("status", "==", "ACTIVE").get());
  await assertFails(unauthDb.collection("listings").doc("l1").set(validBagListingPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("saved").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookings").get());
});

test("Authenticated farmer can create bag/load listing, query active listings, and mark SOLD", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("listings").doc("bag_1").set(validBagListingPayload(ALICE_UID))
  );

  // Filtered active query succeeds for both Alice and Bob
  await assertSucceeds(bobDb.collection("listings").where("status", "==", "ACTIVE").get());
  await assertSucceeds(aliceDb.collection("listings").where("userId", "==", ALICE_UID).get());

  // Unfiltered query on listings fails
  await assertFails(bobDb.collection("listings").get());

  // Bob cannot update or delete Alice's listing
  await assertFails(
    bobDb.collection("listings").doc("bag_1").update({
      priceInr: 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("listings").doc("bag_1").delete());

  // Alice can mark SOLD, and further updates fail (terminal state lock)
  await assertSucceeds(
    aliceDb.collection("listings").doc("bag_1").update({
      status: "SOLD",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("listings").doc("bag_1").update({
      priceInr: 7000,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Listing validation rejects @DocumentId id field, ghost fields, future timestamps, and oversized photo lists", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(
    aliceDb.collection("listings").doc("bad_id").set(
      validBagListingPayload(ALICE_UID, { id: "bad_id" })
    )
  );

  await assertFails(
    aliceDb.collection("listings").doc("ghost").set(
      validBagListingPayload(ALICE_UID, { isAdmin: true })
    )
  );

  await assertFails(
    aliceDb.collection("listings").doc("future_ts").set(
      validBagListingPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  const tooManyPhotos = Array.from({ length: 16 }, (_, i) => `drawable:p_${i}`);
  await assertFails(
    aliceDb.collection("listings").doc("too_many").set(
      validBagListingPayload(ALICE_UID, { photoKeys: tooManyPhotos })
    )
  );
});

test("Private farmer profile, saved items, and bookings are strictly isolated per user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Profile create & owner read/update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      farmName: "Murugan Poultry Farm",
      villageTown: "Thisaiyanvilai",
      phone: "9842155670",
      preferredLang: "en",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Saved item
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved").doc("hz_bag_1").set({
      listingId: "hz_bag_1",
      savedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("saved").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saved").get());

  // Booking create, status transition to COMPLETED, then terminal lock
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("bookings").doc("bk_1").set(
      validLoadBookingPayload(BOB_UID, "hz_load_1")
    )
  );
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).collection("bookings").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("bookings").get());

  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("bookings").doc("bk_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).collection("bookings").doc("bk_1").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
