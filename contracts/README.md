# contracts — What each boundary of the app sends and receives, with sample answers the tests read (architecture v2, section 5).

- `tiles/*.pbf`: three map squares from OpenFreeMap (build 20261220, fetched 2026-12-22), named `<place>-<x>-<y>` at zoom 14 and cut down to their `poi` layer; nothing else changed. Data © OpenStreetMap contributors (ODbL), tiles © OpenMapTiles.
- `tiles/live-counts.properties`: how many places `gradlew.bat :core:liveTiles` found when the lists of kinds were last accepted. That command stops when a live count falls by more than 30%.
