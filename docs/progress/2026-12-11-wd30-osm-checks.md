# WD-30 · OpenStreetMap data checks

- Date: 2026-12-11
- Status: done (closed at the owner's word; open items below stay open).
- Owner sign-off: "把这些任务标记成完成，合并到main，并且删除分支" (2026-12-18, WD-40 session).

## What was done

- Checked the OpenStreetMap side of [architecture v1](../architecture/2026-12-10-architecture-v1.md) that the WD-26 Amap test app did not cover: the A-04 tag lists, the share of places with a usable Commons photo and with a Chinese name (A-03, A-06), and which place-name search to use (A-08). Asked for by the owner ("先做 OSM 检查").
- Throwaway script [`prototypes/osm-checks/osm_check.py`](../../prototypes/osm-checks/osm_check.py), Python standard library only. It samples 8 random 500 m circles within 3 km of each city centre (fixed seed), asks a public Overpass server with the A-04 tags, looks up photos through Wikidata (P18) and Commons (author and licence), and compares Nominatim and Photon on 10 searches. It sends a generic client name and only public city-centre coordinates. Raw answers stayed in the session scratchpad, not the repo.
- Owner answers in this session: no haptics for now ("这个我们目前先不加", Q-33); user interviews stay for later ("这个先留着").

## Results

Sample: Kuala Lumpur 8 circles, Berlin 6 of 8 circles (2 failed on every server, see Problems met). Sample data from public city centres, not a real-location test.

| | KL food | KL go | Berlin food | Berlin go |
|---|---|---|---|---|
| Places found | 790 | 133 | 565 | 540 |
| With a name | 97% | 85% | 99% | 90% |
| Usable Commons photo with author and licence | 1 (0%) | 19 (14%) | 6 (1%) | 346 (64%) |
| Chinese name (`name:zh` and variants) | 5% | 25% | 0% | 2% |
| Opening hours | 15% | 14% | 64% | 11% |

1. **Photos: food places abroad have almost none** (1 in 790 in KL, 6 in 565 in Berlin). Places to go do better: 14% in KL, 64% in Berlin, but in Berlin 201 of the 351 photos are memorials (below). Most food cards abroad would have no photo, which confirms the architecture's photo risk in a second city.
2. **Tag lists: food works as listed.** For places to go, `historic=*` brings in 220 memorials in Berlin (mostly small plaques and stones) and `tourism=artwork` 152 statues and sculptures; together they are 69% of Berlin's places to go. Without `historic=*`, Berlin's photo share for places to go is 150 of 280 (54%). `amenity=place_of_worship` is 19% of KL's places to go.
3. **Chinese names are rare** outside KL's places to go (25%), and they are the local forms: the Petronas towers are 国家石油公司双峰塔, the Brandenburg Gate 布蘭登堡門 (traditional characters).
4. **Overpass was slow and unreliable from this computer**: 12–56 s per circle (mean 36–39 s), and 9 of 16 requests failed on the main server in the first run. A second public server (maps.mail.ru) answered in 12–15 s when the main one failed; two other listed servers returned error pages. A status page alone took 34 s while Nominatim and Photon answered in under 1 s, so the main server looked overloaded; speed from Singapore was not measured.
5. **Place-name search: each server covers a different half.**
   - Photon finds unfinished words as typed ("Bukit Bint", "Alexanderpl") but has no Chinese: "茨厂街" found nothing.
   - Nominatim finds Chinese local names ("茨厂街", "布兰登堡门") and answers in Chinese, but not unfinished words; its usage policy also forbids search-as-you-type.
   - Neither finds common mainland names missing from the map data ("勃兰登堡门", "双子塔" for the Petronas towers; Nominatim returned a 双子塔 in Hunan unless limited to the city area).

## Problems met

- Problem: most requests to the main public Overpass server failed (502, 504) or took 40–55 s.
  - Status: open for the real app; worked around for this check.
  - How it was solved: the script now falls back to a second public server and retries once; the second run lost 2 of 16 circles. The place service will need the same fallback, caching and prefetching (A-04, A-05) and a test of its speed from Singapore.
  - Ask the instructor: no
- Problem: Nominatim without an area limit returned a place with the same Chinese name in another country.
  - Status: solved for the check.
  - How it was solved: limit the search to an area around the start point (`bounded=1` with a box).
  - Ask the instructor: no

## Evidence / checks

- `python3 prototypes/osm-checks/osm_check.py places` and `search`, run 2026-12-11 from the owner's computer; the numbers above are from those runs.
- `python3 scripts/verify_ai_document_authority.py`: see the commit.
- Not checked: speed from a Singapore server; Overpass at other times of day; opening-hours parsing (closed-now filtering); Chinese names and photos outside KL and Berlin; anything on a real phone.

## Still open (owner decisions; architecture v1 not changed)

- Places to go: drop `historic=memorial` (and maybe `tourism=artwork`) from 耍起, or keep them?
- Place-name search (A-08): Photon for search-as-you-type and Nominatim when the text has Chinese characters, or one of them only?
- Food cards abroad will almost never have a photo: accept a no-photo card design for v1, or revisit the source (paid sources are out until there is a budget)?
- Product doc Q-33 still reads "deferred until Q-16"; the owner's "not now" is recorded here only.

## Next step

After the owner's choices above: build the place service and the first real card (architecture v1 section 5, step 4).
