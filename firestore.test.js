import { test, before, after, beforeEach } from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} from "@firebase/rules-unit-testing";

const DB_ID = "ai-studio-android-moe-1657b085-054b-440d-b05f-8b8ff3faeba0";
const PROJECT_ID = "gen-lang-client-0431566183";

let testEnv;

before(async () => {
  const rules = fs.readFileSync("firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      databaseId: DB_ID,
      host: "127.0.0.1",
      port: 8085,
    },
  });
});

after(async () => {
  await testEnv?.cleanup();
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

function validChildPayload() {
  return {
    name: "Aminata Kamara",
    age: 7,
    classLevel: 2,
    dailyMinutesGoal: 25,
    bedtimeLockEnabled: true,
    offlineAutoDownloadEnabled: true,
    autoReadAloudEnabled: false,
    safeAiFilterEnabled: true,
    currentReadingStoryId: "story_ola_and_ball",
    storyPageProgress: { story_ola_and_ball: 3 },
    gameStars: 12,
    mediaLevel: 2,
    recentlyViewedStoryIds: ["story_ola_and_ball"],
    bookmarkedStoryIds: ["story_ola_and_ball"],
    practiceSpellingWords: ["courtyard"],
    knownReadingWords: ["sunlit", "ball"],
    mathCorrectCount: 5,
    mathAttemptCount: 6,
    detectiveCorrectCount: 4,
    detectiveAttemptCount: 4,
    soloCheckRecentResults: [true, true, true, false, true],
    soloCheckCurrentStreak: 1,
    soloCheckBestStreak: 3,
    soloCheckCorrectCount: 4,
    soloCheckAttemptCount: 5,
    dailyMinutesUsed: 14,
    dailyBonusMinutes: 0,
    lastActiveDayKey: "2026-12-22",
    streakDays: 4,
    bestStreakDays: 7,
    activeDaysHistory: ["2026-12-19", "2026-12-20", "2026-12-21", "2026-12-22"],
    dailyMinutesByDay: { "2026-12-22": 14 },
    dailyActivityByDay: { "2026-12-22": 5 },
    completedStoryIds: ["story_ola_and_ball"],
    completedWordPackIds: ["pack_krio_greetings"],
    unlockedStickerIds: ["sticker_ola"],
    createdAt: new Date(Date.now() - 60000),
    updatedAt: new Date(Date.now() - 1000),
  };
}

function validStoryPayload() {
  return {
    title: "Mama's Market Basket",
    author: "Parent Story",
    category: "VALUES",
    summary: "Helping at the Freetown market.",
    takeaway: "Helping family brings joy.",
    pages: [
      {
        text: "Amina carried bright mangoes in her woven basket.",
        highlightWord: "mangoes",
        highlightDefinition: "Sweet tropical fruit.",
      },
    ],
    createdAt: new Date(Date.now() - 60000),
    updatedAt: new Date(Date.now() - 1000),
  };
}

function validWordListPayload() {
  return {
    title: "Class 2 Friday Spelling",
    words: ["mango", "river", "family", "school"],
    createdAt: new Date(Date.now() - 60000),
    updatedAt: new Date(Date.now() - 1000),
  };
}

test("unauthenticated user cannot read or write any family data", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore(DB_ID);
  await assertFails(unauth.doc("users/parentA/children/child1").get());
  await assertFails(unauth.doc("users/parentA/children/child1").set(validChildPayload()));
  await assertFails(unauth.doc("users/parentA/customStories/s1").set(validStoryPayload()));
  await assertFails(unauth.doc("users/parentA/customWordLists/w1").set(validWordListPayload()));
});

test("owner parent can create, read, update, and delete child backup, story, and word list", async () => {
  const db = testEnv.authenticatedContext("parentA").firestore(DB_ID);
  const childRef = db.doc("users/parentA/children/child-1");
  await assertSucceeds(childRef.set(validChildPayload()));
  await assertSucceeds(childRef.get());
  await assertSucceeds(childRef.update({ gameStars: 15, updatedAt: new Date(Date.now() - 500) }));

  const storyRef = db.doc("users/parentA/customStories/story-1");
  await assertSucceeds(storyRef.set(validStoryPayload()));
  await assertSucceeds(storyRef.get());

  const listRef = db.doc("users/parentA/customWordLists/list-1");
  await assertSucceeds(listRef.set(validWordListPayload()));
  await assertSucceeds(listRef.delete());
  await assertSucceeds(storyRef.delete());
  await assertSucceeds(childRef.delete());
});

test("cross-user access is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore(DB_ID).doc("users/parentA/children/child-1").set(validChildPayload());
  });
  const otherDb = testEnv.authenticatedContext("parentB").firestore(DB_ID);
  await assertFails(otherDb.doc("users/parentA/children/child-1").get());
  await assertFails(otherDb.doc("users/parentA/children/child-1").update({ gameStars: 99 }));
  await assertFails(otherDb.doc("users/parentA/children/child-1").delete());
  await assertFails(otherDb.collection("users/parentA/children").get());
});

test("invalid payloads and id field injection are rejected", async () => {
  const db = testEnv.authenticatedContext("parentA").firestore(DB_ID);
  await assertFails(
    db.doc("users/parentA/children/child-1").set({ ...validChildPayload(), id: "bad" }),
  );
  await assertFails(
    db.doc("users/parentA/children/child-2").set({ ...validChildPayload(), age: 99 }),
  );
  await assertFails(
    db.doc("users/parentA/children/child-3").set({ ...validChildPayload(), gameStars: -5 }),
  );
  await assertFails(
    db.doc("users/parentA/customStories/story-bad").set({ ...validStoryPayload(), category: "INVALID" }),
  );
  await assertFails(
    db.doc("users/parentA/customStories/story-empty").set({ ...validStoryPayload(), pages: [] }),
  );
  await assertFails(
    db.doc("users/parentA/customWordLists/list-empty").set({ ...validWordListPayload(), words: [] }),
  );
  await assertFails(
    db.doc("users/parentA/customStories/bad$id").set(validStoryPayload()),
  );
  await assertSucceeds(
    db.doc("users/parentA/children/child-avatar-ok").set({
      ...validChildPayload(),
      avatarBase64: "A".repeat(1200),
    }),
  );
  await assertFails(
    db.doc("users/parentA/children/child-avatar-too-big").set({
      ...validChildPayload(),
      avatarBase64: "A".repeat(76000),
    }),
  );
  await assertFails(
    db.doc("users/parentA/children/child-solo-too-long").set({
      ...validChildPayload(),
      soloCheckRecentResults: Array(15).fill(true),
    }),
  );
});
