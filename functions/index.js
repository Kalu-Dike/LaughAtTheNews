const functions = require("firebase-functions");
const admin = require("firebase-admin");
const Parser = require("rss-parser");

admin.initializeApp();
const db = admin.firestore();
const parser = new Parser();

// List of RSS feed URLs
const rssFeeds = [
  "https://www.bbc.co.uk/feeds/rss/news/world/rss.xml",
  "https://www.reuters.com/rssFeed/topNews",
];

// Helper function to calculate trending score
function calculateTrendingScore(publishedDate) {
  const ageHours = (Date.now() - new Date(publishedDate)) / (1000 * 60 * 60);
  // Trending score decays over time: newer articles = higher score
  return Math.max(100 - ageHours, 0);
}

// Cloud Function to fetch and save news every X minutes
exports.fetchRSSNews = functions.pubsub
    .schedule("every 10 minutes")
    .onRun(async (context) => {
      console.log("Fetching RSS feeds...");

      for (const feedUrl of rssFeeds) {
        try {
          const feed = await parser.parseURL(feedUrl);
          for (const item of feed.items) {
            const newsId = item.guid || item.link;
            const newsRef = db.collection("news_feed").doc(newsId);

            const doc = await newsRef.get();
            if (!doc.exists) {
              await newsRef.set({
                title: item.title || "",
                description: item.contentSnippet || "",
                content: item.content || "",
                source: feed.title || "",
                link: item.link || "",
                publishedAt:
                 item.pubDate || admin.firestore.FieldValue.serverTimestamp(),
                trendingScore: calculateTrendingScore(item.pubDate),
                createdAt: admin.firestore.FieldValue.serverTimestamp(),
                likes: 0,
                replies: 0,
              });
              console.log(`Added article: ${item.title}`);
            } else {
              await newsRef.update({
                trendingScore: calculateTrendingScore(item.pubDate),
              });
            }
          }
        } catch (err) {
          console.error(`Error fetching feed ${feedUrl}:`, err);
        }
      }

      console.log("RSS fetch completed.");
      return null;
    });
