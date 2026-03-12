 const functions = require("firebase-functions");
 const admin = require("firebase-admin");
 const Parser = require("rss-parser");
 const fetch = require("node-fetch");
 const crypto = require("crypto");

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
 // CATEGORY KEYWORDS
 //////////////////////////////////////////////////////
 const categories = {
   politics: ["election","president","senate","parliament","governor","court ruling","supreme court","bill passed","resign","impeachment"],
   security: ["war","attack","military","terror","bomb","explosion","kidnap","protest","riot","clash"],
   economy: ["economy","inflation","fuel","petrol","diesel","tax","naira","dollar","interest rate","price hike","recession"],
   technology: ["ai","artificial intelligence","cyber attack","data breach","hack","google","apple","microsoft","tesla","spacex","startup"],
   entertainment: ["celebrity","movie","film","music","album","award","oscar","grammy","netflix","hollywood","nollywood"],
   sports: ["world cup","champions league","transfer","goal","match","coach sacked","record broken"],
   health: ["virus","pandemic","outbreak","vaccine","hospital","health emergency"],
   environment: ["earthquake","flood","storm","fire","wildfire","hurricane","climate","heatwave"]
 };

 //////////////////////////////////////////////////////
 // BREAKING KEYWORDS
 //////////////////////////////////////////////////////
 const breakingKeywords = ["breaking","urgent","alert","just in","live update"];

 //////////////////////////////////////////////////////
 // BANNED WORDS FOR REPLY MODERATION
 //////////////////////////////////////////////////////
 const bannedWords = ["idiot","stupid","fool"];

 //////////////////////////////////////////////////////
 // HELPER FUNCTIONS
 //////////////////////////////////////////////////////
 const generateArticleId = (url) => crypto.createHash("sha256").update(url).digest("hex");

 const fetchFallbackImage = async (link) => "https://example.com/default_news_image.png";

 //////////////////////////////////////////////////////
 // RSS IMPORT FUNCTION
 //////////////////////////////////////////////////////
 exports.importNews = functions.pubsub.schedule("every 10 minutes").onRun(async () => {
   for (const url of feeds) {
     const feed = await parser.parseURL(url);
     for (const item of feed.items) {
       const articleId = generateArticleId(item.link);
       const doc = await db.collection("news").doc(articleId).get();

       if (!doc.exists) {
         const text = (item.title + " " + (item.contentSnippet || "")).toLowerCase();

         // CATEGORY DETECTION
         let category = "general";
         for (const cat in categories) {
           if (categories[cat].some(word => text.includes(word))) {
             category = cat;
             break;
           }
         }

         // BREAKING DETECTION
         const breaking = breakingKeywords.some(word => text.includes(word));

         // IMAGE URL (RSS enclosure or fallback)
         let imageUrl = item.enclosure?.url || await fetchFallbackImage(item.link);

         // SAVE ARTICLE
         await db.collection("news").doc(articleId).set({
           title: item.title || "No Title",
           description: item.contentSnippet || "",
           imageUrl: imageUrl,
           source: feed.title || "Unknown Source",
           link: item.link,
           category: category,
           publishedAt: item.pubDate ? new Date(item.pubDate) : new Date(),
           likes: 0,
           replyCount: 0,
           emojiCounts: {},
           score: 0,
           breaking: breaking,
           trending: false,
           hotDiscussion: false,
           viral: false,
           pinned: false,
           controllerComment: "",
           controllerName: "",
           controllerTime: null
         });
       }
     }
   }
 });

 //////////////////////////////////////////////////////
 // SMART RANKING ALGORITHM
 //////////////////////////////////////////////////////
 exports.updateNewsScore = functions.firestore.document("news/{articleId}")
   .onUpdate(async (change, context) => {
     const data = change.after.data();
     const likes = data.likes || 0;
     const replies = data.replyCount || 0;
     const emojiCount = Object.values(data.emojiCounts || {}).reduce((a,b)=>a+b,0);

     const published = new Date(data.publishedAt);
     const now = new Date();
     const hoursOld = (now - published) / (1000*60*60);

     let recencyBoost = 0;
     if(hoursOld < 2) recencyBoost = 20;
     else if(hoursOld < 6) recencyBoost = 10;
     else if(hoursOld < 24) recencyBoost = 5;

     const score = likes + (replies*2) + emojiCount + recencyBoost;

     let trending=false, viral=false, pinned=false, hotDiscussion=false;
     if(score>40) trending=true;
     if(score>150) viral=true;
     if(score>60) pinned=true;
     if(replies>20) hotDiscussion=true;

     await change.after.ref.update({score, trending, viral, pinned, hotDiscussion});
   });

 //////////////////////////////////////////////////////
 // REPLY MODERATION + THREADED REPLIES UNDER CONTROLLER
 //////////////////////////////////////////////////////
 exports.moderateReplies = functions.firestore.document("replies/{replyId}")
   .onCreate(async (snap, context) => {
     const data = snap.data();
     const text = (data.text || "").toLowerCase();
     const abusive = bannedWords.some(word => text.includes(word));

     // SPAM DETECTION
     const recentReplies = await db.collection("replies")
       .where("username","==",data.username)
       .where("createdAt",">",Date.now()-60000)
       .get();

     const spamScore = recentReplies.size > 5 ? 1 : 0;

     let parentReplyId = data.parentReplyId;

     // AUTOMATICLY ATTACH TO CONTROLLER COMMENT IF NO PARENT
     if(!parentReplyId && data.articleId){
       const newsDoc = await db.collection("news").doc(data.articleId).get();
       if(newsDoc.exists && newsDoc.data().controllerComment){
         // Create a pseudo-reply ID for controller if needed
         const controllerId = `controller_${data.articleId}`;
         parentReplyId = controllerId;

         // Ensure controller pseudo-reply exists
         const controllerRef = db.collection("replies").doc(controllerId);
         const controllerSnap = await controllerRef.get();
         if(!controllerSnap.exists){
           await controllerRef.set({
             text: newsDoc.data().controllerComment,
             username: newsDoc.data().controllerName || "Controller",
             createdAt: newsDoc.data().controllerTime || new Date(),
             articleId: data.articleId,
             childReplyCount: 0,
             isControllerParent: true
           });
         }
       }
     }

     // Update the reply document
     await snap.ref.update({
       hidden: abusive || spamScore>0,
       spamScore,
       parentReplyId: parentReplyId || null
     });

     // THREAD COUNTER UPDATE
     if(parentReplyId){
       const parentRef = db.collection("replies").doc(parentReplyId);
       const parentSnap = await parentRef.get();
       if(parentSnap.exists){
         await parentRef.update({
           childReplyCount: admin.firestore.FieldValue.increment(1)
         });
       }
     }

     // UPDATE NEWS replyCount
     if(data.articleId){
       const newsRef = db.collection("news").doc(data.articleId);
       await newsRef.update({
         replyCount: admin.firestore.FieldValue.increment(1)
       });
     }
   });

 //////////////////////////////////////////////////////
 // PUSH NOTIFICATIONS FOR TRENDING
 //////////////////////////////////////////////////////
 exports.sendTrendingNotification = functions.firestore.document("news/{articleId}")
   .onUpdate(async (change, context) => {
     const before = change.before.data();
     const after = change.after.data();

     if(!before.trending && after.trending){
       const message = {
         notification: {
           title: "🔥 Trending on Laugh@TheNews",
           body: after.title
         },
         topic: "allUsers"
       };
       await admin.messaging().send(message);
     }
   });