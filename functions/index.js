const {createHash} = require("node:crypto");
const {initializeApp} = require("firebase-admin/app");
const {getFirestore} = require("firebase-admin/firestore");
const {onDocumentCreated} = require("firebase-functions/v2/firestore");

initializeApp();

const db = getFirestore();

exports.updateGlobalLeaderboard = onDocumentCreated(
    {
      document: "players/{playerId}/results/{resultId}",
      retry: true,
    },
    async (event) => {
      const playerId = event.params.playerId;

      const publicId = createHash("sha256")
          .update(playerId)
          .digest("hex")
          .slice(0, 24);

      const resultsRef = db.collection("players")
          .doc(playerId)
          .collection("results");

      const leaderboardRef = db.collection("globalLeaderboard")
          .doc(publicId);

      await db.runTransaction(async (transaction) => {
        await transaction.get(leaderboardRef);
        const results = await transaction.get(resultsRef);
        const bestStars = new Map();

        results.forEach((document) => {
          const result = document.data();
          const levelId = result.levelId;
          const stars = result.stars;

          if (typeof levelId !== "string") return;

          const match = /^level_(\d{3})$/.exec(levelId);
          if (!match) return;

          const levelNumber = Number(match[1]);
          if (levelNumber < 1 || levelNumber > 240) return;

          if (!Number.isInteger(stars) || stars < 1 || stars > 3) {
            return;
          }

          bestStars.set(
              levelId,
              Math.max(bestStars.get(levelId) || 0, stars),
          );
        });

        const totalStars = [...bestStars.values()]
            .reduce((sum, stars) => sum + stars, 0);

        transaction.set(leaderboardRef, {
          publicId,
          totalStars,
          completedLevels: bestStars.size,
        });
      });
    },
);
