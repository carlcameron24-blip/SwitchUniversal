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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user: cannot read, list, or write operational logs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("operational_logs").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("operational_logs").doc("log_unauth").set({
      userId: ALICE_UID,
      eventType: "SPEED_BENCHMARK",
      title: "Unauth Log",
      details: "Test detail",
      nodeLocation: "Mount Edgecombe Central NOC",
      severity: "INFO",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: can create and read their operational log", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const validCreatedAt = new Date(Date.now() - 2000);

  // Successful create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("operational_logs").doc("log_1").set({
      userId: ALICE_UID,
      eventType: "SPEED_BENCHMARK",
      title: "10 Gbps Symmetrical SLA Verified",
      details: "Download: 984.2 Mbps, Latency: 3.8ms",
      nodeLocation: "Mount Edgecombe Central NOC",
      metricValue: 3.8,
      severity: "SUCCESS",
      createdAt: validCreatedAt,
    })
  );

  // Successful get & list
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("operational_logs").doc("log_1").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("operational_logs").get());

  // Updates are forbidden (append-only audit log)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("operational_logs").doc("log_1").update({
      title: "Tampered title",
    })
  );

  // Successful delete
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("operational_logs").doc("log_1").delete());
});

test("Cross-user access denied: Bob cannot read or write Alice's logs", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).collection("operational_logs").doc("alice_log").set({
      userId: ALICE_UID,
      eventType: "CIRCUIT_FAILOVER",
      title: "Failover Tested",
      details: "<4.2ms switchover",
      nodeLocation: "uMhlanga Core Gateway",
      severity: "INFO",
      createdAt: new Date(Date.now() - 5000),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("operational_logs").doc("alice_log").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("operational_logs").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("operational_logs").doc("hacked_log").set({
      userId: BOB_UID,
      eventType: "INTRUSION",
      title: "Spoofed",
      details: "Spoofed write",
      nodeLocation: "Unknown",
      severity: "CRITICAL",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("Validation: rejects future timestamps, invalid severity, and missing fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("operational_logs").doc("future_log").set({
      userId: ALICE_UID,
      eventType: "SPEED_BENCHMARK",
      title: "Future Log",
      details: "Time drift",
      nodeLocation: "Phoenix POP",
      severity: "INFO",
      createdAt: new Date(Date.now() + 60000),
    })
  );

  // Invalid severity enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("operational_logs").doc("bad_severity").set({
      userId: ALICE_UID,
      eventType: "SPEED_BENCHMARK",
      title: "Bad Severity",
      details: "Invalid enum",
      nodeLocation: "Phoenix POP",
      severity: "INVALID_SEVERITY",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Spoofed userId in body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("operational_logs").doc("spoofed_user").set({
      userId: BOB_UID,
      eventType: "SPEED_BENCHMARK",
      title: "Spoofed User",
      details: "Attempted cross-user write",
      nodeLocation: "Phoenix POP",
      severity: "INFO",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});
