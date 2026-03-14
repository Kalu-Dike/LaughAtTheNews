 const { onSchedule } = require("firebase-functions/v2/scheduler");
 const { onDocumentUpdated } = require("firebase-functions/v2/firestore");
 const { setGlobalOptions } = require("firebase-functions/v2");

 const admin = require("firebase-admin");
 const Parser = require("rss-parser");
 const crypto = require("crypto");
 const cheerio = require("cheerio");
 const fetch = require("node-fetch"); // ✅ Added (was missing)

 setGlobalOptions({
   region: "us-central1",
   memory: "512MiB",
   timeoutSeconds: 540,
 });

 admin.initializeApp();
 const db = admin.firestore();
 const parser = new Parser();

 /* -------------------- RSS SOURCES -------------------- */

 const feeds = [
   "https://feeds.bbci.co.uk/news/rss.xml",
   "https://rss.cnn.com/rss/edition.rss",
   "https://techcrunch.com/feed/",
   "https://www.aljazeera.com/xml/rss/all.xml",
 ];

 /* -------------------- HELPERS -------------------- */

 const generateArticleId = (url) =>
   crypto.createHash("sha256").update(url).digest("hex");

 const normalizeText = (text) =>
   (text || "")
     .toLowerCase()
     .replace(/[^a-z0-9 ]/g, "")
     .replace(/\s+/g, " ")
     .trim();

 const generateClusterId = (text) =>
   crypto.createHash("md5").update(text).digest("hex").substring(0, 16);

 const generateFingerprint = (text) => {
   const normalized = normalizeText(text);
   const words = normalized.split(" ").slice(0, 8).join(" ");
   return crypto.createHash("md5").update(words).digest("hex");
 };

 /* -------------------- SCHEDULED IMPORT -------------------- */

 exports.scheduledNewsUpdate = onSchedule(
   {
     schedule: "*/10 * * * *", // ✅ Cron format (every 10 minutes)
     timeZone: "Africa/Lagos", // ✅ Your local timezone
   },
   async () => {
     for (const url of feeds) {
       try {
         const feed = await parser.parseURL(url);

         for (const item of feed.items) {
           if (!item.link) continue;

           const articleId = generateArticleId(item.link);

           const existing = await db.collection("news").doc(articleId).get();
           if (existing.exists) continue;

           const fingerprint = generateFingerprint(
             item.title + " " + (item.contentSnippet || "")
           );

           const duplicateCheck = await db
             .collection("news")
             .where("fingerprint", "==", fingerprint)
             .limit(1)
             .get();

           if (!duplicateCheck.empty) continue;

           const clusterId = generateClusterId(
             normalizeText(item.title)
           );

           let imageUrl = item.enclosure?.url || null;

           if (!imageUrl) {
             try {
               const response = await fetch(item.link, {
                 headers: { "User-Agent": "Mozilla/5.0" },
               });
               const html = await response.text();
               const $ = cheerio.load(html);
               imageUrl =
                 $('meta[property="og:image"]').attr("content") ||
                 $('meta[name="twitter:image"]').attr("content") ||
                 "https://upload.wikimedia.org/wikipedia/commons/6/65/No-Image-Placeholder.svg";
             } catch {
               imageUrl =
                 "https://upload.wikimedia.org/wikipedia/commons/6/65/No-Image-Placeholder.svg";
             }
           }

           await db.collection("news").doc(articleId).set({
             title: item.title || "No Title",
             description: item.contentSnippet || "",
             imageUrl,
             source: feed.title || "Unknown",
             link: item.link,
             fingerprint,
             clusterId,
             publishedAt: item.pubDate
               ? admin.firestore.Timestamp.fromDate(
                   new Date(item.pubDate)
                 )
               : admin.firestore.Timestamp.now(),
             createdAt: admin.firestore.FieldValue.serverTimestamp(),
           });
         }
       } catch (err) {
         console.error("Feed error:", url, err);
       }
     }
   }
 );

 /* -------------------- TRENDING ENGINE -------------------- */

 exports.evaluateTrending = onDocumentUpdated(
   { document: "newsClusters/{clusterId}" },
   async (event) => {
     if (!event.data?.after) return;

     const data = event.data.after.data();
     const sourceCount = data.sourceCount || 0;

     await event.data.after.ref.update({
       trending: sourceCount >= 3,
       viral: sourceCount >= 5,
     });
   }
 );
