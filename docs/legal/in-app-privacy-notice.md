# Wandice in-app privacy notices (trial)

> ⚠ Changed by D-06 (2026-12-11): Amap (高德) is not used anywhere in v1: its free personal quota covers only personal research and coursework, and calls from outside mainland China are paid. Lines here that name Amap, 高德, gaode are out of date; revision: WD-31.

> WD-27, approved by the owner on 2026-12-11 ("确认，存吧"). Placeholders in 【】 must be filled in before the trial. The notice text is in Chinese because it is shown in the app (R-11). Its look follows DESIGN.md when the real app is built; this file fixes only the wording and the rules for when each notice appears.

## Rules

- **N-1 first-launch notice:** shown on the very first launch, before any Amap SDK call or network request. Amap's compliance guide requires this, and the agree and refuse buttons must be equally clear. Only after 「同意」 does the app call `updatePrivacyShow(…, true, true)` and `updatePrivacyAgree(…, true)` and start the Amap SDK.
- Both document links in N-1 open the full text inside the app. The privacy policy can also be reached from 我的 → 隐私政策, within 4 taps of the main screen (Amap's guide).
- **Refusing N-1:** a second, shorter notice (N-1b) explains why the app needs the agreement. If the user refuses again, the app closes; the notice shows again on the next launch. Amap needs the agreement before its SDK runs, so there is no limited mode without it.
- **N-2 location:** shown just before Android's own location permission dialog, the first time a start point is needed. If the user refuses, the app keeps working with random places around the world (P-13).
- **N-3 cross-border consent:** shown when the user starts to log in, before the email is sent anywhere. Login data is stored in Singapore, so separate consent is asked for it. Refusing only cancels login.
- **Changed policy:** when the privacy policy or user agreement changes in a way that matters, N-1 shows again with the first line "我们更新了隐私政策和用户协议，主要变化：…".

## N-1 First-launch notice

标题：欢迎使用 Wandice

正文：
> 在你开始掷骰子之前，请花一分钟了解我们怎么处理你的信息：
>
> · **位置**：只用来找你附近的地方，不会存到任何服务器。最近 5 个起点只保存在你的手机里。
> · **不登录也能用**：收藏只保存在手机里。登录只需要邮箱，用来在几台手机间同步收藏。
> · **地图和地点由高德地图提供**：高德 SDK 会在本机采集设备型号、操作系统等信息，用来显示地图和搜索地点。在中国大陆以外，我们改用 OpenStreetMap 等公开服务。
> · **没有统计、广告和追踪。**
>
> 详细内容请阅读[《用户协议》]、[《隐私政策》]和[《高德地图开放平台隐私权政策》]。点「同意」表示你已阅读并同意以上文件。

按钮：「不同意」　「同意」

## N-1b After refusing

> Wandice 的地图和地点搜索需要先征得你的同意才能启动。如果不同意，App 将无法使用。
>
> 你可以再看一下[《隐私政策》]，看完再决定。

按钮：「退出 App」　「再看看」（回到 N-1）

## N-2 Before the location permission

> **允许 Wandice 使用你的位置吗？**
>
> 我们用位置来找你附近的地方，并计算距离。位置不会存到任何服务器。
>
> 不允许也没关系：卡片会随机显示世界各地的地方，你也可以在地图上手动选起点。

按钮：「暂不」　「继续」（然后弹出系统的定位权限对话框）

(WD-46, 2026-12-22: the app shows this text without "，你也可以在地图上手动选起点", because D-08 removed the map; the clause can return as a search by name once that is built.)

## N-3 Before logging in

> **登录前请确认**
>
> 登录后，你的邮箱、收藏的地点和文件夹会保存在新加坡的服务器上，用来在你的几台手机之间同步。如果你在中国大陆，这意味着这些信息会传到境外。
>
> 服务器不保存你的位置和起点，只有你自己的账号能看到这些数据。你可以随时注销账号，删除云端数据。

按钮：「取消」　「同意并继续」
