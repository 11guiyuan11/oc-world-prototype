# OCREATE · OC 世界观创作平台

OC（Original Character）世界观创作、管理、展示与协作平台。当前仓库包含：

- `src/`：原有 React 纯前端原型（保留，作为交互与视觉参考，**未改动**）
- `server/`：Spring Boot 3.2 单体后端（M0 已完成）
- `admin-web/`：Vue 3 + Element Plus 管理端（M0 已完成）
- `user-web/`：Vue 3 + Element Plus 用户端（M0 已完成）
- `全栈版项目策划案.md`：产品、商业模式、计费、权限与合规
- `全栈版技术方案-v1.2.md`：课程栈落地技术方案（无 Mock 口径）

> `src/` 是原有 React 纯前端原型，**本次未改动**。它的完整说明保留在 [README-原型.md](<README-原型.md>)，交互与视觉基线见 [原型设计方案.md](<原型设计方案.md>)。

## 技术栈

| 端 | 技术 |
|---|---|
| 后端 | JDK 17、Spring Boot 3.2.5、Spring Security + JWT、MyBatis-Plus 3.5.7、MySQL 8、Flyway、Springdoc OpenAPI、Lombok |
| 管理端 | Vue 3、Vite 5.4.11、Vue Router 4.4.5、Axios 1.7.7、Element Plus 2.8.4、Pinia |
| 用户端 | Vue 3、Vite 5.4.11、Vue Router 4.4.5、Axios 1.7.7、Element Plus 2.8.4、Pinia、Vue Flow 1.48（含 MiniMap）、Three.js 0.187、d3-force-3d 3.0、html-to-image |

## 本地启动

### 1. 准备 MySQL

```sql
CREATE DATABASE ocreate DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

默认连接：`root / 123456`，可用环境变量覆盖：

```bash
DB_USERNAME=root
DB_PASSWORD=123456
JWT_SECRET=至少32字节的随机字符串
```

> 生产环境必须替换 `JWT_SECRET` 与数据库密码。

### 2. 启动后端

```bash
cd server
mvn spring-boot:run
```

- 端口：默认 `8080`，可通过 `SERVER_PORT` 覆盖
- Flyway 首次启动自动执行 `V1__init.sql` 到 `V16__codex_upgrade.sql`
- Swagger：<http://localhost:8080/swagger-ui.html>
- 健康检查：<http://localhost:8080/api/public/health>

如果 `8080` 被其他进程占用，可换端口启动：

```powershell
$env:SERVER_PORT = '8081'
& 'D:\apache-maven-3.8.3\bin\mvn.cmd' spring-boot:run
```

启动前端时把代理指向新端口：

```powershell
$env:VITE_API_TARGET = 'http://localhost:8081'
npm run dev
```

Windows 如果 `mvn spring-boot:run` 报 `JAVA_HOME` 未定义，先设置 JDK 17：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17.0.4.1'
```

本机 Maven 不在 PATH 时，可使用：

```powershell
& 'D:\apache-maven-3.8.3\bin\mvn.cmd' spring-boot:run
```

如果本机 Maven 本地仓库不可写，可指定工作区仓库：

```powershell
& 'D:\apache-maven-3.8.3\bin\mvn.cmd' '-Dmaven.repo.local=D:\企业级项目开发\TongRen\.m2repo' spring-boot:run
```

### 3. 启动管理端

```bash
cd admin-web
npm install
npm run dev
```

- 地址：<http://localhost:5173>
- 初始管理员：`admin@ocreate.local / Admin@123456`
- 首次登录后请修改密码（接口已提供 `PUT /api/auth/password`）

### 4. 启动用户端

```bash
cd user-web
npm install
npm run dev
```

- 地址：<http://localhost:5174>
- 演示用户：`demo@ocreate.local / Demo@123456`
- 也可以直接在注册页创建新账号，注册会自动创建个人工作区

### 演示路径

1. 用户端登录 `demo`，新建世界观与 2 个角色。
2. 进入世界观，依次体验关系图、时间轴、图鉴地图、展示卡与 AI 检查。
3. 展示卡保存后打开公开链接，确认免登录访问与浏览计数。
4. 团队页创建团队，复制邀请链接；用另一个账号注册/登录后接受邀请。
5. 管理端 `admin@ocreate.local / Admin@123456` 进入用户管理，赠送买断或点数。
6. 未配置 `DEEPSEEK_API_KEY` 时 AI 页会明确提示不可用，且不扣点。

### 邮箱 / 手机号登录

- 注册页可切换“邮箱注册 / 手机号注册”，登录页可切换“邮箱登录 / 手机号登录”。
- 手机号格式：`1[3-9]` 开头的 11 位中国大陆号码，全局唯一。
- 登录接口使用 `account` 字段，后端自动识别邮箱或手机号；旧客户端传 `email` 仍兼容。
- 当前未接入短信服务商，因此手机号注册/登录为“手机号 + 密码”，不做短信验证码，也不返回 Mock 验证码。
- 管理员账号仍通过邮箱登录。

## M0–M3 已实现（支付宝沙箱支付已接入）

**M0 基础设施**

- 统一返回 `Result`、分页 `PageResult`、`BusinessException`、全局异常处理
- Spring Security + JWT（Access 2h + Refresh 7d，Refresh 轮换、`token_version` 注销）
- 注册、用户登录、管理员登录、刷新、退出当前/全部设备、当前用户、修改密码
- 用户端支持**邮箱或手机号**注册/登录；手机号为 11 位中国大陆号码，当前使用手机号 + 密码，不发送短信验证码（未接短信服务商，不做 Mock 验证码）
- 管理端仍使用邮箱登录
- 注册时自动创建个人工作区与 OWNER 成员
- MyBatis-Plus 分页、逻辑删除、乐观锁、自动填充、防全表更新
- Flyway 管理表结构：`sys_user`、`sys_user_token`、`oc_workspace`、`oc_workspace_member`、`oc_plan`、`oc_credit_pack`
- 管理端登录、路由守卫、Axios 拦截器、后台布局、看板
- 用户端注册/登录、路由守卫、用户布局、首页、定价页（读取真实 `oc_plan` / `oc_credit_pack`）
- 公开接口：健康检查、计划、点数包

**M1 核心内容**

- 世界观：分页、关键词搜索、创建、详情、编辑（`@Version` 乐观锁）、删除
- 角色：角色档案、身份/阵营/年龄/别名、头像与主题色、性格标签、长文设定、外貌、禁忌、人物面板维度、置顶、关系/事件统计、筛选/排序/网格列表视图、角色详情抽屉
- 图片上传：本地磁盘 + `/uploads/**` 静态映射 + 存储配额校验；用户端可上传封面/头像
- 免费额度：1 个世界、每世界 5 个角色；超限返回 `PLAN_3001`，前端展示后端错误文案
- 管理端：用户列表（条件/分页）、用户详情、封禁/解封、重置密码、看板实时统计
- 用户端页面：我的世界观、世界观详情、角色卡片与编辑弹窗
- M1 阶段测试数据已清理；当前 `demo` 账号已预置《雾港纪事》完整演示世界（见 M3 说明）

**M2 创作链路**

- 关系管理：关系增删改、颜色、线型、备注、拖拽连线创建
- 2D 关系图：Vue Flow 自定义角色卡片/关系边、拖拽节点重排、Handle 拖拽连线、搜索与类型筛选、一键聚焦、关系悬停详情、关系路径查找、MiniMap、全屏、导出 PNG、图与表联动、`d3-force-3d` 2D 力导向布局；支持团队/我的双轨、历史版本与 WebSocket 实时同步
- 3D 关系星图：Three.js 立体节点、四芒星晶体锚点与星芒（纯图形不叠字）、按关系度数缩放、倾斜轨道环与环绕卫星、主题色角色标识、箭头化关系、实线/虚线/点线线型映射、连线流动粒子与彗星头、悬停关系名标签与关系详情、选中一度关系聚焦、分层星空粒子、银河穹顶背景、圆形星台与暗角、关系类型图例、标签避让与景深淡出、入场绽放动画、Bloom 辉光、景深、`d3-force-3d` 力导向布局、阵营分簇、节点钉住、OrbitControls 旋转/缩放/自动旋转；布局支持团队/我的双轨、历史版本恢复、WebSocket 实时同步，通过 `oc_relation_layout` / `oc_relation_layout_history` 服务端持久化（乐观锁）；3D 组件懒加载，不拖慢 2D 首屏
- 时间轴：编年史布局、纪元分组、年份索引/总览、空白期提示、事件类型与重要度、标签、关联角色/地图/图鉴/相关事件、搜索与多条件筛选、详情抽屉、快速新增、同年排序、纪元管理、历史版本恢复、PNG 导出/打印、URL 状态与 WebSocket 实时协作；支持公开只读编年史链接（字段可见性开关）与 AI 编年史草稿生成
- 图鉴：角色/地点/组织/物品/种族/术语分类，摘要/封面/置顶、分类与标签筛选、搜索排序、网格/列表视图、条目详情抽屉与封面预览
- 地图：多层级世界/区域/城市地图、缩放平移、Marker 类型/图标/标签/拖拽、区域 Polygon、路线、图鉴/角色/时间线关联、MiniMap、全屏、PNG 导出、地图历史与 WebSocket 实时协作；比例坐标按底图内容存储，避免 letterbox 偏移
- 展示卡：6 套主题、名片/长图/海报三种版式、头像/别名/阵营/年龄/人物面板等字段开关、保存生成公开链接、PNG 导出
- AI 检查：结构化问题报告（严重/提醒/轻微）、检查重点、聚焦角色、问题定位/原文引用/修改建议、复制报告；无 Key 时明确不可用
- 公开分享页：`/share/:slug` 免登录访问，服务端只返回公开字段并统计浏览
- 免费版导出/公开页带 OCREATE 水印；后续改为服务端渲染
- M2 功能可直接在《雾港纪事》演示世界中体验

**M3 非支付部分（已完成）**

- 权益：免费版 / 买断版；管理员可赠送买断，自动同步工作区计划、5GB 存储与去水印
- 点数：账户余额、流水、管理员赠送、AI 预扣/结算/失败退还
- 支付宝沙箱支付：买断版 68 元、点数包 6/30/98 元；订单快照、支付回调验签、app_id/seller_id/金额校验、幂等履约、主动查询、超时关单前支付宝查询、关单补偿、迟到支付补履约；买断权益与点数自动到账
- 支付页与结果页：`/pricing` 下单前确认虚拟商品规则、跳转支付宝，`/pricing/result` 轮询订单状态并支持继续支付；管理端订单列表支持详情、状态日志、支付流水、手动同步与重复支付退款
- 异常处理：重复买断支付标记为 `DUPLICATE` 且不重复发权益，管理员核对后原路退款；重复支付订单退款后为 `REFUNDED`，并写入 `oc_refund` 与状态日志
- 退款策略：虚拟商品不支持用户七天无理由退款，系统不开放用户主动退款入口；仅管理端对重复支付等异常订单做原路退款
- 账户中心：资料、计划、点数余额、存储、点数流水、头像上传
- 主页外观：6 个预设主题色 + 自定义颜色、主页背景上传/移除；主题色同步到按钮、菜单与首页 Hero
- 团队：买断版最多 1 个团队工作区、5 个席位；邀请链接、接受邀请、OWNER/ADMIN/EDITOR/VIEWER、移除成员
- 工作区切换：我的世界观顶部可切换个人/团队工作区，只读角色隐藏写操作
- AI：真实 DeepSeek 同步接口，一致性检查 2 点/次、灵感追问 1 点/次；未配置 Key 返回 503，不返回模拟内容
- 演示账号 `demo@ocreate.local` 已赠送买断版 + 100 点，并预置五个演示世界：**《雾港纪事》**（9 角色 / 17 关系 / 14 事件 / 13 图鉴 / 5 地图标记）、**《灰烬天穹》**（9 / 12 / 16 / 12 / 8）、**《长夜铸星录》**（9 / 12 / 15 / 12 / 8）、**《雷雨》**（8 角色 / 19 关系 / 4 图鉴 / 2 事件，2D 人物关系图）、**《海绵宝宝》**（11 角色 / 15 关系 / 4 图鉴 / 2 事件，3D 人物关系星图）；主页已设置为海洋青主题 + 雾港封面背景，可在账户中心修改
- 全新数据库首次启动时由 `V18__seed_demo_worlds.sql` 自动写入三个世界、角色、关系、时间线、图鉴、地图标记、分享卡和公开编年史；`V19__seed_relation_worlds.sql` 额外写入《雷雨》《海绵宝宝》两个人物关系世界（含 2D/3D 布局）；图片位于 `server/src/main/resources/static/seed/`，通过 `/seed/**` 访问（生产 Nginx 需像 `/uploads/**` 一样转发到后端）。已有同名世界时自动跳过，不重复插入
- 公开编年史示例：`/share/timeline/6aba539ceb90`（灰烬天穹）、`/share/timeline/c65012883581`（长夜铸星录）、`/share/timeline/d5997b051a78`（雾港纪事）

### 用户端界面设计系统

- **设计令牌**：`user-web/src/styles/index.css` 统一声明背景、表面、描边、文字、圆角、阴影与 Element Plus 主题变量；用户设置的主题色依旧由 `utils/theme.js` 生成并实时写入 `--el-color-primary`，外壳、首页与控件统一跟随
- **ATLAS 工作台布局**：`UserLayout.vue` 重构为「指挥条 + 上下文导航 + 画布 + 检查器」四区骨架
  - 指挥条（54px）：品牌 + 工作区切换器 + 全局搜索（⌘K，回车带入 `/worlds?keyword=`）+ 点数徽标 + 用户胶囊
  - 上下文导航（262px）：工作区级入口 + 「当前世界」卡片 + 该世界六个分区（概览与角色 / 关系图 / 时间轴 / 图鉴地图 / 展示卡 / AI 检查），带真实计数徽标
  - 检查器（280px）：当前世界档案、创作统计（角色 / 关系 / 事件 / 图鉴）、最近角色、快捷入口；**关系图页不挂载**，保证 2D / 3D 画布整幅可用
  - `WorldTabs` 瘦身为面包屑（我的世界观 / 世界名 / 当前分区），六个世界页面零改动
- **极光渐变背景**：body 固定三层径向渐变，与 Element Plus 主题色联动
- **3D 关系星图零改动**：本轮布局重构未触碰 `components/Relation3D.vue`（SHA256 实施前后完全一致），关系图页不挂载右侧检查器，画布宽度与改造前一致
- **控件精修**：按钮/输入框/标签/卡片/表格/对话框/抽屉/菜单/分页统一圆角、悬浮位移、焦点光环与浅色滚动条
- **页面打磨**：首页卡片改为「标题 + 副标题」结构，步骤与能力列表改为编号/勾选行；登录与注册页改为银河夜空 + 毛玻璃卡片，与 3D 星图保持同一产品气质
- **排版修正**：标签、单选按钮、药丸徽标统一 `white-space: nowrap`，避免窄容器内文字竖排；图鉴分类药丸、世界详情 Hero 徽标、AI 检查与展示卡头部的小字号标注统一上调并修正相互重叠

### AI 配置

```powershell
$env:DEEPSEEK_API_KEY = 'sk-...'
$env:DEEPSEEK_MODEL = 'deepseek-chat'   # 可选
$env:DEEPSEEK_BASE_URL = 'https://api.deepseek.com'  # 可选
```

设置后重启后端。未设置 Key 时 AI 接口返回 `AI_5000`，不会扣点。

### 支付宝沙箱配置

先把密钥文件放到不入库的 `server/certs/alipay/`：

```text
server/certs/alipay/app_private_key.pem    # 应用私钥（PKCS8）
server/certs/alipay/alipay_public_key.pem  # 支付宝公钥
```

启动后端前设置：

```powershell
$env:ALIPAY_ENABLED = 'true'
$env:ALIPAY_APP_ID = '2021...'
$env:ALIPAY_SELLER_ID = '2088...'                    # 必填，回调必须严格匹配
$env:ALIPAY_PRIVATE_KEY_PATH = 'D:\...\server\certs\alipay\app_private_key.pem'
$env:ALIPAY_PUBLIC_KEY_PATH = 'D:\...\server\certs\alipay\alipay_public_key.pem'
$env:ALIPAY_NOTIFY_URL = 'https://你的公网域名/api/public/payments/alipay/notify'
$env:ALIPAY_RETURN_URL = 'https://你的公网域名/pricing/result'   # 必填；本地联调可填 http://localhost:5174/pricing/result
$env:ALIPAY_GATEWAY = 'https://openapi-sandbox.dl.alipaydev.com/gateway.do'
$env:ALIPAY_SANDBOX = 'true'
$env:ALIPAY_TIMEOUT_EXPRESS = '30m'                  # 可选，默认 30m；本地关单会自动多留 2 分钟缓冲
```

配置项齐全后访问 `GET /api/public/payments/config` 返回 `enabled: true`；缺任意一项返回 `enabled: false` 和具体原因，定价页会显示原因并禁用支付按钮。`ALIPAY_SELLER_ID`、`ALIPAY_RETURN_URL`、`ALIPAY_TIMEOUT_EXPRESS` 均参与配置校验，`ALIPAY_SANDBOX` 与网关不匹配时也会拒绝启用。回调必须是支付宝服务器可访问的 HTTPS 地址，本地开发可用内网穿透。

回调接口：`POST /api/public/payments/alipay/notify`。服务端会验签并严格校验 `app_id`、`seller_id`、订单金额，按 `trade_no` 幂等履约。

关单与对账策略：

- 超时关单前先调用支付宝查询：已支付则补履约；确认未支付则调用 `alipay.trade.close` 后再关本地单；查询或关单失败保留 `PENDING` 下轮重试
- 已 `CLOSED` 的订单收到真实 `TRADE_SUCCESS` 回调时允许补履约，避免“用户已扣款但订单已关”
- 定时任务每 2 分钟主动同步待支付订单，补偿丢失的回调
- 买断版同一用户只保留一笔待支付订单；重复支付会进入 `DUPLICATE`，不重复发权益，管理端可原路退款

> 当前只接入支付宝沙箱；微信支付、正式商户证书与用户自助退款不在此范围。虚拟商品按你的规则不支持七天无理由退款；重复支付由管理端处理退款。

### 支付自动化测试

```powershell
cd server
mvn test
```

当前支付测试覆盖：回调验签、app_id/seller_id 校验、金额校验、迟到支付补履约、重复买断、幂等下单、超时关单查询、关单失败保留、重复支付退款与配置校验。

## 接口前缀与权限

| 前缀 | 权限 | 说明 |
|---|---|---|
| `/api/auth/**` | 匿名 | 注册、登录、管理员登录、刷新、登出 |
| `/api/public/**` | 匿名 | 健康检查、计划、点数包、公开分享 |
| `/api/user/**` | 登录用户（USER） | 创作、资产、AI、点数、团队、账户 |
| `/api/admin/**` | ADMIN | 用户、权益、点数、看板 |

### M1 新增接口

| 方法 | 路径 | 说明 |
|---|---|---|
| GET/POST | `/api/user/worlds` | 世界观分页/创建 |
| GET/PUT/DELETE | `/api/user/worlds/{id}` | 世界观详情/更新/删除 |
| GET/POST | `/api/user/worlds/{worldId}/characters` | 角色分页（关键词/阵营/标签/有头像/置顶/排序）/创建 |
| GET/PUT/DELETE | `/api/user/characters/{id}` | 角色详情/更新/删除 |
| GET | `/api/user/characters/{id}/profile` | 角色档案（关系与编年史足迹） |
| GET | `/api/user/worlds/{worldId}/character-facets` | 角色阵营/标签筛选面 |
| POST | `/api/user/assets/upload` | 图片上传（multipart） |
| GET | `/api/user/workspaces` | 我的工作区 |
| GET | `/api/admin/users` | 用户分页/条件查询 |
| GET | `/api/admin/users/{id}` | 用户详情 |
| PUT | `/api/admin/users/{id}/status` | 封禁/解封 |
| PUT | `/api/admin/users/{id}/password` | 重置密码 |
| GET | `/api/admin/dashboard` | 看板统计 |

### M2 新增接口

| 方法 | 路径 | 说明 |
|---|---|---|
| GET/POST | `/api/user/worlds/{worldId}/relations` | 关系列表/创建 |
| PUT/DELETE | `/api/user/relations/{id}` | 关系更新/删除 |
| GET/POST | `/api/user/worlds/{worldId}/timeline-events` | 时间轴列表（支持关键词/角色/类型/纪元/年份/有图筛选）/创建 |
| GET/PUT/DELETE | `/api/user/timeline-events/{id}` | 事件详情/更新/删除 |
| GET/POST | `/api/user/timeline-events/{id}/history`、`/history/{historyId}/restore` | 事件历史/恢复 |
| GET/POST | `/api/user/worlds/{worldId}/timeline-eras` | 纪元列表/创建 |
| PUT/DELETE | `/api/user/timeline-eras/{id}` | 纪元更新/删除 |
| GET/PUT | `/api/user/worlds/{worldId}/timeline-share` | 时间轴公开分享设置 |
| GET | `/api/public/timelines/{slug}` | 公开只读编年史 |
| POST | `/api/user/ai/timeline-drafts` | AI 编年史草稿（2 点） |
| WS | `/ws/timeline?worldId=...&token=...` | 时间轴实时协作 |
| GET/POST | `/api/user/worlds/{worldId}/codex-entries` | 图鉴列表（分类/关键词/标签/排序）/创建 |
| GET | `/api/user/worlds/{worldId}/codex-facets` | 图鉴分类/标签筛选面 |
| PUT/DELETE | `/api/user/codex-entries/{id}` | 图鉴更新/删除 |
| GET | `/api/user/worlds/{worldId}/map` | 获取/初始化根地图 |
| GET | `/api/user/worlds/{worldId}/map-nodes` | 地图层级列表 |
| GET | `/api/user/map-nodes/{id}` | 获取单张地图 |
| POST | `/api/user/worlds/{worldId}/map-nodes` | 创建子地图 |
| PUT | `/api/user/map-nodes/{id}` | 更新地图信息/底图 |
| POST/PUT/DELETE | `/api/user/map-nodes/{id}/markers`、`/markers/{id}` | 地图标记增改删 |
| POST/PUT/DELETE | `/api/user/map-nodes/{id}/shapes`、`/shapes/{id}` | 地图区域 |
| POST/PUT/DELETE | `/api/user/map-nodes/{id}/routes`、`/routes/{id}` | 地图路线 |
| GET/POST | `/api/user/map-nodes/{id}/history`、`/history/{historyId}/restore` | 地图历史/恢复 |
| WS | `/ws/map?worldId=...&token=...` | 地图实时协作 |
| PUT/DELETE | `/api/user/markers/{id}` | 标记更新/删除 |
| GET/POST | `/api/user/characters/{characterId}/share-card` | 获取/保存展示卡 |
| GET | `/api/public/shares/{slug}` | 公开分享页 |
| GET/PUT/DELETE | `/api/user/worlds/{worldId}/relation-layout?view=3D\|2D&scope=TEAM\|PERSONAL` | 3D/2D 布局读取/保存/重置（团队/我的） |
| GET | `/api/user/worlds/{worldId}/relation-layout/history?view=...&scope=...` | 布局历史版本 |
| POST | `/api/user/worlds/{worldId}/relation-layout/history/{historyId}/restore?view=...&scope=...` | 恢复历史布局 |
| WS | `/ws/relation-layout?worldId=...&token=...` | 3D 布局实时协作 |

### M3 接口（权益、点数、支付）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET/PUT | `/api/user/account` | 账户概览/修改资料 |
| GET | `/api/user/credits` | 点数余额 |
| GET | `/api/user/credits/ledger` | 点数流水 |
| POST | `/api/user/teams` | 创建团队（买断版） |
| GET | `/api/user/workspaces/{id}/members` | 团队成员 |
| POST | `/api/user/workspaces/{id}/invitations` | 生成邀请链接 |
| POST | `/api/user/invitations/{token}/accept` | 接受邀请 |
| PUT/DELETE | `/api/user/workspaces/{id}/members/{userId}` | 修改角色/移除成员 |
| POST | `/api/user/ai/consistency-checks` | AI 一致性检查（2 点） |
| POST | `/api/user/ai/inspirations` | AI 灵感追问（1 点） |
| GET | `/api/user/ai/usage` | AI 用量 |
| GET | `/api/public/payments/config` | 支付渠道是否就绪 |
| POST | `/api/user/payments/orders` | 创建支付宝订单（`Idempotency-Key`） |
| GET | `/api/user/payments/orders` | 我的订单 |
| GET | `/api/user/payments/orders/{orderNo}` | 订单状态/主动查询 |
| POST | `/api/user/payments/orders/{orderNo}/pay` | 继续支付已有待支付订单 |
| POST | `/api/public/payments/alipay/notify` | 支付宝异步回调（验签） |
| GET | `/api/admin/orders` | 管理端订单列表 |
| GET | `/api/admin/orders/{orderNo}` | 订单详情（商品快照/支付流水/状态日志/退款记录） |
| POST | `/api/admin/orders/{orderNo}/sync` | 手动查询支付宝并推进履约/关单 |
| POST | `/api/admin/orders/{orderNo}/refund` | 重复支付订单原路退款 |
| PUT | `/api/admin/users/{id}/grant-lifetime` | 管理员赠送买断 |
| PUT | `/api/admin/users/{id}/credits` | 管理员赠送点数 |

## 下一阶段

- **支付正式化**：支付宝正式商户证书、微信支付 Native、独立对账报表；沙箱支付与异常订单处理已接入
- **体验优化**：AI SSE 流式输出、服务端展示卡水印渲染、审计日志
- **P2**：3D 深化、导入向导、模板市场、地图热力图/迷雾

> 答辩口径：**不使用 Mock 支付与 Mock AI**。支付宝沙箱走官方 SDK、真实签名与验签，未配置凭证时明确降级为不可用；AI 使用真实 DeepSeek Key。虚拟商品不支持七天无理由退款。详见技术方案第 12 章。

## 目录说明

```
server/                 Spring Boot 后端
  src/main/java/com/ocreate/
    common/             Result、PageResult、异常、JWT、UserContext
    config/             Security、MyBatis-Plus、CORS、OpenAPI、静态资源
    security/           JWT 过滤器、401/403 处理
    entity/ mapper/ service/ controller/ dto/ vo/
  src/main/resources/db/migration/   Flyway 脚本
admin-web/              管理端 Vue 3
user-web/               用户端 Vue 3
uploads/                本地文件上传目录（已忽略）
```
