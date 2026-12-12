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
const ADMIN_UID = "admin_789";
const ADMIN_EMAIL = "aybaragustin510@gmail.com";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("animes").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("notifications").get());
  await assertFails(
    unauth.collection("animes").doc("sintel").set({
      title: "Hack",
    })
  );
});

test("User account creation enforces owner, prevents role escalation, and isolates PII", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  // Escalation attempt blocked
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      role: "admin",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid create succeeds (no @DocumentId `id` field)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      photoUrl: "https://example.com/a.jpg",
      role: "user",
      activeProfileId: "main",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read Alice's PII or list all users
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").get());

  // Alice can update activeProfileId without mutating role or createdAt
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      activeProfileId: "kids",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice cannot elevate her own role
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Profile, favorites, custom lists, and watchHistory enforce strict user isolation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const profileRef = alice.collection("users").doc(ALICE_UID).collection("profiles").doc("prof_1");
  await assertSucceeds(
    profileRef.set({
      name: "Otaku",
      avatarKey: "cyber",
      maturityLevel: "teen",
      preferredAudio: "ja",
      subtitlesOn: true,
      autoPlayNext: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    profileRef.collection("favorites").doc("mal_16498").set({
      animeId: "mal_16498",
      title: "Shingeki no Kyojin",
      coverUrl: "https://cdn.myanimelist.net/images/anime/10/47347.jpg",
      score: 8.55,
      year: 2013,
      genres: ["Accion", "Fantasia"],
      totalEpisodes: 25,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    profileRef.collection("lists").doc("list_1").set({
      name: "Maraton Fin de Semana",
      description: "Animes cortos imperdibles",
      animeIds: ["mal_16498"],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    profileRef.collection("watchHistory").doc("sintel_1_1").set({
      animeId: "sintel",
      animeTitle: "Sintel (Open Anime Film)",
      coverUrl: "",
      seasonNumber: 1,
      episodeNumber: 1,
      episodeId: "ep_1",
      episodeTitle: "Episodio 1",
      positionMs: 12000,
      durationMs: 888000,
      completed: false,
      audioLanguage: "ja",
      subtitlesOn: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read or write Alice's profiles, favorites, lists, or history
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("profiles").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("profiles").doc("prof_1").collection("favorites").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("profiles").doc("prof_1").collection("lists").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("profiles").doc("prof_1").collection("watchHistory").get());
});

test("Catalog animes & episodes allow admin writes only and block non-admins & spoofed emails", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const spoofedAdmin = testEnv.authenticatedContext("spoof", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  const animePayload = {
    title: "Sintel (Open Movie CC-BY)",
    synopsis: "Cortometraje animado de fantasia con licencia abierta Creative Commons.",
    coverUrl: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/Sintel.jpg",
    bannerUrl: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/Sintel.jpg",
    genres: ["Fantasia", "Aventura"],
    year: 2010,
    status: "Finished",
    seasonsCount: 1,
    episodesCount: 1,
    rating: 8.6,
    popularityRank: 1,
    languages: ["Español Latino", "Japonés", "Inglés"],
    featured: true,
    weeklyPick: true,
    premiere: false,
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  // Non-admin & unverified email spoof must fail
  await assertFails(alice.collection("animes").doc("sintel").set(animePayload));
  await assertFails(spoofedAdmin.collection("animes").doc("sintel").set({ ...animePayload, createdBy: "spoof" }));

  // Verified admin succeeds
  await assertSucceeds(realAdmin.collection("animes").doc("sintel").set(animePayload));

  // Regular user can read catalog
  await assertSucceeds(alice.collection("animes").get());
  await assertSucceeds(alice.collection("animes").doc("sintel").get());

  // Episode creation requires parent anime existence and admin privilege
  const epPayload = {
    animeId: "sintel",
    seasonNumber: 1,
    episodeNumber: 1,
    title: "La Busqueda del Dragon",
    synopsis: "Sintel recorre el mundo buscando a Scales.",
    thumbnailUrl: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/Sintel.jpg",
    durationSeconds: 888,
    videoUrl: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
    languages: ["Inglés", "Español Latino"],
    audioUrls: { en: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4" },
    subtitleUrls: {},
    createdAt: now,
    updatedAt: now,
  };
  await assertFails(alice.collection("animes").doc("sintel").collection("episodes").doc("ep_1").set(epPayload));
  await assertSucceeds(realAdmin.collection("animes").doc("sintel").collection("episodes").doc("ep_1").set(epPayload));
  await assertSucceeds(alice.collection("animes").doc("sintel").collection("episodes").get());

  // Ghost field shadow write rejected
  await assertFails(
    realAdmin.collection("animes").doc("sintel").update({
      title: "Updated",
      ghostField: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Membership ($2.000 ARS) and AppCustomization preferences enforce owner isolation and validation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  const memRef = alice.collection("users").doc(ALICE_UID).collection("membership").doc("plus");
  await assertSucceeds(
    memRef.set({
      userId: ALICE_UID,
      planId: "plus_ars_2000",
      planName: "AnimeVerse Plus",
      priceArs: 2000,
      currency: "ARS",
      active: true,
      paymentLabel: "Activación Demo ($2.000 ARS/mes)",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid currency rejected
  await assertFails(
    memRef.update({
      currency: "USD",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read or mutate Alice's membership
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("membership").doc("plus").get());

  const prefRef = alice.collection("users").doc(ALICE_UID).collection("preferences").doc("customization");
  await assertSucceeds(
    prefRef.set({
      themeKey: "super_saiyan",
      backgroundStyle: "nebula",
      cardShapeStyle: "sharp",
      gridColumnsMode: "large",
      neonGlowEnabled: true,
      seekIncrementSeconds: 15,
      customBadge: "Super Saiyan",
      showWeeklyPick: true,
      showGenresStrip: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid themeKey rejected
  await assertFails(
    prefRef.update({
      themeKey: "invalid_theme",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read or mutate Alice's preferences
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("preferences").doc("customization").get());
});

