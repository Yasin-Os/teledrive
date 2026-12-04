# Google Files অ্যাপ বিশ্লেষণ ও MyCloud ম্যাপিং রিপোর্ট

> **ভিত্তি (Base):** `main` ব্রাঞ্চ (`v2.0.301`, commit `0638aef`)  
> **ব্রাঞ্চ:** `docs/google-files-analysis`  
> **প্রকৃতি:** সম্পূর্ণ রিসার্চ ও অ্যানালাইসিস ডকুমেন্ট (অ্যাপের কোনো কোডে পরিবর্তন করা হয়নি)  
> **টার্গেট রেফারেন্স:** Files by Google (`com.google.android.apps.nbu.files`) — late 2026 সংস্করণ (v1.13298+, Material 3 Expressive)  
> **তারিখ:** ডিসেম্বর ২০২৬

> [!CAUTION]
> **হার্ড কনস্ট্রেইন্ট (Media Player সম্পূর্ণ আউট-অফ-স্কোপ):**  
> MyCloud-এর নিজস্ব মিডিয়া প্লেয়ার — বিশেষত ভিডিও প্লেয়ার (`ui/screens/preview/VideoPlayerScreen.kt`, এর ভেতরের `BackgroundAudioEngine` এবং `ZeroLagTdlibDataSource`) ও অডিও প্লেয়ার — **হুবহু যেমন আছে তেমনই থাকবে**। এই রিপোর্টে প্লেয়ার পরিবর্তন, রিপ্লেস, রিডিজাইন বা পরিবর্তনের কোনো প্রস্তাব করা হয়নি। পাশাপাশি এই টাস্কে অ্যাপের কোনো সোর্স কোডও পরিবর্তন করা হয়নি।

---

## সূচিপত্র

1. [নির্বাহী সারসংক্ষেপ (Executive Summary)](#১-নির্বাহী-সারসংক্ষেপ-executive-summary)
2. [Google Files অ্যাপ (late 2026) — আর্কিটেকচার ও সাম্প্রতিক বিবর্তন](#২-google-files-অ্যাপ-late-2026--আর্কিটেকচার-ও-সাম্প্রতিক-বিবর্তন)
3. [Google Files — সেকশন-বাই-সেকশন বিস্তারিত ডকুমেন্টেশন](#৩-google-files--সেকশন-বাই-সেকশন-বিস্তারিত-ডকুমেন্টেশন)
   - [৩.১ নেভিগেশন ও লেআউট কাঠামো](#৩১-নেভিগেশন-ও-লেআউট-কাঠামো)
   - [৩.২ Clean সেকশন (পূর্বের Clean ট্যাব) — প্রতিটি সাজেশন কার্ড](#৩২-clean-সেকশন-পূর্বের-clean-ট্যাব--প্রতিটি-সাজেশন-কার্ড)
   - [৩.৩ Browse ফিড (প্রধান হোম স্ক্রিন)](#৩৩-browse-ফিড-প্রধান-হোম-স্ক্রিন)
   - [৩.৪ File-List আচরণ ও ফাইল অপারেশনসমূহ](#৩৪-file-list-আচরণ-ও-ফাইল-অপারেশনসমূহ)
   - [৩.৫ Settings (সেটিংস)](#৩৫-settings-সেটিংস)
   - [৩.৬ Offline আচরণ (অফলাইন ব্যবহার)](#৩৬-offline-আচরণ-অফলাইন-ব্যবহার)
   - [৩.৭ অন্যান্য উল্লেখযোগ্য বৈশিষ্ট্য](#৩৭-অন্যান্য-উল্লেখযোগ্য-বৈশিষ্ট্য)
4. [MyCloud (`v2.0.301`) বর্তমান কোডবেস অডিট বনাম Google Files তুলনামূলক ম্যাট্রিক্স](#৪-mycloud-v20301-বর্তমান-কোডবেস-অডিট-বনাম-google-files-তুলনামূলক-ম্যাট্রিক্স)
5. [কংক্রিট গ্যাপ অ্যানালাইসিস ও সুপারিশমালা (Gap & Recommendations)](#৫-কংক্রিট-গ্যাপ-অ্যানালাইসিস-ও-সুপারিশমালা-gap--recommendations)
   - [৫.১ যেসব Google Files আচরণ MyCloud-এ যুক্ত করা উচিত (Adopt & Map)](#৫১-যেসব-google-files-আচরণ-mycloud-এ-যুক্ত-করা-উচিত-adopt--map)
   - [৫.২ MyCloud-এ যা যেমন আছে তেমনই রাখা উচিত (Keep As-Is)](#৫২-mycloud-এ-যা-যেমন-আছে-তেমনই-রাখা-উচিত-keep-as-is)
   - [৫.৩ যেসব ফিচার MyCloud-এ প্রযোজ্য নয় (Does NOT Apply — ক্লাউড বনাম লোকাল স্টোরেজ)](#৫৩-যেসব-ফিচার-mycloud-এ-প্রযোজ্য-নয়-does-not-apply--ক্লাউড-বনাম-লোকাল-স্টোরেজ)
6. [অগ্রাধিকারভিত্তিক বাস্তবায়ন রোডম্যাপ (P0 / P1 / P2)](#৬-অগ্রাধিকারভিত্তিক-বাস্তবায়ন-রোডম্যাপ-p0--p1--p2)
7. [তথ্যসূত্র (Sources)](#৭-তথ্যসূত্র-sources)

---

## ১. নির্বাহী সারসংক্ষেপ (Executive Summary)

**Files by Google** (`com.google.android.apps.nbu.files`) মূলত একটি **অন-ডিভাইস (লোকাল স্টোরেজ) ফাইল ম্যানেজার ও স্টোরেজ ক্লিনার**, যেখানে **MyCloud** (`com.yasin.mycloud`) হলো একটি **Telegram-ভিত্তিক ক্লাউড স্টোরেজ (TDLib + Saved Messages/Storage Channel + Virtual Folder Manifest)** অ্যাপ।

MyCloud-এর বর্তমান `HomeScreen.kt` ইতিমধ্যেই Google Files-এর ক্লাসিক `Browse` ড্যাশবোর্ডের মূল কাঠামোটি (Search bar, `Recents`, ৬টি `Categories` কার্ড, `Collections` — `Starred` ও `Safe folder`, এবং `All storage` — `Telegram Cloud` ও `Cloud Analysis`) সফলভাবে অনুকরণ করেছে এবং কিছু ক্ষেত্রে (যেমন Vault 2.0 এনক্রিপশন/বায়োমেট্রিক, SQLite FTS4 স্মার্ট সার্চ ফিল্টার, ক্লাউড মেটাডেটা ব্যাকআপ, ট্রান্সফার কিউ পপআপ) Google Files-এর চেয়েও ক্লাউড-বান্ধব ও শক্তিশালী।

তবে কোড-লেভেল অডিট ও late 2026 Google Files-এর সাথে তুলনায় বেশ কয়েকটি গুরুত্বপূর্ণ **ব্যবহারিক গ্যাপ (UX Gap)** ধরা পড়েছে:

1. **কোনো Trash / Undo নেই:** MyCloud-এ ডিলিট করলে সাথে সাথেই `permanentlyDeleteItems()` চলে; Google Files-এর মতো ৩০ দিনের Trash + Undo সুরক্ষা নেই।
2. **Sort অপশন অসম্পূর্ণ এবং ফোল্ডার/`Telegram Cloud`/`Starred`-এ অনুপস্থিত:** বর্তমানে শুধু একমুখী (A–Z, Newest, Largest) সর্ট আছে, এবং `Telegram Cloud` (`ALL_STORAGE`), ভার্চুয়াল ফোল্ডার ও `StarredScreen`-এ কোনো Sort বাটনই দেখানো হয় না।
3. **Recents শুধু মিডিয়াতে সীমাবদ্ধ:** `HomeViewModel.recentFiles` শুধু `image/` এবং `video/` দেখায়; PDF, ডকুমেন্ট, অডিও বা APK কখনোই `Recents`-এ আসে না।
4. **Home ফাইল লিস্টে Android System Share (Quick Share) ও `Move to Safe folder` নেই:** হোম লিস্টের Share শুধু Telegram ফোন নম্বরে পাঠায় (যদিও `FileSharingHelper.shareFile()` কোডে ইতিমধ্যেই আছে), আর Safe folder-এ ফাইল লুকানোর জন্য আগে Safe folder-এ ঢুকে `Add from Cloud` পিকার খুলতে হয়।
5. **ক্লিনআপ ও স্টোরেজ টুলগুলো ছড়ানো-ছিটানো:** `CloudAnalysisScreen`, `StorageAnalyzerScreen`, `DuplicateFinderScreen`, `CacheDetailsScreen`, `BackupHealthScreen` — এসব শক্তিশালী স্ক্রিন ইতিমধ্যেই আছে, কিন্তু Google Files-এর `Clean` হাবের মতো এক জায়গায় অ্যাকশনেবল সাজেশন কার্ড আকারে একত্রিত নয়।

---

## ২. Google Files অ্যাপ (late 2026) — আর্কিটেকচার ও সাম্প্রতিক বিবর্তন

অফিশিয়াল Play Store লিস্টিং (নভেম্বর ২০২৬), Google Help Center, এবং 9to5Google / Android Authority-এর ২০২৪–২০২৬ রিপোর্ট অনুযায়ী **Files by Google** (সর্বশেষ স্টেবল বিল্ড `v1.13298`, Android 8.0+, সাইজ <20 MB, বিজ্ঞাপনমুক্ত, ৯০টি ভাষা) গত আড়াই বছরে বড় ধরনের ডিজাইন ও ফিচার পরিবর্তনের মধ্য দিয়ে গেছে:

- **বটম নেভিগেশন বার অপসারণ (ফেব্রুয়ারি ২০২৪):** আগে নিচে `Clean`, `Browse`, ও `Nearby Share` নামে ৩টি ট্যাব ছিল। Google সেই বটম বার সরিয়ে দিয়ে **`Browse`-কে একমাত্র মূল ফিড** করেছে। `Clean` এবং `Trash` চলে গেছে উপরের বাম পাশের Navigation Drawer (`Menu`)-এ।
- **স্টোরিজ-স্টাইল Recents ক্যারোসেল ও 'Starred' রিনেম (মে–জুলাই ২০২৪):** `Favorites`-এর নাম বদলে `Starred` করা হয় (মে ২০২৪), এবং `Recents`-কে বড় ভিজ্যুয়াল ক্যারোসেল কার্ডে রূপান্তর করা হয় (জুলাই ২০২৪)। ডিসেম্বর ২০২৪-এ Recents কার্ডের ওভারফ্লো মেনুতেই সরাসরি `Move to Safe folder` যুক্ত হয়।
- **নেটিভ PDF ভিউয়ার + অ্যানোটেশন + Gemini (ডিসেম্বর ২০২৪):** আগে PDF খুললে Google Drive PDF Viewer ওপেন হতো। এখন Files by Google-এর নিজস্ব বিল্ট-ইন PDF ভিউয়ার আছে যেখানে `Star`, `Share`, `Open with`, `Move to Trash`, `Move to`, `Copy to`, `Move to Safe folder`, `File info`, `Find in file`, `Print`, এবং পেন/হাইলাইটার অ্যানোটেশন আছে। Android 15+ ও যোগ্য Gemini প্ল্যানে `Ask about this PDF` ইন্টিগ্রেশনও রয়েছে।
- **Material 3 Expressive রিডিজাইন (আগস্ট ২০২৫ – ২০২৬):**
  - হোমপেজের শীর্ষে **অ্যানিমেটেড Material 3 multi-browse carousel** (`Recents`) — বামের কার্ড সবচেয়ে বড়, মাঝেরটি মাঝারি, আর ডানেরটি ভার্টিক্যাল পিল আকারের (স্ক্রল করলে প্যারালাক্স ও শেপ-মর্ফিং হয়), উপরের ডানে পিল-শেপড ওভারফ্লো মেনু।
  - নিচে ডানপাশের দুটি আলাদা FAB সরিয়ে **মাঝখানে একটি পিল-শেপড ফ্লোটিং টুলবার** (`Quick Share` ও `Scan` বাটন)।
  - ফোনেও চিকন **Navigation Rail / Drawer** লেআউট, ফ্ল্যাটার ফোল্ডার আইকন, বোল্ড টাইপোগ্রাফি, রাউন্ডেড-স্কয়ার গ্রিড থাম্বনেইল, লিস্ট ভিউতে বড় প্রিভিউ, এবং ফাইল কপি/ZIP/APK ইনস্টলের সময় **ওয়েভি (squiggly) প্রোগ্রেস বার**।
- **বিল্ট-ইন ZIP কম্প্রেশন ও টেক্সট ভিউয়ার (২০২৫–২০২৬):** আগে শুধু `.zip` এক্সট্র্যাক্ট করা যেত; এখন সরাসরি ফাইল/ফোল্ডার `Compress` করে `.zip` তৈরি করা যায়। পাশাপাশি নেটিভ রিড-অনলি টেক্সট ফাইল ভিউয়ারও (copy সাপোর্টসহ) রোলআউট/ডেভেলপমেন্টে এসেছে।
- **AI-চালিত ডকুমেন্ট স্ক্যানার (মে–জুলাই ২০২৬):** Google Play Services-ভিত্তিক অন-ডিভাইস ML স্ক্যানার; ৮ GB+ RAM ডিভাইসে হোভার-টু-ক্যাপচার **Smart Batch Scanning**, **Auto-Best Frame** (ব্লারি ফ্রেম বদলে পরিষ্কার ফ্রেম নেয়), ও **Duplicate Detection** (একই পৃষ্ঠা দুবার স্ক্যান এড়ায়) যুক্ত হয়েছে; পাশাপাশি জুলাই ২০২৬-এর টিয়ারডাউনে PDF-এর পাশাপাশি JPEG সেভ, রিনেম ও লোকেশন বাছাইয়ের উন্নতি দেখা গেছে।
- **সতর্কতা (Google One বনাম Files by Google):** ২০২৫–২০২৬-এ আলোচিত Tinder-স্টাইল *"swipe to delete large files"* ইন্টারফেসটি **Google One Storage Manager**-এ এসেছে, Files by Google-এ নয়। Files by Google-এ এখনো সিলেক্ট-অ্যান্ড-ডিলিট মেনুই ব্যবহৃত হয় (Gadget Hacks / Android Authority, নভেম্বর ২০২৬)।

---

## ৩. Google Files — সেকশন-বাই-সেকশন বিস্তারিত ডকুমেন্টেশন

### ৩.১ নেভিগেশন ও লেআউট কাঠামো

- **প্রধান স্ক্রিন (`Browse`):** অ্যাপ খুললেই সরাসরি `Browse` ফিড ওপেন হয় (কোনো বটম নেভিগেশন বার নেই)।
- **টপ বার:** বামে হ্যামবার্গার মেনু আইকন (`Menu`), মাঝে/পাশে পূর্ণ-প্রস্থের সার্চ বার (`Search`)।
- **Navigation Drawer / Rail (`Menu`):**
  - `Browse` (মূল স্ক্রিন)
  - `Clean` (স্টোরেজ ক্লিনআপ সাজেশন কার্ডসমূহ)
  - `Trash` / `Bin` (৩০ দিনের রিসাইকেল বিন)
  - `Settings` (অ্যাপ সেটিংস)
  - `Help & feedback` (হেল্প আর্টিকেল ও সিস্টেম লগসহ ফিডব্যাক)
- **ফ্লোটিং পিল টুলবার (নিচে মাঝখানে, M3 Expressive):**
  - `Quick Share` (কাছাকাছি ডিভাইসে অফলাইনে ফাইল পাঠানো ও গ্রহণ করা)
  - `Scan` (ক্যামেরা দিয়ে কাগজের ডকুমেন্ট স্ক্যান করে PDF তৈরি করা)
- **ট্যাবলেট / ফোল্ডেবল সাপোর্ট:** বড় স্ক্রিনে ডুয়াল-কলাম (বামে ক্যাটাগরি/নেভিগেশন, ডানে কনটেন্ট) লেআউট।
- **অ্যান্ড্রয়েড হোম স্ক্রিন শর্টকাট:** অ্যাপ আইকনে লং-প্রেস করলে `Clean` এবং `Downloads` শর্টকাট ড্র্যাগ করে ফোনের হোম স্ক্রিনে রাখা যায়।

---

### ৩.২ Clean সেকশন (পূর্বের Clean ট্যাব) — প্রতিটি সাজেশন কার্ড

`Menu → Clean` খুললে প্রথমেই ডিভাইসের ইন্টারনাল স্টোরেজ (ও থাকলে SD কার্ড) ব্যবহারের সামারি বার দেখায় (কত GB ব্যবহৃত / মোট কত GB)। এরপর অন-ডিভাইস বিশ্লেষণের ভিত্তিতে ডাইনামিক **সাজেশন কার্ড** দেখানো হয় — কোনো ক্যাটাগরিতে যথেষ্ট ফাইল না থাকলে সেই কার্ডটি হাইড থাকে।

| সাজেশন কার্ড | কী শনাক্ত করে | কীভাবে কাজ করে | Trash-এ যায়? |
|---|---|---|---|
| **Junk files** | অ্যাপের টেম্পোরারি ফাইল ও ক্যাশ রেসিডিউয়াল | কার্ডে `Clean xx MB` বাটন থাকে; ট্যাপ করে কনফার্ম করলে এক ট্যাপেই মুছে যায়। | **না — সাথে সাথেই স্থায়ীভাবে (permanently) ডিলিট হয়** |
| **Duplicate files** | ডিভাইসে হুবহু একই ফাইলের একাধিক কপি | ডুপ্লিকেট গ্রুপ দেখায় এবং আসল ফাইলটির পাশে `Original` ব্যাজ দেখায় যাতে ইউজার অরিজিনাল রেখে বাকি কপিগুলো সিলেক্ট করে মুছতে পারেন (`Select files` → `Move x file(s) to Trash`)। | হ্যাঁ (৩০ দিন Trash) |
| **Delete large files** | ইন্টারনাল স্টোরেজে বড় সাইজের ফাইল (বিশেষত ভিডিও, আর্কাইভ, ডাউনলোড) | বড় ফাইলগুলো সাইজ অনুযায়ী তালিকাভুক্ত করে; ইউজার চেকবক্স দিয়ে বেছে নিয়ে মুছে ফেলেন (কোনো সোয়াইপ জেসচার নেই)। | হ্যাঁ (৩০ দিন Trash) |
| **Delete unused apps** | দীর্ঘদিন খোলা হয়নি এমন ইনস্টলড অ্যাপ | প্রথমবার `Usage access` পারমিশন চায় (`Free up more space` → `Search for apps` → `Permit usage access`)। প্রতিটি অ্যাপ সর্বশেষ কবে ওপেন হয়েছে তা দেখায় এবং একাধিক অ্যাপ সিলেক্ট করে `Uninstall` করা যায়। | প্রযোজ্য নয় (অ্যাপ আনইনস্টল) |
| **Old screenshots** | ৪ সপ্তাহের বেশি পুরোনো স্ক্রিনশট | চার সপ্তাহের আগে তৈরি বা রিসিভ হওয়া স্ক্রিনশটগুলো একসাথে দেখায় (`Select files` → `Move to Trash`)। | হ্যাঁ (৩০ দিন Trash) |
| **Delete suggested pictures** (Blurry / Low quality) | অন-ডিভাইস ML দিয়ে শনাক্ত করা **Blurry**, **Low resolution**, এবং **Too dark / Too bright** ছবি | অন্তত ৫টি লো-কোয়ালিটি ছবি থাকলে কার্ডটি স্বয়ংক্রিয়ভাবে আসে। সবগুলো একসাথে বা বেছে `Move to Trash` করা যায়। | হ্যাঁ (৩০ দিন Trash) |
| **Delete memes** | অন-ডিভাইস ML দিয়ে শনাক্ত করা মিম ইমেজ | মেসেজিং বা ডাউনলোড ফোল্ডারে জমা হওয়া মিম ছবিগুলো আলাদা করে দেখায় → সিলেক্ট করে Trash। | হ্যাঁ (৩০ দিন Trash) |
| **Delete downloaded files** | ফোনের `Downloads` ফোল্ডারে জমে থাকা ফাইল | ইন্টারনেট থেকে ডাউনলোড করা পুরোনো বা বড় ফাইলগুলো দ্রুত রিভিউ করে মুছে ফেলার সুযোগ দেয়। | হ্যাঁ (৩০ দিন Trash) |
| **Delete WhatsApp media files** | WhatsApp (ও অন্যান্য চ্যাট অ্যাপ)-এর ফরোয়ার্ড করা ছবি/ভিডিও | চ্যাট অ্যাপের মিডিয়া ফোল্ডার থেকে লোকাল কপি দেখায়। (উল্লেখ্য: এখান থেকে ডিলিট করলে শুধু ফোনের লোকাল কপি মোছে; Google Photos-এ ব্যাকআপ থাকলে তা থেকে যায়।) | হ্যাঁ (৩০ দিন Trash) |
| **Delete backed-up photos / Smart Storage** | Google Photos-এ ইতিমধ্যেই ব্যাকআপ হওয়া লোকাল ছবি ও ভিডিও | ম্যানুয়ালি ব্যাকআপ হওয়া মিডিয়া ফ্রি-আপ করা যায়, অথবা Settings-এ **Smart Storage** চালু করলে ৬০ দিনের পুরোনো ব্যাকআপড ছবি (অথবা ডিভাইস স্টোরেজ ২৫%-এর নিচে নামলে) স্বয়ংক্রিয়ভাবে লোকাল থেকে মুছে যায়। | স্থায়ীভাবে লোকাল কপি মোছে (ক্লাউড কপি অক্ষুণ্ণ থাকে) |
| **Back up your photos / Move to SD card** | Google Photos অটো-ব্যাকআপ চালু না থাকলে বা SD কার্ড থাকলে সাজেশন কার্ড | ইউজারকে ক্লাউড ব্যাকআপ চালু করতে বা বড় ফাইল SD কার্ডে সরাতে গাইড করে। | — |

---

### ৩.৩ Browse ফিড (প্রধান হোম স্ক্রিন)

উপর থেকে নিচে `Browse` স্ক্রিনে ৫টি মূল অংশ থাকে:

#### ১. Search Bar ও Smart Search
- টপ সার্চ বারে ট্যাপ করলে পূর্ণ-স্ক্রিন সার্চ ইন্টারফেস খোলে।
- **সাম্প্রতিক সার্চ (Recent searches):** খালি সার্চ বক্সে আগের সার্চগুলোর তালিকা দেখায়।
- **ফিল্টার চিপস:** `Images`, `Videos`, `Audio`, `Documents` ক্যাটাগরি চিপ থাকে। ২০২৫–২০২৬ সালের আপডেটে চিপগুলো সরাসরি সার্চ স্ক্রিনে দেখানো, নন-মিডিয়া ফাইলের (APK, TXT, ZIP) জন্য `Other` চিপ এবং ইন্টারনাল/SD/USB আলাদা করার জন্য **Storage filter chip** যুক্ত করার কাজ চলছে/রোলআউট হচ্ছে।
- **Smart Search (অন-ডিভাইস AI ইনডেক্সিং):** ফাইলের নাম মনে না থাকলেও কনটেন্ট দিয়ে খোঁজা যায়:
  - ছবি ও `.pdf` ফাইলের ভেতরের লেখা (OCR টেক্সট)
  - ছবিতে থাকা বস্তু (objects) ও লোকেশন
  - অডিও ও ভিডিওর Artist, Album, Title মেটাডেটা
  - সব স্ক্যানিং সম্পূর্ণ **অন-ডিভাইসে** ব্যাকগ্রাউন্ডে হয় (কোনো ডেটা সার্ভারে যায় না); প্রথমবার ইনডেক্সিং সম্পূর্ণ হতে কয়েক দিন লাগতে পারে এবং Settings থেকে অফ করা যায়। **Safe folder-এর ফাইল কখনোই সার্চে আসে না।**

#### ২. Recents (সাম্প্রতিক ফাইল)
- সম্প্রতি যোগ করা, ডাউনলোড করা, স্ক্যান করা বা মডিফাই করা **সব ধরনের ফাইল** (ছবি, ভিডিও, PDF, ডকুমেন্ট, অডিও ইত্যাদি) দেখায়।
- **M3 Expressive Carousel:** বামের কার্ড বড়, মাঝেরটি মাঝারি, ডানেরটি সরু পিল; নিচে ফাইলের নাম ও কোন ফোল্ডারে আছে তা দেখায়।
- **কুইক ওভারফ্লো মেনু (কার্ডের উপরের ডান কোণে):** ফাইল না খুলেই `Share`, `Add to Starred`, `Move to Safe folder`, `Move to Trash` করা যায়।
- সম্পূর্ণ তালিকা দেখার জন্য Recents সেকশনে ঢুকে সর্ট/ফিল্টার করা যায়।

#### ৩. Categories (৬টি প্রিসেট ক্যাটাগরি — ২×৩ গ্রিড, প্রতিটিতে মোট সাইজ)
1. **Downloads:** ডিভাইসের `Downloads` ডিরেক্টরির সব ফাইল (ব্রাউজার ডাউনলোড, Quick Share-এ পাওয়া ফাইল, ও `Scanned` সাব-ফোল্ডার)। ট্যাপ করলে লিস্ট/গ্রিড ভিউতে সব ডাউনলোড ফাইল খোলে।
2. **Images:** ডিভাইসের সব ছবি। ট্যাপ করলে উপরে হরাইজন্টাল ফোল্ডার/অ্যালবাম চিপ (`All`, `Camera`, `Screenshots`, `WhatsApp Images`, `Download` ইত্যাদি) দেখায় এবং নিচে ছবিগুলো গ্রিড/লিস্টে দেখায়।
3. **Videos:** ডিভাইসের সব ভিডিও। ট্যাপ করলে ফোল্ডার ট্যাবসহ (`All`, `Camera`, `Movies`, `WhatsApp Video` ইত্যাদি) ভিডিও তালিকা খোলে।
4. **Audio:** মিউজিক, ভয়েস রেকর্ডিং, রিংটোন। ট্যাপ করলে অডিও তালিকা খোলে; ফাইলের মেনুতে `Set as ringtone` অপশনও থাকে।
5. **Documents & Other (Documents):** PDF, DOCX, XLSX, PPTX, TXT, EPUB, আর্কাইভ ইত্যাদি। ট্যাপ করলে ডকুমেন্ট ফাইল এবং `Scanned` ডকুমেন্ট ফোল্ডার ট্যাব পাওয়া যায়।
6. **Apps:** ট্যাপ করলে ৩টি সাব-সেকশন/ট্যাব পাওয়া যায়:
   - `Installed apps` — সাথে ফিল্টার চিপ: **Large apps**, **Unused apps**, **Games** ইত্যাদি; এখান থেকে সরাসরি আনইনস্টল বা অ্যাপের স্টোরেজ দেখা যায়।
   - `System apps` — প্রি-ইনস্টলড সিস্টেম অ্যাপ ও তাদের ডেটা সাইজ দেখা যায় (Largest first সর্ট করে)।
   - `App install files (APKs)` — ডিভাইসে থাকা `.apk` ইনস্টলার ফাইল, যেগুলো ইনস্টল বা ডিলিট করা যায়।

#### ৪. Collections (`Starred` ও `Safe folder`)
- **Starred** (মে ২০২৪-এ `Favorites` থেকে নাম পরিবর্তন):
  - যেকোনো ক্যাটাগরি বা ফোল্ডার থেকে এক বা একাধিক ফাইল `Add to starred` করলে ফাইলে স্টার ব্যাজ বসে এবং `Collections → Starred`-এ শর্টকাট হিসেবে একত্রে দেখায়।
  - ফাইলের আসল অবস্থান (path) বদলায় না। এখান থেকেই একক বা বাল্ক `Remove from starred` করা যায়।
- **Safe folder (বিস্তারিত লকিং ও হাইডিং মেকানিজম):**
  - **লক টাইপ:** ৪-ডিজিটের **PIN** অথবা **Pattern** (ফোনের স্ক্রিন লকের চেয়ে আলাদা হতে পারে; Android 8.0+ প্রয়োজন)।
  - **এনক্রিপশন ও স্টোরেজ:** কোনো ফাইল `Move to Safe folder` করলে (লক কনফার্মেশন নিয়ে) ফাইলটি তার আসল ফোল্ডার থেকে সরিয়ে অ্যাপ-ম্যানেজড এনক্রিপ্টেড ইন্টারনাল স্টোরেজে রাখা হয়।
  - **সম্পূর্ণ আইসোলেশন ও হাইডিং:**
    - Safe folder-এ নেওয়ার পর ফাইলটি সাথে সাথে `Categories`, `Recents`, `Search` / `Smart Search`, এবং অন্য যেকোনো থার্ড-পার্টি অ্যাপ বা গ্যালারি থেকে অদৃশ্য হয়ে যায়।
    - ভেতরে থাকাকালীন `Share`, `Open with` (থার্ড-পার্টি অ্যাপ), এবং `Back up to Google Drive` সম্পূর্ণ নিষ্ক্রিয় থাকে।
    - স্ক্রিনশট ও স্ক্রিন রেকর্ডিং ব্লক থাকে (`FLAG_SECURE`)।
    - অ্যাপ থেকে বের হলে বা ব্যাকগ্রাউন্ডে গেলে সাথে সাথেই অটো-লক হয়ে যায়।
  - **Safe folder নিজেই লুকিয়ে রাখা (`Hide Safe folder`):** `Collections` হেডারের ৩-ডট মেনুতে ট্যাপ করলে `Hide Safe folder` অপশন আসে; এটি চালু করলে Browse স্ক্রিন থেকে `Safe folder` কার্ডটিই গায়েব হয়ে যায়! আবার দেখতে হলে একই ৩-ডট মেনু থেকে `Show Safe folder` ট্যাপ করতে হয়।
  - **বাইরে বের করা (`Move out of Safe folder`):** এক বা একাধিক ফাইল সিলেক্ট করে `Move out of Safe folder` করলে ফাইলটি তার **আসল ফোল্ডারে** ফেরত যায় (মূল ফোল্ডার মুছে গিয়ে থাকলে সেটি পুনরায় তৈরি করে)।
  - **সীমাবদ্ধতা ও রিসেট নিয়ম:**
    - ইনস্টলড অ্যাপ বা সরাসরি পুরো ফোল্ডার Safe folder-এ নেওয়া যায় না (শুধু ফাইল)।
    - PIN বা Pattern ভুলে গেলে কোনো রিকভারি অপশন নেই; `Settings → Safe folder → Reset your Safe folder` করলে ভেতরের **সব ফাইল স্থায়ীভাবে মুছে যায়**।
    - Safe folder-এর ভেতর থেকে কোনো ফাইল ডিলিট করলে তা Trash-এ যায় না — **সরাসরি স্থায়ীভাবে ডিলিট হয়**।
    - অ্যাপের ডেটা ক্লিয়ার করলে বা অন্য ফোনে এনক্রিপ্টেড ফাইল কপি করলে ফাইল নষ্ট/অব্যবহারযোগ্য হয়ে যায়।

#### ৫. Storage Section (`Storage devices` / `All storage`)
- **Internal storage:** ব্যবহৃত ও খালি জায়গার হিসাব দেখায়। ট্যাপ করলে ডিভাইসের পূর্ণ হায়ারার্কিক্যাল ফোল্ডার ট্রি খোলে (`DCIM`, `Download`, `Documents`, `Android`, ইত্যাদি), যেখান থেকে ফোল্ডার তৈরি (`Add new folder`) ও রিনেম করা যায়।
- **SD card:** পোর্টেবল SD কার্ড লাগানো থাকলে এখানে দেখায় (ফাইল মুভ/কপি করা যায়)।
- **USB storage:** USB OTG ড্রাইভ যুক্ত করলে এখানে দেখায়।
- **Other storage / Cloud:** Google Drive শর্টকাট এবং ফাইল মেনু থেকে `Back up to Google Drive` অপশন।

---

### ৩.৪ File-List আচরণ ও ফাইল অপারেশনসমূহ

| আচরণ | Google Files-এ কীভাবে কাজ করে |
|---|---|
| **Sort options** | প্রতিটি ক্যাটাগরি, Recents ও ফোল্ডার লিস্টে টপ-রাইট `More (⋮) → Sort by`: **Name (A to Z / Z to A)**, **Date (Newest first / Oldest first)**, **Size (Largest first / Smallest first)**। |
| **Grid / List view** | টপ বারে এক ট্যাপে Grid ↔ List সুইচ। M3 Expressive-এ গ্রিড ভিউতে রাউন্ডেড স্কয়ার থাম্বনেইল এবং লিস্ট ভিউতে বড় বাম-পাশের থাম্বনেইল দেখায়। |
| **Multi-select** | Grid ভিউতে ফাইল লং-প্রেস করে (আর List ভিউতে লং-প্রেস বা `More → Select` দিয়ে) সিলেকশন মোড চালু হয়। প্রতিটি ফাইলে সার্কুলার চেকবক্স + টপে `All items` (Select all) থাকে। অ্যাকশন বারে `Share`, `Move to Trash`, এবং ওভারফ্লোতে `Add to starred`, `Move to`, `Copy to`, `Move to Safe folder`, `Compress`, `Back up to Google Drive`। |
| **Share ও Quick Share** | সাধারণ শেয়ার করলে Android সিস্টেম Share Sheet খোলে। পাশাপাশি হোমে ডেডিকেটেড **Quick Share** (পূর্বের Nearby Share) বাটন আছে: **Send** (ফাইল বেছে আশেপাশের Android/Chromebook বা **QR কোড** দিয়ে পাঠানো) ও **Receive** (সরাসরি Files থেকেই রিসিভ ভিজিবিলিটি অন করা)। ইন্টারনেট ছাড়াই এন্ড-টু-এন্ড এনক্রিপশনে সর্বোচ্চ **480 Mbps** গতিতে ফাইল ট্রান্সফার হয়। |
| **Rename** | একক ফাইল (যেকোনো ক্যাটাগরি/স্টোরেজ থেকে) ও ফোল্ডার (`Internal storage` থেকে) রিনেম করা যায়। |
| **Move ও Copy** | `Move to` / `Copy to` ট্যাপ করলে স্টোরেজ (Internal / SD) বেছে বিদ্যমান ফোল্ডারে নেওয়া যায়, অথবা পিকারের ভেতরেই **`Add new folder`** বাটনে নতুন ফোল্ডার বানিয়ে সাথে সাথে Move/Copy করা যায়। |
| **Compress & Extract (ZIP)** | ফাইল/ফোল্ডার সিলেক্ট করে `More → Compress` দিয়ে `.zip` ফাইল বানানো যায়। `.zip` ফাইলে ট্যাপ করলে ভেতরের প্রিভিউ দেখিয়ে `Extract` করার অপশন ও `Delete ZIP file` চেকবক্স দেয়। |
| **Delete, Trash ও Undo** | যেকোনো সাধারণ ডিলিটে ফাইল `Menu → Trash`-এ যায় এবং **৩০ দিন** থাকে (এরপর অটো-ডিলিট)। ডিলিটের পর নিচে কনফার্মেশন/আনডু বার্তা আসে। Trash থেকে `Restore` করলে ফাইল আসল ফোল্ডারে ফিরে যায়, অথবা `Delete` / `Empty trash` করলে স্থায়ীভাবে মোছে। (ব্যতিক্রম: `Junk files` কার্ড ও `Safe folder`-এর ভেতরে ডিলিট করলে Trash-এ যায় না।) |
| **Open with ও Built-in Viewers** | **Image viewer:** জুম, সোয়াইপ, `Edit`, `Circle to Search`, `Star`, `Share`, `Move to Safe folder`, `File info`। **PDF viewer (নেটিভ, Dec 2024+):** পিঞ্চ/ডাবল-ট্যাপ জুম, Pen/Highlighter অ্যানোটেশন, `Find in file`, `Print`, `Star`, `Share`, `Open with`, `Move/Copy`, `Move to Safe folder`, `File info`, `Ask Gemini about this PDF`। **Text viewer:** নেটিভ রিড-অনলি টেক্সট ভিউয়ার (কপি সাপোর্ট, ২০২৫ রোলআউট)। **Media player:** বিল্ট-ইন ভিডিও/অডিও প্লেয়ার (প্লেব্যাক স্পিড, ডাবল-ট্যাপ সিক ইত্যাদি)। যেকোনো ফাইলে **`Open with`** দিয়ে থার্ড-পার্টি অ্যাপে খোলা যায়। |
| **File info** | ফাইলের নাম, সাইজ, সর্বশেষ পরিবর্তনের তারিখ ও সময় (`Modified`), পূর্ণ ফাইল পাথ (`Location`), টাইপ/MIME, ও প্রযোজ্য ক্ষেত্রে ছবির রেজল্যুশন/মেটাডেটা দেখায়। |

---

### ৩.৫ Settings (সেটিংস)

`Menu → Settings`-এ মূলত নিচের অপশনগুলো থাকে:

- **Browse:** `Show hidden files` (ডট `.` দিয়ে শুরু হওয়া সিস্টেম/হিডেন ফাইল ও `.nomedia` দেখানোর টগল)।
- **Search:** `Smart Search` (অন-ডিভাইস ব্যাকগ্রাউন্ড OCR/অবজেক্ট স্ক্যানিং অন/অফ)।
- **Safe folder:**
  - `Change lock` (বর্তমান PIN/Pattern দিয়ে নতুন PIN বা Pattern সেট করা)।
  - `Reset your Safe folder` (পাসওয়ার্ড ভুলে গেলে ভল্ট রিসেট — সব ফাইল স্থায়ীভাবে মুছে যায়)।
- **Storage:** `Smart storage` (Google Photos-এ ব্যাকআপ হওয়া ৬০ দিনের পুরোনো বা <25% ফ্রি স্টোরেজে লোকাল ছবি অটো-ডিলিট)।
- **Notifications:** ফ্রি-আপ সাজেশনের জন্য গ্র্যানুলার নোটিফিকেশন টগল (Low storage, Unused apps, Junk files, Large files, Old screenshots, Downloads ইত্যাদি)।
- **App preferences:** `Language` (অ্যাপের ভাষা, ৯০+ ভাষা), Theme (Android সিস্টেম ডার্ক/লাইট ও Material You Dynamic Color অনুসরণ করে)।
- **Support:** `Help & feedback`, অ্যাপ ভার্সন ও ওপেন-সোর্স লাইসেন্স।

---

### ৩.৬ Offline আচরণ (অফলাইন ব্যবহার)

- **১০০% অফলাইন কাজ করে:** সব লোকাল ফাইল ব্রাউজিং, সার্চ ও `Smart Search` (ইনডেক্সড কনটেন্ট), ফোল্ডার তৈরি/রিনেম/মুভ/কপি, ZIP কম্প্রেস/এক্সট্র্যাক্ট, `Safe folder` লক/আনলক/ভিউ, `Trash` রিস্টোর/ডিলিট, `Clean` স্ক্যান (জাঙ্ক/ডুপ্লিকেট/বড় ফাইল/ব্লারি/মিম/আনইউজড অ্যাপ), বিল্ট-ইন ভিউয়ার (ছবি/PDF/মিডিয়া), ডকুমেন্ট স্ক্যানার (অন-ডিভাইস Play Services ML), এবং **Quick Share** P2P ট্রান্সফার।
- **ইন্টারনেট প্রয়োজন হয়:** `Back up to Google Drive`, Google Photos-এর ব্যাকআপ স্ট্যাটাস চেক (`Smart storage`), `Circle to Search`, এবং `Ask Gemini about this PDF`।

---

### ৩.৭ অন্যান্য উল্লেখযোগ্য বৈশিষ্ট্য

- **খুবই হালকা ও বিজ্ঞাপনমুক্ত:** অ্যাপের সাইজ ২০ MB-এর কম, কোনো অ্যাড নেই।
- **বিল্ট-ইন ডকুমেন্ট স্ক্যানার:** হোম স্ক্রিন থেকেই এক ট্যাপে মাল্টি-পেজ স্ক্যান, অটো-ক্রপ, কালার/গ্রেস্কেল ফিল্টার, অবাঞ্ছিত দাগ পরিষ্কার (`Clean`), এবং ২০২৬-এ উচ্চ-র‍্যাম ডিভাইসে হোভার-টু-ক্যাপচার ব্যাচ স্ক্যানিং। স্ক্যান করা ফাইল `Downloads/Scanned` ও `Documents → Scanned`-এ সেভ হয়।

---

## ৪. MyCloud (`v2.0.301`) বর্তমান কোডবেস অডিট বনাম Google Files তুলনামূলক ম্যাট্রিক্স

MyCloud-এর `main` ব্রাঞ্চের আসল কোড (`HomeScreen.kt`, `HomeViewModel.kt`, `FilePresentation.kt`, `NavGraph.kt`, `StarredScreen.kt`, `SecureStorageScreen.kt`, `SecurityViewModel.kt`, `CloudAnalysisScreen.kt`, `StorageAnalyzerScreen.kt`, `DuplicateFinderScreen.kt`, `CacheDetailsScreen.kt`, `SettingsScreen.kt`, `SmartSearch.kt`, `ContentSearchIndexer.kt`, `FileSharingHelper.kt`, `PreviewScreen.kt`, `PdfViewerScreen.kt`, `TextViewerScreen.kt`, `MediaScreen.kt`, `DriveRepository.kt`) বিশ্লেষণ করে Google Files-এর সাথে সরাসরি তুলনা:

| সেকশন / ফিচার | Google Files (late 2026) | MyCloud বর্তমান অবস্থা (`v2.0.301`, `0638aef`) | গ্যাপের ধরন |
|---|---|---|---|
| **নেভিগেশন কাঠামো** | বটম বার নেই; শুধু `Browse` ফিড + `Menu` ড্রয়ার (`Clean`, `Trash`, `Settings`) + ফ্লোটিং `Quick Share`/`Scan` পিল | ৩-ট্যাব বটম বার (`Home` / `Media` / `Settings` — `NavGraph.kt:233`), টপ বারে `Upload`/`Download` পিল + `Search` (`HomeScreen.kt:789-822`), নিচে `+ New` FAB (`HomeScreen.kt:875-884`) | **আর্কিটেকচারাল পার্থক্য** (ক্লাউড ড্রাইভের জন্য MyCloud-এর বটম বার ও ট্রান্সফার পিল যুক্তিসঙ্গত) |
| **Search ও Smart Search** | ফাইল নাম + অন-ডিভাইস ML (ছবি/PDF OCR, অবজেক্ট, লোকেশন, অডিও ট্যাগ) + টাইপ/স্টোরেজ চিপ | SQLite FTS4 নাম + টেক্সট ফাইল কনটেন্ট সার্চ (`SmartSearch.kt`, `ContentSearchIndexer.kt` — প্রথম ২০০ KB টেক্সট), সাথে ৪টি ফিল্টার রো (Type, Size, Date, Scope) ও Recent Searches (`HomeScreen.kt:1004-1092`)। PDF টেক্সট ইনডেক্স হয় না। | **সামান্য গ্যাপ** (MyCloud-এর ফিল্টার চিপ বরং আরও রিচ; শুধু PDF টেক্সট ইনডেক্সিং ও রেজাল্ট সর্টিং নেই) |
| **Recents** | সব ধরনের ফাইল (ছবি, ভিডিও, PDF, ডক, স্ক্যান), M3 Expressive ক্যারোসেল, কার্ড মেনুতে `Share`, `Star`, `Move to Safe folder`, `Move to Trash` | `HomeViewModel.kt:158-175` অনুযায়ী **শুধু `image/` এবং `video/`** (প্লে বা ডাউনলোড করা); PDF/ডক/অডিও/APK আসে না। `RecentOpenedFileCard` মেনুতে `Star`, `Download`/`Save as phone`, `Share` (Telegram), `Remove from recents` আছে — `Move to Safe folder` ও `Delete/Trash` নেই। | **মাঝারি-বড় গ্যাপ** |
| **Categories (৬টি কার্ড)** | `Downloads`, `Images`, `Videos`, `Audio`, `Documents`, `Apps` (প্রতিটিতে সাইজ + ভেতরে সাব-ফোল্ডার/টাইপ চিপ) | একই ৬টি কার্ড ২×৩ গ্রিডে আছে (`HomeScreen.kt:1623-1678`)। তবে `sizes` হিসাব (`HomeScreen.kt:1551`) শুধু `.apk` গোনে (`.apks`/`.xapk` মিস করে, যদিও `HomeViewModel.isAppFile` সেগুলো গোনে)। `Downloads` মানে আসলে লোকালি ডাউনলোড করা ক্লাউড ফাইল। ভেতরে ভার্চুয়াল ফোল্ডার চিপ (`CategoryFolderTabsRow`) আছে, টাইপ সাব-চিপ নেই। | **ছোট-মাঝারি গ্যাপ** |
| **Collections — Starred** | `Starred` কালেকশন; সর্ট, গ্রিড/লিস্ট, মাল্টি-সিলেক্ট আনস্টার/শেয়ার/ডিলিট/মুভ | `StarredScreen.kt` আছে; Grid/List টগল ও বাল্ক Download আছে। **কিন্তু Sort নেই, Search নেই, বাল্ক Unstar নেই, Rename/Move/Delete মেনু পাস করা হয়নি** (`StarredScreen.kt:187-232`)। | **মাঝারি গ্যাপ** |
| **Collections — Safe folder** | PIN/Pattern লক, ফাইল এনক্রিপশন, ক্যাটাগরি/সার্চ থেকে হাইড, `FLAG_SECURE`, `Move to Safe folder` যেকোনো ফাইল মেনু থেকে, `Hide Safe folder` টগল, অরিজিনাল ফোল্ডারে ফেরত (`Move out`), Reset অপশন | **Vault 2.0 (`SecurityViewModel.kt`, `SecureStorageScreen.kt`):** Argon2id PIN + Keystore বায়োমেট্রিক + অটো-লক টাইমার (1/5/15/30 min/Never) + অপশনাল Encrypt-on-hide + ব্রুট-ফোর্স লকআউট + `FLAG_SECURE` + Home আইকনে লং-প্রেস শর্টকাট। **গ্যাপ:** (১) সাধারণ ফাইল মেনু (`DriveItemMenu`) বা Recents থেকে সরাসরি `Move to Safe folder` করা যায় না — ভল্টে ঢুকে `Add from Cloud` করতে হয়; (২) `Hide Safe folder` কার্ড টগল নেই; (৩) Unhide করলে সবসময় রুট `"0"`-এ ফেরত যায়, আগের ভার্চুয়াল ফোল্ডার মনে রাখে না (`DriveRepository.kt:1398`); (৪) Reset Safe folder অপশন নেই। | **মাঝারি গ্যাপ** (নিরাপত্তা আর্কিটেকচারে MyCloud এগিয়ে, কিন্তু UX ফ্লোতে গ্যাপ আছে) |
| **All storage & Clean** | `Internal storage` / `SD` / `USB` + আলাদা `Clean` স্ক্রিনে ১০+ অ্যাকশনেবল সাজেশন কার্ড | `All storage`-এ `Telegram Cloud` (ভার্চুয়াল ফোল্ডার ও ফাইল) ও `Cloud Analysis`। ক্লিনআপ টুল (`CloudAnalysisScreen`, `StorageAnalyzerScreen`, `DuplicateFinderScreen`, `CacheDetailsScreen`, `BackupHealthScreen`) আলাদা আলাদা জায়গায় (মূলত Settings-এ) ছড়ানো। | **বড় UX গ্যাপ** (ইঞ্জিন ইতিমধ্যেই আছে, শুধু একটি ইউনিফাইড `Clean / Cloud Analysis` হাবে সাজাতে হবে) |
| **Sort অপশন** | `Name (A-Z / Z-A)`, `Date (Newest / Oldest)`, `Size (Largest / Smallest)` — সব ফাইল লিস্টে | `SortOrder` শুধু `NAME` (A–Z), `DATE` (Newest), `SIZE` (Largest) — কোনো Asc/Desc নেই (`HomeViewModel.kt:43-45, 339-355`)। এবং `HomeScreen.kt:775` অনুযায়ী **`Telegram Cloud` (`ALL_STORAGE`) ও ভার্চুয়াল ফোল্ডারের ভেতরে Sort বাটনই দেখানো হয় না!** | **বড় গ্যাপ** |
| **Grid / List View** | সব ফাইল লিস্টে টগল | `HomeScreen` (ক্যাটাগরি/ফোল্ডার) ও `StarredScreen`-এ আছে। `SecureStorageScreen`-এ শুধু List view (কোনো Grid toggle নেই)। | **ছোট গ্যাপ** |
| **Multi-select** | Select all, Share, Trash, Star, Move, Copy, Safe folder, Compress | `HomeScreen.kt:706-749`: Select all, Move, Download, Delete। **নেই:** বাল্ক `Star`, বাল্ক `Share`, বাল্ক `Move to Safe folder`। | **মাঝারি গ্যাপ** |
| **Share / Quick Share** | Android সিস্টেম Share Sheet + ডেডিকেটেড Quick Share (QR + 480 Mbps অফলাইন) | `HomeScreen.kt:2388` (`ShareDialog`) **শুধু Telegram ফোন নম্বরে ফরওয়ার্ড** করে। Android System Share (যেখান থেকে Quick Share/WhatsApp/Email পাওয়া যায়) শুধু `PreviewScreen.kt:484`-এ সীমাবদ্ধ, ফাইল লিস্ট বা Recents থেকে সরাসরি নেই! | **বড় গ্যাপ** |
| **Rename / Move / Copy** | Rename (ফাইল+ফোল্ডার), Move/Copy (ভেতরেই `Add new folder`), ZIP Compress/Extract | Rename (ফাইল+ফোল্ডার) আছে; Move (ভার্চুয়াল ফোল্ডারে, শুধু ফাইলের জন্য) আছে (`MoveToFolderDialog`)। **নেই:** Move ডায়ালগের ভেতরে `New folder` বাটন, `Copy` অপশন, ফোল্ডার মুভ, এবং ZIP প্রিভিউ/এক্সট্র্যাক্ট। | **মাঝারি গ্যাপ** |
| **Delete & Trash / Undo** | ৩০ দিনের Trash + Restore + Undo snackbar | **কোনো Trash বা Undo নেই!** কনফার্মেশন ডায়ালগের পর `HomeViewModel.kt:535` সরাসরি `driveRepository.permanentlyDeleteItems()` চালায় — ভুল ডিলিটে ফাইল চিরতরে হারায়। | **গুরুতর (P0) গ্যাপ** |
| **Open with & Built-in Viewers** | Image, নেটিভ PDF (Find/Annotate/Print/Star/Share), Text, ZIP, এবং `Open with` | Image viewer + Photo Editor (`PreviewScreen.kt`), PDF viewer (`PdfViewerScreen.kt` — শুধু রেন্ডার + জুম + Open with), Text viewer (`TextViewerScreen.kt` — প্রথম ২০০ KB + Copy), এবং **নিজস্ব Video/Audio Player (আউট-অফ-স্কোপ)**। ফাইল লিস্টের `DriveItemMenu`-তে `Open with` নেই। | **ছোট-মাঝারি গ্যাপ** (প্লেয়ার সম্পূর্ণ আউট-অফ-স্কোপ) |
| **File Info** | নাম, সাইজ, তারিখ/সময়, পূর্ণ পাথ, টাইপ, রেজল্যুশন | `InfoDialog` (`HomeScreen.kt:2312-2338`) শুধু নাম, সাইজ, MIME টাইপ ও Offline/Cloud স্ট্যাটাস দেখায় — **তারিখ (`createdAt`) ও ফোল্ডার লোকেশন নেই**, এবং বাটনে `Close`-এর বদলে `Cancel` লেখা (`HomeScreen.kt:2335`)! | **ছোট গ্যাপ (কুইক উইন)** |
| **Settings** | Hidden files, Smart Search, Safe folder lock/reset, Smart Storage, Notifications, Language | অত্যন্ত সমৃদ্ধ (`SettingsScreen.kt`): Auto-Backup, Auto-delete after backup, Wi-Fi only, Storage/Cache limit ও age, Storage Analyzer, Duplicate Finder, Backup Health, App PIN + Biometric, Dark theme + 14 Accent colors, Save location, GitHub Self-Update, Language (EN/BN), Logs, Cloud Metadata Backup/Restore ও JSON Export/Import। **গ্যাপ:** Safe Folder সেটিংস মূল Settings থেকে অ্যাক্সেসযোগ্য নয় (শুধু আনলকড ভল্টের ভেতরে আছে); নোটিফিকেশন কন্ট্রোল ও Smart Search ইনডেক্স টগল নেই। | **ছোট গ্যাপ** |
| **Offline আচরণ** | প্রায় সবকিছু অফলাইনে চলে | অফলাইন ব্যানার দেখায় (`HomeScreen.kt:894-910`), `+ New` FAB লুকায়, Room ক্যাশ থেকে ফাইল লিস্ট ব্রাউজ করা যায়, এবং আগে ডাউনলোড করা (`localPath != null`) ফাইল অফলাইনে ওপেন করা যায়। | **ক্লাউড অ্যাপ হিসেবে উপযুক্ত** (আরও স্পষ্ট অফলাইন ব্যাজ/ফিল্টার দিলে ভালো হবে) |

---

## ৫. কংক্রিট গ্যাপ অ্যানালাইসিস ও সুপারিশমালা (Gap & Recommendations)

### ৫.১ যেসব Google Files আচরণ MyCloud-এ যুক্ত করা উচিত (Adopt & Map)

নিচের প্রতিটি সুপারিশে স্পষ্টভাবে উল্লেখ করা হয়েছে এটি MyCloud-এর কোন সেকশনে কীভাবে ম্যাপ হবে:

#### ১. ভার্চুয়াল ক্লাউড Trash (৩০ দিনের Soft Delete + Undo Snackbar) — `[P0]`
- **Google Files আচরণ:** সাধারণ ডিলিটে ফাইল `Trash`-এ ৩০ দিন থাকে, Restore বা Empty Trash করা যায়, এবং ডিলিটের পরপরই `Undo` করা যায়।
- **MyCloud ম্যাপিং:** MyCloud ইতিমধ্যেই `virtualParentId` ও `TeleDriveManifest` ব্যবহার করে (`SAFE_SPACE_VIRTUAL_ID = "vf_safe_space"` প্যাটার্নে)। ঠিক একইভাবে একটি রিজার্ভড `TRASH_VIRTUAL_ID = "vf_trash"` + প্রতিটি ট্র্যাশড আইটেমের `trashedAt` ও `previousVirtualParentId` ম্যানিফেস্ট/Room-এ সংরক্ষণ করা যায়:
  - ইউজার Delete করলে তাৎক্ষণিক Telegram মেসেজ ডিলিট না করে ফাইলটি `vf_trash`-এ সরানো হবে এবং নিচে **`Moved to Trash · Undo`** snackbar দেখাবে।
  - `Collections` (অথবা `All storage` / `Cloud Analysis`)-এ একটি `Trash` এন্ট্রি থাকবে যেখানে Restore (আসল ফোল্ডারে ফেরত), Delete forever, ও Empty Trash থাকবে।
  - ৩০ দিন পেরিয়ে গেলে ব্যাকগ্রাউন্ডে (WorkManager) স্থায়ীভাবে Telegram মেসেজ ডিলিট হবে।
  - Google Files-এর মতোই `Safe folder`-এর ভেতরে ডিলিট করলে সরাসরি স্থায়ী ডিলিট রাখা উচিত (যাতে গোপন ফাইল Trash-এ ফাঁস না হয়)।

#### ২. পূর্ণাঙ্গ Sort সিস্টেম (Asc/Desc + সব স্ক্রিনে উপস্থিতি) — `[P0]`
- **Google Files আচরণ:** `Name (A–Z / Z–A)`, `Date (Newest / Oldest)`, `Size (Largest / Smallest)` — সব লিস্টে।
- **MyCloud ম্যাপিং:**
  - `HomeViewModel.kt`-এ `SortOrder`-এর সাথে `SortDirection (ASC / DESC)` যোগ করা।
  - `HomeScreen.kt:751-783`-এ বর্তমানে `CategoryFolderTabsRow` (যার ভেতরে Sort বাটন আছে) শুধু ক্যাটাগরিতে দেখায়, **`Telegram Cloud` (`ALL_STORAGE`) ও ভার্চুয়াল ফোল্ডারের ভেতরে দেখায় না**। TopAppBar-এ (Search ও Grid/List বাটনের পাশে) সব ফাইল-লিস্ট মোডে (Categories, Telegram Cloud, Virtual Folders, Recents, এবং `StarredScreen.kt` ও `SecureStorageScreen.kt`-এ) একটি ধারাবাহিক Sort বাটন রাখা।

#### ৩. Recents-কে সব ফাইল টাইপে সম্প্রসারণ ও কুইক অ্যাকশন — `[P0]`
- **Google Files আচরণ:** সম্প্রতি যোগ/ডাউনলোড/খোলা সব ধরনের ফাইল (PDF, ডক, অডিও, APK, ছবি, ভিডিও) Recents-এ থাকে এবং কার্ড মেনুতে সরাসরি `Move to Safe folder` ও `Trash` থাকে।
- **MyCloud ম্যাপিং:**
  - `HomeViewModel.kt:158-175` ও `303-312`-এ `mediaOnly` সীমাবদ্ধতা তুলে দিয়ে সব নন-এনক্রিপ্টেড ফাইল (`image/`, `video/`, `audio/`, `application/pdf`, ডকুমেন্ট, APK) সাপোর্ট করা। নতুন আপলোড করা বা সম্প্রতি খোলা (`recordFileOpened`) ও ডাউনলোড করা ফাইলগুলো Recents-এ দেখানো।
  - `RecentOpenedFileCard` (`HomeScreen.kt:1826-1855`)-এর ওভারফ্লো মেনুতে `Move to Safe folder` ও `Move to Trash` যোগ করা।
  - ভিজ্যুয়াল পোলিশ হিসেবে (P2) M3 Expressive-ধাঁচের বড় প্রথম কার্ড/মাল্টি-ব্রাউজ ক্যারোসেল অনুভব দেওয়া যেতে পারে।

#### ৪. ডুয়াল Share (Android System Share / Quick Share + Telegram Share) — `[P0]`
- **Google Files আচরণ:** যেকোনো ফাইল লিস্ট, গ্রিড বা মাল্টি-সিলেক্ট থেকে সরাসরি Android System Share Sheet (যাতে Quick Share, WhatsApp, Gmail, Bluetooth সব থাকে) ওপেন হয়।
- **MyCloud ম্যাপিং:**
  - `FileSharingHelper.shareFile()` ইতিমধ্যেই কোডে আছে (`FileSharingHelper.kt:34`), কিন্তু `HomeScreen.kt`-এ `Share` চাপলে শুধু Telegram ফোন নম্বর ডায়ালগ (`ShareDialog`) খোলে!
  - `Share` ট্যাপ করলে একটি পরিষ্কার বটম-শিট/ডায়ালগে ২টি অপশন দেওয়া:
    1. **Share via Apps / Quick Share (Android Share Sheet):** ফাইলটি লোকালি ডাউনলোড করা থাকলে সাথে সাথে `FileSharingHelper.shareFile()` চালাবে; ক্লাউড-অনলি হলে এক ট্যাপে ডাউনলোড করে শেয়ার শিট ওপেন করবে।
    2. **Share via Telegram (MyCloud-এর বিদ্যমান ফিচার):** ফোন নম্বরে সরাসরি Telegram-এ ফরওয়ার্ড করা (ক্লাউড-টু-ক্লাউড, ডাউনলোড ছাড়াই!)।

#### ৫. Safe Folder UX প্যারিটি (`Move to Safe folder`, `Hide Safe folder`, অরিজিনাল ফোল্ডার রিস্টোর) — `[P1]`
- **Google Files আচরণ:** যেকোনো ফাইলের মেনু থেকেই `Move to Safe folder`; Collections মেনু থেকে `Hide Safe folder` / `Show Safe folder`; বের করলে আগের ফোল্ডারে ফেরত যাওয়া।
- **MyCloud ম্যাপিং:**
  - `DriveItemMenu` (`FilePresentation.kt`) ও `HomeScreen`-এর মাল্টি-সিলেক্ট বারে `Move to Safe folder` যোগ করা (PIN না থাকলে Create PIN ডায়ালগ, থাকলে কনফার্ম করে `setCloudItemsSafeState(ids, true)` চালানো)।
  - `HomeScreen`-এর `Collections` হেডারের ডান পাশে ৩-ডট মেনুতে `Hide Safe folder` / `Show Safe folder` টগল দেওয়া। এটি MyCloud-এর বিদ্যমান **Home বটম-ট্যাবে লং-প্রেস করে Safe Folder খোলার** (`NavGraph.kt:260`) শর্টকাটের সাথে অসাধারণভাবে মানিয়ে যাবে!
  - `DriveRepository.setCloudItemsSafeState()`-এ হাইড করার সময় ফাইলের পূর্বের `virtualParentId` সংরক্ষণ করা, যাতে Unhide (`Move out of Safe folder`) করলে ফাইলটি সবসময় রুট `"0"`-এ না গিয়ে তার আসল ভার্চুয়াল ফোল্ডারে ফিরে যায়।
  - `SettingsScreen.kt`-এর `Security` সেকশনে `Safe folder` সেটিংসের একটি সরাসরি এন্ট্রি যোগ করা (Change PIN / Lock settings / সতর্কতাসহ Reset Safe folder)।
  - `SecureStorageScreen.kt`-এ Grid/List টগল যোগ করা।

#### ৬. ইউনিফাইড "Clean / Cloud Analysis" হাব (Google Files Clean-এর ক্লাউড সংস্করণ) — `[P1]`
- **Google Files আচরণ:** `Clean` স্ক্রিনে অ্যাকশনেবল কার্ড আকারে স্টোরেজ ফ্রি-আপ করার সুযোগ।
- **MyCloud ম্যাপিং:** MyCloud-এর হোমে `All storage`-এর ভেতর ইতিমধ্যেই **`Cloud Analysis`** কার্ড আছে, আর ব্যাকএন্ডে `CloudAnalysisScreen`, `StorageAnalyzerScreen`, `DuplicateFinderScreen`, `CacheDetailsScreen`, ও `BackupHealthScreen` তৈরি করা আছে। এগুলোকে `Cloud Analysis` কার্ডের অধীনে একটি ইউনিফাইড **Clean & Analyze** হাব স্ক্রিনে কার্ড আকারে সাজালে Google Files-এর Clean অভিজ্ঞতা ১০০% ক্লাউড-উপযোগী হয়ে উঠবে:
  1. **Local Cache (ফোনের জায়গা খালি করুন):** Google Files-এর `Junk files` কার্ডের ক্লাউড সমতুল্য — এক ট্যাপে TDLib ক্যাশ ও থাম্বনেইল ক্লিয়ার (`CacheDetailsScreen` সংযুক্ত), স্পষ্ট বার্তাসহ যে *"ক্লাউড ফাইল নিরাপদ থাকবে"*।
  2. **Downloaded Offline Copies (ফোন থেকে লোকাল কপি সরান):** যেসব ক্লাউড ফাইল ফোনে ডাউনলোড হয়ে জায়গা দখল করে আছে, সেগুলোর লোকাল কপি মুছে শুধু ক্লাউডে রাখার কুইক-ক্লিন কার্ড।
  3. **Cloud Duplicates:** `DuplicateFinderScreen`-এর রিক্লেইমেবল সাইজ সরাসরি কার্ডে দেখিয়ে এক ট্যাপে ওপেন করা।
  4. **Large Cloud Files:** `StorageAnalyzerScreen`-এর বড় ফাইলগুলোর তালিকা + মাল্টি-সিলেক্ট করে `Move to Trash` করার সুবিধা।
  5. **Old Screenshots in Cloud:** ফাইলের নামের প্যাটার্ন (`screenshot*`) ও `createdAt` (>30 দিন) দেখে কোনো ডাউনলোড ছাড়াই মেটাডেটা থেকে সাজেশন কার্ড।
  6. **Backup Health:** পেন্ডিং বা ফেইল্ড অটো-ব্যাকআপ আইটেম দেখানোর কার্ড (`BackupHealthScreen` সংযুক্ত)।

#### ৭. File Info, Multi-Select, Starred ও Move/Copy পোলিশ — `[P1]`
- **`InfoDialog` আপগ্রেড (`HomeScreen.kt:2312`, `PreviewScreen.kt:359`):** `createdAt` তারিখ ও সময়, কোন ভার্চুয়াল ফোল্ডারে আছে (`Location`), লোকাল ক্যাশ স্ট্যাটাস/পাথ, ও `isStarred` তথ্য যোগ করা; এবং ডায়ালগের `Cancel` বাটনকে `Close` করা।
- **Multi-Select প্যারিটি:** `HomeScreen`-এর সিলেকশন বারে `Star/Unstar`, `Move to Safe folder`, ও `Share` যোগ করা। `StarredScreen.kt`-এ বাল্ক `Remove from starred`, `Delete/Trash`, `Move`, `Rename`, `Sort`, ও `Search` সাপোর্ট আনা।
- **Move ডায়ালগে `New folder` (`HomeScreen.kt:2346`):** `MoveToFolderDialog`-এর ভেতরেই `Create new folder` অপশন যোগ করা (Google Files-এর `Add new folder` প্যাটার্ন)।
- **`DriveItemMenu`-তে `Open with` (`FilePresentation.kt`):** লোকালি ডাউনলোড করা নন-এনক্রিপ্টেড ফাইলের জন্য সরাসরি `Open with` অপশন (কোডে `FileSharingHelper.openFileExternally()` ইতিমধ্যেই আছে)।
- **ক্যাটাগরি সাইজ বাগ ফিক্স ও সাব-চিপস:**
  - `GoogleFilesDashboardSection`-এর `sizes` লুপে (`HomeScreen.kt:1551`) `.apks` এবং `.xapk` যোগ করা যাতে `HomeViewModel.isAppFile()`-এর সাথে ১০০% মেলে।
  - `Downloads` ক্যাটাগরির সাবটাইটেল/টুলটিপে স্পষ্ট করা যে এগুলো *"Offline / Downloaded from Cloud"* এবং প্রতি ফাইলে "Remove local copy (keep in cloud)" অ্যাকশন রাখা।
  - `Documents` ক্যাটাগরিতে ভার্চুয়াল ফোল্ডার চিপের পাশাপাশি টাইপ চিপ (`All`, `PDF`, `Text`, `Archives`, `Office`) যোগ করা।

#### ৮. অতিরিক্ত উৎপাদনশীলতা ফিচার (পোলিশ ও ফিউচার) — `[P2]`
- **বিল্ট-ইন ডকুমেন্ট স্ক্যানার (ML Kit):** `+ New` বটম শিটে (`Folder`, `Upload`, `Camera`-র সাথে) `Scan Document` অপশন (`play-services-mlkit-document-scanner` দিয়ে) — স্ক্যান করে সরাসরি PDF হিসেবে Telegram Cloud-এ আপলোড হবে।
- **PDF Viewer উন্নতি (`PdfViewerScreen.kt` — মিডিয়া প্লেয়ার নয়):** পৃষ্ঠা নম্বর ইন্ডিকেটর (`Page 3 / 12`), `Share`, `Star`, `File info`, এবং সম্ভব হলে `Find in file` (টেক্সট সার্চ) যোগ করা।
- **ZIP ফাইল প্রিভিউ / আনজিপ:** লোকালি ডাউনলোড করা `.zip` ফাইলে ট্যাপ করলে ভেতরের ফাইলের তালিকা দেখানো এবং এক্সট্র্যাক্ট করে ক্লাউডে আপলোড বা ফোনে সেভ করার অপশন।
- **অ্যান্ড্রয়েড হোম স্ক্রিন লঞ্চার শর্টকাট:** MyCloud আইকনে লং-প্রেস করলে `Upload`, `Search`, `Downloads`, `Cloud Analysis` শর্টকাট।
- **সার্চ কনটেন্ট ইনডেক্স সম্প্রসারণ:** `ContentSearchIndexer.kt` বর্তমানে শুধু টেক্সট ফাইল (`.txt`, `.md`, `.json`, `.csv` ইত্যাদি) ইনডেক্স করে; ভবিষ্যতে লাইটওয়েট PDF টেক্সট এক্সট্র্যাক্টর যোগ করলে ডাউনলোড করা PDF-এর ভেতরের লেখাও সার্চ করা যাবে (এনক্রিপ্টেড ভল্ট ফাইল বরাবরের মতোই বাদ থাকবে)।

---

### ৫.২ MyCloud-এ যা যেমন আছে তেমনই রাখা উচিত (Keep As-Is)

নিচের অংশগুলো MyCloud-এর নিজস্ব শক্তি এবং ক্লাউড স্টোরেজ অ্যাপ হিসেবে Google Files-এর চেয়েও ভালোভাবে ডিজাইন করা — এগুলো বদলানো উচিত নয়:

1. **ভিডিও প্লেয়ার ও অডিও প্লেয়ার (হার্ড কনস্ট্রেইন্ট — সম্পূর্ণ অপরিবর্তিত):**  
   `ui/screens/preview/VideoPlayerScreen.kt` (যার মধ্যে `BackgroundAudioEngine` এবং `ZeroLagTdlibDataSource` রয়েছে) ও অডিও প্লেয়ার — **একেবারেই হাত দেওয়া যাবে না**।
2. **৩-ট্যাব বটম নেভিগেশন বার (`Home` / `Media` / `Settings`):**  
   Google Files বটম বার সরিয়েছে কারণ এর মূল কাজ শুধুই লোকাল ফাইল ব্রাউজ করা। কিন্তু MyCloud-এ ডেডিকেটেড `Media` গ্যালারি (`MediaScreen.kt` — Camera, Screenshots, Screen Recordings, WhatsApp, Facebook ও কাস্টম অ্যালবামসহ) এবং ক্লাউড-কেন্দ্রিক `Settings` থাকায় এই ৩টি ট্যাব ইউজারদের জন্য অনেক বেশি দ্রুত ও সুবিধাজনক। পাশাপাশি Home আইকনে লং-প্রেস করে Safe Folder খোলার শর্টকাটও দারুণ।
3. **টপ বারের `Upload` ও `Download` ট্রান্সফার পিল ও পপআপ (`UploadTransferBarItem`, `DownloadTransferBarItem`, `TransferPositionedPopup`):**  
   ক্লাউড ড্রাইভের জন্য রিয়েল-টাইম ট্রান্সফার পার্সেন্টেজ, পজ/রিজিউম/ক্যানসেল কন্ট্রোল অপরিহার্য (এবং ওনারের নির্ধারিত আইকন ম্যাপিং যেমন আছে তেমনই রাখা উচিত)।
4. **`+ New` FAB (Folder / Upload / Camera):**  
   Google Files-এর `Quick Share + Scan` পিলের বদলে MyCloud-এর `+ New` FAB ক্লাউড ড্রাইভ ওয়ার্কফ্লোর জন্য অনেক বেশি স্বাভাবিক।
5. **Vault 2.0 সিকিউরিটি ইঞ্জিন (`SecurityViewModel.kt`, `EncryptionManager.kt`):**  
   Argon2id কী ডেরিভেশন, র‍্যান্ডম পার-ভল্ট DEK, Keystore `CryptoObject` বায়োমেট্রিক আনলক, কনফিগারেবল অটো-লক টাইমার, ব্রুট-ফোর্স লকআউট, fail-closed `SecureSettings`, `FLAG_SECURE`, ও *"hiding is not encryption"* সৎ UX নোট — এগুলো Google Files-এর সাধারণ PIN/Pattern লকের চেয়েও প্রযুক্তিগতভাবে উন্নত।
6. **Smart Search FTS4 আর্কিটেকচার ও মাল্টি-ফিল্টার চিপস (`SmartSearch.kt`):**  
   Type + Size (`<1MB`, `1-100MB`, `>100MB`) + Date (`Today`, `This week`, `This month`) + Scope (`Everywhere`, `Current folder`) ফিল্টার চিপগুলো Google Files-এর চেয়েও বেশি কন্ট্রোল দেয়।
7. **ক্লাউড মেটাডেটা ব্যাকআপ/রিস্টোর, JSON এক্সপোর্ট/ইমপোর্ট, অটো-ব্যাকআপ ও স্প্লিট (>2 GB) ফাইল সাপোর্ট:**  
   Telegram ক্লাউডের ২ GB ফাইল লিমিট অতিক্রম করা (`splitFileMasters`), অটো-ব্যাকআপ (`MediaBackupWorker`, `BackupWorker`), `PendingOriginalDeleteWatcher` (ক্লাউডে কনফার্ম হওয়ার পরেই ফোন থেকে ডিলিট), এবং ক্যাশ সাইজ/এজ লিমিট — এগুলো MyCloud-এর কোর ইউনিক ভ্যালু; যেমন আছে তেমনই রাখা উচিত।
8. **বিল্ট-ইন Photo Editor (`PhotoEditorScreen` in `PreviewScreen.kt`) এবং ০-মিলিসেকেন্ড ইন-মেমোরি ক্যাটাগরি ফিল্টারিং (`HomeViewModel.kt`):**  
   ভল্ট প্রোটেকশনসহ (`allowPublicGallery = !currentFile.isEncrypted`) ফটো এডিটর এবং ফাস্ট ইন-মেমোরি স্টেট ম্যানেজমেন্ট অত্যন্ত কার্যকর।

---

### ৫.৩ যেসব ফিচার MyCloud-এ প্রযোজ্য নয় (Does NOT Apply — ক্লাউড বনাম লোকাল স্টোরেজ)

MyCloud-এর ফাইলগুলো **ফোনের লোকাল ফ্ল্যাশ স্টোরেজে নয়, বরং Telegram ক্লাউডে** সংরক্ষিত থাকে। এই মৌলিক পার্থক্যের কারণে Google Files-এর নিচের ফিচারগুলো MyCloud-এ প্রযোজ্য নয় বা ভুল অ্যাপ্রোচ হবে:

| Google Files ফিচার | কেন MyCloud-এ প্রযোজ্য নয় (ক্লাউড বনাম লোকাল ব্যাখ্যা) |
|---|---|
| **Junk files (অন্যান্য অ্যাপের সিস্টেম/ক্যাশ ক্লিনার)** | MyCloud একটি ক্লাউড ড্রাইভ, ফোন ক্লিনার নয়। Android Scoped Storage-এ অন্য অ্যাপের ক্যাশ মোছা সম্ভবও নয় এবং যুক্তিসঙ্গতও নয়। (শুধু MyCloud-এর **নিজস্ব** TDLib লোকাল ক্যাশ মোছা প্রযোজ্য, যা `CacheDetailsScreen`-এ ইতিমধ্যেই আছে।) |
| **Apps ক্যাটাগরিতে Installed apps / System apps / Unused apps আনইনস্টল** | Google Files ফোনে ইনস্টল করা অ্যাপ পরিচালনা করে (`Usage access` পারমিশন নিয়ে)। কিন্তু MyCloud-এর `Apps` ক্যাটাগরি হলো Telegram ক্লাউডে ব্যাকআপ রাখা **`.apk` / `.apks` / `.xapk` ফাইল**। ফোনের ইনস্টলড অ্যাপ লিস্ট বা আনইনস্টলার MyCloud-এ অপ্রাসঙ্গিক। |
| **Internal storage / SD card / USB OTG ফাইল এক্সপ্লোরার** | MyCloud-এর স্টোরেজ ব্যাকএন্ড হলো Telegram Cloud ও ভার্চুয়াল ফোল্ডার ম্যানিফেস্ট, ফোনের `/storage/emulated/0` বা এক্সটার্নাল SD/USB ড্রাইভ নয়। লোকাল ফাইল বাছার জন্য Android-এর সিস্টেম ফাইল পিকার (SAF) ব্যবহার করাই সঠিক। |
| **Show hidden files (dotfiles / `.nomedia`)** | POSIX ডটফাইল (`.filename`) লোকাল ফাইলসিস্টেমের ধারণা। Telegram ক্লাউড মেসেজে এই কনসেপ্ট নেই; MyCloud-এ ফাইল লুকানোর সঠিক মাধ্যম হলো `Safe folder`। |
| **Smart Storage (Google Photos ব্যাকআপ অটো-ডিলিট) ও Back up to Google Drive** | MyCloud নিজেই ইউজারের ক্লাউড ব্যাকআপ গন্তব্য (Telegram-এর মাধ্যমে) এবং Settings-এ ইতিমধ্যেই নিজস্ব `Auto-delete from phone after backup` ফিচার রয়েছে। |
| **অন-ডিভাইস ML Blurry photo / Memes / WhatsApp local folder cleaner** | Telegram ক্লাউডে থাকা শত শত বা হাজার হাজার আন-ডাউনলোডেড ছবি/ভিডিওতে ML ব্লার বা মিম ডিটেকশন চালাতে গেলে গিগাবাইট ডেটা ডাউনলোড করতে হবে — যা ব্যান্ডউইথ, ব্যাটারি ও লোকাল স্টোরেজ নষ্ট করবে। লোকাল WhatsApp ফোল্ডার ক্লিন করাও ক্লাউড ড্রাইভের কাজ নয়। |
| **নিজস্ব Quick Share / Wi-Fi Direct P2P ইঞ্জিন তৈরি** | Quick Share হলো Google Play Services-এর OS-লেভেল ফিচার। MyCloud-এর আলাদা P2P ট্রান্সফার প্রোটোকল বানানোর কোনো দরকার নেই — সিস্টেম `Intent.ACTION_SEND` (Share Sheet) ওপেন করলেই ইউজার সরাসরি Quick Share ব্যবহার করতে পারবেন। |
| **ক্লাউড-অনলি ফাইলে ১০০% অফলাইন ভিউ/কম্প্রেস/শেয়ার** | লোকাল স্টোরেজের মতো ইন্টারনেট ছাড়া ক্লাউড-অনলি ফাইল ওপেন, ZIP বা শেয়ার করা সম্ভব নয়। শুধু আগে ডাউনলোড/ক্যাশ হওয়া ফাইলই অফলাইনে খোলা যাবে (এবং Room মেটাডেটা ব্রাউজ করা যাবে)। |
| **Gemini "Ask about this PDF" ও Circle to Search ইন-অ্যাপ ইন্টিগ্রেশন** | এগুলো Google-এর নিজস্ব প্রোপ্রাইটারি Play Services / Gemini সাবস্ক্রিপশন-নির্ভর ফিচার; থার্ড-পার্টি অ্যাপে একইভাবে এমবেড করা যায় না (যদিও সাপোর্টেড Android ফোনে ইউজার OS-লেভেল Circle to Search যেকোনো স্ক্রিনেই ব্যবহার করতে পারেন)। |
| **Set audio file as ringtone** | লোকাল ডিভাইস ইউটিলিটি; ক্লাউড-অনলি অডিও ফাইলের ক্ষেত্রে প্রাসঙ্গিকতা খুব কম (এবং অডিও প্লেয়ার স্কোপের বাইরে)। |

---

## ৬. অগ্রাধিকারভিত্তিক বাস্তবায়ন রোডম্যাপ (P0 / P1 / P2)

ভবিষ্যতে কোড ইমপ্লিমেন্টেশন শুরু করলে নিচের ধাপে এগোনো সবচেয়ে কার্যকর হবে (প্লেয়ার কোড সম্পূর্ণ অস্পৃশ্য রেখে):

| অগ্রাধিকার | কাজ | সংশ্লিষ্ট ফাইল (ভবিষ্যৎ কাজের রেফারেন্স) |
|---|---|---|
| **P0 (সবচেয়ে জরুরি)** | ১. ৩০ দিনের ভার্চুয়াল ক্লাউড `Trash` (`vf_trash`) + Restore + `Undo` snackbar | `DriveRepository.kt`, `ManifestModels.kt`, `HomeViewModel.kt`, `HomeScreen.kt`, `NavGraph.kt` |
| **P0** | ২. পূর্ণাঙ্গ `Sort` (Asc/Desc) এবং `Telegram Cloud`, Virtual Folders ও `StarredScreen`-এ Sort বাটন যুক্ত করা | `HomeViewModel.kt`, `HomeScreen.kt`, `StarredScreen.kt`, `StarredViewModel.kt` |
| **P0** | ৩. `Recents`-এ সব ফাইল টাইপ (PDF, Docs, Audio, APK) সাপোর্ট + ওভারফ্লো মেনুতে `Move to Safe folder` ও `Trash` | `HomeViewModel.kt`, `HomeScreen.kt` |
| **P0** | ৪. ফাইল লিস্ট ও Recents-এ ডুয়াল Share (Android System Share / Quick Share + Telegram Share) | `HomeScreen.kt`, `StarredScreen.kt`, `FileSharingHelper.kt` |
| **P1 (উচ্চ গুরুত্ব)** | ৫. `DriveItemMenu` ও মাল্টি-সিলেক্টে `Move to Safe folder` + `Collections`-এ `Hide Safe folder` টগল + Unhide করলে আসল ফোল্ডারে ফেরত + `Settings`-এ Safe folder লিংক | `FilePresentation.kt`, `HomeScreen.kt`, `DriveRepository.kt`, `SecureStorageScreen.kt`, `SettingsScreen.kt` |
| **P1** | ৬. ইউনিফাইড **Clean / Cloud Analysis** হাব (Local Cache + Downloaded Copies Cleanup + Cloud Duplicates + Large Cloud Files + Old Screenshots + Backup Health) | `CloudAnalysisScreen.kt`, `StorageAnalyzerScreen.kt`, `DuplicateFinderScreen.kt`, `CacheDetailsScreen.kt` |
| **P1** | ৭. `InfoDialog` আপগ্রেড (`createdAt`, লোকেশন, `Close` বাটন), `MoveToFolderDialog`-এ inline `New folder`, `DriveItemMenu`-তে `Open with`, `StarredScreen` মাল্টি-সিলেক্ট প্যারিটি, এবং `sizes` লুপে `.apks`/`.xapk` ফিক্স | `HomeScreen.kt`, `FilePresentation.kt`, `StarredScreen.kt`, `PreviewScreen.kt` |
| **P2 (ভ্যালু-অ্যাড পোলিশ)** | ৮. `+ New` শিটে ML Kit Document Scanner, `PdfViewerScreen`-এ page indicator/Share/Star/Find, ডাউনলোডেড `.zip` এক্সট্র্যাক্ট, `Documents` সাব-টাইপ চিপস, এবং হোম স্ক্রিন লঞ্চার শর্টকাট | `HomeScreen.kt`, `PdfViewerScreen.kt`, `AndroidManifest.xml` |

---

## ৭. তথ্যসূত্র (Sources)

এই বিশ্লেষণে ব্যবহৃত অফিশিয়াল ও নির্ভরযোগ্য পাবলিক সোর্সসমূহ (সবকিছু ওয়েব রিসার্চের মাধ্যমে যাচাইকৃত):

1. **Google Play Store — Files by Google (`com.google.android.apps.nbu.files`):**  
   https://play.google.com/store/apps/details?id=com.google.android.apps.nbu.files&hl=en (আপডেট: নভেম্বর ২০২৬)
2. **Google Support — Files by Google Help Center (অফিশিয়াল ডকুমেন্টেশন):**
   - How to use Files by Google: https://support.google.com/files/answer/9848742?hl=en
   - View your files & Sort / Grid-List: https://support.google.com/files/answer/9765314?hl=en
   - Search for a file & Smart Search: https://support.google.com/files/answer/9765316?hl=en-GB
   - Protect your files with Safe folder: https://support.google.com/files/answer/9935264?hl=en
   - Manage your starred files: https://support.google.com/files/answer/10317313?hl=en-GB
   - Move files to Trash & restore files from Trash: https://support.google.com/files/answer/10607740?hl=en
   - Share your files with Quick Share on Files by Google: https://support.google.com/files/answer/15685428?hl=en
   - Open, manage & edit PDFs in Files by Google: https://support.google.com/files/answer/15949407?hl=en
   - How to scan documents with Files by Google: https://support.google.com/files/answer/15598575?hl=en
   - Compress your files (ZIP): https://support.google.com/files/answer/15679548?hl=en
   - Unzip your files: https://support.google.com/files/answer/9048509?hl=en
   - Clear your junk files: https://support.google.com/files/answer/9713869?hl=en
   - Delete duplicate files: https://support.google.com/files/answer/9764075?hl=en
   - Delete large files: https://support.google.com/files/answer/10434652?hl=en
   - Delete unused apps and free up space: https://support.google.com/files/answer/9765112?hl=en
   - Delete your screenshots (Old screenshots): https://support.google.com/files/answer/9808842?hl=en-YE
   - Delete suggested pictures (Blurry / Low resolution / Dark & Bright): https://support.google.com/files/answer/11544776?hl=en
   - Delete memes: https://support.google.com/files/answer/10436680?hl=en
   - Delete downloaded files: https://support.google.com/files/answer/9764708?hl=en
   - Delete backed-up photos automatically (Smart Storage): https://support.google.com/files/answer/10862356?hl=en-GB
   - Get notifications to free up space: https://support.google.com/files/answer/9747186?hl=en
   - View file information: https://support.google.com/files/answer/9765018?hl=en
   - Copy / Move files to new/existing folders: https://support.google.com/files/answer/9808835?hl=en
   - Rename a file / Rename a folder: https://support.google.com/files/answer/9746888?hl=en এবং https://support.google.com/files/answer/9764912?hl=en
   - Save files to SD card / Use USB storage devices: https://support.google.com/files/answer/9321529?hl=en এবং https://support.google.com/files/answer/9301516?hl=en
   - Back up to Google Drive: https://support.google.com/files/answer/9849042?hl=en
   - Add shortcuts to the home screen (Clean / Downloads): https://support.google.com/files/answer/12327643?hl=en
3. **9to5Google — ফিচার ও UI আপডেট কভারেজ:**
   - Files by Google redesign removes bottom bar (Feb 2024): https://9to5google.com/2024/02/06/files-google-redesign-bottom-bar/
   - Files by Google gets new PDF viewer on Android (Dec 2024): https://9to5google.com/2024/12/16/files-by-google-pdf-viewer/
   - Files by Google will support Gemini's 'Ask about this PDF' & Recents Safe Folder menu (Dec 2024): https://9to5google.com/2024/12/20/files-by-google-gemini/
   - Files by Google M3 Expressive redesign: animated carousel, nav rail (Aug 2025): https://9to5google.com/2025/08/18/files-m3-expressive-redesign/
   - What Google Material 3 Expressive redesigns are rolling out (Nov 2025): https://9to5google.com/2025/11/17/google-material-3-expressive-redesign/
4. **Android Authority — APK টিয়ারডাউন ও স্টেবল রোলআউট বিশ্লেষণ:**
   - Material 3 Expressive APK teardown (May 2025): https://www.androidauthority.com/files-by-google-material-3-expressive-apk-teardown-3558907/
   - Search filter improvements APK teardown (Jul 2025): https://www.androidauthority.com/files-by-google-search-improvements-apk-teardown-3579220/
   - Built-in text file viewer APK teardown (Aug 2025): https://www.androidauthority.com/files-by-google-text-viewer-3585915/
   - Material 3 Expressive stable rollout (Aug 2025): https://www.androidauthority.com/files-by-google-material-3-expressive-3586696/
   - Document scanner JPEG/PDF/rename/location teardown (Jul 2026): https://www.androidauthority.com/files-by-google-document-scanner-apk-teardown-3693113/
5. **অন্যান্য নির্ভরযোগ্য টেক রিপোর্ট ও রেফারেন্স:**
   - Wikipedia — Files (Google) (v1.13298 Build 1022130352, Nov 2026): https://en.wikipedia.org/wiki/Files_(Google)
   - Android Central — Smart Search features: https://www.androidcentral.com/apps-software/files-by-google-smart-search-features
   - Gadget Hacks — Files by Google vs Google One swipe-to-delete clarification (Nov 2026): https://android.gadgethacks.com/news/files-by-google-swipe-to-delete-large-files-whats-real/
   - BigGo Finance — Google Drive & Files by Google AI batch document scanner (May 2026): https://finance.biggo.com/news/202605300022_Google_Drive_scanner_redesign_on-device_AI_batch_scanning
6. **MyCloud কোডবেস (v2.0.301, commit `0638aef`):**  
   `HomeScreen.kt`, `HomeViewModel.kt`, `FilePresentation.kt`, `NavGraph.kt`, `StarredScreen.kt`, `SecureStorageScreen.kt`, `SecurityViewModel.kt`, `CloudAnalysisScreen.kt`, `StorageAnalyzerScreen.kt`, `DuplicateFinderScreen.kt`, `CacheDetailsScreen.kt`, `SettingsScreen.kt`, `SmartSearch.kt`, `ContentSearchIndexer.kt`, `FileSharingHelper.kt`, `PreviewScreen.kt`, `PdfViewerScreen.kt`, `TextViewerScreen.kt`, `MediaScreen.kt`, `DriveRepository.kt`।
