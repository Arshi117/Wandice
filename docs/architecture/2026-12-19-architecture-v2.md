---
type: architecture
status: accepted
date: 2026-12-19
task: WD-43
scope: How Wandice is built: live places from OpenStreetMap and Overture, the draw on the phone, a small Supabase service, Google login only
topics: [place-source, draw, service, login, sync, distribution]
supersedes: 2026-12-10-architecture-v1.md
---

# Wandice architecture · v2

- Date: 2026-12-19, revised 2026-12-22 · Task: WD-43 · Builds on [intent v2](../intent/2026-12-08-intent-v2.md) (R-01…R-25) and [product v1](../product/2026-12-10-product-v1.md) (P-01…P-22, P-07 dropped).
- Status: **accepted** A-01…A-10, A-12 and A-13 by the owner on 2026-12-22 ("批准并写入", answering "检查完可以批准吗？" after an outline of every decision); A-11 withdrawn. A-01, A-02, A-06 and Supabase in A-07 keep their 2026-12-11 acceptance.
- Supersedes [architecture v1](2026-12-10-architecture-v1.md) as a whole and keeps its IDs. Unchanged: A-01, A-02, A-06. Changed: A-03, A-04, A-05, A-07, A-08, A-09. New: A-10 (Google source), A-12 (getting the app to friends), A-13 (data on the phone and sync). A-11 was withdrawn in review and is not reused.
- Applies D-06 and D-07 (no Amap, no Tencent map service), D-08 (no map), and D-09 with D-10 (login by Google account only). Uses the results of WD-30, WD-32 and WD-36 and the open questions of WD-38, whose draft was never accepted.
- Second draft, 2026-12-19, after the owner's comments: no places packed into the app ("不行，不要打包", "不打包"), the first card must come at once everywhere ("不能立即出吗"), login by Google abroad and WeChat or QQ at home (D-09), and Q-43, Q-44, Q-46, Q-49 answered.
- Third draft, 2026-12-22: QQ and WeChat dropped ("这俩就不用了", D-10); Q-48 and Q-51 answered; why Overture's places are gone is explained in A-03.
- Fourth draft, 2026-12-22: both sources stay ("俩个数据源我们都要"); OpenStreetMap shows first and Overture joins in the background ("先显示OpenFreeMap的，然后Overture的在后台加载").
- **What is different from v1, in one breath:** places come live from a public, free copy of OpenStreetMap that answers in a fraction of a second anywhere in the world; Overture's places follow a few seconds later through our service; the phone does the drawing; our server also adds photos, opening hours, place-name search and login.

## 1. Starting facts

- **Who builds it.** One developer on a Windows PC, outside mainland China. Android Studio, Java, Node.js, Python and Docker Desktop are installed. (project profile; checked 2026-12-19)
- **Who uses it.** The owner and friends: "就自己做着玩吧，给自己和身边朋友用一用" (WD-36).
- **Where it must work.** Any region (R-10), checked in Kuala Lumpur and Guilin.
- **No budget.** Only free services. Sign-ups, paid calls and global installs need the owner's word each time.
- **Sources allowed.** OpenStreetMap, Overture, Wikimedia Commons (free commercial use checked, WD-32); Google with each user's own key (R-25). Ruled out: Amap (D-06), Tencent (D-07), Baidu, Mapillary, Openverse, Flickr, KartaView.
- **Card rules already decided.** Food cards get no Commons photo; 耍起 cards may (WD-32). Missing rating or cost shows "—" (P-03).
- **Measured.** 3 km around the centre: Kuala Lumpur 4,980 food places and 780 for 耍起; Guilin 122 and 123 (WD-32, WD-36). All 14 non-places among the spike's 180 cards were Overture 耍起 records (WD-36). A public Overpass server took 12–56 s per circle and often failed (WD-30).
- **Measured on 2026-12-19, from the owner's PC:** OpenFreeMap's public map tiles (OpenStreetMap data, rebuilt weekly) hold nearly the same places as a direct OpenStreetMap query, and answer far faster. Everything within 3 km of a city centre, eight squares at a time:

| City | Tiles | Time for all | 吃饭 places | 耍起 places |
|---|---|---|---|---|
| Kuala Lumpur | 9 | 0.24 s | 2,095 (direct query, WD-32: 2,100) | 216, plus 115 places of worship (222) |
| Guilin | 9 | 0.10 s | 92 (92) | 60, plus 11 (66) |
| Penang | 16 | 0.27 s | 965 | 259, plus 132 |
| Chiang Mai | 16 | 0.34 s | 1,850 | 88, plus 123 |
| Lisbon | 16 | 0.29 s | 2,921 | 720, plus 135 |
| Reykjavik | 49 | 1.45 s | 383 | 188, plus 19 |

  Overture publishes its places as map tiles too, but made for its preview site: the same 3 km took 5.0 s and 39 MB for Kuala Lumpur, 6.0 s and 27 MB for Lisbon, 2.3 s and 0.25 MB for Guilin. Keeping only named 吃饭 and 耍起 places (name, kind, position, ID, confidence 0.7 or more) leaves 378 KB, 252 KB and 4 KB compressed: 9,578, 6,833 and 131 places. Decoding all of Kuala Lumpur took 1.3 s in Python on the PC (2026-12-22).

  Four at a time, as the app will do (A-04), the first four squares took 0.06–0.26 s in five cities, two of them never asked for before. The PC has a fast connection; a phone on mobile data will be slower.

  The tiles carry names (with Chinese where mapped), kind and position, but no opening hours or photo links. Nominatim's lookup by ID adds those: 120 of 120 sampled places were found, 20 places per request, in 0.3–1.1 s. Nine tiles are 0.3 MB (Guilin) to 1.9 MB (Kuala Lumpur) of mobile data.

Facts found or rechecked on 2026-12-19 that change the design:

| Fact | Effect |
|---|---|
| Supabase's built-in mail sends only to members of the project's own team | v1's email-code login could never have reached friends; D-09 removes the need for mail (A-07) |
| OpenFreeMap: free, no key, no request limit, commercial use allowed; it may stop without notice. Its terms forbid collecting data "in automated ways" beyond set offline downloads | places can load live (A-05); reading places for cards instead of drawing a map is not named either way; the owner's view: we collect no data (Q-51) |
| WeChat login needs a certified company; QQ login needs the owner's ID card and a face check | the owner dropped both (D-10); Google is the only login (A-07) |
| The Overpass manual lists "an app for more than just OSM mappers" relying on the public servers as its backend as problematic use | Overpass is not used at all (A-05) |
| Nominatim forbids search-as-you-type, allows 1 request a second for the whole app, and asks for a proxy with caching | start-point search runs when the user submits, not while typing (A-08); the canvas state "起点 · 输入中" changes |
| Android blocks apps whose package name is not registered: since 2026-09-30 in Brazil, Indonesia, Singapore and Thailand, worldwide in 2027. A free "limited distribution" account covers up to 50 devices, without a government ID | sharing an APK needs this account (A-12) |
| Google documents direct calls to its web service from an Android app, with the key locked to the app by two headers | no Google SDK is needed (A-10) |
| Google names come back in one language per request | showing both names (R-21) costs a second request (A-10, Q-49) |
| Wikimedia serves pictures only in fixed widths (500, 960, 1280 px and others) and asks for contact details in the client name | A-05, Q-46 |

## 2. Trust boundaries

Each decision below names the boundary (T) or the constraint it follows from. An option that breaks one is out.

- **T-1 Location.** The exact start point never leaves the phone. OpenFreeMap sees which map squares (about 2.4 km wide) a phone loads, as with any online map; Google sees random points in the range; our service sees typed place names, the IDs of the next few places, a coarse area to sort search results or name a city, and the map squares of the range, to fetch Overture's places. No server of ours stores or logs any of these.
- **T-2 The Google key.** It exists on the user's phone and in requests to Google, nowhere else: not on our service, not in a log, a backup or the sync.
- **T-3 Google's content.** Names, ratings and photos from Google live in the phone's memory while the app is open. Only Google place IDs are ever saved.
- **T-4 Liked places.** On the phone, and, only after login, in rows that one account alone can read or write.
- **T-5 The server's secrets.** The service key and the Google login secret live only in Supabase. Everything inside the app file counts as public, so the service treats every caller as a stranger and limits them.
- **T-6 Money and goodwill.** Nothing we run can create a bill for the owner. Public servers get few requests, an honest client name and a cache. A user's own Google bill is bounded by a daily limit they set at Google.
- **T-7 Outside data is untrusted.** Place names, opening hours and photo credits are shown as plain text and checked for shape; a broken record is dropped, not shown.

## 3. The system in one picture

```mermaid
flowchart LR
  subgraph phone[On the phone]
    engine[Draw engine] --- mine[(Own data: settings, start points, likes, encrypted Google key, recent map squares)]
  end
  engine -- "1. map squares in range" --> tiles[OpenFreeMap: OpenStreetMap places, worldwide]
  engine -- "2. same squares, in the background; IDs of the next cards; search text" --> svc[Our service, Supabase Singapore]
  svc -- "Overture places, filtered" --> ov[Overture's public place tiles]
  svc -- "opening hours, city, search" --> nom[Nominatim]
  svc -- "pictures" --> commons[Wikimedia Commons]
  engine -- "Google source: own key, random points" --> google[Google Places]
  mine -- "only when logged in: likes and folders" --> account[(Account data, Supabase)]
```

Reading: the phone loads the few map squares its range touches from OpenFreeMap and draws the first card from OpenStreetMap's places at once. At the same time it asks our service for Overture's places in the same squares; the service reads Overture's large public tiles, keeps only 吃饭 and 耍起 and sends back a small list, which joins the pool a few seconds later. From then on both sources are drawn together at random. Our service also adds what the squares lack (opening hours, a photo for 耍起) for the next few cards. With the Google source the phone talks to Google directly. Only likes and folders of a logged-in user go to the cloud.

## 4. Decisions

### A-01 · Platform: Android only (unchanged)

- Guarantee: one platform, built and tested on the owner's PC.
- Why: no Mac. Rejected: iPhone first or both (needs a Mac or a paid cloud build, and USD 99 a year).
- Revisit when: a trial friend who matters has only an iPhone.
- Consequences: friends with iPhones cannot join.
- Owner: accepted 2026-12-11 ("可以").

### A-02 · App: native Kotlin with Jetpack Compose (unchanged)

- Guarantee: card swipes, the category wheel and haptics use the system's own tools directly.
- Why: Android only (A-01) and heavy custom gestures (P-04, P-10). Rejected: React Native and Flutter (their gain is a second platform we do not have).
- Revisit when: A-01 changes.
- Consequences: no over-the-air updates; two languages (Kotlin, and TypeScript for the service). v1's map SDKs no longer apply (D-08).
- Owner: accepted 2026-12-11 ("可以").

### A-03 · Free place data: OpenStreetMap and Overture together (R-02, R-07, R-10)
> ⚠ Changed by D-15 (2026-12-22): Places of worship (temples, churches, mosques) do not count as 耍起 for now, from any source; asked again when Overture is built, whose list in A-03 names temples. Revision: WD-46.

- Context: the spike mixed both sources and was judged "够格"; the owner chose to add Overture in WD-32 ("叠加") and kept it in review: "俩个数据源我们都要" (2026-12-22). OpenStreetMap loads in a fraction of a second; Overture has no fast tiles for apps, only large ones made for its preview site.
- Guarantee: a free card is a real place of its category, as far as the sources know; both sources allow free commercial use; a slow or missing Overture never delays a card.
- Options: (a) **both, OpenStreetMap first, Overture joining in the background**; (b) both, waiting until both have loaded; (c) OpenStreetMap only (third draft).
- Decision: **(a)**.
  - 吃饭 and 耍起 are two lists of kinds per source, kept in one file in `core/`. Overture places need a confidence of 0.7 or more, and its 耍起 list holds only named attractions (parks, museums, temples, viewpoints and the like), because every non-place card in the spike came from Overture's 耍起 records.
  - Unnamed places are dropped. When both sources hold the same place (within 60 m, similar name), the OpenStreetMap record is kept, since it has opening hours.
  - Overture places have no opening hours: they count as "hours unknown" and stay in the draw (R-04).
- Why: the first card stays instant, and Kuala Lumpur gets its full pool back a few seconds later. Follows T-6, T-7.
- Rejected: (b) up to 6 s of waiting in dense cities; (c) refused by the owner, and Kuala Lumpur would lose about 2,900 restaurants.
- Revisit when: friends report non-places among the cards, or Overture's tiles move or stop.
- Consequences:
  - **Overture's places come only through our service.** If Supabase is down or blocked, cards still come, from OpenStreetMap alone.
  - The first few cards in a new dense area are always from OpenStreetMap; the mix evens out once Overture has arrived.
  - Some Overture 耍起 cards may still not be places; the first build is the check.
  - Credits: "OpenFreeMap © OpenMapTiles, data from OpenStreetMap" and "Overture Maps Foundation" on the 地点来源 page; author and licence on each Commons photo.
- Owner: accepted 2026-12-22 ("批准并写入").

### A-04 · The draw runs on the phone, one engine for every source (R-01, R-04, R-20, P-01, P-04, P-13, P-20)

- Guarantee: every place in range has a chance, popularity never ranks, no place repeats until the range is used up, and the start point stays on the phone (T-1).
- Options: (a) the service draws, as in v1; (b) **the phone draws; sources only hand over places**.
- Decision: **(b)**.
  1. The phone lists the map squares its range touches, shuffles them, and loads four at a time from OpenFreeMap (the provider's limit for downloads). The first card is drawn as soon as the first four are in; loading goes on behind it until the range is complete, or, for large ranges, until 50 unseen places are waiting.
  2. In parallel the phone asks our service for Overture's places in the same squares. They join the pool as they arrive, duplicates removed (A-03); no card waits for them.
  3. Distance is measured on the phone; places outside the range are dropped. Places known to be closed now are skipped, unknown hours stay (R-04). Places rated 3.0 or more come first; lower and unrated ones are held back until no more 3.0+ places turn up.
  4. The next three cards are prepared ahead: hours and photo are asked for in one request. A card never waits more than one second for them; it then shows with "hours unknown" or our illustration.
  5. **End card** when nothing is left (P-20), only after both sources have answered or failed; 重来 shuffles again. Cards already shown stay in memory for going back (P-04).
  6. **No start point** (P-13): pick a city at random from a list of about 100 city names and positions in the app (names only, no places), then draw there.
- Why: one set of rules, testable without a network. Follows T-1 and T-6.
- Rejected: (a) the start point would leave the phone on every draw, and the rules would exist twice once Google is added.
- Revisit when: a source can only answer "random place near X" itself.
- Consequences: while squares are still loading, places in quiet squares, and OpenStreetMap's places, come up slightly more often; once both sources have loaded the range the draw is even. In a small pool chains repeat (Guilin, WD-36).
- Owner: accepted 2026-12-22 ("批准并写入").

### A-05 · Places load live from public map tiles; our service adds Overture and the rest (R-10, R-12, P-01)

- Context: the owner wants no packed places and a first card at once, everywhere.
- Guarantee: anywhere in the world, on a normal connection, the first card is there about a second after the start point is known; with our service down, cards still come, from OpenStreetMap.
- Options:
  - (a) live Overpass queries (v1);
  - (b) a places database on Supabase for chosen cities, something slower elsewhere;
  - (c) places packed into the app (first draft);
  - (d) **OpenFreeMap's public tiles, read directly by the phone**;
  - (e) the same tiles, always through our service.
- Comparison:

| | First card | Where it is fast | Parts we run | If Supabase is blocked |
|---|---|---|---|---|
| (a) | 12–56 s, often fails | nowhere | service | no cards |
| (b) | under 1 s | chosen cities only | service, database, loading job | no cards |
| (c) | at once | chosen cities only | build script | cards |
| (d) | **about 0.1–1.5 s for a whole 3 km range** | **everywhere** | service for extras only | **cards, without photos or hours** |
| (e) | slightly slower than (d) | everywhere | service | no cards |

- Decision: **(d)** for OpenStreetMap, with (e) as the automatic fallback when the phone cannot reach the tiles. Overture always goes through our service (below), because its tiles are up to 11 MB each.
  - **Opening the app**: the draw starts from the phone's last known position while the exact one is being found, and the squares of recent areas stay in the phone's cache for 7 days, so a familiar place opens without waiting and even offline. The cache is never synced.
  - **Service**: one Supabase function (TypeScript, Singapore) with six jobs: **Overture's places for one map square** (read from Overture's public tiles by byte range, kept to named 吃饭 and 耍起 places with name, kind, position and ID, and stored for the month in Supabase Storage so each square is read from Overture once per release; the newest release is found in Overture's release catalogue, since each month's file is deleted after 60 days); opening hours, city and photo links for up to 20 place IDs (Nominatim lookup), with "open now" worked out in the place's own time zone; a 耍起 place's Commons photo with author and licence (linked, or within 30 m), passed through at 960 px; place-name search; tiles as a fallback; deleting an account.
  - **Limits**: requests per job per day are counted and capped (start: 2,000). Nominatim gets at most one request a second in total, from a queue, with answers cached. Place IDs and names travel in the request body, never in the address, because the platform logs addresses.
  - The tile address comes from a small settings file the app reads at start, so a move needs no new app version.
- Why: the only option that is fast everywhere and needs no database, pack or loading job; for Overture, the service turns 39 MB into under 0.4 MB before it reaches a phone. Pictures pass through us because Wikimedia is reported blocked in mainland China. Follows T-1, T-5, T-6.
- Rejected: (a) too slow, and Overpass asks apps like ours not to rely on it; (b) fast only where we prepared; (c) refused by the owner; (e) as the main path adds a stop and makes every card depend on our service.
- Revisit when: OpenFreeMap stops or changes its terms (its weekly planet files and open-source server allow the same tiles elsewhere, on a rented server), or Overture stops publishing its place tiles (then a monthly job on the owner's PC makes small Overture tiles from Overture's data files, a new decision).
- Consequences:
  - **Cards now depend on one free service run by a small company, with no promise that it stays up.** If it stops, the free source stops until we move.
  - OpenFreeMap sees a phone's internet address and the squares it loads. It states that its access logs keep neither.
  - A new area costs about 0.3–2 MB of mobile data for OpenStreetMap and up to 0.4 MB for Overture.
  - **Overture's tiles are made for its preview site, not promised for apps.** They may change shape or move; the service then returns nothing and cards come from OpenStreetMap alone until it is fixed.
  - Our service sees the map squares of each new area (T-1), and in dense cities uses about 0.4 MB of Supabase's 5 GB free monthly traffic per area: about 12,000 new dense areas a month.
  - Reading Kuala Lumpur's biggest Overture square (11 MB) must fit Supabase's 2 s of computing per request. Not tested in TypeScript; tested in step 3, and split by kind if it does not fit.
  - **Without a pack, Guilin needs the tiles or our service to be reachable from mainland China.** Neither is tested (section 6).
  - Data is up to about a week old.
- Owner: accepted 2026-12-22 ("批准并写入").

### A-06 · No translation service (unchanged; R-21, P-14)

- Guarantee: a name on a card is never machine-translated.
- Decision: the free source shows the local name plus the source's own Chinese name when it has one; the introduction is the category in words. For Google names see A-10.
- Why: P-14. Rejected: DeepL or Google Translate (an extra service for introductions only).
- Revisit when: trial friends say they cannot tell what a place is.
- Consequences: most places abroad show only their local name (Kuala Lumpur: 5% of food places have a Chinese one, WD-30).
- Owner: accepted 2026-12-11 ("可以").

### A-07 · Accounts: Supabase in Singapore, login with a Google account only (D-09, D-10, R-12, R-22, P-15)

- Context: the owner chose Google abroad and WeChat or QQ at home (D-09), then dropped WeChat and QQ (D-10) after hearing their conditions (a company for WeChat; ID card and face check for QQ). Email codes are gone, and with them the need for a mail service.
- Guarantee: login is optional, and nobody but the owner of an account can read its likes, even through a bug in the app.
- Options: (a) **Google sign-in, built into Supabase**; (b) Google sign-in through our own code.
- Decision: **(a)**. The phone asks Android for the user's Google account and hands Google's signed token to Supabase. The login page is set up in the existing Google Cloud project, asking only for name and email, which needs no review by Google and no billing. Login is built last. Every table has row-level security; deleting the account deletes its rows.
- Why: free, no mail service, no extra server code. Follows T-4, T-5.
- Rejected: (b) more code for the same result.
- Revisit when: friends in mainland China want their likes on two phones.
- Consequences:
  - **Friends in mainland China cannot log in**: Google is blocked there. The app works fully without login; their likes stay on their phone.
  - Android's Google sign-in needs Google's services on the phone; most phones sold in mainland China lack them, so the same holds for such phones abroad.
  - Supabase stores the name, email address and picture Google sends; the privacy policy must say so. It also pauses a free project after a week with little activity; the owner restores it by hand.
- Owner: Supabase accepted 2026-12-11 ("就用 Supabase"); Google only decided 2026-12-19 and 2026-12-22 (D-09, D-10); this decision accepted 2026-12-22 ("批准并写入").

### A-08 · No map: start point by location or by name; hand-off to map apps (D-08, R-05, R-06, P-06, P-08, P-09)

- Guarantee: changing the start point never needs a map, and works on phones without Google services.
- Options for search: (a) **Nominatim when the user presses search**; (b) Photon while typing; (c) both.
- Decision: **(a)**, for both place sources.
  1. The distance slider is an ordinary control; no map library is in the app.
  2. Current location comes from Android's own location service, not Google's, which phones sold in mainland China lack.
  3. Search goes through our service (at most one request a second in total, cached). Each result shows name, city and country; results near the current area come first, using a coarse area only (about 10 km). The sheet carries the OpenStreetMap credit.
  4. Navigation opens an installed map app. For a target in mainland China the shifted Chinese coordinates are used where the map app expects them.
- Why: Nominatim finds Chinese names ("茨厂街"), Photon does not (WD-30), and this app's users type Chinese. Follows T-1, T-6.
- Rejected: (b) no Chinese; (c) two services for one field. Nominatim while typing is forbidden.
- Revisit when: friends often fail to find a start point by name.
- Consequences:
  - Results appear after pressing search, not while typing. This changes a state drawn in WD-42 (Q-48).
  - Some everyday names find nothing ("双子塔" for the Petronas towers).
  - **Nominatim's policy asks the developer to choose it knowingly.** Before approving, the owner should read the [usage policy](https://operations.osmfoundation.org/policies/nominatim/): at most 1 request a second for all users together, no search while typing, no bulk or grid queries, visible credit, an identifying client name, no personal data, and access can be withdrawn at any time.
- Owner: accepted 2026-12-22 ("批准并写入").

### A-09 · One place format, two sources, switchable while the app runs (R-25, P-10, P-22)

- Guarantee: adding or losing a source touches one adapter, not the pages or the draw rules.
- Options: (a) **one interface with adapters**; (b) pages that know each source; (c) a separate app per source.
- Decision: **(a)**.
  - A source gives: its categories, "more places for this range", a photo for a place, and details by ID. There are two: Free (A-05) and Google (A-10).
  - Our place format: source and ID, names, category and kind, coordinates (WGS-84), open now (yes, no, unknown), rating, cost, photo with credit. Every field except source, ID, name and coordinates may be missing.
  - The choice is a setting on the phone and applies from the next card. Sources are never mixed in one draw.
- Why: R-25 makes two sources a present need, not a future one (deletion test: without the interface the draw rules and card would each exist twice). v1's map interface fails the same test and is deleted.
- Rejected: (b) and (c) double the work for each change.
- Revisit when: a third source needs something the format cannot express.
- Consequences: a field only one source has (for example Google's reviews) is not shown.
- Owner: accepted 2026-12-22 ("批准并写入").

### A-10 · The Google source: straight from the phone with the user's own key (R-07, R-21, R-25, P-22)

- Context: "各用各的" (WD-36). Google's content may not be stored; mainland China is a prohibited territory; the app shows no map, so Google's "no non-Google map" rule is met.
- Guarantee: a friend's key and Google's content never reach our service.
- Options: (a) **direct web requests from the phone**; (b) Google's Places SDK for Android; (c) through our service; (d) Google's ready-made place cards (UI Kit).
- Decision: **(a)**.
  1. **Key**: checked once with a free request, then stored encrypted (Android Keystore), left out of backups, shown only by its last digits. Every request carries the app's package name and signature, so a key locked to Wandice is useless elsewhere.
  2. **Draw**: a random point in the range, "nearest first" (never "popular first"), up to 20 places per request, then the A-04 rules. After five requests in a row bring nothing new, the range counts as used up.
  3. **Categories**: 早餐, 午餐 and 晚餐 ask for food places and keep those Google marks as serving that meal; 耍起 and 全部 go by place type.
  4. **Cost line**: Google's price range when it has one ("人均 RM 20–40"), otherwise "人均 —". It comes in the same price tier as the rating. Google's documentation does not say the range is per person.
  5. **Names**: asked for in Chinese. When Google returns a Chinese name outside Chinese-speaking regions, one more request fetches the local name for the card being shown (Q-49, "要").
  6. **Introduction**: Google's own type name in Chinese. Its written summaries would move 耍起 and 全部 to a dearer tier.
  7. **Photos**: only for the current and next card. When the photo allowance is used up, the card uses our illustration.
  8. **Start point in mainland China**: the free source is used and the card page says so once (Q-43, "ok"). The app carries a simple outline of mainland China for this and for A-08's coordinates.
  9. **Key stops working**: say so once, return to the free source (P-22).
- Free amounts per key and month, then price per 1,000: meals 1,000 ($40); 耍起 and 全部 1,000 ($35); photos 1,000 ($7); second name 5,000 ($17).
- Why: T-2 and T-3 hold by construction. Plain requests can be tested with saved answers, switch keys at once, and need no Google software on the phone.
- Rejected: (b) an extra library for the same requests; (c) breaks T-2 and T-3; (d) not our card (P-02).
- Revisit when: Google changes its terms or prices (check before each trial round).
- Consequences:
  - Photos run out first: about 32 photo cards a day stay free. The key help page tells friends to set Google's daily limits (30 a day for searches and for photos). **A friend who skips this can get a bill from Google.**
  - Google requires billing to be switched on even for free use.
  - Google's terms do not address users bringing their own keys; the owner accepted this risk in intent v2.
  - The user agreement must say that Google's terms and privacy policy apply.
- Owner: accepted 2026-12-22 ("批准并写入").

### A-11 · Withdrawn

- The first draft built a file of packed places with a script on the owner's PC. The owner refused packing (2026-12-19); nothing replaces it, because places load live (A-05). DuckDB and Overture are not used.

### A-12 · Getting the app to friends: signed file, registered with Google's free hobby account (A-01)

- Context: from 2027 Android worldwide refuses apps whose package name is not registered; Brazil, Indonesia, Singapore and Thailand already do.
- Guarantee: a friend can install and update Wandice without switching off a phone's protection.
- Options: (a) **limited distribution account** (free, 50 devices, no government ID); (b) full developer account; (c) Google Play; (d) an unregistered file.
- Decision: **(a)**. The owner signs each version with one key, kept outside git with a backup. When opened, the app reads a small settings file on Supabase (newest version, tile address) and offers the newer version; without it, built-in values apply.
- Why: fits "给自己和身边朋友". Rejected: (b) and (c) ask for more identity or review than a trial needs; (d) already fails in Singapore, Thailand, Indonesia and Brazil.
- Revisit when: more than 50 devices, or a public launch.
- Consequences: the owner must sign up (Google account with two-step verification, a payments profile with legal name and address). Each friend approves once by link or QR code. **If the signing key is lost, every friend must uninstall and loses likes that were not synced.** How this works on phones in mainland China without Google services is not checked.
- Owner: accepted 2026-12-22 ("批准并写入").

### A-13 · Data on the phone, and who wins when two phones disagree (R-12, R-22, R-23, P-15, P-18, P-19)

- Guarantee: likes survive restarts and never vanish silently in a sync.
- Options for sync: (a) **the latest change to each item wins**; (b) the cloud always wins; (c) a full merge system.
- Decision: one local database for likes, folders and order; a small settings store for the rest. The app always works from the local copy. With login, each changed item is sent with its time and the latest change wins; deletions are kept as marks for 90 days so that another phone does not bring a like back. First login adds both sides together (P-15); logout removes the local copy after the last changes are sent.
  - A free like stores source, ID, name, coordinates and city. A Google like stores only the ID, the city of the start point and the user's own order; its name is fetched with the key when the list opens. Without a working key it shows "Google 地点，需要 Google key" (Q-44, "ok").
  - City folders: the city Nominatim gives for the place, or, for a Google like, for a point about 1 km around the start. Nominatim sometimes gives a district instead (秀峰区 for half of Guilin's sample), so the service climbs to the city level. Until the name is known the like waits in "其他".
- Libraries named for approval: Room (database), DataStore (settings), Ktor (requests), Coil (pictures), Protobuf (reading map tiles), Credential Manager (Google sign-in), supabase-kt (login and sync; kept by its community, not by Supabase).
- Why: single items rarely change on two phones at once; simple rules can be tested. Follows T-3, T-4.
- Rejected: (b) loses likes made offline; (c) far more than likes need.
- Revisit when: folders can be shared between people.
- Consequences: if the same folder is reordered on two phones offline, one order is lost. A Google like can end up in a neighbouring city's folder, since Google's own city may not be stored.
- Owner: accepted 2026-12-22 ("批准并写入").

## 5. Blueprint

### Layout

| Part | Folder | Language |
|---|---|---|
| Draw rules, place format, reading tiles, category lists, sync rules: no Android, no network | `core/` | Kotlin |
| App: pages, storage, adapters | `app/` | Kotlin |
| Service and database migrations | `supabase/` | TypeScript, SQL |
| Contracts and sample answers | `contracts/` | OpenAPI, SQL, JSON |

### Invariants (proposed until build-core writes their tests)

| # | Never | Held by |
|---|---|---|
| I-1 | The exact start point is sent anywhere | type (requests accept only a map square, place IDs, a search text, a coarse area or a Google point made by the draw) and test |
| I-2 | The Google key appears in a log, a backup, the sync or a request to anyone but Google | type (a key that prints as "•••") and test |
| I-3 | Google names, ratings, photos or coordinates are written to storage | type (the saved form of a Google like has no such fields) |
| I-4 | One account reads or changes another's rows | database rule and test |
| I-5 | A card outside the range, or of another category, is shown | test |
| I-6 | A place repeats before the range is used up | test |
| I-7 | A map square, start point, search text, place ID or name is written to our logs | test on the service's log calls; the platform's own logs by written rule (data only in the request body) |

### Contracts

| Boundary | Source of truth | Drift check |
|---|---|---|
| App ↔ service | `contracts/service.openapi.yaml` | sample answers are checked against it; the app's and the service's tests read the same samples |
| App ↔ map tiles | the OpenMapTiles description of the `poi` layer, and the list of kinds in `core/` | tests read three saved tiles; a by-hand check command loads live tiles for Kuala Lumpur and Guilin and stops if the counts fall by more than 30% |
| Service ↔ Overture tiles | Overture's places schema and the list of kinds in `core/` | tests read two saved Overture squares; the same by-hand command checks the newest release for both cities |
| App ↔ Google | Google's Places documentation | adapter tests on hand-written samples; one manual run with a real key before each trial round |
| App ↔ account data | `supabase/migrations/` | tests against a local database |

Whose fault is a lost request: the app numbers each request; if the service's daily count did not rise, the request never arrived.

### Seams

Tests never touch the real thing; each has a fake that records calls: Google Places (paid by a friend), our service, map tiles, Overture's tiles and release catalogue, Nominatim, Commons, Google sign-in, location, clock and time zone, randomness (a fixed seed), key storage, opening another app. The real Google source is used only by hand, with a key its owner offers.

### Tests and gate

- `core`: I-1, I-5, I-6, R-04's order, the end card, the sync rules, reading saved tiles, A-03's filters. App: I-2, I-3, both adapters. Service: I-7, Overture filtering and its monthly store, opening hours and time zones, caps, the one-a-second queue, answers against the contract. Database: I-4.
- By hand on a real phone: swipes against the back gesture, the slider, navigation hand-off, haptics (Q-33).
- **One check command**: the existing `python3 scripts/verify_ai_document_authority.py`, joined by format, lint and tests for `core` and `app` when the app scaffold lands, and for the service when it lands. Database tests need Docker running and the Supabase command-line tool as a project-local package; they start with the first migration. A failing check blocks the commit. No CI.

### Observability and release

- Counted per day on the service: requests and failures per job, cache hits, fallbacks, caps reached. Never recorded: anything in I-7, the key, account IDs next to places. The app has no analytics (P-16); its error log stays on the phone.
- A release needs the owner's word: checks pass, the version number matches the tag, the file's checksum is in the settings file. Rollback: the app, the old code under a higher version number; the service, the previous commit.

### Build order

1. App scaffold and the one check command.
2. Draw engine and map tiles: **the first real card, anywhere, with no server of ours**.
3. Service: Overture's places joining the draw, opening hours, photos, place-name search, tile fallback.
4. Likes and folders; the Google source.
5. Hobby account and first file for friends (A-12). Google login and sync (A-07, A-13).

### Blueprint check

1. Every decision has its guarantee, why, rejected, revisit and accepted cost: yes. 2. Each changed or new decision names its boundary or constraint: yes. 3. Contracts have a source of truth and a drift check: yes. 4. Every paid, private or outside effect has a seam: yes. 5. Every invariant names what holds it; I-7 is partly a written rule because the platform's logs are not ours. 6. Product v1 marks no state "affects architecture"; P-13, P-18, P-20, P-21 and P-22 are covered. 7. Privacy (R-12) and "any region" (R-10) hold. 8. The check can be green on scaffold day; database tests come later, as stated. 9. Sign-ups still needing the owner's word: the hobby account (A-12) and Google's login page in the existing project (A-07).

## 6. Riskiest decision and its experiment

**Can a phone in mainland China load the map tiles (A-05), and can it reach Supabase in Singapore?** Without a pack, Guilin gets cards only if at least one of them answers.

- Experiment, no code needed: someone in mainland China opens two links in a phone browser, without a VPN, on mobile data and on Wi-Fi, a few times on two days: OpenFreeMap's tile address and our Supabase project's address.

| Tiles | Supabase | Then |
|---|---|---|
| yes | yes | keep the design |
| yes | no | cards work from OpenStreetMap; Overture, photos, hours and search need a domain of our own in front of Supabase, or are missing there |
| no | yes | tiles go through our service there (already planned) |
| no | no | back to the owner: Guilin needs a server inside mainland China, which needs a company or filing, or R-10's Guilin half changes |

- When: **now, before step 3**. Who can do it is the owner's call.

Second: Overture's preview tiles changing, and whether its biggest squares fit Supabase's computing limit (step 3). Third: OpenFreeMap stopping. Moving to the same tiles on a rented server costs money; the app needs no update to move.

## 7. Open questions and risks

| ID | Question | Answer or proposal |
|---|---|---|
| Q-43 | Google source with a start point in mainland China? | answered: use the free source there and say so once (owner, 2026-12-19, "ok") |
| Q-44 | A liked Google place without a working key? | answered: show "Google 地点，需要 Google key" (owner, "ok") |
| Q-45 | Which cities are packed? | answered: none (owner, "不打包") |
| Q-46 | Contact in the client name sent to OpenFreeMap, OpenStreetMap and Wikimedia? | answered: the public repo's address, no email (owner, "ok") |
| Q-47 | Which mail service sends login codes? | answered: none; Google account only (D-09, D-10) |
| Q-48 | Start-point results only after pressing search, not while typing? | answered: yes (owner, 2026-12-22, "可以"); "起点 · 输入中" to be redrawn |
| Q-49 | Google places: one more request to show the local name beside the Chinese one? | answered: yes (owner, "要") |
| Q-50 | Google first, then QQ, WeChat once there is a company? | answered: Google only; QQ and WeChat are not used (owner, "这俩就不用了", D-10) |
| Q-51 | Ask OpenFreeMap whether reading places for cards fits its terms? | answered: no need; the app collects no data, it loads tiles as a map would (owner, "不用，我们没收集数据") |

| Risk | Handling |
|---|---|
| OpenFreeMap stops or refuses | the tile address can change without a new app; the same tiles can be hosted for money |
| Google changes terms or prices, or objects to users' own keys | recheck before each trial round; the free source always remains |
| Overture 耍起 cards that are not places | strict kind list and confidence; look at 30 cards per city in the first build (A-03) |
| Overture's place tiles change or disappear | OpenStreetMap carries on; a monthly job of our own is the fallback (A-05, Revisit when) |
| H2, "one at a time", has no evidence | user interviews, not an architecture matter |

## 8. What changes elsewhere after approval

Each is its own draft for the owner: product v1 (P-08 search, P-18 city folders, P-22 for Q-43, Q-44 and the cost line); surface contracts and canvas ("起点 · 输入中", the Google card's cost line, the logo 16–19 dp high); the privacy policy, user agreement and in-app notice (remove Amap (D-06), the map and the email code; add OpenFreeMap's and Overture's new roles, the Google source and Google login); the project profile. D-06 to D-10 are set to applied when no canonical document needs their marks any more.

## 9. Sources

Checked 2026-12-19: Supabase [mail limits](https://supabase.com/docs/guides/auth/auth-smtp), [function limits](https://supabase.com/docs/guides/functions/limits), [function quota](https://supabase.com/docs/guides/functions/pricing), [traffic](https://supabase.com/docs/guides/platform/manage-your-usage/egress), [pausing](https://supabase.com/docs/guides/platform/free-project-pausing), [regional blocks](https://supabase.com/blog/navigating-regional-network-blocks) · [Overpass manual](https://dev.overpass-api.de/overpass-doc/en/preface/commons.html) · [Nominatim policy](https://operations.osmfoundation.org/policies/nominatim/) · [Photon](https://photon.komoot.io/) · OpenFreeMap [site](https://openfreemap.org/), [terms](https://openfreemap.org/tos/) and [privacy](https://openfreemap.org/privacy/) (both updated 2026-12-17) · Wikimedia [picture sizes](https://www.mediawiki.org/wiki/Common_thumbnail_sizes) and [client-name policy](https://foundation.wikimedia.org/wiki/Policy:Wikimedia_Foundation_User-Agent_Policy) · Android [developer verification](https://developer.android.com/developer-verification) and [limited distribution](https://developer.android.com/developer-verification/guides/limited-distribution) · Google [Nearby Search](https://developers.google.com/maps/documentation/places/web-service/nearby-search), [fields and tiers](https://developers.google.com/maps/documentation/places/web-service/data-fields), [prices](https://developers.google.com/maps/billing-and-pricing/pricing), [daily limits](https://developers.google.com/maps/documentation/places/web-service/usage-and-billing), [key security](https://developers.google.com/maps/api-security-best-practices), [display rules](https://developers.google.com/maps/documentation/places/android-sdk/policies), [service terms](https://cloud.google.com/maps-platform/terms/maps-service-terms) (modified 2026-12-16), [prohibited territories](https://cloud.google.com/maps-platform/terms/maps-prohibited-territories).

Login: Google [with Supabase](https://supabase.com/docs/guides/auth/social-login/auth-google) and [when review is needed](https://support.google.com/cloud/answer/13463073); WeChat [login](https://developers.weixin.qq.com/doc/oplatform/Mobile_App/WeChat_Login/Development_Guide.html) and QQ [application questions](https://wiki.connect.qq.com/%E7%94%B3%E8%AF%B7%E7%9B%B8%E5%85%B3%E9%97%AE%E9%A2%98/), read before D-10 dropped them. Overture's [tile notes](https://docs.overturemaps.org/examples/overture-tiles/) (tiles for inspection, not production) and [release catalogue](https://stac.overturemaps.org/catalog.json), checked 2026-12-22.

From earlier records: WD-30 (Overpass, Nominatim, Photon), WD-31 (Amap, D-06), WD-32 (source terms and counts), WD-36 (spike, Google terms), v1 section 7. Not checked: Google's terms for billing addresses in the EEA; reachability from mainland China; tile speed on a phone or mobile data; any of this on a phone. Not legal advice.
