# Wandice architecture · v1

- Date: 2026-12-10 · Task: WD-24 · Builds on [intent v2](../intent/2026-12-08-intent-v2.md) (R-01…R-24) and [product v1](../product/2026-12-10-product-v1.md) (P-01…P-21).
- Status: **confirmed** A-01…A-09, each by the owner on 2026-12-11 (words quoted under each decision). Nothing has been installed, signed up for or called yet.
- Answers: Q-16 (A-01, A-02), Q-17 (A-03…A-05, A-08), Q-20 (A-06), Q-22 (A-07). Q-32 and Q-33 are checked in the first build (section 4).

## 1. Starting facts

These shape every choice below.

- **Who builds it.** One developer on a Windows PC with no Mac. Node.js and Java 24 are installed; Android Studio and the Android SDK are not.
- **Who uses v1.** Friends on a trial, not a store launch (intent section 3). The app can be installed directly; no app store is needed yet.
- **Where it must work.** Kuala Lumpur and Guilin (R-10, Q-09), so both outside and inside mainland China.
- **Google does not work in mainland China**, and a Chinese SIM roaming abroad most likely sends its data back through China, so Google stays blocked there too (inferred from how roaming works; no direct test found). Amap (高德) is the strong source inside mainland China; its coverage abroad is not confirmed.
- **Paid APIs.** Google and Amap both need an account; Google also needs a billing account with a card. Signing up and each paid call need the owner's approval (AGENTS.md).

## 2. The system in one picture

```mermaid
flowchart LR
  app[Phone app] -- "start point in mainland China" --> amap[Amap search, called from the app]
  app -- "start point elsewhere" --> proxy[Our place service, outside mainland China]
  proxy --> google[Google Places]
  app -- "only when logged in" --> sync[Account and liked-place sync]
  app --- local[(On this phone: settings, start points, liked places, cards seen)]
```

Reading: the app keeps everything on the phone by default. To draw places it asks Amap directly when the start point is in mainland China, and otherwise asks our own small place service, which holds the Google key and talks to Google for it. Only a logged-in user's liked places go to the cloud.

## 3. Decisions

Each decision: context, options, decision, consequences.

### A-01 · Platform: Android only; no iPhone version planned (Q-16)

- Context: no Mac. Building for iPhone needs macOS and Xcode, or a cloud build service, plus an Apple Developer account (USD 99 a year) to install on friends' phones. Android apps can be built on Windows and installed directly from a file.
- Options: (a) Android first; (b) iPhone first; (c) both at once.
- Decision: **Android only.** First accepted as "Android first" (2026-12-11, "先做 Android"); narrowed the same day when the owner chose native Kotlin (A-02) and said an iPhone version is not needed ("我们不做iphone版的也行"). If one is wanted later, Compose Multiplatform can share part of the Kotlin code, but building it still needs a Mac.
- Owner: accepted 2026-12-11 ("可以").
- Consequences: trial friends with iPhones cannot join. Worth asking in the trial invitation who has which phone.

### A-02 · App framework: native Kotlin with Jetpack Compose (Q-16)

- Context: Android only (A-01); heavy custom gestures and animation (card swipes P-04, the quarter wheel P-10, the pinch circle P-09); two colour styles switched at once (R-24); Amap and Google maps and place search.
- Options:
  - (a) React Native + Expo: one TypeScript codebase, iPhone later by cloud build, over-the-air updates. Amap comes only from a community package (expo-gaode-map, active in November 2026 but kept by one person).
  - (b) Flutter: very good for custom animation; Amap's official Flutter plugin has not been maintained for years.
  - (c) Native Kotlin with Jetpack Compose: official Android SDKs from both Amap and Google; direct access to system gestures and haptics; Compose themes fit the two colour styles.
- Decision: **(c) Kotlin + Jetpack Compose.** First proposed as (a); the owner chose (c) after weighing the one-person Amap package against an iPhone version that is not needed.
- Owner: accepted 2026-12-11 ("可以").
- Consequences:
  - Only Android Studio is installed (it carries its own Java); install approval needed.
  - No over-the-air updates: the app checks for a newer version when opened and offers to download it.
  - Two languages: Kotlin for the app, TypeScript for the small place service on Supabase (A-05).

### A-03 · Place data: screened sources, one main source per region (Q-17)

- Context: R-01, R-02, R-04, R-07 and R-10 need nearby places with a photo, and ideally rating, cost and opening hours, in both Guilin and Kuala Lumpur. "Map" here means two separate things: the **place data** behind the cards, and the **map display** on the map page (A-08). This decision is about place data.

#### Screening method

The owner's three tests, applied in order; a source that fails one stops there.

1. **Can we reach it?** Three parts: (a) phones in mainland China reach it; (b) phones abroad reach it, including Chinese SIMs roaming (their data most likely leaves through China); (c) one person can sign up for it. Our place service (A-05) can call a source for the phone, which solves (b) but not (a).
2. **Can we use it for free?** The free allowance covers the trial (about 600 cards a month, section 5), and the terms allow a free app run by one person. A card on file is acceptable if a spending cap can be set.
3. **Can we get its photos?** The source's own API returns photo URLs that we may show in the app. Photos copied from websites or other apps do not count: that breaks their terms and copyright.

Then, among the sources that pass, rank by: rating, cost and opening hours (R-04, R-02); Chinese names (R-21); coverage of our categories (R-07: meals and 耍起); and how many sources we must maintain.

#### Results (checked 2026-12-10 and 2026-12-11)

| Source | 1 Reach | 2 Free | 3 Photos | Other fields | Verdict |
|---|---|---|---|---|---|
| Amap 高德 | ✅ mainland; abroad unconfirmed | ✅ personal 5,000 searches a month for one year; licence for a free personal app unconfirmed | ✅ `photos` | rating and 人均 for food, hotels, sights, cinemas; no hours field found | **pass: main source in mainland China** |
| Baidu 百度 | ✅ mainland; abroad only for licensed companies | ⚠️ personal 100 searches a day (about 3,000 a month) | ❓ doc page not readable; check with one free test call | rating, price, hours unconfirmed | **possible second source in mainland China** |
| Tencent 腾讯 | ✅ mainland; abroad has an overseas search | ✅ personal 200 a day, "for personal learning" | ❌ no photo field documented | no rating, cost or hours | fail (good for map display only) |
| Dianping 大众点评 / Meituan | ❌ no open API for outside apps | — | — | — | fail |
| Tianditu 天地图 | ✅ | ✅ | ❌ no photos or ratings | — | fail |
| Google Places | ❌ mainland; ✅ abroad, via our service for roaming SIMs | ✅ free monthly allowance per item (1,000 searches with rating and hours, 1,000 photos); card needed, spending cap possible | ✅ with the photographer's credit | rating, price level, hours, Chinese names and summaries | **pass: main source outside mainland China** |
| Tripadvisor | ✅ abroad via our service | ✅ 5,000 calls a month, card needed; reports say the old API ends 31 Aug 2026 and its successor gives 1,000 free calls (unconfirmed) | ✅ up to 5 photos a place | rating; restaurants, sights and hotels only | **possible second source abroad** |
| Foursquare | ✅ via our service | ⚠️ 500 free basic calls a month | ❌ photos and hours are paid-only (USD 18.75 per 1,000) | — | fail on test 3 |
| Yelp | ✅ via our service | ❌ USD 229 a month after a 30-day trial | — | — | fail |
| Apple Maps server API | ✅ | ⚠️ free 25,000 a day but needs the USD 99 Apple membership | ❓ none documented | — | fail for now |
| Huawei Site Kit | ✅ | ❌ free coupon only for companies | ❓ | — | fail |
| Mapbox, HERE, TomTom, OpenStreetMap, Overture | ✅ | ✅ or cheap | ❌ no place photos (not rechecked today) | no ratings | fail (OpenStreetMap stays an option for map display) |

#### Decision

- **Main sources: Amap inside mainland China, Google Places outside.** The app carries a boundary of mainland China and picks the source from the start point, with no network call. The no-start-point world draw (P-13) uses Google with a fixed list of cities around the world.
- **Built for more sources.** Every source sits behind one adapter that turns its answer into our own place format (name, category, rating out of 5, cost, hours, photo, coordinates). Adding Baidu or Tripadvisor later is a new adapter, not a change to the app.
- **v1 uses one source per region.** Mixing two sources in one area means matching the same place across them (names and coordinates differ), two rating scales and two quotas to watch. Baidu and Tripadvisor are kept as second sources to switch on if the main one runs short of quota or photos in the trial.
- Owner: accepted 2026-12-11 ("可以，先接两家"): Amap and Google in v1, Baidu and Tripadvisor kept as second sources.

#### Consequences

- Cards in mainland China may show no opening hours; R-04 already allows places with unknown hours.
- Maps in mainland China use shifted coordinates (GCJ-02, and Baidu its own BD-09); the adapter converts all points to one system.
- Google may not be stored: only place IDs may be kept forever, coordinates up to 30 days, and names, photos and ratings must be fetched fresh. So liked places keep the place ID and fetch the name and photo again when shown.
- Photos from Google must show the photographer's credit; the card needs a small credit line (a DESIGN.md change, proposed separately).
- Before the trial: confirm Amap's terms for a free personal app, and Baidu's photo fields with one free test call (sign-up needs the owner's approval).

### A-04 · Random draw: random small circles of the range, no search words (R-01, R-04, P-20)

- Context: one Google search returns at most 20 places, ranked by popularity unless told otherwise. Taking the top 20 would bring back the "everyone goes there" problem the product exists to avoid. Searches are also the scarcest free item (about 1,000 a month), so each one should yield as many cards as possible. Which places come back must not depend on the user's language or on search words.
- Earlier versions (replaced): a random point per draw (about 5 cards per two searches); then Text Search in squares with a fixed English word per category. The owner asked whether English and local-language words would also give different places; they could, and Text Search takes only one place type per search, while 耍起 spans many.
- Decision:
  1. **Nearby Search, no words.** Google's Nearby Search takes no search text: places are chosen only by type (`includedTypes`, up to 50 types, so 耍起 and 全部 are one search each), by a circle (`locationRestriction`) and by distance order (`rankPreference`). The language setting (`languageCode`) only sets the language of the answer, which is Chinese.
  2. **Small circles, not random points.** The range is covered by small circles sized to how dense the area is. They are visited in random order, each searched once per session: no search is spent on an area already covered.
  3. **Split full circles.** Nearby Search has no next page: a circle that comes back with the full 20 may hold more, so it is split into smaller circles that are searched later. Every place in range can therefore be reached, whatever its ranking.
  4. **Use the whole answer.** The places from one search are filtered on the phone (rated 3.0 or above, open now when hours are known), shuffled and shown one by one before the next circle is searched; the app keeps the next card and its photo ready.
  5. **Original names only when needed.** When a name comes back as a Chinese translation of a place outside Chinese-speaking regions, the app fetches the original name for that one card (Place Details, a separate free allowance of 5,000 a month).
  6. **Photos only for cards shown** (the current one and the next), never for the whole batch.
  7. **Fallbacks** (R-04, P-20): places below 3.0 and unrated places from the same searches are kept aside and shown only after every place rated 3.0 or above in range; then the end card. No extra searches are needed for this round. Amap works the same way with its own circle search and types.
- Consequences:
  - Google cannot filter by rating in Nearby Search, so some places in each answer are set aside: roughly 12 to 15 usable cards per search. The trial's 600 cards a month need about 40 to 50 searches instead of about 240. Photos (1,000 free a month) become the first limit, at about 1,000 cards a month.
  - "Every place in range has been shown" (P-20) becomes exact for what Google holds: every circle searched and every full one split.
  - Google content from a search is used only during the session and never stored, as its terms require.
  - The test app checks, on a few real circles in Kuala Lumpur and Berlin, that the same circle gives the same places with Chinese and with the local language as the answer language.
- Owner: accepted 2026-12-11 ("可以"), keeping R-04 as it is ("保持现在的规则").

### A-05 · Our place service: a small server outside mainland China (Q-17, R-12)

- Context: the Google key must not sit inside the app, where anyone can copy it and run up the bill; and roaming Chinese SIMs may not reach Google directly.
- Decision: a small server function in Singapore (same provider as A-07) that receives a start point, radius, category and language, calls Google, and returns trimmed place data and photos. It keeps no log of coordinates (R-12), only counts. Amap is called from the app directly, with a key locked to the app's signature, so users in mainland China never depend on a server abroad.
- Consequences: whether this server is reachable from a Chinese SIM roaming abroad is unverified; the trial in Kuala Lumpur with a Chinese SIM is the test.
- Owner: accepted 2026-12-11 with A-07 ("就用 Supabase"): the place service runs as a Supabase server function in Singapore.

### A-06 · Translation: no separate translation service in v1 (Q-20)

- Context: R-21 and P-14 need the local name plus a Chinese name, and a Chinese introduction. P-14 already rules out machine-translated names.
- Decision: search Google by place type with no search words, and ask for the answer in Chinese (A-04). Google returns its own Chinese name when it has one, and the original otherwise, which is what P-14 asks for. When the name is a Chinese translation of a place outside Chinese-speaking regions, the app fetches the original name for that one card (A-04). Introductions use Google's own Chinese summary when it exists; otherwise the card shows the category in words (P-03). Amap places in mainland China are already in Chinese.
- Options left out: DeepL or Google Translate (both about 500,000 free characters a month) would add machine-translated introductions; not needed for v1.
- Consequences: one extra lookup for cards whose name was translated; Chinese summaries are missing for many places, so many cards show the category stand-in.
- Owner: accepted 2026-12-11 ("可以"); machine translation of introductions is reconsidered after the trial.

### A-07 · Accounts and sync: Supabase in Singapore, email code login (Q-22, R-12, R-22, R-23)

- Context: login is optional (R-22); a logged-in user's liked places and folders sync across phones; nobody else may see them (R-12).
- Options:
  - (a) Supabase: login, database and server functions in one place; free plan covers 50,000 monthly users and a 500 MB database; free projects pause after a week without use (a trial must keep it awake or resume it). Reachability from mainland China not confirmed.
  - (b) Firebase: reported blocked in mainland China.
  - (c) A mainland Chinese cloud (Tencent, Alibaba): reachable in China, but needs a company or ICP filing and real-name steps.
- Decision: **(a) Supabase, Singapore region**, with login by a one-time code sent to an email address (free; phone SMS costs money and WeChat login needs a company account).
- Protection: each row belongs to one account and the database itself refuses reads and writes from any other account (row-level security); the cloud holds only place IDs, folder names and order, never a location or start point (P-08 keeps start points on the phone); all traffic is encrypted; no usage statistics (P-16).
- Consequences: login and sync may not work from mainland China; a test from Guilin decides whether (c) is needed later. Logging out removes local data (P-15).
- Owner: accepted 2026-12-11 ("就用 Supabase"), for both login and sync and the place service (A-05). Login by email code only (Q-39, "可以", 2026-12-11).

### A-08 · Maps on the map page and navigation (P-06, P-08, P-09)

- Decision: the map page uses Amap's map inside mainland China and Google's map elsewhere (Google: "All mobile usage of the Maps SDK for Android is unlimited", checked 2026-12-11; it still needs an API key on a project with billing turned on, and Street View, which we do not use, is billed); place-name search uses each source's search suggestions. Navigation (P-06) hands the place to map apps installed on the phone, with no API cost.
- Consequences: two map components behind one map page; the pin and circle (P-09) are drawn by us on top, so they look the same on both.
- Fallback abroad: MapLibre with OpenFreeMap (free, no key). Google's map display on Android is unlimited, so the reason to switch would be cost or style, not running out. Google's terms limit the switch: Places content may be used "without a corresponding Google Map" (15.1) but "must not" be used "in conjunction with a non-Google map" (15.2). So on a MapLibre map, place-name search must come from an OpenStreetMap-based search instead of Google, and no Google place may be pinned on it; the cards, which show no map, may keep Google data.
- To keep the switch cheap: the app talks to the map only through our own map interface (show map, move centre, draw pin and circle, search a place name); all coordinates inside the app are in one system; nothing Google-specific is stored for the map page.
- Owner: accepted 2026-12-11 ("先接谷歌和高德"), with MapLibre and OpenStreetMap as the fallback abroad.

### A-09 · Built to switch providers

- Context: v1 starts on Amap, Google and Supabase, with second sources and a map fallback named in A-03 and A-08. Switching should touch one layer, not the whole app.
- Decision:
  1. **One adapter per place source.** Each turns its answer into our own place format (name, category, rating out of 5, cost, hours, photo, coordinates). The app reads only that format; a new source is a new adapter.
  2. **Our own map interface.** Pages only ask it to show the map, move the centre, draw the pin and circle, and search a place name. Which map sits behind it (Amap, Google, MapLibre) is decided inside it.
  3. **One coordinate system inside the app** (WGS-84). Amap's GCJ-02 (and Baidu's BD-09, if added) are converted where data enters and leaves those adapters.
  4. **We draw the pin, circle and cards ourselves**, never a provider's own markers or pop-ups, so the look stays the same after a switch.
  5. **Liked places store only the source and its place ID**; names and photos are fetched fresh when shown (also required by Google's terms). After a switch, old liked places are still found through their source.
  6. **Keys and limits live on the server** where they can: the Google key and its daily caps sit in the place service (A-05), so switching providers or changing limits needs no new app. The Amap key has to be in the app, locked to the app's signature; its quota is managed in Amap's console. New app versions reach trial phones through the app's own version check (A-02).
- Owner: accepted 2026-12-11 ("我觉得这些提议不错").

## 4. Checks after the platform choice

- **Q-32, swipe strip vs system gestures.** On Android the system's pull-down starts at the very top edge, so the strip below the status bar (P-07) should not clash. The left and right card swipes (P-04) can clash with Android's back gesture from the screen edges; the card can claim a limited band of the edges from the system. Tested on a real phone in the first build.
- **Q-33, haptics.** Android gives light ticks, clicks and heavier taps, so the proposed haptics in the product doc can all be built; the choice of which ones stays with the owner.

## 5. Cost and first steps

Rough trial estimate: 20 friends, 30 cards each a month → about 40 to 50 Google searches (A-04), up to 600 original-name lookups and 600 photos a month. Google's free monthly allowance (about 1,000 searches and 1,000 photos at the rating-and-hours level) covers that, so the trial should cost USD 0 for Google; Amap's personal free quota is 5,000 searches a month for one year; Supabase free plan USD 0. Above the free allowance, Google costs about USD 35–40 per 1,000 searches and USD 7 per 1,000 photos; Amap about ¥30 per 10,000 searches. Whether a free personal Amap key is allowed for a free trial app (rather than its ¥50,000 a year licence) is not confirmed and must be checked before the trial.

First steps, each needing the owner's go-ahead where marked:
1. Install Android Studio (install approval).
2. A throwaway test app: Amap's official map with our own pin and circle on top, one Amap nearby search showing photo, rating and 人均, one swipeable card, on the emulator and one real phone.
3. Sign up for Google Maps Platform (with a spending cap), Amap (personal) and Supabase (sign-up and paid-API approval).
4. Build the place service and the first real card.

## 6. Open questions and risks

| ID | Question or risk | Affects | Decided by |
|---|---|---|---|
| Q-37 | Is the trial's Android-only start acceptable if some friends use iPhones? | A-01 | answered: yes; Android only (owner, 2026-12-11) |
| Q-38 | Is the approximate "every place shown" acceptable? | P-20 | answered: A-04 now makes it exact for what Google holds (2026-12-11) |
| Q-39 | Is email the only login method in v1? | A-07 | answered: yes, email code only; phone login reconsidered at launch (owner, 2026-12-11) |
| Risk | Amap coverage abroad, and whether its free personal key may be used in a free trial app | A-03 | check before the trial |
| Q-40 | Turn on Baidu and Tripadvisor as second sources in v1, or keep them for later? | A-03 | answered: later; v1 uses Amap and Google only (owner, 2026-12-11) |
| Risk | Whether Supabase (Singapore) is reachable from mainland China and from Chinese SIMs roaming abroad | A-05, A-07 | test from Guilin and Kuala Lumpur |

## 7. Sources (checked 2026-12-10 and 2026-12-11)

- Google search parameters: [Text Search (New)](https://developers.google.com/maps/documentation/places/web-service/text-search), [Nearby Search (New)](https://developers.google.com/maps/documentation/places/web-service/nearby-search).
- Google Places pricing and SKUs: [pricing list](https://developers.google.com/maps/billing-and-pricing/pricing), [Places usage and billing](https://developers.google.com/maps/documentation/places/web-service/usage-and-billing), [Places policies](https://developers.google.com/maps/documentation/places/web-service/policies) (storage rules).
- Amap: [quotas and licence](https://lbs.amap.com/upgrade), [licence change](https://lbs.amap.com/commercial), [POI search fields](https://lbs.amap.com/api/webservice/guide/api-advanced/search).
- Baidu: [developer quotas](https://lbsyun.baidu.com/solutions/privilege), [quota packs](https://lbsyun.baidu.com/cashier/quota).
- Tencent: [quotas](https://lbs.qq.com/dev/console/quotaImprove), [place search fields](https://lbs.qq.com/service/webService/webServiceGuide/search/webServiceSearch), [overseas search](https://lbs.qq.com/service/webService/webServiceGuide/Overseas/webServiceSearch).
- Other sources: [Tripadvisor Content API FAQ](https://tripadvisor-content-api.readme.io/reference/faq), [Foursquare pricing](https://foursquare.com/pricing/), [Foursquare changes](https://docs.foursquare.com/developer/reference/upcoming-changes), [Yelp Places API](https://business.yelp.com/data/products/places-api/), [Huawei pricing](https://developer.huawei.com/consumer/en/hms/price), [Apple Maps Server API](https://developer.apple.com/documentation/applemapsserverapi).
- Translation: [DeepL API Free](https://support.deepl.com/hc/en-us/articles/360021200939-DeepL-API-Free), [Google Cloud Translation pricing](https://cloud.google.com/translation/pricing).
- Google terms, Places API 15.1 and 15.2: [Service Specific Terms](https://cloud.google.com/maps-platform/terms/maps-service-terms) (last modified 2026-12-09).
- Free map display: [OpenFreeMap](https://openfreemap.org), [OSM tile usage policy](https://operations.osmfoundation.org/policies/tiles/), [MapTiler plans](https://maptiler.com/cloud/plans).
- Google map display on Android: [Maps SDK for Android usage and billing](https://developers.google.com/maps/documentation/android-sdk/usage-and-billing).
- Accounts: [Supabase pricing](https://supabase.com/pricing), [Supabase on regional network blocks](https://supabase.com/blog/navigating-regional-network-blocks), [Firebase in China](https://appinchina.co/does-firebase-work-in-china) (a vendor source).
- Roaming through the home network: [NANOG thread](https://mailman.nanog.org/pipermail/nanog/2015-November/082402.html) (informal; no direct test of a Chinese SIM found).
