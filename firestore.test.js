const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_quantumania";
const BOB_UID = "bob_quantumania";
const BOSS_UID = "boss_masif";
const BOSS_EMAIL = "makhulk898@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProfile(uid, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    displayName: "Creator User",
    email: "creator@example.com",
    photoUrl: "https://example.com/avatar.png",
    projectCount: 0,
    preferredPlatform: "CROSS_PLATFORM",
    createdAt: ts,
    lastSeenAt: ts,
    ...overrides,
  };
}

function validProjectPayload(uid, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    name: "Quantum Hopper 3D",
    description: "Floating isometric arena",
    projectType: "GAME",
    dimension: "D3",
    targetPlatform: "LINUX",
    accentColorHex: "#00E5FF",
    gravity: 9.8,
    bgColorHex: "#0B0F1A",
    nodes: [
      {
        nodeId: "node_player",
        label: "Player Cube",
        shape: "CUBE",
        role: "PLAYER",
        colorHex: "#00E5FF",
        x: 0.0,
        y: 1.5,
        z: 0.0,
        rotX: 0.0,
        rotY: 0.0,
        rotZ: 0.0,
        scaleX: 1.0,
        scaleY: 1.0,
        scaleZ: 1.0,
        visible: true,
        spinSpeed: 0.0,
      },
    ],
    widgets: [],
    rules: [],
    createdAt: ts,
    updatedAt: ts,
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

test("User profiles: owner can create/read/update own profile; non-boss cannot list all users", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, { email: "alice@example.com" }))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      projectCount: 3,
      preferredPlatform: "WINDOWS",
      lastSeenAt: new Date(Date.now() - 1000),
    })
  );

  // Regular user cannot list all users or read Bob's profile
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
});

test("Spoofed unverified Boss email is rejected", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID));
  });

  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: BOSS_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(spoofDb.collection("users").get());
  await assertFails(spoofDb.collection("users").doc(ALICE_UID).get());
  await assertFails(spoofDb.collection("users").doc(ALICE_UID).collection("projects").get());
});

test("Verified Boss (M Asif) can list all users and inspect user projects", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, { displayName: "Alice" }));
    await db.collection("users").doc(BOB_UID).set(validUserProfile(BOB_UID, { displayName: "Bob" }));
    await db.collection("users").doc(ALICE_UID).collection("projects").doc("p1").set(validProjectPayload(ALICE_UID));
  });

  const bossDb = testEnv.authenticatedContext(BOSS_UID, {
    email: BOSS_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(bossDb.collection("users").get());
  await assertSucceeds(bossDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(bossDb.collection("users").doc(ALICE_UID).collection("projects").get());
  // Boss cannot overwrite a user's project data
  await assertFails(
    bossDb.collection("users").doc(ALICE_UID).collection("projects").doc("p1").update({
      name: "Modified",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Projects: owner CRUD with targetPlatform works; invalid platform rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const projectsRef = aliceDb.collection("users").doc(ALICE_UID).collection("projects");

  await assertSucceeds(projectsRef.doc("p_ok").set(validProjectPayload(ALICE_UID, { targetPlatform: "CROSS_PLATFORM" })));
  await assertSucceeds(
    projectsRef.doc("p_ok").update({
      targetPlatform: "WINDOWS",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    projectsRef.doc("p_bad").set(validProjectPayload(ALICE_UID, { targetPlatform: "SYMBIAN_OS" }))
  );
});
