# Arshi-Wandice · 市场调研（第 0 步）

- 日期：2026-12-05 起，2026-12-06 按讲师的"六个问题"模板重排
- 状态：桌面调研已完成，**用户验证（访谈、测试）还没开始**
- 格式依据：预备课附录 C"六个问题模板"、第 40 节"写完念给家里人听，听不懂就重写"；一年级第 1 课第 3 节"市场调研的本质是了解你的竞争对手"

> 结构：先写决策记录，正文是六个问题，接着是挑刺（附录 C 的配套 prompt），最后附竞品分析、验证计划和来源，作为六个问题的依据。

---

## 决策记录

**D-01 · 2026-12-05（12-06 更新交互）· 第一版只做"掷骰子"，旅行足迹放到后面**

- **核心功能**：掷骰子，随机给出一个附近的地点。
- **结果用卡片展示**：
  - 一次只显示**一张卡片**。卡片用地点的照片做背景，旁边配介绍文字、离你多远、评分等信息。
  - **卡片上没有按钮**，**滑动卡片**就切到下一个随机地点。
- **起点随你定**：
  - 默认用**当前位置**。
  - 也可以自己**选任意一个地点**做起点，比如家、酒店，或者准备要去的地方。
- **可以按类别掷**：早餐、午餐、晚餐、景点等。
- **场景**：本地日常随机出门、出门旅行，两种都适用。
- **后续功能**：Travel Tracker。走到哪里就点亮哪里，可以存照片。**不放进第一版。**

**D-02 · 2026-12-05 · 第一版可以标记"去过了"，并有"不再掷到去过的地方"开关**

- 可以把地点标记为"去过了"。第一版不做地图，也不存照片。
- 开关**打开**时，以后不会再掷到去过的地方；**关闭**时，去过的地方仍然可能被掷到。
- **待定**：
  - 卡片上没有按钮（D-01），"去过了"在哪里标记，还要再定。
  - 开关默认打开还是关闭，留到第 3 步写产品文档时决定。

**D-03 · 2026-12-06 · 目标用户不限地区和语言，先做中文版**

- 目标用户面向全世界，不分国内、海外：说中文的人，也包括说英文、马来语等其他语言的人。
- 第一版只做**中文版**，之后陆续增加其他语言。
- 暂不考虑变现。

**D-04 · 2026-12-06 · 第一版和 DayWeave 的 Roll & Go 的区别在卡片和趣味性**

- DayWeave 的 Roll & Go 功能掷完只告诉你一个地名。
- 我们用**卡片**呈现地点：地点照片做背景，配上介绍文字，让人看了就想去；滑一下就换下一张，像拆盲盒。

**D-05 · 2026-12-06 · App 英文名定为 Wandice**

- Wandice = wander（闲逛）+ dice（骰子），两个词共用中间的 d，意思是"掷个骰子，随便走走"。
- 读音按 "WAN-dice"。
- 初步搜索没发现同名 App；商标和各应用商店的同名检查还没做。

---

## 六个问题

### 1. 给谁用？这个人现在怎么凑合？

- **给**：想出门却不知道去哪的人，不限地区和语言；第一版先服务说中文的人（D-03）。两种典型场景：
  - **本地日常**：周末在家，想出去走走或吃顿饭，但不知道去哪。
  - **出门旅行**：住在酒店，早上起来没有安排。
- **他现在的做法（一步一步写）**：
  - 本地日常：
    1. 打开 Google 地图或大众点评，搜"附近"。
    2. 翻列表，比评分、看评论。
    3. 犹豫半天，最后还是去了常去的老地方。
  - 出门旅行：
    1. 打开小红书，搜"吉隆坡 必去"。
    2. 看十几篇笔记，越看越纠结。
    3. 再到 Google 地图上查距离、看有没有开门。
    4. 半小时后人还在酒店里。

### 2. 这一类东西，他心里排前两名的是谁？

- **小红书**：搜攻略笔记。
- **Google 地图**：搜附近、看评分。

> 同类的还有大众点评、高德扫街榜等榜单。专门"帮你随机决定"的 App 用户量都不大（见附录 A.2）。

### 3. 那两家没顾上的是什么？

- 它们给的是**更多信息**（一个列表、一堆笔记），不是**一个决定**。
- 它们回答的是"**大家都去哪**"：越热门越靠前，大家都被推向同几家店。
- 它们不管**你去过哪里**，不会帮你避开去过的地方。

### 4. 用一句话说你的东西

**"榜单告诉你大家都去哪，骰子带你去你还没去过的地方。"**

- 定位方法参照课程里七喜的"非可乐"（预备课第 33–36 节）：不跟大厂比数据和排名，站到榜单的反面，只占"**新鲜感、不用纠结、没去过的地方**"这个位置。
- 备选："不知道去哪？掷个骰子，滑一下就出发。"

### 5. 为了这一句，这四周不做什么？

- 不做：Travel Tracker（点亮地图、存照片）
- 不做：排一整天的行程
- 不做：攻略、评论、社区
- 不做：AI 聊天
- 不做：中文以外的语言
- 不做：收费和订票

### 6. 第四周看哪个数，算你做对了？

- 验证期（人工抽签，见附录 C 实验 D）：
  - 收到签以后**真的去了的比例 ≥ 50%**。
  - 至少 3 个人**主动再来要签**。
- 上线后：种子用户在一个月内掷骰子并真的去了 **≥ 3 次**的比例。

> 讲师要求：写完念给家里人听，听不懂就重写。

---

## 挑刺：扮演目标用户来质问

按附录 C 的配套 prompt："我为什么不直接问 ChatGPT / 用现成的 App？"

| 用户会问 | 目前的回答 |
|---|---|
| "我刷小红书就行了，为什么要用你的？" | 小红书给的是一堆笔记，要自己挑；骰子打开就给一个地点 |
| "我直接问 ChatGPT 不行吗？" | 可以。把地址和需求告诉它，它也能推荐附近的地方。区别是：要自己打字描述，回复是一段文字或一组推荐；骰子打开就掷，结果是一张带照片的卡片，并且会自动避开你去过的地方 |
| "DayWeave 的 Roll & Go 也能掷，你有什么不一样？" | Roll & Go 只给一个地名；我们给一张有照片、有介绍的卡片，滑一下就换。另外是手机 App、有中文、起点可以选任意地点、能避开去过的地方 |
| "掷到我不喜欢的怎么办？" | 滑一下就是下一张；可以按类别筛选 |
| "随机的地方会不会很烂？" | 只从评分高、正在营业的地方里抽 |
| "我一年才出国一两次" | 周末在本地也能用 |
| "高德、点评哪天也加个'随便挑一个'按钮呢？" | 我们还有"避开去过的地方"，之后有 Travel Tracker |

需要在实验中观察的：平均滑几张才出发；收到卡片的人是不是比只收到地名的人更常去；本地多久用一次。

---

## 附录 A. 竞品分析

按一年级第 1 课的竞品分析方法，比较"目标用户、核心功能、价格、短板"，找对手没顾上的那一块。

### A.1 直接对手：随机抽地点

| 产品 | 目标用户 | 核心功能 | 价格 | 短板 |
|---|---|---|---|---|
| [DayWeave 的 Roll & Go 功能](https://dayweave.com/roll-and-go) | 英文用户 | 选类别和预算，抽一个附近正在营业的地方 | 免费，靠打赏 | 只是网页；只给地名；不记录去过哪里；只有英文 |
| [Gacha – Random Eats & Trips](https://apps.apple.com/my/app/id6754163192) | 韩国为主 | 在地图上框一块区域，随机抽餐厅或景点 | 免费 | **还没有评分**；只有 iOS；名字太泛，搜不到 |
| [MapSpinner](https://apps.apple.com/us/app/mapspinner-find-hidden-gems/id6743109576) | 英文用户 | 一键生成附近的出游点子 | 免费，有内购 | **还没有评分** |
| [Randonautica](https://apps.apple.com/us/app/randonautica/id1493743521) | 年轻人猎奇 | 生成一个随机坐标去探险 | 免费，有内购 | 名气最大（iOS 约 61 万次安装，[AppGoblin](https://appgoblin.info/apps/1493743521)），但抽的是坐标，不保证好玩 |
| [Where Should I Eat?](https://appstor.io/app/where-should-i-eat-random-restaurant-picker) | 英文用户 | 随机挑附近餐厅 | 免费 | 约 4,400 个评分，只管吃饭 |

另外，[Tiny Decisions](https://apps.apple.com/us/app/tiny-decisions-spin-wheel/id1338769645) 这类通用决策转盘有 8.9 万个评分，选项要自己输入，和位置无关。

### A.2 用户最多的三个同类产品（2026-12-06 查询）

| 排名 | 产品 | 用户规模（公开可见） | 主要特征 |
|---|---|---|---|
| 1 | [Randonautica](https://apps.apple.com/us/app/randonautica/id1493743521) | iOS 约 61 万次安装、1.2 万个评分（[AppGoblin](https://appgoblin.info/apps/1493743521) 估算） | 生成随机坐标去探险，地点不一定是店铺或景点 |
| 2 | [Where Should I Eat?](https://appstor.io/app/where-should-i-eat-random-restaurant-picker) | 约 4,400 个评分，4.1 分 | 随机挑附近餐厅，只管吃饭 |
| 3 | [Restaurant Roulette](https://apps.apple.com/us/app/-/id1431314346) | 约 1,600 个评分，4.5 分 | 从自己建的餐厅清单里转盘抽，显示评分、距离、价格 |

口径：按 App Store 评分数和第三方安装量估算排序，不等于真实活跃用户数。

### A.3 足迹记录类（后续 Travel Tracker 的对手）

| 产品 | 目标用户 | 核心功能 | 价格 | 短板 |
|---|---|---|---|---|
| [Polarsteps](https://www.polarsteps.com/news/20-million-travelers-and-counting-tech-success-story-polarsteps-celebrates-its-fast-growing-community) | 欧美长途旅行者，2000 万用户 | 自动记录路线、照片，可以打印相册 | 免费；Plus 每年 €29.99 | 不帮你决定去哪；不覆盖日常出门 |
| [足迹时光机](https://apps.apple.com/cn/app/id1556184153) | 中文用户 | 足迹地图、AI 导游、**随机旅行** | 会员每年 $9.99 | 用户少（96 个评分）；"随机旅行"具体是什么还没试 |
| [世界迷雾](https://apps.apple.com/cn/app/n-a/id505367096) / [小旅豆](https://apps.apple.com/cn/app/id6739428170) | 中文用户 | 点亮走过的地方 | 世界迷雾 ¥198 买断 | 不帮你发现新地方 |

### A.4 用户现在凑合用的：真正的对手

| 产品 | 目标用户 | 怎么解决"去哪" | 短板 |
|---|---|---|---|
| **小红书** | 中文用户 | 搜攻略笔记；AI 搜索"点点"（[爱范儿](https://www.ifanr.com/1655559)） | 信息太多、越看越纠结；不管你此刻在哪、店有没有开 |
| **Google 地图** | 全球 | 附近搜索；2026 年 3 月推出 Ask Maps（[Google 官方](https://blog.google/products-and-platforms/products/maps/ask-maps-immersive-navigation/)） | Ask Maps 只在美国和印度；结果仍然是一组推荐 |
| **大众点评** | 中文用户 | 必吃榜已覆盖吉隆坡（[深圳新闻网](https://www.sznews.com/news/content/2026-08/27/content_32157698.htm)）；海外必玩榜（[东方财富](https://finance.eastmoney.com/a/202609013861120119.html)） | 榜单，要你自己选 |
| **高德扫街榜** | 中文用户 | 用真实导航和到店数据排名；100 天用户超 6.6 亿（[中国日报](https://cn.chinadaily.com.cn/a/202601/07/WS695e0f41a310942cc499a6c0.html)）；海外只确认新加坡（[钛媒体](https://www.tmtpost.com/8013835.html)） | 越热门越靠前，把人推向同几家店（[澎湃](https://www.thepaper.cn/newsDetail_forward_32346525)） |
| **ChatGPT 等 AI** | 所有人 | 告诉它地址和需求，它推荐附近的地方；Trip.com、Expedia 都在里面做了应用（[PhocusWire](https://www.phocuswire.com/openai-chatgpt-apps-expedia-booking-tripadvisor)） | 要自己打字描述；回复是文字或一组推荐 |

### A.5 空白对照

| | 小红书 / 点评 / 扫街榜 | Google 地图 | 抽签类 App | 足迹类 App | **我们** |
|---|---|---|---|---|---|
| 直接给**一个**结果 | ❌ | ❌ | ✅ | ❌ | ✅ |
| 只推荐正在营业、离你近的 | 部分 | ✅ | ✅ | ❌ | ✅ |
| 用好看的卡片呈现，滑动换下一个 | ❌ | ❌ | ❌（只给地名） | — | ✅ |
| 避开去过的地方 | ❌ | ❌ | ❌ | — | ✅ |
| 去过的地方收集成地图 | ❌ | ❌ | ❌ | ✅ | 后续 |
| 中文，之后多语言 | 只有中文 | ✅ | 只有英文 | 部分 | ✅ |

### A.6 相关开源项目（GitHub，2026-12-06 查询）

| 项目 | 做什么 | 数据来源 | 许可证 |
|---|---|---|---|
| [christarazi/random-restaurant-generator](https://awesome.ecosyste.ms/projects/github.com%2Fchristarazi%2Frandom-restaurant-generator) | Android：随机给一家附近餐厅，**左滑换下一个**，右滑打开详情，可收藏 | Yelp | GPL-3.0 |
| [sam-pop/DineTonight](https://github.com/sam-pop/DineTonight) | 网页：一键随机一家附近高分餐厅，可导航 | Google Places | 待核查 |
| [usainbloot/wheel-of-lunch](https://github.com/usainbloot/wheel-of-lunch) | 网页：取附近 12 个地点做转盘 | Google Places | 待核查 |
| [pjaerr/findr](https://awesome.ecosyste.ms/projects/github.com%2Fpjaerr%2Ffindr) | 网页：像 Tinder 一样滑动浏览附近可以做的事 | Foursquare | 待核查 |
| [getsambal/sambal](https://github.com/getsambal/sambal) | 手机 App：滑动卡片发现美食 | 待核查 | 待核查 |

用途：参考"随机挑选 + 滑动卡片"的交互和数据接口写法。如果以后要闭源商用，GPL 项目的代码不能直接拿来用，其他项目要逐个核查许可证。

---

## 附录 B. 要验证的假设

| 编号 | 假设 | 怎么验证 | 当前证据 |
|---|---|---|---|
| H1 | 想出门时**经常**"不知道去哪"，现在的办法让人纠结、浪费时间 | 访谈 | 有间接证据：盲盒旅行、citywalk 流行（[凤凰网](https://news.ifeng.com/c/8uaSPBdA3Lh)） |
| H2 | 愿意接受"**一次只给一个**"，并且真的照着去 | 实验 D | **没有证据**：同类 App 几乎没有评分 |
| H3（随 Tracker 延后） | 愿意手动标记去过的地方，之后会回头看 | 访谈 | 有间接证据：Polarsteps 有 2000 万用户 |
| H4 | 卡片（照片 + 介绍）比只给地名更能让人出门 | 实验 D 对比 | 没有证据 |

**H2 风险最大**，必须优先验证。

---

## 附录 C. 验证计划（两周，需要亲自做）

**实验 A：试用竞品（进行中）**

| 产品 | 试用结论（2026-12-05） |
|---|---|
| DayWeave 的 Roll & Go | 和设想最接近，但只是一个简单的网页，不是完整的手机 App |
| Polarsteps | 主要面向长途旅行；不覆盖"平时随手掷个骰子去附近玩"的场景 |
| Gacha | 网上搜不到。核实：App Store 马来西亚区有，只有 iOS，名字太泛被游戏淹没，说明几乎没有曝光 |
| 足迹时光机 | 没试（用的人少）。**仍然待办**：它是唯一同时有足迹和"随机旅行"的竞品 |
| 小红书点点 | 还没试 |

**实验 B：用户访谈**

- 找 5–10 个最近想出门却不知道去哪的人，本地和旅行场景都要有。
- 先问对方**过去实际怎么做**，最后才介绍想法；不要问"你会不会用"。
- 提纲：
  1. 最近一次不知道去哪是什么时候？**最后怎么决定的？**用了什么 App、花了多久？
  2. 那个过程里最烦的是什么？
  3. 刷攻略时，有没有越看越纠结的时候？
  4. 在国外找地方玩，最常用小红书、Google 地图、点评，还是问 AI？出国时 Google 能用吗？
  5. 周末在自己的城市，会不会也不知道去哪？
  6. 有没有在地图上标记去过地方的习惯？
  7. （最后再介绍）如果有一个 App 一次给你一张地点卡片，滑一下换下一张，你会用吗？**什么原因会让你不用？**

**实验 C：小红书概念帖**

- 发在 #马来西亚旅游、#吉隆坡、#citywalk 等话题下，配卡片草图。
- 看收藏数、评论里有没有人问"哪里下载"、有没有人私信。

**实验 D：人工抽签（Zappos 式，最关键）**

不写一行代码：

1. 找 3–5 个正在旅行或周末要出门的朋友。
2. 他们不知道去哪时，在微信里发位置给你。
3. 你挑一个附近评分高、正在营业的地方，**只回复一个**，例如："🎲 天后宫 Thean Hou Temple · 步行 12 分钟 · 4.6 分 · 营业到 22:00"。
   - **验证 H4**：有时只发地名这一行，有时配一张地点照片和两三句介绍（模拟卡片），比较哪种更多人真的去。
4. 记录：收到后**有没有去**、**要求换了几次**、有没有**主动再来要**。

**判断标准（先定好，再看结果）**

| 结果 | 条件 | 下一步 |
|---|---|---|
| ✅ 继续 | ≥ 6/10 受访者有"不知道去哪又很纠结"的经历；收到签后真的去了 ≥ 50%；至少 3 人主动再来要 | 进入第 1 步：写理解文档 |
| 🔄 调整 | 痛点存在，但大家更想要列表，或更在意足迹 | 调整定位，再测一轮 |
| ⛔ 停止 | 大部分人觉得小红书或 AI 就够用，人工抽签也没人去 | 换方向。按课程的说法，这也是收获 |

**访谈记录模板**

```
受访者：（代号）   地区：      场景：本地 / 旅行
1. 不知道去哪的经历（原话）：
2. 当时怎么决定的、花了多久：
3. 最烦的一步：
4. 常用的找地方工具：
5. 本地周末会不会不知道去哪：
6. 听完概念后的反应（原话）：
7. 不会用的原因：
8. 我的观察（有没有眼睛一亮？）：
```

---

## 附录 D. 来源与可信度

| 可信度 | 来源 |
|---|---|
| 官方 | [Google Ask Maps](https://blog.google/products-and-platforms/products/maps/ask-maps-immersive-navigation/)；[Google Maps 价格](https://developers.google.com/maps/billing-and-pricing/pricing)；[Polarsteps 用户数](https://www.polarsteps.com/news/20-million-travelers-and-counting-tech-success-story-polarsteps-celebrates-its-fast-growing-community)；[Polarsteps Plus](https://www.polarsteps.com/news/polarsteps-launches-polarsteps-plus-a-new-subscription-for-its-most-dedicated-travelers)；[DayWeave](https://dayweave.com/about) |
| 应用商店页面（开发者自述） | Gacha、MapSpinner、足迹时光机、小旅豆、世界迷雾、Randonautica（链接见附录 A） |
| 主流媒体 | [Bloomberg：台湾封锁小红书](https://www.bloomberg.com/news/articles/2025-12-05/taiwan-bans-china-s-rednote-app-for-a-year-citing-fraud-worries)；[The Star：小红书与马来西亚旅游](https://www.thestar.com.my/aseanplus/aseanplus-news/2024/12/08/xiaohongshu-the-chinese-app-transforming-malaysias-tourism-landscape)；[PhocusWire：ChatGPT 旅行应用](https://www.phocuswire.com/openai-chatgpt-apps-expedia-booking-tripadvisor)；[中国日报：扫街榜](https://cn.chinadaily.com.cn/a/202601/07/WS695e0f41a310942cc499a6c0.html) |
| 国内媒体 / 测评 | [深圳新闻网：必吃榜](https://www.sznews.com/news/content/2026-08/27/content_32157698.htm)；[东方财富：必玩榜](https://finance.eastmoney.com/a/202609013861120119.html)、[扫街榜 AI 化](https://finance.eastmoney.com/a/202609103870490686.html)；[钛媒体](https://www.tmtpost.com/8013835.html)；[澎湃](https://www.thepaper.cn/newsDetail_forward_32346525)；[爱范儿：点点](https://www.ifanr.com/1655559)；[凤凰网：盲盒旅行](https://news.ifeng.com/c/8uaSPBdA3Lh) |
| 第三方估算（参考价值较低） | [AppGoblin](https://appgoblin.info/apps/1493743521)；[appstor.io](https://appstor.io/app/where-should-i-eat-random-restaurant-picker) |

**待核实**：

- 卡片上的地点照片和介绍文字从哪来、要花多少钱：Google Places 的照片每加载一张都要单独计费（第 3 步写产品文档时决定）
- "去过了"在卡片上怎么标记（D-02）
- 出国时能不能用 Google（中国手机卡漫游时可能用不了；在访谈中问），这决定地点数据用 Google 还是其他来源
- Ask Maps 什么时候进入东南亚，支不支持中文
- 足迹时光机的"随机旅行"具体是什么（在实验 A 中试）
- Wandice 的商标、App Store / Google Play 同名、域名是否可用（D-05）
