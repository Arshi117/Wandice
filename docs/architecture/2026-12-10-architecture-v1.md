# Wandice architecture · v1

> ⚠ Changed by D-07 (2026-12-12): Tencent (腾讯位置服务) is not used either; mainland China has no licensed Chinese map source in v1, only OpenStreetMap and the free sources tested in WD-32. Lines here that name Tencent, 腾讯 are out of date; revision: WD-31.

> ⚠ Changed by D-06 (2026-12-11): Amap (高德) is not used anywhere in v1: its free personal quota covers only personal research and coursework, and calls from outside mainland China are paid. Lines here that name Amap, 高德, gaode are out of date; revision: WD-31.

- Date: 2026-12-10 · Task: WD-24 · Builds on [intent v2](../intent/2026-12-08-intent-v2.md) (R-01…R-24) and [product v1](../product/2026-12-10-product-v1.md) (P-01…P-21).
- Status: **confirmed** A-01…A-09, each by the owner on 2026-12-11 (words quoted under each decision). Revised the same day: outside mainland China, place data now comes from OpenStreetMap, with photos from Wikimedia Commons where a place links to one, and the map from MapLibre with OpenFreeMap. Google's billing asks for a prepayment the owner cannot make, and Tripadvisor's free API has ended ("先用这个吧"). A-03, A-04, A-05, A-06, A-08 and A-09 carry the change.
- Done so far: Android Studio installed; Amap personal developer account certified; a Google Cloud project exists with no billing and is not used in v1. No paid API has been called.
- Answers: Q-16 (A-01, A-02), Q-17 (A-03…A-05, A-08), Q-20 (A-06), Q-22 (A-07). Q-32 and Q-33 are checked in the first build (section 4).

## 1. Starting facts

These shape every choice below.

- **Who builds it.** One developer on a Windows PC with no Mac. Node.js, Java 24 and Android Studio (with its own Java) are installed; the Android SDK is downloaded by Android Studio's first-run setup.
- **Who uses v1.** Friends on a trial, not a store launch (intent section 3). The app can be installed directly; no app store is needed yet.
- **Where it must work.** Kuala Lumpur and Guilin (R-10, Q-09), so both outside and inside mainland China.
- **Google does not work in mainland China**, and a Chinese SIM roaming abroad most likely sends its data back through China, so Google stays blocked there too (inferred from how roaming works; no direct test found). Amap (高德) is the strong source inside mainland China; its service abroad is sold separately from ¥12,000 (2026-12-11).
- **No budget.** v1 runs only on free services. Google's billing asked the owner for a prepayment, and Tripadvisor now charges for every place after 1,000 free ones per account, so neither is used in v1.
- **Paid APIs.** Signing up and each paid call need the owner's approval (AGENTS.md).

## 2. The system in one picture

```mermaid
flowchart LR
  app[Phone app] -- "start point in mainland China" --> amap[Amap search, called from the app]
  app -- "start point elsewhere" --> proxy[Our place service, outside mainland China]
  proxy --> osm[OpenStreetMap data, through a public Overpass server]
  proxy --> commons[Wikimedia Commons photos]
  app -- "only when logged in" --> sync[Account and liked-place sync]
  app --- local[(On this phone: settings, start points, liked places, cards seen)]
```

Reading: the app keeps everything on the phone by default. To draw places it asks Amap directly when the start point is in mainland China, and otherwise asks our own small place service, which looks up OpenStreetMap and, for places that link to one, a Wikimedia Commons photo. Only a logged-in user's liked places go to the cloud.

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
> ⚠ Changed by D-06 (2026-12-11): Amap (高德) is not used anywhere in v1: its free personal quota covers only personal research and coursework, and calls from outside mainland China are paid. Revision: WD-31.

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
| Tripadvisor | ✅ abroad via our service | ❌ the free Content API (5,000 calls a month) ended on 2026-08-31; its successor Terra gives 1,000 free places once per account, then USD 0.009–0.015 for every place returned (about USD 20–40 a month for the trial) | ✅ up to 5 photos a place | rating, price level, hours; restaurants, sights and hotels only | **later, when there is a budget** |
| OpenStreetMap, with Wikimedia Commons photos | ✅ abroad via our service; no sign-up | ✅ free, no key; public Overpass servers ask each user to stay under about 10,000 requests and 1 GB a day | ⚠️ only places that link to a Commons photo or a Wikidata item. Kuala Lumpur sample: 7 of 3,173 food places, 64 of 559 places to go | no ratings or cost; opening hours on 19% of food places and 9% of places to go; Chinese names on some places | **pass with gaps: main source outside mainland China in v1** |
| Foursquare | ✅ via our service | ⚠️ 500 free basic calls a month | ❌ photos and hours are paid-only (USD 18.75 per 1,000) | — | fail on test 3 |
| Yelp | ✅ via our service | ❌ USD 229 a month after a 30-day trial | — | — | fail |
| Apple Maps server API | ✅ | ⚠️ free 25,000 a day but needs the USD 99 Apple membership | ❓ none documented | — | fail for now |
| Huawei Site Kit | ✅ | ❌ free coupon only for companies | ❓ | — | fail |
| Mapbox, HERE, TomTom, Overture | ✅ | ✅ or cheap | ❌ no place photos (not rechecked today) | no ratings | fail |

Kuala Lumpur sample: one Overpass count on 2026-12-11 over the city centre (latitude 3.10–3.18, longitude 101.64–101.73). Food places are restaurants, cafés, fast food, bars, pubs, food courts and ice cream. Places to go are attractions, museums, galleries, viewpoints, artworks, zoos, theme parks and aquariums, plus named parks, gardens, historic sites and places of worship. A link to Wikidata does not always lead to a photo, so the real photo share is at most these numbers.

#### Decision

- **Main sources: Amap inside mainland China, OpenStreetMap outside.** The app carries a boundary of mainland China and picks the source from the start point, with no network call. The no-start-point world draw (P-13) uses OpenStreetMap with a fixed list of cities around the world.
- **Built for more sources.** Every source sits behind one adapter that turns its answer into our own place format (name, category, rating out of 5, cost, hours, photo, coordinates). Adding Google or Tripadvisor when there is a budget is a new adapter, not a change to the app.
- **v1 uses one source per region.** Mixing two sources in one area means matching the same place across them (names and coordinates differ), two rating scales and two quotas to watch.
- Owner: accepted 2026-12-11 ("可以，先接两家"): Amap and Google. Changed the same day to Amap and OpenStreetMap when Google asked for a prepayment and Tripadvisor's free API turned out to have ended ("先用这个吧").

#### Consequences

- **Most cards abroad have no photo**, nearly all food cards included; they show a picture for the category instead. How that card looks is a DESIGN.md change, proposed separately.
- **No ratings abroad.** Under R-04 every place abroad counts as unrated, so all places in range are shown in random order, with nothing held back. Places with a photo do not come first: the order stays random under the search rule (Q-41, owner 2026-12-11).
- Cards in mainland China may show no opening hours, and so may most cards abroad; R-04 already allows places with unknown hours.
- Maps in mainland China use shifted coordinates (GCJ-02, and Baidu its own BD-09); the adapter converts all points to one system.
- Credits: OpenStreetMap data needs "© OpenStreetMap contributors" where it is shown. Each Commons photo carries its own licence; most need the author's name and the licence on the card, so the card needs a small credit line (DESIGN.md, proposed separately).
- OpenStreetMap data may be stored and cached (open licence, ODbL), unlike Google and Tripadvisor content. A place's OpenStreetMap ID can change when mappers edit it, so a liked place also keeps its name and coordinates to find it again.
- Before the trial: confirm Amap's terms for a free personal app, and Baidu's photo fields with one free test call (sign-up needs the owner's approval).

### A-04 · Random draw: random small circles of the range, no search words (R-01, R-04, P-20)

- Context: the draw must not bring back the "everyone goes there" problem the product exists to avoid, and which places come back must not depend on the user's language or on search words. OpenStreetMap answers by tags, not by search words, and returns every matching place in an area, with no cap of 10 or 20. Its public servers ask for moderate use (about 10,000 requests a day for each user, which here means our place service).
- Earlier versions (replaced): a random point per draw; then Text Search in squares with a fixed English word per category; then Google Nearby Search, then Tripadvisor Nearby Search, both dropped for cost (A-03).
- Decision:
  1. **Tags, no words.** Places are chosen only by category tags: food places for 饭点; attractions, museums, galleries, viewpoints, parks, historic sites and similar for 耍起; both for 全部. The exact tag lists are set and tested in the test app.
  2. **Small circles, not the whole range at once.** The range is covered by small circles. They are visited in random order, each fetched once per session, so the first cards come back fast and no request is spent on an area already covered.
  3. **Use the whole answer.** The places from one circle are shuffled and shown one by one before the next circle is fetched. Places known to be closed now are left out; places with unknown hours are kept (R-04). The app keeps the next card and its photo ready.
  4. **Photos only for cards shown** (the current one and the next): when a place links to a Commons photo or a Wikidata item, the place service looks up the photo and its author and licence.
  5. **Fallbacks** (R-04, P-20): abroad there are no ratings, so there is no held-back round; after every place in range, the end card. Amap in mainland China keeps the full R-04 order: rated 3.0 or above first, then the rest. Amap works with its own circle search and types.
- Consequences:
  - The trial's 600 cards a month need a few hundred Overpass requests and a few photo lookups; this is far below the public servers' limits, and the place service caches answers so the same circle is not fetched twice in a day.
  - "Every place in range has been shown" (P-20) is exact for what OpenStreetMap holds.
  - The test app checks the tag lists in Kuala Lumpur and Berlin, how many cards have a photo, and how many places have a Chinese name.
- Owner: accepted 2026-12-11 ("可以"), keeping R-04 as it is ("保持现在的规则"); moved to OpenStreetMap the same day ("先用这个吧").

### A-05 · Our place service: a small server outside mainland China (Q-17, R-12)

- Context: abroad there is no key to hide now, but the public OpenStreetMap servers ask for caching, for an identifying name on every request, and for apps that can switch servers without an update; and roaming Chinese SIMs may not reach them directly.
- Decision: a small server function in Singapore (same provider as A-07) that receives a start point, radius and category, asks a public Overpass server, caches the answer, and returns trimmed place data. For cards being shown it looks up the Commons photo with its author and licence. It sends an identifying name with each request, keeps the server addresses in its own settings, and keeps no log of coordinates (R-12), only counts. Amap is called from the app directly, with a key locked to the app's signature, so users in mainland China never depend on a server abroad.
- Consequences: whether this server is reachable from a Chinese SIM roaming abroad is unverified; the trial in Kuala Lumpur with a Chinese SIM is the test. If the public servers get busy, the service can switch to another public Overpass server or, later, run its own.
- Owner: accepted 2026-12-11 with A-07 ("就用 Supabase"): the place service runs as a Supabase server function in Singapore.

### A-06 · Translation: no separate translation service in v1 (Q-20)

- Context: R-21 and P-14 need the local name plus a Chinese name, and a Chinese introduction. P-14 already rules out machine-translated names.
- Decision: abroad, a card shows the place's own name and, when OpenStreetMap has one (`name:zh`), its Chinese name. Introductions abroad are the category in words (P-03); OpenStreetMap has no introductions. Amap places in mainland China are already in Chinese.
- Options left out: DeepL or Google Translate (both about 500,000 free characters a month) would add machine-translated introductions; not needed for v1.
- Consequences: many places abroad show only their local name; how many have a Chinese name is checked in the test app.
- Owner: accepted 2026-12-11 ("可以"); machine translation of introductions is reconsidered after the trial.

### A-07 · Accounts and sync: Supabase in Singapore, email code login (Q-22, R-12, R-22, R-23)
> ⚠ Changed by D-10 (2026-12-22): Login is by Google account only; QQ and WeChat (named in D-09) are not used. Friends in mainland China, where Google is blocked, use the app without login. Revision: WD-43.
> ⚠ Changed by D-09 (2026-12-19): Login uses a Google account outside mainland China and WeChat or QQ inside; the code sent by email (A-07, Q-39) is dropped. Whether one person can register for WeChat and QQ login is being checked in WD-43. Revision: WD-43.

- Context: login is optional (R-22); a logged-in user's liked places and folders sync across phones; nobody else may see them (R-12).
- Options:
  - (a) Supabase: login, database and server functions in one place; free plan covers 50,000 monthly users and a 500 MB database; free projects pause after a week without use (a trial must keep it awake or resume it). Reachability from mainland China not confirmed.
  - (b) Firebase: reported blocked in mainland China.
  - (c) A mainland Chinese cloud (Tencent, Alibaba): reachable in China, but needs a company or ICP filing and real-name steps.
- Decision: **(a) Supabase, Singapore region**, with login by a one-time code sent to an email address (free; phone SMS costs money and WeChat login needs a company account).
- Protection: each row belongs to one account and the database itself refuses reads and writes from any other account (row-level security); the cloud holds only liked places (their source, ID, name and coordinates, A-03), folder names and order, never a location or start point (P-08 keeps start points on the phone); all traffic is encrypted; no usage statistics (P-16).
- Consequences: login and sync may not work from mainland China; a test from Guilin decides whether (c) is needed later. Logging out removes local data (P-15).
- Owner: accepted 2026-12-11 ("就用 Supabase"), for both login and sync and the place service (A-05). Login by email code only (Q-39, "可以", 2026-12-11).

### A-08 · Maps on the map page and navigation (P-06, P-08, P-09)
> ⚠ Changed by D-08 (2026-12-17): No map in the app, for both place sources: the map page goes; a slider below the card on the same page sets the distance; the start point can still be changed by searching a place name. Revision: WD-38.
> ⚠ Changed by D-06 (2026-12-11): Amap (高德) is not used anywhere in v1: its free personal quota covers only personal research and coursework, and calls from outside mainland China are paid. Revision: WD-31.

- Decision: the map page uses Amap's map inside mainland China and **MapLibre with OpenFreeMap** elsewhere (free, no key, no sign-up). Google's map was the first choice abroad; it needs a billing account, which asks for a prepayment (A-03). Place-name search abroad uses an OpenStreetMap search through the place service: Nominatim's public server allows at most 1 request a second in total and asks apps to be able to switch servers without an update; Photon's public server asks for fair use. Which one is settled in the test app. Navigation (P-06) hands the place to map apps installed on the phone, with no API cost.
- Consequences: two map components behind one map page; the pin and circle (P-09) are drawn by us on top, so they look the same on both. The map abroad shows "© OpenStreetMap contributors" in a corner.
- Later, with a budget: Google's map (unlimited on Android, but needs billing). Google's terms forbid using Google places on a non-Google map (15.2), so Google places and Google's map would come together.
- To keep the switch cheap: the app talks to the map only through our own map interface (show map, move centre, draw pin and circle, search a place name); all coordinates inside the app are in one system; nothing provider-specific is stored for the map page.
- Owner: accepted 2026-12-11 ("先接谷歌和高德"), with MapLibre and OpenStreetMap as the fallback abroad; the fallback became the main map abroad the same day ("先用这个吧").

### A-09 · Built to switch providers
> ⚠ Changed by D-08 (2026-12-17): No map in the app, for both place sources: the map page goes; a slider below the card on the same page sets the distance; the start point can still be changed by searching a place name. Revision: WD-38.
> ⚠ Changed by D-06 (2026-12-11): Amap (高德) is not used anywhere in v1: its free personal quota covers only personal research and coursework, and calls from outside mainland China are paid. Revision: WD-31.

- Context: v1 starts on Amap, OpenStreetMap, MapLibre and Supabase, with paid sources (Google, Tripadvisor) named in A-03 and A-08 for when there is a budget. Switching should touch one layer, not the whole app.
- Decision:
  1. **One adapter per place source.** Each turns its answer into our own place format (name, category, rating out of 5, cost, hours, photo, coordinates). The app reads only that format; a new source is a new adapter. Missing fields (no rating, no photo) are allowed in the format.
  2. **Our own map interface.** Pages only ask it to show the map, move the centre, draw the pin and circle, and search a place name. Which map sits behind it (Amap, MapLibre, Google) is decided inside it.
  3. **One coordinate system inside the app** (WGS-84). Amap's GCJ-02 (and Baidu's BD-09, if added) are converted where data enters and leaves those adapters.
  4. **We draw the pin, circle and cards ourselves**, never a provider's own markers or pop-ups, so the look stays the same after a switch. Credits a source requires (OpenStreetMap, a photo's author and licence) sit in a fixed spot on the card.
  5. **Liked places store the source and its place ID**, plus the name and coordinates where the source allows it (OpenStreetMap does; Google and Tripadvisor allow only the ID). Photos are fetched fresh when shown. After a switch, old liked places are still found through their source.
  6. **Server addresses, keys and limits live on the server** where they can: the Overpass and search server addresses sit in the place service (A-05), so switching servers or providers needs no new app. The Amap key has to be in the app, locked to the app's signature; its quota is managed in Amap's console. New app versions reach trial phones through the app's own version check (A-02).
- Owner: accepted 2026-12-11 ("我觉得这些提议不错").

## 4. Checks after the platform choice

- **Q-32, swipe strip vs system gestures.** On Android the system's pull-down starts at the very top edge, so the strip below the status bar (P-07) should not clash. The left and right card swipes (P-04) can clash with Android's back gesture from the screen edges; the card can claim a limited band of the edges from the system. Tested on a real phone in the first build.
- **Q-33, haptics.** Android gives light ticks, clicks and heavier taps, so the proposed haptics in the product doc can all be built; the choice of which ones stays with the owner.

## 5. Cost and first steps

Rough trial estimate: 20 friends, 30 cards each a month → about 600 cards. Abroad that is a few hundred requests to public OpenStreetMap and Wikimedia servers, which cost nothing and need no sign-up. Amap's personal free quota is 5,000 searches a month for one year; MapLibre with OpenFreeMap and the Supabase free plan cost USD 0. So the trial costs nothing. Whether a free personal Amap key is allowed for a free trial app (rather than its ¥50,000 a year licence) is not confirmed and must be checked before the trial.

First steps, each needing the owner's go-ahead where marked:
1. Android Studio first-run setup (downloads the Android SDK).
2. A throwaway test app: Amap's official map with our own pin and circle on top, one Amap nearby search showing photo, rating and 人均, one swipeable card, on the emulator and one real phone.
3. Sign up for Supabase (free plan; sign-up approval). Amap's personal account is done; OpenStreetMap needs no account.
4. Build the place service and the first real card.

## 6. Open questions and risks

| ID | Question or risk | Affects | Decided by |
|---|---|---|---|
| Q-37 | Is the trial's Android-only start acceptable if some friends use iPhones? | A-01 | answered: yes; Android only (owner, 2026-12-11) |
| Q-38 | Is the approximate "every place shown" acceptable? | P-20 | answered: A-04 makes it exact for what the source holds (2026-12-11) |
| Q-39 | Is email the only login method in v1? | A-07 | answered: yes, email code only; phone login reconsidered at launch (owner, 2026-12-11) |
| Risk | Whether Amap's free personal key may be used in a free trial app | A-03 | check before the trial |
| Q-40 | Turn on second sources in v1, or keep them for later? | A-03 | answered: later (owner, 2026-12-11); abroad the main source became OpenStreetMap ("先用这个吧") |
| Q-41 | Abroad, should places with a photo come before places without one, the way R-04 puts rated places first? | A-03, A-04, R-04 | answered: no; all random under the existing search rule (owner, 2026-12-11: "不，都是随机的，遵循我们之前规定的搜索rule") |
| Risk | Few cards abroad have a photo (Kuala Lumpur sample: almost no food places), which weakens the photo-card idea abroad | A-03 | test app; paid sources when there is a budget |
| Risk | Public OpenStreetMap servers may throttle or change their rules | A-04, A-05, A-08 | the place service can switch servers without a new app |
| Risk | Whether Supabase (Singapore) is reachable from mainland China and from Chinese SIMs roaming abroad | A-05, A-07 | test from Guilin and Kuala Lumpur |

## 7. Sources (checked 2026-12-10 and 2026-12-11)

- OpenStreetMap: [Overpass API usage on public servers](https://dev.overpass-api.de/overpass-doc/en/preface/commons.html) (about 10,000 requests and 1 GB a day), [Nominatim usage policy](https://operations.osmfoundation.org/policies/nominatim/), [Photon](https://photon.komoot.io/), [attribution guidelines](https://osmfoundation.org/wiki/Licence/Attribution_Guidelines), Kuala Lumpur sample (one Overpass count query, 2026-12-11).
- Photos: [Reusing Wikimedia Commons content](https://commons.wikimedia.org/wiki/Commons:Reusing_content_outside_Wikimedia), [Wikimedia User-Agent policy](https://foundation.wikimedia.org/wiki/Policy:Wikimedia_Foundation_User-Agent_Policy).
- Tripadvisor: [legacy Content API FAQ](https://tripadvisor-content-api.readme.io/reference/faq), [Terra migration FAQ](https://docs.terra.tripadvisor.com/docs/faq) (legacy API ends 2026-08-31), [Terra usage-based pricing](https://docs.terra.tripadvisor.com/docs/usage-based-pricing) (1,000 free places once per account), [Terra caching policy](https://docs.terra.tripadvisor.com/docs/caching-policy).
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
