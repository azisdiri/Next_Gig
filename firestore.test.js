const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");
const fs = require("fs");

let testEnv;
const PROJECT_ID = "nextgig-test";

async function clearFirestore() {
  const response = await fetch(
    `http://${process.env.FIRESTORE_EMULATOR_HOST || "localhost:8080"}/emulator/v1/projects/${PROJECT_ID}/databases/(default)/documents`,
    { method: 'DELETE' }
  );

  const body = await response.text();

  if (!response.ok) {
    throw new Error(`Failed to clear Firestore: ${body}`);
  }
}

beforeAll(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: fs.readFileSync("firestore.rules", "utf8"),
      host: "localhost",
      port: 8080,
    },
  });
});

afterAll(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await clearFirestore();
  }
});

describe("Next Gig Firestore Security Rules Comprehensive Test Suite", () => {

  const publicContext = () => testEnv.unauthenticatedContext();
  const userContext = (uid, claims = {}) => testEnv.authenticatedContext(uid, claims);
  const adminContext = () => testEnv.authenticatedContext("admin_user", { admin: true });

  async function seedUser(uid, role) {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("users").doc(uid).set({
        uid: uid,
        email: uid + "@test.com",
        role: role
      });
    });
  }

  // --- 1. USER & ADMIN SECURITY TESTS ---

  test("Users cannot create a user document with role admin", async () => {
    const db = userContext("attacker_user").firestore();
    await assertFails(
      db.collection("users").doc("attacker_user").set({
        uid: "attacker_user",
        email: "attacker@test.com",
        role: "admin"
      })
    );
  });

  test("Users can create their own document with valid non-admin role", async () => {
    const db = userContext("new_user").firestore();
    await assertSucceeds(
      db.collection("users").doc("new_user").set({
        uid: "new_user",
        email: "new@test.com",
        displayName: "Valid Name",
        role: "musician"
      })
    );
  });

  test("Creating a user with an empty displayName or email fails", async () => {
    const db1 = userContext("user_empty_name").firestore();
    await assertFails(
      db1.collection("users").doc("user_empty_name").set({
        uid: "user_empty_name",
        email: "test@test.com",
        displayName: "",
        role: "public"
      })
    );

    const db2 = userContext("user_empty_email").firestore();
    await assertFails(
      db2.collection("users").doc("user_empty_email").set({
        uid: "user_empty_email",
        email: "",
        displayName: "Valid Name",
        role: "public"
      })
    );
  });

  test("Users cannot change their own role or UID", async () => {
    await seedUser("user_1", "public");
    const db = userContext("user_1").firestore();

    await assertFails(
      db.collection("users").doc("user_1").update({ role: "admin" })
    );
    await assertFails(
      db.collection("users").doc("user_1").update({ uid: "other_uid" })
    );
  });

  test("Users can update permitted profile fields (displayName, email)", async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("users").doc("user_editable").set({
        uid: "user_editable",
        email: "old@test.com",
        displayName: "Old Name",
        role: "public",
        createdAt: new Date()
      });
    });

    const db = userContext("user_editable").firestore();
    await assertSucceeds(
      db.collection("users").doc("user_editable").update({
        displayName: "New Name",
        email: "new@test.com"
      })
    );
  });

  test("Updating displayName or email to empty string or null fails", async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("users").doc("user_null_empty").set({
        uid: "user_null_empty",
        email: "valid@test.com",
        displayName: "Valid Name",
        role: "public",
        createdAt: new Date()
      });
    });

    const db = userContext("user_null_empty").firestore();
    await assertFails(
      db.collection("users").doc("user_null_empty").update({ displayName: "" })
    );
    await assertFails(
      db.collection("users").doc("user_null_empty").update({ displayName: null })
    );
    await assertFails(
      db.collection("users").doc("user_null_empty").update({ email: "" })
    );
    await assertFails(
      db.collection("users").doc("user_null_empty").update({ email: null })
    );
  });

  test("Users cannot modify createdAt or add arbitrary fields", async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("users").doc("user_protected").set({
        uid: "user_protected",
        email: "user@test.com",
        displayName: "Name",
        role: "public",
        createdAt: new Date()
      });
    });

    const db = userContext("user_protected").firestore();
    await assertFails(
      db.collection("users").doc("user_protected").update({
        createdAt: new Date()
      })
    );
    await assertFails(
      db.collection("users").doc("user_protected").update({
        isAdmin: true
      })
    );
  });

  test("Non-admin users cannot delete profiles or events, admins can", async () => {
    await seedUser("musician_1", "musician");
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_1").set({
        name: "Artist", ownerUid: "musician_1", verificationStatus: "verified"
      });
    });

    const ownerDb = userContext("musician_1").firestore();
    await assertFails(ownerDb.collection("artists").doc("art_1").delete());

    const adminDb = adminContext().firestore();
    await assertSucceeds(adminDb.collection("artists").doc("art_1").delete());
  });


  // --- 2. ARTIST & VENUE PROFILE SECURITY TESTS ---

  test("Public direct reads of verified profiles succeed, pending/rejected fail", async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_verified").set({
        name: "Verified", ownerUid: "m1", verificationStatus: "verified"
      });
      await db.collection("artists").doc("art_pending").set({
        name: "Pending", ownerUid: "m1", verificationStatus: "pending"
      });
      await db.collection("venues").doc("venue_rejected").set({
        name: "Rejected", ownerUid: "v1", verificationStatus: "rejected"
      });
    });

    const db = publicContext().firestore();
    await assertSucceeds(db.collection("artists").doc("art_verified").get());
    await assertFails(db.collection("artists").doc("art_pending").get());
    await assertFails(db.collection("venues").doc("venue_rejected").get());
  });

  test("Public collection queries filtered by verificationStatus vs unfiltered", async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_1").set({
        name: "V", ownerUid: "m1", verificationStatus: "verified"
      });
      await db.collection("artists").doc("art_2").set({
        name: "P", ownerUid: "m1", verificationStatus: "pending"
      });
    });

    const db = publicContext().firestore();
    await assertSucceeds(
      db.collection("artists").where("verificationStatus", "==", "verified").get()
    );
    await assertFails(db.collection("artists").get());
  });

  test("Owners can read their own pending/rejected profiles, others cannot", async () => {
    await seedUser("musician_1", "musician");
    await seedUser("musician_2", "musician");
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_pending").set({
        name: "Pending", ownerUid: "musician_1", verificationStatus: "pending"
      });
    });

    const ownerDb = userContext("musician_1").firestore();
    await assertSucceeds(ownerDb.collection("artists").doc("art_pending").get());

    const otherDb = userContext("musician_2").firestore();
    await assertFails(otherDb.collection("artists").doc("art_pending").get());
  });

  test("Owners cannot change verificationStatus, admins can", async () => {
    await seedUser("musician_1", "musician");
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_1").set({
        name: "Artist", ownerUid: "musician_1", verificationStatus: "pending"
      });
    });

    const ownerDb = userContext("musician_1").firestore();
    await assertFails(
      ownerDb.collection("artists").doc("art_1").update({ verificationStatus: "verified" })
    );

    const adminDb = adminContext().firestore();
    await assertSucceeds(
      adminDb.collection("artists").doc("art_1").update({ verificationStatus: "verified" })
    );
  });

  // Venue owner access tests
  test("Venue owner can read their own pending and rejected venues, others cannot", async () => {
    await seedUser("venue_owner_1", "venue_owner");
    await seedUser("venue_owner_2", "venue_owner");
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("venues").doc("venue_pending").set({
        name: "Pending Venue", ownerUid: "venue_owner_1", verificationStatus: "pending"
      });
      await db.collection("venues").doc("venue_rejected").set({
        name: "Rejected Venue", ownerUid: "venue_owner_1", verificationStatus: "rejected"
      });
    });

    const ownerDb = userContext("venue_owner_1").firestore();
    await assertSucceeds(ownerDb.collection("venues").doc("venue_pending").get());
    await assertSucceeds(ownerDb.collection("venues").doc("venue_rejected").get());

    const otherDb = userContext("venue_owner_2").firestore();
    await assertFails(otherDb.collection("venues").doc("venue_pending").get());

    const publicDb = publicContext().firestore();
    await assertFails(publicDb.collection("venues").doc("venue_pending").get());
  });

  // Venue verification tests
  test("Venue owners cannot change verificationStatus, admins can", async () => {
    await seedUser("venue_owner_1", "venue_owner");
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("venues").doc("venue_1").set({
        name: "Venue", ownerUid: "venue_owner_1", verificationStatus: "pending"
      });
    });

    const ownerDb = userContext("venue_owner_1").firestore();
    await assertFails(
      ownerDb.collection("venues").doc("venue_1").update({ verificationStatus: "verified" })
    );

    const adminDb = adminContext().firestore();
    await assertSucceeds(
      adminDb.collection("venues").doc("venue_1").update({ verificationStatus: "verified" })
    );
  });


  // --- 3. EVENT CREATION & EDITING SECURITY TESTS ---

  test("Creating unpublished draft with verified artist and venue succeeds", async () => {
    await seedUser("musician_1", "musician");
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_1").set({
        name: "Art", ownerUid: "musician_1", verificationStatus: "verified"
      });
      await db.collection("venues").doc("venue_1").set({
        name: "Ven", ownerUid: "venue_1", verificationStatus: "verified"
      });
    });

    const db = userContext("musician_1").firestore();
    await assertSucceeds(
      db.collection("events").add({
        title: "Draft Event",
        artistId: "art_1",
        venueId: "venue_1",
        genres: ["Jazz"],
        startTime: new Date(),
        priceTnd: 15,
        capacity: 100,
        bookedCount: 0,
        published: false,
        creatorUid: "musician_1"
      })
    );
  });

  test("Creating unpublished draft with unverified artist fails", async () => {
    await seedUser("musician_1", "musician");
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_unver").set({
        name: "Art", ownerUid: "musician_1", verificationStatus: "pending"
      });
      await db.collection("venues").doc("venue_1").set({
        name: "Ven", ownerUid: "venue_1", verificationStatus: "verified"
      });
    });

    const db = userContext("musician_1").firestore();
    await assertFails(
      db.collection("events").add({
        title: "Draft Event",
        artistId: "art_unver",
        venueId: "venue_1",
        genres: ["Jazz"],
        startTime: new Date(),
        priceTnd: 15,
        capacity: 100,
        bookedCount: 0,
        published: false,
        creatorUid: "musician_1"
      })
    );
  });

  test("Creating unpublished draft with unverified venue fails", async () => {
    await seedUser("musician_1", "musician");
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_1").set({
        name: "Art", ownerUid: "musician_1", verificationStatus: "verified"
      });
      await db.collection("venues").doc("venue_unver").set({
        name: "Ven", ownerUid: "venue_1", verificationStatus: "pending"
      });
    });

    const db = userContext("musician_1").firestore();
    await assertFails(
      db.collection("events").add({
        title: "Draft Event",
        artistId: "art_1",
        venueId: "venue_unver",
        genres: ["Jazz"],
        startTime: new Date(),
        priceTnd: 15,
        capacity: 100,
        bookedCount: 0,
        published: false,
        creatorUid: "musician_1"
      })
    );
  });

  test("Publishing event with artist verified but venue pending is denied; succeeds when both verified", async () => {
    await seedUser("musician_1", "musician");
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_1").set({
        name: "Art", ownerUid: "musician_1", verificationStatus: "verified"
      });
      await db.collection("venues").doc("venue_pending").set({
        name: "Ven", ownerUid: "venue_1", verificationStatus: "pending"
      });
      await db.collection("venues").doc("venue_verified").set({
        name: "Ven2", ownerUid: "venue_1", verificationStatus: "verified"
      });
    });

    const db = userContext("musician_1").firestore();
    await assertFails(
      db.collection("events").add({
        title: "Published Event",
        artistId: "art_1",
        venueId: "venue_pending",
        genres: ["Jazz"],
        startTime: new Date(),
        priceTnd: 15,
        capacity: 100,
        bookedCount: 0,
        published: true,
        creatorUid: "musician_1"
      })
    );

    await assertSucceeds(
      db.collection("events").add({
        title: "Published Event",
        artistId: "art_1",
        venueId: "venue_verified",
        genres: ["Jazz"],
        startTime: new Date(),
        priceTnd: 15,
        capacity: 100,
        bookedCount: 0,
        published: true,
        creatorUid: "musician_1"
      })
    );
  });

  test("Creator cannot delete own event, but admin can", async () => {
    await seedUser("musician_1", "musician");
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_1").set({
        name: "Art", ownerUid: "musician_1", verificationStatus: "verified"
      });
      await db.collection("venues").doc("venue_1").set({
        name: "Ven", ownerUid: "venue_1", verificationStatus: "verified"
      });
      await db.collection("events").doc("evt_1").set({
        title: "Event", artistId: "art_1", venueId: "venue_1", genres: ["Jazz"],
        startTime: new Date(), priceTnd: 10, capacity: 50, bookedCount: 0, published: false, creatorUid: "musician_1"
      });
    });

    const ownerDb = userContext("musician_1").firestore();
    await assertFails(ownerDb.collection("events").doc("evt_1").delete());

    const adminDb = adminContext().firestore();
    await assertSucceeds(adminDb.collection("events").doc("evt_1").delete());
  });

  test("Verification revocation allows editing draft but denies publishing", async () => {
    await seedUser("musician_1", "musician");
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_1").set({
        name: "Art", ownerUid: "musician_1", verificationStatus: "verified"
      });
      await db.collection("venues").doc("venue_1").set({
        name: "Ven", ownerUid: "venue_1", verificationStatus: "verified"
      });
      await db.collection("events").doc("evt_draft").set({
        title: "Draft", artistId: "art_1", venueId: "venue_1", genres: ["Jazz"],
        startTime: new Date(), priceTnd: 10, capacity: 50, bookedCount: 0, published: false, creatorUid: "musician_1"
      });

      await db.collection("artists").doc("art_1").update({
        verificationStatus: "pending"
      });
    });

    const db = userContext("musician_1").firestore();
    await assertSucceeds(
      db.collection("events").doc("evt_draft").update({ title: "Updated Draft Title" })
    );
    await assertFails(
      db.collection("events").doc("evt_draft").update({ published: true })
    );

    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_1").update({ verificationStatus: "verified" });
      await db.collection("venues").doc("venue_1").update({ verificationStatus: "pending" });
    });

    await assertSucceeds(
      db.collection("events").doc("evt_draft").update({ title: "Another Update" })
    );
    await assertFails(
      db.collection("events").doc("evt_draft").update({ published: true })
    );
  });

  test("Authenticated admin can perform administrative event update", async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_1").set({
        name: "Art", ownerUid: "musician_1", verificationStatus: "verified"
      });
      await db.collection("venues").doc("venue_1").set({
        name: "Ven", ownerUid: "venue_1", verificationStatus: "verified"
      });
      await db.collection("events").doc("evt_1").set({
        title: "Event", artistId: "art_1", venueId: "venue_1", genres: ["Jazz"],
        startTime: new Date(), priceTnd: 10, capacity: 50, bookedCount: 0, published: false, creatorUid: "musician_1"
      });
    });

    const adminDb = adminContext().firestore();
    await assertSucceeds(
      adminDb.collection("events").doc("evt_1").update({ title: "Admin Updated Title" })
    );
  });

  test("Editing an existing unpublished draft after its artist becomes unverified", async () => {
    await seedUser("musician_1", "musician");
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_1").set({
        name: "Art", ownerUid: "musician_1", verificationStatus: "pending"
      });
      await db.collection("venues").doc("venue_1").set({
        name: "Ven", ownerUid: "venue_1", verificationStatus: "verified"
      });
      await db.collection("events").doc("evt_draft").set({
        title: "Draft",
        artistId: "art_1",
        venueId: "venue_1",
        genres: ["Jazz"],
        startTime: new Date(),
        priceTnd: 10,
        capacity: 50,
        bookedCount: 0,
        published: false,
        creatorUid: "musician_1"
      });
    });

    const db = userContext("musician_1").firestore();
    await assertSucceeds(
      db.collection("events").doc("evt_draft").update({
        title: "Updated Draft Title"
      })
    );

    await assertFails(
      db.collection("events").doc("evt_draft").update({
        published: true
      })
    );
  });

  test("Attempting to change creatorUid, artistId or venueId during update fails", async () => {
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("artists").doc("art_1").set({
        name: "Art", ownerUid: "musician_1", verificationStatus: "verified"
      });
      await db.collection("venues").doc("venue_1").set({
        name: "Ven", ownerUid: "venue_1", verificationStatus: "verified"
      });
      await db.collection("events").doc("evt_1").set({
        title: "Event",
        artistId: "art_1",
        venueId: "venue_1",
        genres: ["Jazz"],
        startTime: new Date(),
        priceTnd: 10,
        capacity: 50,
        bookedCount: 0,
        published: false,
        creatorUid: "musician_1"
      });
    });

    const db = userContext("musician_1").firestore();
    await assertFails(
      db.collection("events").doc("evt_1").update({ creatorUid: "other_user" })
    );
    await assertFails(
      db.collection("events").doc("evt_1").update({ artistId: "other_artist" })
    );
    await assertFails(
      db.collection("events").doc("evt_1").update({ venueId: "other_venue" })
    );
  });

});
