# Arshi-Wandice · Market research (step 0)

- Date: from 2026-12-05; reorganised on 2026-12-06 to the instructor's "six questions" template
- Status: desk research done; **user validation (interviews, tests) has not started**
- Format basis: prep course Appendix C "six questions template" and section 40 "read it aloud to your family; if they don't understand, rewrite it"; Year 1 lesson 1 section 3 "market research is about understanding your competitors"

> Structure: the decision log first, then the six questions as the body, then the stress test (the prompt paired with Appendix C), and finally the competitor analysis, validation plan and sources that back the six questions.

---

## Decision log

**D-01 · 2026-12-05 (interaction updated 12-06) · v1 is only the dice roll; travel footprints come later**

- **Core feature**: roll a dice and get one random nearby place.
- **The result is shown as a card**:
  - Only **one card** at a time. The card uses a photo of the place as its background, with an introduction, distance and rating next to it.
  - **No buttons on the card**: **swiping the card** moves to the next random place.
- **The start point is up to you**:
  - Defaults to the **current location**.
  - You can also **choose any place** as the start point, such as home, a hotel, or somewhere you plan to go.
- **Roll by category**: breakfast, lunch, dinner, attractions and so on.
- **Scenarios**: random local outings and travel; both apply.
- **Later feature**: Travel Tracker. Wherever you go lights up on a map, and you can store photos. **Not in v1.**
- **Changed 2026-12-10 (WD-20)**: the card gets one tappable element, a small navigation icon, and swiping right goes back to the previous card; see R-03 in the [intent doc](../intent/2026-12-08-intent-v2.md) and the [product doc](../product/2026-12-10-product-v1.md).

**D-02 · 2026-12-05 · v1 can mark a place "visited" and has a "don't roll places I've visited" toggle**

- A place can be marked as visited. v1 has no map and stores no photos.
- With the toggle **on**, visited places are never rolled again; with it **off**, visited places can still be rolled.
- **Open**:
  - The card has no buttons (D-01), so where "visited" is marked is still to be decided.
  - Whether the toggle defaults on or off is decided in step 3, the product doc.
- **Changed 2026-12-10 (WD-22)**: the owner moved marking visited, the toggle and any list of visited places to a later version; v1 has none of them. See R-08 and R-09 in the [intent doc](../intent/2026-12-08-intent-v2.md).

**D-03 · 2026-12-06 · Target users are not limited by region or language; the Chinese version comes first**

- Target users are worldwide, at home or abroad: Chinese speakers, and also speakers of English, Malay and other languages.
- v1 ships in **Chinese only**; other languages follow later.
- No monetization for now.

**D-04 · 2026-12-06 · v1 differs from DayWeave's Roll & Go in the card and the fun**

- DayWeave's Roll & Go only tells you a place name after the roll.
- We present the place as a **card**: a photo of the place as background with an introduction, so it makes you want to go; one swipe brings the next card, like opening a blind box.

**D-05 · 2026-12-06 · The app's English name is Wandice**

- Wandice = wander + dice, sharing the middle "d": "roll a dice and wander around".
- Pronounced "WAN-dice".
- A first search found no app with the same name; trademark and app-store name checks have not been done.

---

## Six questions

### 1. Who is it for? How do they get by today?

- **For**: people who want to go out but don't know where, in any region and language; v1 serves Chinese speakers first (D-03). Two typical scenarios:
  - **Local everyday**: at home on the weekend, wanting to go for a walk or a meal, but not knowing where.
  - **Travel**: staying in a hotel, waking up with no plan.
- **What they do now (step by step)**:
  - Local everyday:
    1. Open Google Maps or Dianping and search "nearby".
    2. Scroll the list, compare ratings, read reviews.
    3. Hesitate for ages and end up at the usual place.
  - Travel:
    1. Open Xiaohongshu and search "Kuala Lumpur must-visit".
    2. Read a dozen posts and get more and more torn.
    3. Check distances and opening hours in Google Maps.
    4. Half an hour later they are still in the hotel.

### 2. In this category, who are the top two in their mind?

- **Xiaohongshu**: searching guide posts.
- **Google Maps**: nearby search and ratings.

> Similar options include Dianping and Amap's street rankings. Apps dedicated to "deciding randomly for you" all have small user bases (see Appendix A.2).

### 3. What do those two miss?

- They give **more information** (a list, a pile of posts), not **a decision**.
- They answer "**where does everyone go**": the more popular, the higher it ranks, so everyone is pushed to the same few places.
- They don't track **where you've been** and won't help you avoid places you've visited.

### 4. Your product in one sentence

**"Rankings tell you where everyone goes; the dice takes you somewhere you haven't been."**

- Positioning follows the course's 7 Up "Uncola" example (prep course sections 33–36): don't compete with the big players on data and rankings; stand on the opposite side of the rankings and own only "**novelty, no agonising, places you haven't been**".
- Alternative: "Don't know where to go? Roll a dice, swipe once and go."

### 5. To keep that sentence, what will these four weeks not do?

- Not: Travel Tracker (lit-up map, stored photos)
- Not: full-day itineraries
- Not: guides, reviews, community
- Not: AI chat
- Not: languages other than Chinese
- Not: payments and bookings

### 6. Which number in week four says you got it right?

- Validation phase (manual draws, see Appendix C experiment D):
  - **At least 50% actually go** after receiving a draw.
  - At least 3 people **come back on their own for another draw**.
- After launch: the share of seed users who roll and actually go **3 or more times** within a month.

> Instructor's requirement: read it aloud to your family; if they don't understand, rewrite it.

---

## Stress test: questions from the target user

Using the prompt paired with Appendix C: "Why wouldn't I just ask ChatGPT or use an existing app?"

| The user asks | Current answer |
|---|---|
| "I just scroll Xiaohongshu, why use yours?" | Xiaohongshu gives you a pile of posts to pick from; the dice gives you one place as soon as you open it |
| "Can't I just ask ChatGPT?" | You can. Tell it your address and what you want and it will recommend nearby places too. The difference: you have to type a description, and the reply is a paragraph or a set of recommendations; the dice rolls as soon as you open it, the result is a card with a photo, and it automatically avoids places you've been |
| "DayWeave's Roll & Go can roll too; what's different?" | Roll & Go only gives a place name; we give a card with a photo and introduction, and one swipe brings the next. It is also a mobile app, in Chinese, with any place as the start point, and it avoids places you've been |
| "What if I roll something I don't like?" | Swipe for the next one; you can filter by category |
| "Won't random places be bad?" | Draws come only from well-rated places that are open now |
| "I only travel abroad once or twice a year" | It works on local weekends too |
| "What if Amap or Dianping add a 'just pick one' button some day?" | We also avoid places you've been, and Travel Tracker comes later |

To observe in experiments: how many cards people swipe before they set off; whether people who get a card go more often than people who only get a name; how often it is used locally.

---

## Appendix A. Competitor analysis

Following the Year 1 lesson 1 method: compare target users, core features, price and weaknesses, and find the part competitors miss.

### A.1 Direct competitors: random place pickers

| Product | Target users | Core feature | Price | Weakness |
|---|---|---|---|---|
| [DayWeave's Roll & Go](https://dayweave.com/roll-and-go) | English speakers | Pick a category and budget, draw one nearby place that is open now | Free, tip-supported | Web page only; gives only a place name; doesn't record where you've been; English only |
| [Gacha – Random Eats & Trips](https://apps.apple.com/my/app/id6754163192) | Mostly Korea | Box an area on the map and draw a random restaurant or attraction | Free | **No ratings yet**; iOS only; name too generic to find |
| [MapSpinner](https://apps.apple.com/us/app/mapspinner-find-hidden-gems/id6743109576) | English speakers | One tap generates nearby outing ideas | Free with in-app purchases | **No ratings yet** |
| [Randonautica](https://apps.apple.com/us/app/randonautica/id1493743521) | Young thrill seekers | Generates a random coordinate to explore | Free with in-app purchases | Best known (about 610,000 iOS installs, [AppGoblin](https://appgoblin.info/apps/1493743521)), but it draws coordinates, so fun is not guaranteed |
| [Where Should I Eat?](https://appstor.io/app/where-should-i-eat-random-restaurant-picker) | English speakers | Random nearby restaurant | Free | About 4,400 ratings; food only |

Also, general decision wheels like [Tiny Decisions](https://apps.apple.com/us/app/tiny-decisions-spin-wheel/id1338769645) have 89,000 ratings, but you type the options yourself and they have nothing to do with location.

### A.2 The three similar products with the most users (checked 2026-12-06)

| Rank | Product | User scale (publicly visible) | Main traits |
|---|---|---|---|
| 1 | [Randonautica](https://apps.apple.com/us/app/randonautica/id1493743521) | About 610,000 iOS installs and 12,000 ratings ([AppGoblin](https://appgoblin.info/apps/1493743521) estimate) | Random coordinates to explore; the spot isn't necessarily a shop or attraction |
| 2 | [Where Should I Eat?](https://appstor.io/app/where-should-i-eat-random-restaurant-picker) | About 4,400 ratings, 4.1 stars | Random nearby restaurant; food only |
| 3 | [Restaurant Roulette](https://apps.apple.com/us/app/-/id1431314346) | About 1,600 ratings, 4.5 stars | Spins a wheel over your own restaurant list; shows rating, distance and price |

Basis: ordered by App Store rating counts and third-party install estimates; not the same as real active users.

### A.3 Footprint trackers (later competitors to Travel Tracker)

| Product | Target users | Core feature | Price | Weakness |
|---|---|---|---|---|
| [Polarsteps](https://www.polarsteps.com/news/20-million-travelers-and-counting-tech-success-story-polarsteps-celebrates-its-fast-growing-community) | Western long-haul travellers, 20 million users | Records routes and photos automatically; printable albums | Free; Plus €29.99 a year | Doesn't decide where to go; doesn't cover everyday outings |
| [Zuji Shiguangji ("Footprint Time Machine")](https://apps.apple.com/cn/app/id1556184153) | Chinese speakers | Footprint map, AI guide, **random trips** | Membership $9.99 a year | Few users (96 ratings); what "random trips" does is untested |
| [Shijie Miwu ("World Fog")](https://apps.apple.com/cn/app/n-a/id505367096) / [Xiaolüdou](https://apps.apple.com/cn/app/id6739428170) | Chinese speakers | Lights up the places you've walked | World Fog ¥198 one-off | Doesn't help you discover new places |

### A.4 What users get by with now: the real competitors

| Product | Target users | How it solves "where to go" | Weakness |
|---|---|---|---|
| **Xiaohongshu** | Chinese speakers | Guide posts; AI search "Diandian" ([ifanr](https://www.ifanr.com/1655559)) | Too much information, more agonising the more you read; ignores where you are now and whether a place is open |
| **Google Maps** | Global | Nearby search; Ask Maps launched March 2026 ([Google](https://blog.google/products-and-platforms/products/maps/ask-maps-immersive-navigation/)) | Ask Maps only in the US and India; results are still a set of recommendations |
| **Dianping** | Chinese speakers | Must-eat list now covers Kuala Lumpur ([sznews](https://www.sznews.com/news/content/2026-08/27/content_32157698.htm)); overseas must-visit list ([East Money](https://finance.eastmoney.com/a/202609013861120119.html)) | Rankings; you still choose |
| **Amap street rankings** | Chinese speakers | Ranked by real navigation and visit data; over 660 million users in 100 days ([China Daily](https://cn.chinadaily.com.cn/a/202601/07/WS695e0f41a310942cc499a6c0.html)); overseas only Singapore confirmed ([TMTPost](https://www.tmtpost.com/8013835.html)) | The more popular the higher, pushing people to the same few places ([The Paper](https://www.thepaper.cn/newsDetail_forward_32346525)) |
| **ChatGPT and other AI** | Everyone | Tell it your address and needs and it recommends nearby places; Trip.com and Expedia have built apps inside it ([PhocusWire](https://www.phocuswire.com/openai-chatgpt-apps-expedia-booking-tripadvisor)) | You type a description; the reply is text or a set of recommendations |

### A.5 Gap comparison

| | Xiaohongshu / Dianping / Amap rankings | Google Maps | Random-picker apps | Footprint apps | **Us** |
|---|---|---|---|---|---|
| Gives **one** result directly | ❌ | ❌ | ✅ | ❌ | ✅ |
| Only places that are open and nearby | partly | ✅ | ✅ | ❌ | ✅ |
| Attractive card, swipe for the next | ❌ | ❌ | ❌ (name only) | — | ✅ |
| Avoids places you've been | ❌ | ❌ | ❌ | — | ✅ |
| Collects visited places into a map | ❌ | ❌ | ❌ | ✅ | later |
| Chinese, more languages later | Chinese only | ✅ | English only | partly | ✅ |

### A.6 Related open-source projects (GitHub, checked 2026-12-06)

| Project | What it does | Data source | License |
|---|---|---|---|
| [christarazi/random-restaurant-generator](https://awesome.ecosyste.ms/projects/github.com%2Fchristarazi%2Frandom-restaurant-generator) | Android: one random nearby restaurant, **swipe left for the next**, swipe right for details, favourites | Yelp | GPL-3.0 |
| [sam-pop/DineTonight](https://github.com/sam-pop/DineTonight) | Web: one tap picks a random well-rated nearby restaurant, with navigation | Google Places | to check |
| [usainbloot/wheel-of-lunch](https://github.com/usainbloot/wheel-of-lunch) | Web: a wheel of 12 nearby places | Google Places | to check |
| [pjaerr/findr](https://awesome.ecosyste.ms/projects/github.com%2Fpjaerr%2Ffindr) | Web: swipe through nearby things to do, Tinder-style | Foursquare | to check |
| [getsambal/sambal](https://github.com/getsambal/sambal) | Mobile app: swipe cards to discover food | to check | to check |

Use: reference for the "random pick + swipe card" interaction and data-API code. If the app is ever closed-source and commercial, GPL code cannot be copied in, and the other projects' licenses must be checked one by one.

---

## Appendix B. Hypotheses to validate

| ID | Hypothesis | How to validate | Current evidence |
|---|---|---|---|
| H1 | People **often** don't know where to go when they want to go out, and today's methods are agonising and waste time | Interviews | Indirect: blind-box travel and citywalks are popular ([ifeng](https://news.ifeng.com/c/8uaSPBdA3Lh)) |
| H2 | People accept "**one place at a time**" and actually go | Experiment D | **No evidence**: similar apps have almost no ratings |
| H3 (deferred with Tracker) | People are willing to mark visited places by hand and look back at them later | Interviews | Indirect: Polarsteps has 20 million users |
| H4 | A card (photo + introduction) gets people out more than a place name alone | Experiment D comparison | No evidence |

**H2 is the riskiest** and must be validated first.

---

## Appendix C. Validation plan (two weeks, done in person)

**Experiment A: try the competitors (in progress)**

| Product | Finding (2026-12-05) |
|---|---|
| DayWeave's Roll & Go | Closest to the idea, but just a simple web page, not a full mobile app |
| Polarsteps | Mainly for long trips; doesn't cover "roll a dice on an ordinary day and go somewhere nearby" |
| Gacha | Not findable by web search. Checked: it is in the Malaysian App Store, iOS only, and its generic name is buried among games, so it has almost no exposure |
| Zuji Shiguangji | Not tried (few users). **Still to do**: it is the only competitor with both footprints and "random trips" |
| Xiaohongshu Diandian | Not tried yet |

**Experiment B: user interviews**

- Find 5–10 people who recently wanted to go out but didn't know where, covering both local and travel scenarios.
- Ask first about **what they actually did**, and introduce the idea only at the end; don't ask "would you use it".
- Outline:
  1. When was the last time you didn't know where to go? **How did you finally decide?** Which app, and how long did it take?
  2. What was the most annoying part of that?
  3. When reading guides, have you ever become more torn the more you read?
  4. When looking for places abroad, do you mostly use Xiaohongshu, Google Maps, Dianping, or ask an AI? Does Google work for you abroad?
  5. On weekends in your own city, do you also not know where to go?
  6. Do you have a habit of marking places you've been on a map?
  7. (Introduce the idea last) If an app gave you one place card at a time and one swipe changed it, would you use it? **What would stop you?**

**Experiment C: Xiaohongshu concept post**

- Post under topics such as #MalaysiaTravel, #KualaLumpur and #citywalk, with card sketches.
- Watch saves, whether comments ask "where can I download it", and whether anyone messages privately.

**Experiment D: manual draws (Zappos-style, the most important)**

No code at all:

1. Find 3–5 friends who are travelling or going out at the weekend.
2. When they don't know where to go, they send you their location on WeChat.
3. You pick one well-rated nearby place that is open now and **reply with just one**, for example: "🎲 Thean Hou Temple · 12 min walk · 4.6 · open until 22:00".
   - **To test H4**: sometimes send only that one line, sometimes add a photo and two or three sentences of introduction (a mock card), and compare which gets more people to go.
4. Record: whether they **went**, **how many times they asked for another**, and whether they **came back on their own**.

**Decision criteria (set before looking at results)**

| Result | Condition | Next step |
|---|---|---|
| ✅ Continue | ≥ 6/10 interviewees have been stuck agonising over where to go; ≥ 50% actually went after a draw; at least 3 came back on their own | Move to step 1: write the intent doc |
| 🔄 Adjust | The pain exists, but people prefer a list or care more about footprints | Adjust the positioning and test another round |
| ⛔ Stop | Most people find Xiaohongshu or AI good enough, and nobody goes on manual draws | Change direction. As the course puts it, that is a result too |

**Interview note template**

```
Interviewee: (code)   Region:      Scenario: local / travel
1. Experience of not knowing where to go (their words):
2. How they decided and how long it took:
3. Most annoying step:
4. Usual tools for finding places:
5. Do they get stuck on local weekends:
6. Reaction to the concept (their words):
7. Reasons they wouldn't use it:
8. My observation (did their eyes light up?):
```

---

## Appendix D. Sources and reliability

| Reliability | Sources |
|---|---|
| Official | [Google Ask Maps](https://blog.google/products-and-platforms/products/maps/ask-maps-immersive-navigation/); [Google Maps pricing](https://developers.google.com/maps/billing-and-pricing/pricing); [Polarsteps user count](https://www.polarsteps.com/news/20-million-travelers-and-counting-tech-success-story-polarsteps-celebrates-its-fast-growing-community); [Polarsteps Plus](https://www.polarsteps.com/news/polarsteps-launches-polarsteps-plus-a-new-subscription-for-its-most-dedicated-travelers); [DayWeave](https://dayweave.com/about) |
| App store pages (developer claims) | Gacha, MapSpinner, Zuji Shiguangji, Xiaolüdou, Shijie Miwu, Randonautica (links in Appendix A) |
| Mainstream media | [Bloomberg: Taiwan bans RedNote](https://www.bloomberg.com/news/articles/2025-12-05/taiwan-bans-china-s-rednote-app-for-a-year-citing-fraud-worries); [The Star: Xiaohongshu and Malaysian tourism](https://www.thestar.com.my/aseanplus/aseanplus-news/2024/12/08/xiaohongshu-the-chinese-app-transforming-malaysias-tourism-landscape); [PhocusWire: ChatGPT travel apps](https://www.phocuswire.com/openai-chatgpt-apps-expedia-booking-tripadvisor); [China Daily: street rankings](https://cn.chinadaily.com.cn/a/202601/07/WS695e0f41a310942cc499a6c0.html) |
| Chinese media / reviews | [sznews: must-eat list](https://www.sznews.com/news/content/2026-08/27/content_32157698.htm); [East Money: must-visit list](https://finance.eastmoney.com/a/202609013861120119.html), [AI street rankings](https://finance.eastmoney.com/a/202609103870490686.html); [TMTPost](https://www.tmtpost.com/8013835.html); [The Paper](https://www.thepaper.cn/newsDetail_forward_32346525); [ifanr: Diandian](https://www.ifanr.com/1655559); [ifeng: blind-box travel](https://news.ifeng.com/c/8uaSPBdA3Lh) |
| Third-party estimates (less reliable) | [AppGoblin](https://appgoblin.info/apps/1493743521); [appstor.io](https://appstor.io/app/where-should-i-eat-random-restaurant-picker) |

**To verify**:

- Where card photos and introductions come from and what they cost: Google Places bills every photo load separately (decided in step 3, the product doc)
- How "visited" is marked on the card (D-02)
- Whether Google works abroad (it may not on a roaming Chinese SIM; ask in interviews), which decides whether place data comes from Google or another source
- When Ask Maps reaches Southeast Asia, and whether it supports Chinese
- What Zuji Shiguangji's "random trips" actually does (try it in experiment A)
- Whether the Wandice trademark, App Store / Google Play name and domains are available (D-05)
