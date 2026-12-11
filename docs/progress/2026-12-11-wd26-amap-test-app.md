# WD-26 Throwaway test app: Amap map, pin, circle, search, one card

Date: 2026-12-11 · Status: done · Branch: `claude/wd-26-amap-test-app`

Owner sign-off: "完成" (2026-12-11).

## What was done

- A throwaway Android test app in `prototypes/amap-test-app/` checks the three things the architecture draft (WD-24, section 5) wanted proven before building: Amap's own map with our pin and circle, one Amap nearby search that returns photo, rating and 人均, and one swipeable card. It is not the start of the real app.
- Stack used for the test only: Kotlin, Jetpack Compose, Gradle 9.9.4 with the Android Gradle plugin 9.5.3, and Amap's combined SDK `com.amap.api:3dmap-location-search:11.3.100_loc11.3.101_sea9.8.1`. Package `app.wandice`, matching the Amap key.
- The Amap key is read from `local.properties` (`AMAP_KEY=`), which git ignores. The owner pasted the key there; it is in no commit. `.gitignore` now also ignores `local.properties`, `*.jks` and `*.keystore`.
- One screen: the map (260 dp high) centred on central Guilin, a pin and a 3 km circle; a 搜索 button that runs one nearby search for 餐饮 (type `050000`, 25 results, random order); below it a card with the photo, name, type, distance, rating and 人均. Swipe left for the next place, right for the previous one; a short drag springs back, and so does a swipe past the first or last place. On the emulator a mouse wheel or touchpad scroll also moves one card.
- How to run it: open `prototypes/amap-test-app/` in Android Studio, or run `gradlew.bat assembleDebug` there with `JAVA_HOME` set to Android Studio's `jbr`, then install `app/build/outputs/apk/debug/app-debug.apk`.
- [project-profile.md](../agents/project-profile.md) records the build command and the two emulator workarounds below.

## Problems met

- Problem: the first build failed to compile: three Amap names differ from the docs we wrote against (rating is `getmRating()`, the search listener also needs `onVisualSearched`, and a nearby result has no distance field here).
  - Status: solved
  - How it was solved: read the real class signatures from the downloaded SDK with `javap`; distance is now worked out from the start point and the place's coordinates.
  - Ask the instructor: no
- Problem: the newest Compose libraries (BOM 2026.12.00) need Android API 37.1, and the SDK installed here is 37.0.
  - Status: solved
  - How it was solved: used Compose BOM 2026.09.00 and activity-compose 1.12.4, which build against 37.0. Installing API 37.1 later would allow the newest ones.
  - Ask the instructor: no
- Problem: the map area stayed black. Amap ships its map library for ARM phones only, and the emulator is an x86_64 machine, so the library was never loaded.
  - Status: solved
  - How it was solved: the APK now carries only the `arm64-v8a` libraries; the emulator runs them through its built-in ARM translation. Real phones are ARM, so this does not affect them.
  - Ask the instructor: no
- Problem: the owner could not move the card with the mouse on the emulator. The card read the drag in its own coordinates, which move with it, so a slow drag cancelled itself out; my first checks used fast scripted swipes, which hid it. Swiping past the last card also made it disappear.
  - Status: solved
  - How it was solved: the drag is now read in screen coordinates, before the card is moved; a swipe past either end springs back; mouse wheel and touchpad scroll also move one card.
  - Ask the instructor: no
- Problem: place photos did not show. Amap returns photo links that start with `http://`, and Android blocks plain `http` by default.
  - Status: solved for the test app; open for the real app
  - How it was solved: the test app allows `http` (`usesCleartextTraffic`). The real app should allow it only for Amap's photo host, or load the `https` form if Amap serves one; not checked yet.
  - Ask the instructor: no

## Evidence / checks

- Built with `gradlew.bat assembleDebug`: exit 0, APK 48.5 MB (debug, unshrunk).
- Installed and run on the `Medium_Phone_API_37.0` emulator, 2026-12-11:
  - The Amap map draws Guilin (秀峰区, 象山区, 两江四湖) with our pin and the 3 km circle, and the 高德地图 logo.
  - One search returned 25 food places within 3 km: 22 with a photo, 25 with a rating, 19 with 人均. The app's log line: "共 25 个；有照片 22，有评分 25，有人均 19".
  - The card showed real data, for example 欣隆记小锅饭 (163 米, ★ 3.4, 人均 22.00) and a place with its photo loaded.
  - Swipes, read from the app's log after each scripted gesture, slow (1.5 s) and fast: left went to the next place, right went back, right on the first card and a short drag left it in place, and one mouse-wheel step went to the next place. One drag gave one result each time.
- Screenshots were taken only to check and are not kept in the repo: Amap's terms forbid storing its map and content (3.5, 4.12).
- `python3 scripts/verify_ai_document_authority.py`: "ok: 110 reference(s) checked in 11 file(s)".
- Not checked:
  - A real phone.
  - The phone's own location; the app uses a fixed start point.
  - A privacy notice screen. The test app tells Amap the user agreed without asking; the real app must ask first (Amap terms 8.3).
  - How much of the free daily search quota one search uses.
  - Other categories than food.

## Still open

- Whether Amap allows a free trial with friends (the non-commercial question): ask Amap through a ticket.
- A privacy policy and in-app notice before anyone else uses a build.
- Allowing `http` photos only for Amap's photo host in the real app.

## Next step

- None for this task. The owner noted the test app's layout is not the design: the real app follows the canvas, with the card full screen and the map reached by swiping the card down.
