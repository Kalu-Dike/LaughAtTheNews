 const functions = require("firebase-functions");
 const admin = require("firebase-admin");
 const Parser = require("rss-parser");
 const fetch = require("node-fetch");
 const crypto = require("crypto");
 const cheerio = require("cheerio");

 admin.initializeApp();
 const db = admin.firestore();
 const parser = new Parser();

 //////////////////////////////////////////////////////
 // RSS SOURCES
 //////////////////////////////////////////////////////
 const feeds = [
   "https://feeds.bbci.co.uk/news/rss.xml",
   "https://rss.cnn.com/rss/edition.rss",
   "https://techcrunch.com/feed/",
   "https://www.aljazeera.com/xml/rss/all.xml"
 ];

 //////////////////////////////////////////////////////
 // HELPER FUNCTIONS
 //////////////////////////////////////////////////////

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

 //////////////////////////////////////////////////////
 // SMART IMAGE EXTRACTION
 //////////////////////////////////////////////////////
 const fetchFallbackImage = async (link) => {
   try {
     const response = await fetch(link, {
       headers: { "User-Agent": "Mozilla/5.0" }
     });

     const html = await response.text();
     const $ = cheerio.load(html);

     let image = $('meta[property="og:image"]').attr("content");
     if (!image) image = $('meta[name="twitter:image"]').attr("content");
     if (!image) image = "https://example.com/default_news_image.png";

     return image;
   } catch {
     return "https://example.com/default_news_image.png";
   }
 };

 //////////////////////////////////////////////////////
 // SIMPLE CLUSTER SUMMARY GENERATOR
 //////////////////////////////////////////////////////
 const generateClusterSummary = (titles, descriptions) => {

   const combined = (titles.join(" ") + " " + descriptions.join(" "))
     .toLowerCase();

   const words = combined
     .replace(/[^a-z0-9 ]/g, "")
     .split(" ")
     .filter(w => w.length > 4);

   const frequency = {};

   words.forEach(word => {
     frequency[word] = (frequency[word] || 0) + 1;
   });

   const topWords = Object.keys(frequency)
     .sort((a,b) => frequency[b] - frequency[a])
     .slice(0, 10);

   if (topWords.length === 0)
     return "Multiple sources report this developing story.";

   return `Key developments involve: ${topWords.slice(0,5).join(", ")}.`;

 };

 //////////////////////////////////////////////////////
 // IMPORT NEWS
 //////////////////////////////////////////////////////
 exports.importNews =
 functions.pubsub.schedule("every 10 minutes").onRun(async () => {

   for (const url of feeds) {

     const feed = await parser.parseURL(url);

     for (const item of feed.items) {

       const articleId = generateArticleId(item.link);
       const doc = await db.collection("news").doc(articleId).get();

       if (doc.exists) continue;

       const normalizedTitle = normalizeText(item.title);
       const clusterId = generateClusterId(normalizedTitle);

       const duplicateCheck = await db.collection("news")
         .where("clusterId", "==", clusterId)
         .limit(1)
         .get();

       if (!duplicateCheck.empty) continue;

       let importanceScore = 0;

       const text = (item.title + " " + (item.contentSnippet || "")).toLowerCase();

       const strongKeywords = [
         "war","attack","election","crisis","breaking",
         "earthquake","flood","terror","court"
       ];

       strongKeywords.forEach(word => {
         if (text.includes(word)) importanceScore += 5;
       });

       if (["BBC","CNN","Reuters","Al Jazeera"]
         .some(s => feed.title.includes(s))) {
         importanceScore += 20;
       }

       if (item.pubDate) {
         const hoursOld =
           (Date.now() - new Date(item.pubDate).getTime()) / 3600000;

         if (hoursOld < 2) importanceScore += 40;
         else if (hoursOld < 6) importanceScore += 20;
       }

       let label = "NORMAL";
       if (importanceScore >= 80) label = "TOP_STORY";
       else if (importanceScore >= 60) label = "BREAKING";
       else if (importanceScore >= 40) label = "TRENDING";
       else label = "ANALYSIS";

       const imageUrl =
         item.enclosure?.url || await fetchFallbackImage(item.link);

       //////////////////////////////////////////////////////
       // SAVE ARTICLE
       //////////////////////////////////////////////////////

       await db.collection("news").doc(articleId).set({
         title: item.title || "No Title",
         description: item.contentSnippet || "",
         imageUrl,
         source: feed.title || "Unknown",
         link: item.link,
         clusterId,
         importanceScore,
         importanceLabel: label,
         publishedAt: item.pubDate
           ? admin.firestore.Timestamp.fromDate(new Date(item.pubDate))
           : admin.firestore.Timestamp.now(),
         createdAt: admin.firestore.FieldValue.serverTimestamp()
       });

       //////////////////////////////////////////////////////
       // UPDATE CLUSTER
       //////////////////////////////////////////////////////

       const clusterRef =
         db.collection("newsClusters").doc(clusterId);

       const clusterDoc = await clusterRef.get();

       if (!clusterDoc.exists) {

         await clusterRef.set({
           title: item.title,
           sources: [feed.title],
           articles: [articleId],
           sourceCount: 1,
           trending: false,
           viral: false,
           summary: "",
           lastUpdated:
             admin.firestore.FieldValue.serverTimestamp()
         });

       } else {

         await clusterRef.update({
           sources:
             admin.firestore.FieldValue.arrayUnion(feed.title),
           articles:
             admin.firestore.FieldValue.arrayUnion(articleId),
           sourceCount:
             admin.firestore.FieldValue.increment(1),
           lastUpdated:
             admin.firestore.FieldValue.serverTimestamp()
         });

       }

     }

   }

 });

 //////////////////////////////////////////////////////
 // TRENDING ENGINE
 //////////////////////////////////////////////////////
 exports.evaluateTrending =
 functions.firestore
 .document("newsClusters/{clusterId}")
 .onUpdate(async (change) => {

   const data = change.after.data();

   const sourceCount = data.sourceCount || 0;

   const lastUpdated =
     data.lastUpdated?.toDate() || new Date();

   const hoursOld =
     (Date.now() - lastUpdated.getTime()) / 3600000;

   let trending = false;
   let viral = false;

   if (sourceCount >= 3 && hoursOld < 6)
     trending = true;

   if (sourceCount >= 5 && hoursOld < 12)
     viral = true;

   //////////////////////////////////////////////////////
   // GENERATE SUMMARY
   //////////////////////////////////////////////////////

   if (!data.summary) {

     const articlesSnap =
       await db.collection("news")
         .where("clusterId", "==", change.params.clusterId)
         .get();

     const titles = [];
     const descriptions = [];

     articlesSnap.forEach(doc => {
       const d = doc.data();
       titles.push(d.title || "");
       descriptions.push(d.description || "");
     });

     const summary =
       generateClusterSummary(titles, descriptions);

     await change.after.ref.update({
       trending,
       viral,
       summary
     });

   } else {

     await change.after.ref.update({
       trending,
       viral
     });

   }

 });