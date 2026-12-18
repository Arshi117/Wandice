# WD-32 · Test of extra place, photo and text sources

- Date: 2026-12-11
- Status: done (closed at the owner's word; open items below stay open).
- Owner sign-off: "把这些任务标记成完成，合并到main，并且删除分支" (2026-12-18, WD-40 session).

## What was done

- Background: the owner ruled out Amap everywhere ("高德明确不能用，要钱"), the Flickr API (a listed free app still counts as commercial) and user-uploaded photos ("这个算了"). The owner chose to add extra free sources to OpenStreetMap ("叠加"): Overture Maps and Foursquare for places, Wikivoyage for introductions, and Commons, Mapillary and Openverse for photos, and to use only sources checked to allow free commercial use ("都要核实确实是可以免费商用的才行"). Downloads approved: "可以下载".
- Terms of every source read on the providers' own pages (2026-12-11). Results below.
- Two throwaway scripts in [`prototypes/multi-source/`](../../prototypes/multi-source/): `photo_text_check.py` (OpenStreetMap places, Commons photos near each place, Wikivoyage listings) and `overture_check.py` (Overture places in two boxes, compared with OpenStreetMap). Both use public city centres only and a generic client name. Raw answers stayed in the session scratchpad. DuckDB 2.0.1 was installed in a throwaway environment in the scratchpad, not in the project or system.

## Results

### Terms (free commercial use)

| Source | Verdict | Conditions |
|---|---|---|
| Overture Maps places | yes | no account; per-record licence CDLA-Permissive-2.0, Apache-2.0 or CC0; credit Overture and its sources; merged with OpenStreetMap the published files fall under ODbL |
| Foursquare Open Source Places | yes | Apache 2.0, keep Foursquare's NOTICE file; download needs a Places Portal account and token (the owner's) |
| Wikivoyage listings | yes | CC BY-SA 4.0: show the text unchanged with a link, the authors' credit and the licence |
| Commons photos found by coordinates | yes | Commons accepts only licences that allow commercial use; credit author and licence per photo |
| Protomaps, self-hosted | yes | ODbL produced work, OpenStreetMap credit; the hosted Protomaps API is noncommercial only |
| Mapillary | no | its terms limit commercial use to listed purposes and forbid apps that "merely redistribute" content |
| Openverse | no | its terms reserve fees for commercial use and do not verify licences |

### Photos from Commons by coordinates

50 random named places per city and category, every query answered.

| | photo within 30 m | within 100 m | photo title names the place |
|---|---|---|---|
| Kuala Lumpur food | 26% | 64% | 2% (30 m) |
| Kuala Lumpur places to go | 46% | 74% | 20% (30 m) |
| Guilin food | 22% | 66% | 0% |
| Guilin places to go | 38% | 58% | 6% (30 m) |

Nearby photos are mostly street views and panoramas, not the place. The name check is a crude text match and undercounts Chinese names (a correct photo of 桂海碑林 was missed).

### Wikivoyage introductions

- Kuala Lumpur (3 km): 58 listings with coordinates, 20 of them hotels; OpenStreetMap has 2,322 named places there.
- Guilin (3 km): 22 listings, 18 sights.
- About 1% of places would get an introduction, mostly well-known sights.

### Overture places (release 2026-11-18.0, 3 km around each centre)

| | OSM named places | Overture, confidence ≥ 0.7 | Overture places not in OSM |
|---|---|---|---|
| Kuala Lumpur food | 2,100 | 4,101 | 3,211 |
| Kuala Lumpur places to go | 222 | 1,128 | 1,099 |
| Guilin food | 92 | 40 | 32 |
| Guilin places to go | 66 | 44 | 43 |

- Kuala Lumpur food places roughly 2.5× with Overture. Overture has 33,071 places of all kinds in the Kuala Lumpur box but only 270 in the Guilin box: it barely covers mainland China.
- Overture has its own duplicates (two McDonald's at one spot in Guilin) and junk. My category rules for places to go also caught housing blocks and district names, so a real tag list for Overture is still needed.
- Overture holds no Chinese name field; Chinese appears only inside the main name ("Thean Hou Temple Malaysia（雪隆海南会馆天后宫）").
- About 2% of Overture's records here come from Foursquare already (Apache-2.0 licence).

### Card preview with the sources merged (2026-12-12)

[`card_preview.py`](../../prototypes/multi-source/card_preview.py) merges OpenStreetMap and Overture (duplicates and small memorials removed), adds Commons photos (linked to the place, via Wikidata, or within 30 m) and Wikivoyage introductions, draws 24 random cards per city and category from a start point at the centre, and writes an HTML page of cards (kept out of the repo: it shows other people's photos).

| | places to draw | of them from Overture | linked photo | nearby photo | no photo | Wikivoyage intro |
|---|---|---|---|---|---|---|
| Kuala Lumpur food | 4,990 | 2,890 | 0 | 10 | 14 | 0 |
| Kuala Lumpur places to go | 863 | 645 | 1 | 10 | 13 | 2 |
| Guilin food | 122 | 30 | 0 | 4 | 20 | 0 |
| Guilin places to go | 123 | 58 | 4 | 5 | 15 | 1 |

Checked by file name (the preview pane blocks outside images, so not by eye):

- Linked photos: 5 of 5 show the place.
- Nearby photos for food places: 0 of 14 show the place (a temple, a mall interior, a limousine, a bus, a monorail entrance, a city panorama).
- Nearby photos for places to go: about 9 of 15 show the place or its park (Forest in the City, the Fatima church courtyard, the Hibiscus Garden, the Petronas towers, 古南门, 靖江王府 for 承运门, General Fubo); the rest show something else nearby.
- The pool still holds non-places such as condominiums (Vipod Residences, Sky Box) under places to go.

### After the preview (2026-12-12)

- Owner decisions: food cards use no Commons photos for now, linked or nearby ("所有餐馆照片先不用这个数据源，我们再想别的办法"); places to go keep Commons photos, and non-places such as residential buildings are to be filtered out later. Richer category illustrations are recorded as a proposal ("这个可以有，可以把它标记成提议"), not decided.
- KartaView (Grab's open street-level photos), terms read on kartaview.org/terms: the street images are under CC BY-SA 4.0 and "You are free to copy, distribute, transmit and adapt data on KartaView" with the credit "© Grab and KartaView Contributors". The licence allows commercial use. Not checked: its API, rate limits, coverage in Kuala Lumpur and Guilin, and whether faces and number plates are blurred.
- Map-background sample ([`map_card_sample.py`](../../prototypes/multi-source/map_card_sample.py)): 12 food places, each card's background a map of about 300 m around the place from OpenFreeMap in its three ready-made styles (liberty, positron, bright), with our own pin. Every card gets a correct picture; the screenshot stays in `tmp/` (git-ignored). Rejected by the owner ("排除这个想法，很烂").

### KartaView street photos for food places (2026-12-12)

Asked for by the owner ("我们测一测这个"). [`kartaview_check.py`](../../prototypes/multi-source/kartaview_check.py): 50 random OpenStreetMap food places per city, KartaView's public photo API (no account) within 60 m, and a contact sheet of the nearest photo for 16 places (kept in `tmp/`).

| | photo within 30 m | within 60 m | camera pointed at the place (30 m) | year taken (30 m) |
|---|---|---|---|---|
| Kuala Lumpur | 42 of 50 | 49 of 50 | 24 | 2019: 23, 2020: 17, later: 2 |
| Guilin | 0 of 50 | 0 of 50 | 0 | none |

- Looked at by eye on the contact sheet: almost all are forward-facing dashcam frames from inside a car (dashboard at the bottom, road in the middle); shopfronts sit at the edges, small. None of the 16 shows the restaurant clearly; a few show the street market around it. Faces are blurred (38 of the 42 photos are marked BLURRED).
- Most photos are 6–7 years old, so shops may have changed.
- No coverage at all in Guilin.
- The photo storage hosts resolve to a private address (10.210.x.x) in public DNS; KartaView's own site loads photos through `cdn.kartaview.org`, an image proxy, so an app would depend on that proxy too.
- Verdict: the licence allows it, but the photos do not work as card pictures. Ruled out by the owner ("那排除这个").

## Problems met

- Problem: Commons answered 429 (too many requests) to 69 of 200 photo queries at one request a second.
  - Status: solved for the check; open for the real pipeline.
  - How it was solved: three seconds between requests and retries after 10, 30 and 60 s; the rerun answered all 200. The real pipeline must pace itself and send a User-Agent with contact details (owner to choose the contact).
  - Ask the instructor: no
- Problem: the app's browser pane blocks images from outside sites, so the card preview could not be checked by eye there.
  - Status: open.
  - How it was solved: photos were judged by their Commons file names; the owner opens the page in an ordinary browser.
  - Ask the instructor: no
- Problem: KartaView photo downloads timed out: its storage hosts resolve to a private address.
  - Status: solved for the check.
  - How it was solved: read KartaView's own map page in the browser pane and found it loads photos through `cdn.kartaview.org/insecure/<base64 of the storage URL>`; the script does the same.
  - Ask the instructor: no
- Problem: headless Edge drew blank maps once MapLibre's own credit box was turned off.
  - Status: solved.
  - How it was solved: keep the credit box and hide it with CSS; the card shows the credit in its own line.
  - Ask the instructor: no
- Problem: the repo's Python (MSYS2) cannot install DuckDB wheels.
  - Status: solved.
  - How it was solved: a throwaway environment from the Windows Python 3.14 in the scratchpad.
  - Ask the instructor: no
- Problem: DuckDB 2.0 rejects the `->` lambda syntax shown in Overture's examples.
  - Status: solved.
  - How it was solved: the `lambda s: …` syntax.
  - Ask the instructor: no

## Evidence / checks

- The four script runs above, 2026-12-11, from the owner's computer; terms read the same day.
- Not checked: Foursquare's own data (needs the owner's account); Overture outside these two boxes; whether nearby photos look like the place (only titles were checked); any of this on a phone.

## Still open

- Foursquare Open Source Places: the owner creates a Places Portal account and token, or it is skipped (Overture already carries some Foursquare records).
- Small memorials (plaques, stones) left out of 耍起, large monuments kept: to measure in the next data build.
- Rules for using a nearby Commons photo (distance, name match, or never for food).
- Contact details for the User-Agent sent to Wikimedia and OpenStreetMap servers.
- Owner decisions to carry into architecture v2: no Amap anywhere; no ratings or cost shown when missing (P-03, "可以"); Protomaps self-hosted as the map fallback ("可以，记录文件里"); Mapillary and Openverse dropped for their terms.
- The five scripts in the multi-source folder were taken out of git on 2026-12-15 (WD-34 rule, owner: "移吧"); they now live only in this worktree, git-ignored. Before this worktree is removed, copy that folder into the main checkout's prototypes folder, or they are lost.

## Next step

Draft architecture v2 and the product-doc changes for the owner's review.
