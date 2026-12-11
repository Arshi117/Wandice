# Wandice architecture · v1

- Date: 2026-12-10 · Task: WD-24 · Builds on [intent v2](../intent/2026-12-08-intent-v2.md) (R-01…R-24) and [product v1](../product/2026-12-10-product-v1.md) (P-01…P-21).
- Status: **confirmed** A-01…A-09, each by the owner on 2026-12-11 (words quoted under each decision). Revised the same day: outside mainland China, place data now comes from Tripadvisor and the map from MapLibre with OpenFreeMap, because Google's billing asks for a prepayment the owner cannot make ("用 Tripadvisor"). A-03, A-04, A-05, A-06 and A-08 carry the change.
- Done so far: Android Studio installed; Amap personal developer account certified; a Google Cloud project exists with no billing and is not used in v1. Nothing has been called yet.
- Answers: Q-16 (A-01, A-02), Q-17 (A-03…A-05, A-08), Q-20 (A-06), Q-22 (A-07). Q-32 and Q-33 are checked in the first build (section 4).

## 1. Starting facts

These shape every choice below.

- **Who builds it.** One developer on a Windows PC with no Mac. Node.js, Java 24 and Android Studio (with its own Java) are installed; the Android SDK is downloaded by Android Studio's first-run setup.
- **Who uses v1.** Friends on a trial, not a store launch (intent section 3). The app can be installed directly; no app store is needed yet.
- **Where it must work.** Kuala Lumpur and Guilin (R-10, Q-09), so both outside and inside mainland China.
- **Google does not work in mainland China**, and a Chinese SIM roaming abroad most likely sends its data back through China, so Google stays blocked there too (inferred from how roaming works; no direct test found). Amap (高德) is the strong source inside mainland China; its service abroad is sold separately from ¥12,000 (2026-12-11).
- **No budget for prepayment.** v1 runs only on free allowances. A card on file is acceptable when the provider takes no prepayment and a spending cap can be set; Google's billing asked the owner for a prepayment, so Google is not used in v1.
- **Paid APIs.** Signing up and each paid call need the owner's approval (AGENTS.md).

## 2. The system in one picture

```mermaid
flowchart LR
  app[Phone app] -- "start point in mainland China" --> amap[Amap search, called from the app]
  app -- "start point elsewhere" --> proxy[Our place service, outside mainland China]
  proxy --> ta[Tripadvisor Content API]
  app -- "only when logged in" --> sync[Account and liked-place sync]
  app --- local[(On this phone: settings, start points, liked places, cards seen)]
```

Reading: the app keeps everything on the phone by default. To draw places it asks Amap directly when the start point is in mainland China, and otherwise asks our own small place service, which holds the Tripadvisor key and talks to Tripadvisor for it. Only a logged-in user's liked places go to the cloud.

## 3. Decisions

Each decision: context, options, decision, consequences.

### A-01 · Platform: Android only; no iPhone version planned (Q-16)

- Context: no Mac. Building for iPhone needs macOS and Xcode, or a cloud build service, plus an Apple Developer account (USD 99 a year) to install on friends' phones. Android apps can be built on Windows and installed directly from a file.
- Options: (a) Android first; (b) iPhone first; (c) both at once.
- Decision: **Android only.** First accepted as "Android first" (2026-12-11, "先做 Android"); narrowed the same day when the owner chose native Kotlin (A-02) and said an iPhone version is not needed ("我们不做iphone版的也行"). If one is wanted later, Compose Multiplatform can share part of the Kotlin code, but building it still needs a Mac.
- Owner: accepted 2026-12-11 ("可以").
- Consequences: trial friends with iPhones cannot join. Worth asking in the trial invitation who has which phone.

### A-02 · App framework: native Kotlin with Jetpack Compose (Q-16)

- Context: Android only (A-01); heavy custom gestures and animation (card swipes P-04, the quarter wheel P-10, the pinch circle P-09); two colour styles switched at once (R-24); Amap's map and place search inside mainland China, an open map abroad.
- Options:
  - (a) React Native + Expo: one TypeScript codebase, iPhone later by cloud build, over-the-air updates. Amap comes only from a community package (expo-gaode-map, active in November 2026 but kept by one person).
  - (b) Flutter: very good for custom animation; Amap's official Flutter plugin has not been maintained for years.
  - (c) Native Kotlin with Jetpack Compose: official Android SDK from Amap, and an official Android SDK from MapLibre; direct access to system gestures and haptics; Compose themes fit the two colour styles.
- Decision: **(c) Kotlin + Jetpack Compose.** First proposed as (a); the owner chose (c) after weighing the one-person Amap package against an iPhone version that is not needed.
- Owner: accepted 2026-12-11 ("可以").
- Consequences:
  - Android Studio is installed (it carries its own Java).
  - No over-the-air updates: the app checks for a newer version when opened and offers to download it.
  - Two languages: Kotlin for the app, TypeScript for the small place service on Supabase (A-05).

### A-03 · Place data: screened sources, one main source per region (Q-17)

- Context: R-01, R-02, R-04, R-07 and R-10 need nearby places with a photo, and ideally rating, cost and opening hours, in both Guilin and Kuala Lumpur. "Map" here means two separate things: the **place data** behind the cards, and the **map display** on the map page (A-08). This decision is about place data.

#### Screening method

The owner's three tests, applied in order; a source that fails one stops there.

1. **Can we reach it?** Three parts: (a) phones in mainland China reach it; (b) phones abroad reach it, including Chinese SIMs roaming (their data most likely leaves through China); (c) one person can sign up for it. Our place service (A-05) can call a source for the phone, which solves (b) but not (a).
2. **Can we use it for free?** The free allowance covers the trial (about 600 cards a month, section 5), and the terms allow a free app run by one person. A card on file is acceptable if no prepayment is asked and a spending cap can be set.
3. **Can we get its photos?** The source's own API returns photo URLs that we may show in the app. Photos copied from websites or other apps do not count: that breaks their terms and copyright.

Then, among the sources that pass, rank by: rating, cost and opening hours (R-04, R-02); Chinese names (R-21); coverage of our categories (R-07: meals and 耍起); and how many sources we must maintain.

#### Results (checked 2026-12-10 and 2026-12-11)

| Source | 1 Reach | 2 Free | 3 Photos | Other fields | Verdict |
|---|---|---|---|---|---|
| Amap 高德 | ✅ mainland; abroad is a separate paid service | ✅ personal 5,000 searches a month for one year; licence for a free personal app unconfirmed. ❌ abroad: from ¥12,000 since 2026-10-30 | ✅ `photos` | rating and 人均 for food, hotels, sights, cinemas; no hours field found | **pass: main source in mainland China** |
| Baidu 百度 | ✅ mainland; abroad only for licensed companies | ⚠️ personal 100 searches a day (about 3,000 a month) | ❓ doc page not readable; check with one free test call | rating, price, hours unconfirmed | **possible second source in mainland China** |
| Tencent 腾讯 | ✅ mainland; abroad has an overseas search | ✅ personal 200 a day, "for personal learning" | ❌ no photo field documented | no rating, cost or hours | fail (good for map display only) |
| Dianping 大众点评 / Meituan | ❌ no open API for outside apps | — | — | — | fail |
| Tianditu 天地图 | ✅ | ✅ | ❌ no photos or ratings | — | fail |
| Google Places | ❌ mainland; ✅ abroad, via our service for roaming SIMs | ❌ for now: free monthly allowance per item, but the owner's billing account asks for a prepayment first (2026-12-11) | ✅ with the photographer's credit | rating, price level, hours, Chinese names and summaries | **later, when there is a budget** |
| Tripadvisor | ✅ abroad via our service | ✅ first 5,000 calls a month free, no prepayment; card on file, pay as you go above that; a daily budget set at sign-up stops calls instead of charging more | ✅ up to 5 photos a place | rating (shown with Tripadvisor's bubble image), price level, hours; restaurants, sights and hotels only | **pass: main source outside mainland China** |
| Foursquare | ✅ via our service | ⚠️ 500 free basic calls a month | ❌ photos and hours are paid-only (USD 18.75 per 1,000) | — | fail on test 3 |
| Yelp | ✅ via our service | ❌ USD 229 a month after a 30-day trial | — | — | fail |
| Apple Maps server API | ✅ | ⚠️ free 25,000 a day but needs the USD 99 Apple membership | ❓ none documented | — | fail for now |
| Huawei Site Kit | ✅ | ❌ free coupon only for companies | ❓ | — | fail |
| Mapbox, HERE, TomTom, OpenStreetMap, Overture | ✅ | ✅ or cheap | ❌ no place photos (not rechecked today) | no ratings | fail (OpenStreetMap is the map display abroad, A-08) |

#### Decision

- **Main sources: Amap inside mainland China, Tripadvisor outside.** The app carries a boundary of mainland China and picks the source from the start point, with no network call. The no-start-point world draw (P-13) uses Tripadvisor with a fixed list of cities around the world.
- **Built for more sources.** Every source sits behind one adapter that turns its answer into our own place format (name, category, rating out of 5, cost, hours, photo, coordinates). Adding Google or Baidu later is a new adapter, not a change to the app.
- **v1 uses one source per region.** Mixing two sources in one area means matching the same place across them (names and coordinates differ), two rating scales and two quotas to watch. Google (abroad, once there is a budget) and Baidu (mainland China) are kept as later sources.
- Owner: accepted 2026-12-11 ("可以，先接两家"): Amap and Google. Changed the same day to Amap and Tripadvisor when Google asked for a prepayment ("用 Tripadvisor").

#### Consequences

- Abroad, cards cover only what Tripadvisor lists: restaurants (饭点) and attractions (耍起); hotels are left out. Shops and other kinds of places that are not listed as attractions do not appear.
- Cards in mainland China may show no opening hours; R-04 already allows places with unknown hours.
- Maps in mainland China use shifted coordinates (GCJ-02, and Baidu its own BD-09); the adapter converts all points to one system.
- Tripadvisor may not be stored: only the location ID may be kept; every other field may not be cached, stored or indexed. So liked places keep the location ID and fetch the name and photo again when shown.
- Tripadvisor must be credited: its logo and its bubble rating image are shown, loaded from Tripadvisor's own addresses, never saved in the app. The card's rating display abroad therefore uses their image (a DESIGN.md change, proposed separately).
- Tripadvisor says a new platform (Terra) is coming; the free allowance may change then. Only the Tripadvisor adapter and the place service would change.
- Before the trial: confirm Amap's terms for a free personal app, and Baidu's photo fields with one free test call (sign-up needs the owner's approval).

### A-04 · Random draw: random small circles of the range, no search words (R-01, R-04, P-20)

- Context: Tripadvisor's Nearby Search returns at most 10 places around a point, with no next page and without ratings; rating, price, hours and photos each come from a separate call per place. Calls are the scarce free item (5,000 a month), so each should yield as many cards as possible. Taking only the places nearest the centre would bring back the "everyone goes there" problem the product exists to avoid. Which places come back must not depend on the user's language or on search words.
- Earlier versions (replaced): a random point per draw; then Text Search in squares with a fixed English word per category; then Google Nearby Search, dropped with Google (A-03).
- Decision:
  1. **Nearby Search, no words.** Places are chosen only by category (`restaurants` for 饭点, `attractions` for 耍起, both for 全部) and by a point and radius. The language setting only sets the language of the answer, which is Chinese.
  2. **Small circles, not random points.** The range is covered by small circles sized to how dense the area is. They are visited in random order, each searched once per session: no call is spent on an area already covered.
  3. **Split full circles.** A circle that comes back with the full 10 may hold more, so it is split into smaller circles that are searched later. Every place in range can therefore be reached.
  4. **Details one card at a time.** From a circle's answer the app picks the next place at random and asks for its details (rating, price, hours). Places rated 3.0 or above and open now (when hours are known) are shown; others are set aside without fetching their photos. The app keeps the next card and its photo ready.
  5. **Original names only when needed.** When a name comes back as a Chinese translation of a place outside Chinese-speaking regions, the app asks for that one place's details again in the local language.
  6. **Photos only for cards shown** (the current one and the next), never for the whole batch.
  7. **Fallbacks** (R-04, P-20): places below 3.0 and unrated places from the same circles are kept aside and shown only after every place rated 3.0 or above in range; then the end card. Their details are already known, so this round needs only photo calls.
  Amap works the same way with its own circle search and types; its answers already carry rating and cost.
- Consequences:
  - About 2.5 Tripadvisor calls per card shown (details, photo, a share of the circle search and of the places set aside), plus one for each translated name. The trial's 600 cards a month need about 1,500 to 2,100 calls, inside the 5,000 free.
  - "Every place in range has been shown" (P-20) becomes exact for what Tripadvisor holds: every circle searched and every full one split.
  - Tripadvisor content is used only during the session and never stored, as its terms require.
  - The test app checks, on a few real circles in Kuala Lumpur and Berlin, that the same circle gives the same places with Chinese and with the local language as the answer language, and how many places have Chinese names.
- Owner: accepted 2026-12-11 ("可以"), keeping R-04 as it is ("保持现在的规则"); moved to Tripadvisor the same day ("用 Tripadvisor").

### A-05 · Our place service: a small server outside mainland China (Q-17, R-12)

- Context: the Tripadvisor key must not sit inside the app, where anyone can copy it and run up the bill; and roaming Chinese SIMs may not reach Tripadvisor directly.
- Decision: a small server function in Singapore (same provider as A-07) that receives a start point, radius, category and language, calls Tripadvisor, and returns trimmed place data and photo addresses. It keeps no log of coordinates (R-12), only counts. Tripadvisor's daily budget is set in its own console. Amap is called from the app directly, with a key locked to the app's signature, so users in mainland China never depend on a server abroad.
- Consequences: whether this server is reachable from a Chinese SIM roaming abroad is unverified; the trial in Kuala Lumpur with a Chinese SIM is the test.
- Owner: accepted 2026-12-11 with A-07 ("就用 Supabase"): the place service runs as a Supabase server function in Singapore.

### A-06 · Translation: no separate translation service in v1 (Q-20)

- Context: R-21 and P-14 need the local name plus a Chinese name, and a Chinese introduction. P-14 already rules out machine-translated names.
- Decision: search by place category with no search words, and ask for the answer in Chinese (A-04). Tripadvisor answers in Chinese where it has Chinese text. When the name is a Chinese translation of a place outside Chinese-speaking regions, the app fetches the original name for that one card (A-04). Introductions use Tripadvisor's own description when it exists in Chinese; otherwise the card shows the category in words (P-03). Amap places in mainland China are already in Chinese.
- Options left out: DeepL or Google Translate (both about 500,000 free characters a month) would add machine-translated introductions; not needed for v1.
- Consequences: one extra lookup for cards whose name was translated; Chinese descriptions are missing for many places, so many cards show the category stand-in. How often Tripadvisor has Chinese names and descriptions in Kuala Lumpur is checked in the test app.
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

- Decision: the map page uses Amap's map inside mainland China and **MapLibre with OpenFreeMap** elsewhere (free, no key, no sign-up). Google's map was the first choice abroad; it needs a billing account, which asks for a prepayment (A-03). Place-name search abroad uses an OpenStreetMap-based search; which one, and its public server's usage limits, is settled in the test app. Navigation (P-06) hands the place to map apps installed on the phone, with no API cost.
- Consequences: two map components behind one map page; the pin and circle (P-09) are drawn by us on top, so they look the same on both. Tripadvisor places may be pinned on any map; its terms set no map requirement like Google's.
- Later, with a budget: Google's map (unlimited on Android, but needs billing). Google's terms forbid using Google places on a non-Google map (15.2), so Google places and Google's map would come together.
- To keep the switch cheap: the app talks to the map only through our own map interface (show map, move centre, draw pin and circle, search a place name); all coordinates inside the app are in one system; nothing provider-specific is stored for the map page.
- Owner: accepted 2026-12-11 ("先接谷歌和高德"), with MapLibre and OpenStreetMap as the fallback abroad; the fallback became the main map abroad the same day ("用 Tripadvisor").

### A-09 · Built to switch providers

- Context: v1 starts on Amap, Tripadvisor, MapLibre and Supabase, with later sources named in A-03 and A-08. Switching should touch one layer, not the whole app.
- Decision:
  1. **One adapter per place source.** Each turns its answer into our own place format (name, category, rating out of 5, cost, hours, photo, coordinates). The app reads only that format; a new source is a new adapter.
  2. **Our own map interface.** Pages only ask it to show the map, move the centre, draw the pin and circle, and search a place name. Which map sits behind it (Amap, MapLibre, Google) is decided inside it.
  3. **One coordinate system inside the app** (WGS-84). Amap's GCJ-02 (and Baidu's BD-09, if added) are converted where data enters and leaves those adapters.
  4. **We draw the pin, circle and cards ourselves**, never a provider's own markers or pop-ups, so the look stays the same after a switch. Credits a source requires (Tripadvisor's logo and bubble rating) sit in a fixed spot on the card.
  5. **Liked places store only the source and its place ID**; names and photos are fetched fresh when shown (also required by Tripadvisor's and Google's terms). After a switch, old liked places are still found through their source.
  6. **Keys and limits live on the server** where they can: the Tripadvisor key sits in the place service (A-05) and its daily budget in Tripadvisor's console, so switching providers or changing limits needs no new app. The Amap key has to be in the app, locked to the app's signature; its quota is managed in Amap's console. New app versions reach trial phones through the app's own version check (A-02).
- Owner: accepted 2026-12-11 ("我觉得这些提议不错").

## 4. Checks after the platform choice

- **Q-32, swipe strip vs system gestures.** On Android the system's pull-down starts at the very top edge, so the strip below the status bar (P-07) should not clash. The left and right card swipes (P-04) can clash with Android's back gesture from the screen edges; the card can claim a limited band of the edges from the system. Tested on a real phone in the first build.
- **Q-33, haptics.** Android gives light ticks, clicks and heavier taps, so the proposed haptics in the product doc can all be built; the choice of which ones stays with the owner.

## 5. Cost and first steps

Rough trial estimate: 20 friends, 30 cards each a month → about 600 cards. Abroad that is about 1,500 to 2,100 Tripadvisor calls (A-04), inside the 5,000 free; the daily budget is set low so nothing above the free amount can be charged by surprise. Amap's personal free quota is 5,000 searches a month for one year; MapLibre with OpenFreeMap and the Supabase free plan cost USD 0. So the trial should cost nothing. Whether a free personal Amap key is allowed for a free trial app (rather than its ¥50,000 a year licence) is not confirmed and must be checked before the trial.

First steps, each needing the owner's go-ahead where marked:
1. Android Studio first-run setup (downloads the Android SDK).
2. A throwaway test app: Amap's official map with our own pin and circle on top, one Amap nearby search showing photo, rating and 人均, one swipeable card, on the emulator and one real phone.
3. Sign up for Tripadvisor Content API (card entered by the owner, low daily budget) and Supabase (sign-up and paid-API approval). Amap's personal account is done.
4. Build the place service and the first real card.

## 6. Open questions and risks

| ID | Question or risk | Affects | Decided by |
|---|---|---|---|
| Q-37 | Is the trial's Android-only start acceptable if some friends use iPhones? | A-01 | answered: yes; Android only (owner, 2026-12-11) |
| Q-38 | Is the approximate "every place shown" acceptable? | P-20 | answered: A-04 makes it exact for what the source holds (2026-12-11) |
| Q-39 | Is email the only login method in v1? | A-07 | answered: yes, email code only; phone login reconsidered at launch (owner, 2026-12-11) |
| Risk | Whether Amap's free personal key may be used in a free trial app | A-03 | check before the trial |
| Q-40 | Turn on second sources in v1, or keep them for later? | A-03 | answered: later (owner, 2026-12-11); abroad the main source became Tripadvisor ("用 Tripadvisor") |
| Risk | Tripadvisor's coming Terra platform may change the free allowance | A-03, A-04 | watch; only the adapter and place service change |
| Risk | Tripadvisor covers only restaurants and attractions; Chinese names may be sparse abroad | A-03, A-06 | test app in Kuala Lumpur |
| Risk | Whether Supabase (Singapore) is reachable from mainland China and from Chinese SIMs roaming abroad | A-05, A-07 | test from Guilin and Kuala Lumpur |

## 7. Sources (checked 2026-12-10 and 2026-12-11)

- Tripadvisor: [Content API FAQ](https://tripadvisor-content-api.readme.io/reference/faq) (free calls, card, daily budget), [Nearby Search](https://tripadvisor-content-api.readme.io/reference/searchfornearbylocations) (up to 10 places), [Location Details](https://tripadvisor-content-api.readme.io/reference/getlocationdetails) (rating, price level, hours, bubble image rule), [Location Photos](https://tripadvisor-content-api.readme.io/reference/getlocationphotos) (up to 5), [Caching Policy](https://tripadvisor-content-api.readme.io/reference/caching-policy) (only the location ID may be kept), [Master Terms](https://tripadvisor-content-api.readme.io/reference/terms-of-use).
- Google search parameters: [Text Search (New)](https://developers.google.com/maps/documentation/places/web-service/text-search), [Nearby Search (New)](https://developers.google.com/maps/documentation/places/web-service/nearby-search).
- Google Places pricing and SKUs: [pricing list](https://developers.google.com/maps/billing-and-pricing/pricing), [Places usage and billing](https://developers.google.com/maps/documentation/places/web-service/usage-and-billing), [Places policies](https://developers.google.com/maps/documentation/places/web-service/policies) (storage rules).
- Amap: [quotas and licence](https://lbs.amap.com/upgrade), [licence change](https://lbs.amap.com/commercial), [POI search fields](https://lbs.amap.com/api/webservice/guide/api-advanced/search), [overseas service change](https://lbs.amap.com/news/yunyingcelue20261008) (from ¥12,000, since 2026-10-30).
- Baidu: [developer quotas](https://lbsyun.baidu.com/solutions/privilege), [quota packs](https://lbsyun.baidu.com/cashier/quota).
- Tencent: [quotas](https://lbs.qq.com/dev/console/quotaImprove), [place search fields](https://lbs.qq.com/service/webService/webServiceGuide/search/webServiceSearch), [overseas search](https://lbs.qq.com/service/webService/webServiceGuide/Overseas/webServiceSearch).
- Other sources: [Foursquare pricing](https://foursquare.com/pricing/), [Foursquare changes](https://docs.foursquare.com/developer/reference/upcoming-changes), [Yelp Places API](https://business.yelp.com/data/products/places-api/), [Huawei pricing](https://developer.huawei.com/consumer/en/hms/price), [Apple Maps Server API](https://developer.apple.com/documentation/applemapsserverapi).
- Translation: [DeepL API Free](https://support.deepl.com/hc/en-us/articles/360021200939-DeepL-API-Free), [Google Cloud Translation pricing](https://cloud.google.com/translation/pricing).
- Google terms, Places API 15.1 and 15.2: [Service Specific Terms](https://cloud.google.com/maps-platform/terms/maps-service-terms) (last modified 2026-12-09).
- Free map display: [OpenFreeMap](https://openfreemap.org), [OSM tile usage policy](https://operations.osmfoundation.org/policies/tiles/), [MapTiler plans](https://maptiler.com/cloud/plans).
- Google map display on Android: [Maps SDK for Android usage and billing](https://developers.google.com/maps/documentation/android-sdk/usage-and-billing).
- Accounts: [Supabase pricing](https://supabase.com/pricing), [Supabase on regional network blocks](https://supabase.com/blog/navigating-regional-network-blocks), [Firebase in China](https://appinchina.co/does-firebase-work-in-china) (a vendor source).
- Roaming through the home network: [NANOG thread](https://mailman.nanog.org/pipermail/nanog/2015-November/082402.html) (informal; no direct test of a Chinese SIM found).
