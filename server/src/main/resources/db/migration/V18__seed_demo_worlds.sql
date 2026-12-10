-- Auto-generated demo content seed.
-- Idempotent: skips worlds already present and rows with the seed ids.
-- Images are served from /seed/ (server/src/main/resources/static/seed).

SET @demo_id = (SELECT id FROM sys_user WHERE email = 'demo@ocreate.local' LIMIT 1);
SET @demo_ws = (SELECT id FROM oc_workspace WHERE owner_user_id = @demo_id ORDER BY id LIMIT 1);

-- Demo account: lifetime + 100 credits (fresh databases only).
INSERT INTO oc_entitlement (user_id, plan_code, source_type, source_id, start_time, status)
SELECT @demo_id, 'LIFETIME', 'SEED', 0, NOW(), 'ACTIVE'
WHERE @demo_id IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM oc_entitlement WHERE user_id = @demo_id AND plan_code = 'LIFETIME' AND status = 'ACTIVE'
);
UPDATE oc_workspace SET plan_code = 'LIFETIME', storage_limit = 5368709120
WHERE id = @demo_ws;
INSERT INTO oc_credit_account (user_id, balance, total_purchased, total_consumed)
SELECT @demo_id, 100, 100, 0
WHERE @demo_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM oc_credit_account WHERE user_id = @demo_id);
UPDATE oc_credit_account SET balance = 100, total_purchased = GREATEST(total_purchased, 100)
WHERE user_id = @demo_id AND balance = 0 AND NOT EXISTS (SELECT 1 FROM oc_credit_ledger WHERE user_id = @demo_id);
INSERT INTO oc_credit_ledger (user_id, change_amount, balance_after, type, ref_type, idempotency_key, remark)
SELECT @demo_id, 100, 100, 'SEED', 'SEED', 'seed:demo-credits', '演示数据初始化'
WHERE @demo_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM oc_credit_ledger WHERE user_id = @demo_id);

-- World 雾港纪事 (original id 8)
INSERT INTO `oc_world` (`id`, `workspace_id`, `user_id`, `name`, `tagline`, `genre_tags`, `era`, `calendar_name`, `calendar_start`, `cover_url`, `description`, `visibility`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1001', @demo_ws, @demo_id, '雾港纪事', '星历 302 年，雾从海上来，记忆被潮汐带走。', '["奇幻", "悬疑", "蒸汽朋克", "记忆悬疑", "群像"]', '蒸汽纪元', '星历', '288', '/seed/18d6ad9430c0424d910454c7d95512b4.png', '雾港是一座被潮汐与海雾共同统治的港口城市。白天，潮汐议会用蒸汽与律法维持秩序；入夜之后，雾里会传来不属于这个时代的钟声。

三年前，外港开始有人失踪。失踪者没有尸体，没有遗书，只在床头留下一枚停在 03:17 的怀表。潮汐议会称其为“记忆潮”，并封锁了旧灯塔以北的海域。

星历 302 年，雾月 3 日，雾港再次封港。调查员林见月接到一封没有署名的信，信上只有一句话：

“别相信灯塔上的光。”

潮下档案：雾港的官方历史由潮汐议会编纂，但真正的历史藏在退潮后露出的潮下档案里。首席档案官顾潮生保管着被抹去的名字；审计官祁砚正在发起清港审计，决定哪些人还有资格被记住；雾民歌者阿澜把名字唱进歌里。林见月寻找的姐姐林见星，可能就在雾隙深处，提着一盏没有火的灯。', 'PRIVATE', '2', '0', '2026-11-27 15:56:33', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM oc_world WHERE id = 1001 OR (name = '雾港纪事' AND user_id = @demo_id));

-- World 灰烬天穹 (original id 10)
INSERT INTO `oc_world` (`id`, `workspace_id`, `user_id`, `name`, `tagline`, `genre_tags`, `era`, `calendar_name`, `calendar_start`, `cover_url`, `description`, `visibility`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1002', @demo_ws, @demo_id, '灰烬天穹', '太阳碎裂后的第七十年，六座炉城吊在灰海之上，靠燃烧记忆维持最后的天光。', '["废土", "科幻", "悬疑", "群像", "末日"]', '余烬纪元', '炉历', '0', '/seed/930fb037c3554b49a1e00405b649cc4a.jpg', '七十年前，太阳在正午裂开。坠落的日核点燃了整片大陆，灰烬遮住天空，海面变成会呼吸的灰海。幸存者把六座城市吊上云层，用“升炉”和“天索”让它们彼此相连。

炉城的一切都靠炉心燃烧。炉心烧的不是煤，而是记忆：被选中的“持火者”会献出自己最珍贵的一段人生，让城市多亮一季。联盟把这称为“持火”，把拒绝称为“自私”。

如今主炉的火色开始发白，联盟执政官晏烬启动“第二太阳”计划，准备把整座城推上冷穹；归返派则相信灰海之下还有未熄的春天，只要找到足够多的回声石，就能让大地重新呼吸。

修炉师闻烛在一次例行维修中听见炉心咳嗽。她顺着声音找到了零号炉灵——一个不该拥有名字的城市之魂。零告诉她：主炉不是要熄灭，它是在醒来。', 'UNLISTED', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM oc_world WHERE id = 1002 OR (name = '灰烬天穹' AND user_id = @demo_id));

-- World 长夜铸星录 (original id 11)
INSERT INTO `oc_world` (`id`, `workspace_id`, `user_id`, `name`, `tagline`, `genre_tags`, `era`, `calendar_name`, `calendar_start`, `cover_url`, `description`, `visibility`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1003', @demo_ws, @demo_id, '长夜铸星录', '长夜三百年，人间以命铸星；每一颗星，都是一个不肯熄灭的名字。', '["东方奇幻", "宫廷", "悬疑", "群像", "宿命"]', '铸星纪', '星历', '0', '/seed/e0851cb6865f4080843084dd72246bc4.jpg', '三百年前，天穹最后一丝日光熄灭，长夜降临。幸存者在废都上建起大曜王朝，以“星钉”把伪造的星辰钉上夜空，靠星光照亮农田与城池。

铸星司以人寿为炉、以真名为引，每铸一颗星，就有一个人的名字从世间消失。星台宣称这是“与天换光”的代价。

如今皇帝萧重光病重，星台大祭司晏星沉准备点燃“帝星”，让皇权与长夜同寿；皇子萧承夜却在追查一颗从天外坠落的“无名星”。

女铸星匠姜照在师父沈观澜留下的废炉里，发现一颗没有名字、却还在呼吸的星。它叫出了她母亲的名字。', 'UNLISTED', '1', '0', '2026-12-10 15:16:17', '2026-12-10 15:25:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM oc_world WHERE id = 1003 OR (name = '长夜铸星录' AND user_id = @demo_id));

-- oc_character
INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1101', '1001', @demo_ws, @demo_id, '林见月', '["见月", "雾港的耳朵"]', '潮汐议会调查员', '27', '潮汐议会', '/seed/c356195ec92e4c1eae8c9b080dbd1bd8.png', '#7c3aed', '雾港调查员，擅长从潮汐留下的痕迹里找回失踪者。她相信每一场雾都藏着一个人没说出口的名字。', '林见月出生在雾港外港的修船巷，母亲是潮汐议会最早的记录员。十七岁那年，她的姐姐林见星在一次雾潮中失踪，只留下一枚停在 03:17 的怀表。

她加入潮汐议会，从最底层的档案抄写员做到调查员。她熟悉雾港每一条暗巷、每一张潮汐表，也熟悉如何在议会面前装傻。她怕黑，却总在夜里出门；她不信任何人，却总在替别人收尸。', '["冷静", "敏锐", "嘴硬心软", "失眠"]', '黑发束起，常年穿一件洗得发白的风衣，左耳有一枚潮汐银环。右手指节有旧伤，握笔时会轻轻发抖。', '[{"value": 92, "dimension": "洞察"}, {"value": 74, "dimension": "共情"}, {"value": 61, "dimension": "战斗"}, {"value": 88, "dimension": "潮汐亲和"}]', '["姐姐的失踪", "深海钟声"]', '0', '3', '0', '2026-11-27 15:56:33', '2026-12-08 09:10:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1101');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1102', '1001', @demo_ws, @demo_id, '沈雾', '["老沈", "守灯人"]', '旧灯塔守夜人', '58', '守灯人', '/seed/7eb735b809f843e9a68d836b33fde2ef.png', '#0891b2', '旧灯塔最后一任守夜人。他记得每一次灯灭的夜晚，也记得每一个被雾带走的人。', '沈雾在旧灯塔守了三十一年。没有人知道他为什么不肯搬进城里，也没有人知道他每天黄昏对着海面说的那句话是什么。

他曾是潮汐议会的水文测量员，因“灯塔熄灭之夜”被除名。他收留过林见月，教她读雾、辨潮、在黑暗里不闭眼。他的左眼在那一夜之后再也看不见东西，但他坚持说，自己能看见雾里的船。', '["温和", "神秘", "守旧", "记性极好"]', '银灰短发，旧海军大衣，左手戴一只停摆的机械表。左眼蒙着薄纱，右眼却亮得吓人。', '[{"value": 86, "dimension": "洞察"}, {"value": 82, "dimension": "共情"}, {"value": 48, "dimension": "战斗"}, {"value": 96, "dimension": "潮汐亲和"}]', '["灯塔熄灭之夜", "那艘没有名字的船"]', '0', '0', '0', '2026-11-27 15:56:33', '2026-11-27 16:10:00'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1102');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1103', '1001', @demo_ws, @demo_id, '阿烬', '["烬哥", "灰帆的野狗"]', '灰帆会走私船长', '31', '灰帆会', '/seed/7fc311723dc143e4914fab1477440a90.png', '#ea580c', '灰帆会最年轻的船长，嘴上没有一句真话，却从没弄丢过一个答应带回来的人。', '阿烬在灰帆礁长大，十二岁第一次跟船，十九岁抢了第一艘属于自己的船。他不信议会、不信法律、不信明天，只信潮汐和欠条。

三年前，他替白鸦运过一只不能打开的箱子；两年前，他把苏弥从钟楼的火里拖出来；一年前，他开始替林见月跑一条不该跑的航线。他知道自己迟早会死在这片海上，但坚持要先把欠的债还清。', '["桀骜", "重诺", "爱赌", "怕水母"]', '乱发被海盐粘成一缕一缕，右眉有一道旧疤，耳后纹着灰帆。总穿一件不合身的船长外套，口袋里塞满欠条和糖。', '[{"value": 68, "dimension": "洞察"}, {"value": 57, "dimension": "共情"}, {"value": 89, "dimension": "战斗"}, {"value": 72, "dimension": "潮汐亲和"}]', '["那口不能打开的箱子", "水母"]', '0', '0', '0', '2026-11-27 15:56:33', '2026-11-27 16:09:00'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1103');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1104', '1001', @demo_ws, @demo_id, '苏弥', '["小苏", "钟表匠"]', '钟楼机械师', '24', '潮汐议会', '/seed/ce9f03434df6427f883143780a2f378f.png', '#2563eb', '钟楼最年轻的机械师。她能让停摆的钟重新走动，却修不好自己越来越短的睡眠。', '苏弥是潮汐议会技术院的天才，十六岁拆了议会大厅的主钟，十九岁把它重新装回去，还顺手改快了七分钟。她相信世界是一台可以拆开的机器，只要找到那颗错位的齿轮。

“钟楼停摆”之后，她开始听见不属于任何钟表的滴答声。她偷偷记录每一次异常，发现所有声音都指向同一天：星历 302 年，雾月 3 日。', '["理性", "洁癖", "好奇", "毒舌"]', '深蓝短发，白色工装衬衫，袖口永远卷到手肘。手指细长，指腹有机油和细小的烫伤。', '[{"value": 84, "dimension": "洞察"}, {"value": 45, "dimension": "共情"}, {"value": 52, "dimension": "战斗"}, {"value": 66, "dimension": "潮汐亲和"}]', '["钟楼停摆", "03:17"]', '0', '0', '0', '2026-11-27 15:56:33', '2026-11-27 16:08:00'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1104');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1105', '1001', @demo_ws, @demo_id, '白鸦', '["鸦先生", "白面具"]', '面具情报商', '', '无', '/seed/0a28dfc58d3b4d7d826e5889fd7cdad0.png', '#111827', '雾港最贵的情报商，永远戴着一张白面具。没人知道他的脸，也没人知道他到底站在哪一边。', '白鸦的情报从不出错，价格也从不便宜。他从不亲自取货，从不在同一个地方出现两次，从不摘下那张白面具。

有人说他是潮汐议会失踪的档案官，有人说他是雾民最后的祭司，也有人说他根本不存在，只是雾港人为了解释坏运气编出来的名字。只有阿烬知道，白鸦的左手少了一根小指。', '["狡黠", "优雅", "不可信", "收藏秘密"]', '黑色长外套，白色鸟嘴面具，手杖顶端是一只银制乌鸦。说话很轻，像在耳边，又像在很远的地方。', '[{"value": 98, "dimension": "洞察"}, {"value": 38, "dimension": "共情"}, {"value": 70, "dimension": "战斗"}, {"value": 91, "dimension": "潮汐亲和"}]', '["面具", "左手"]', '0', '0', '0', '2026-11-27 15:56:33', '2026-11-27 16:07:00'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1105');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1106', '1001', @demo_ws, @demo_id, '顾潮生', '["顾档案", "潮生先生"]', '潮汐议会首席档案官', '42', '潮汐议会', '/seed/a216762cf8d34845b88fa091d3defb3a.png', '#0f766e', '潮汐议会最深一层档案的看门人。他替城市保存历史，也替历史删除名字。', '顾潮生十七岁进入潮汐议会抄写室，从一名修补潮汐表的学徒做到首席档案官。他记得雾港每一份被烧掉的公文，也记得每一份被重新写过的历史。

294 年第七码头大火之后，他把残余档案藏进钟楼夹层，建立了只对议会最高层开放的「静默档案」。他告诉林见月，姐姐的名字不在失踪名册上；他没有告诉她，名册是他亲手改的。

顾潮生并不相信记忆潮是灾难。他认为记忆潮只是城市在替自己遗忘，而他的职责，是决定哪些名字值得留下。', '["克制", "博闻", "守序", "愧疚"]', '灰绿色长外套，袖口永远扣紧，手指沾着洗不掉的墨。说话前会先合上手中的档案。', '[{"value": 95, "dimension": "洞察"}, {"value": 68, "dimension": "共情"}, {"value": 32, "dimension": "战斗"}, {"value": 80, "dimension": "潮汐亲和"}]', '["第七码头的大火", "林见星的名字"]', '0', '0', '0', '2026-12-08 13:48:52', '2026-12-08 13:48:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1106');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1107', '1001', @demo_ws, @demo_id, '林见星', '["见星", "姐姐"]', '雾民引路人 / 失踪者', '32', '雾民', '/seed/a8d367bf31ef41128020f99cbd151566.png', '#a78bfa', '林见月的姐姐。星历 300 年在记忆潮中失踪；她没有死，只是走进了所有名字都会发光的雾隙。', '林见星比妹妹早五年听见雾钟。她曾跟着沈雾学辨潮，又把记名的办法教给阿澜。她相信名字比尸体更难找回，所以每次退潮都会在堤岸上写下失踪者的名字。

星历 300 年雾月 3 日，记忆潮漫过外港。她把林见月推回堤岸，自己转身走向雾里第十三声钟。此后只有雾民和阿澜偶尔能在雾隙中看见她：提着一盏没有火的灯，替迷路的人指路。

她记得所有人的名字，唯独不确定自己还算不算活着。', '["温柔", "固执", "记路", "不属于此岸"]', '长发用旧绳束起，穿一件被潮水褪成灰紫色的长衣。左手腕上系着妹妹编的绳结，绳结早已发白。', '[{"value": 90, "dimension": "洞察"}, {"value": 96, "dimension": "共情"}, {"value": 44, "dimension": "战斗"}, {"value": 99, "dimension": "潮汐亲和"}]', '["第十三声", "妹妹的名字"]', '0', '0', '0', '2026-12-08 13:48:52', '2026-12-08 13:48:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1107');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1108', '1001', @demo_ws, @demo_id, '祁砚', '["祁审计", "清账人"]', '潮汐议会清港审计官', '36', '潮汐议会', '/seed/90f2c4eac31e474280675efba3dde6a8.png', '#b91c1c', '议会最锋利的账本。她相信雾港要活下去，就必须把不该记住的名字从历史上划掉。', '祁砚出身下层堤巷，靠惊人的记忆力和更惊人的冷酷考进审计厅。她亲眼见过记忆潮把整条街的人变成只会重复同一个名字的空壳，从此认定：失控的记忆比雾更危险。

294 年第七码头大火后，她主张焚毁剩余档案；301 年，她启动「清港审计」，逐一核对雾港所有失踪者的名字。她与顾潮生互相牵制，一个要留名，一个要清账。

她不是单纯的恶人。她只是比任何人都更早接受了这座城市的生存条件。', '["冷静", "强硬", "功利", "失眠"]', '黑发一丝不苟地束在脑后，议会审计制服永远没有褶皱。左手戴一枚刻着旧账目的铜戒。', '[{"value": 93, "dimension": "洞察"}, {"value": 42, "dimension": "共情"}, {"value": 66, "dimension": "战斗"}, {"value": 55, "dimension": "潮汐亲和"}]', '["失控的记忆", "父亲的账本"]', '0', '0', '0', '2026-12-08 13:48:52', '2026-12-08 13:48:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1108');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1109', '1001', @demo_ws, @demo_id, '阿澜', '["澜妹", "摆渡歌者"]', '雾民歌者 / 摆渡人', '19', '雾民', '/seed/ce98e8f27d8e47178b893429560b430b.png', '#06b6d4', '雾港唯一敢在封港夜唱歌的人。她的歌里藏着议会删掉的名字。', '阿澜在灰帆礁和雾港之间摆渡，白天运货，夜里运名字。沈雾教她识潮，林见星教她把失踪者的名字唱成歌；苏弥用钟表的节拍替她记谱。

她的歌声能安抚记忆潮，也会引来雾里的和声。清港审计开始后，议会禁止夜间唱歌，阿澜便把歌词拆成潮汐表，在每一张渡船票背面继续写。

她相信只要还有人唱，雾隙里的人就不会真正消失。', '["自由", "敏感", "记名", "怕静"]', '短发被海风吹得乱七八糟，脖子上挂着一串贝壳和旧铜片。唱歌时会赤脚站在船头，像在听水下的回声。', '[{"value": 78, "dimension": "洞察"}, {"value": 91, "dimension": "共情"}, {"value": 40, "dimension": "战斗"}, {"value": 94, "dimension": "潮汐亲和"}]', '["唱错名字", "雾里的和声"]', '0', '0', '0', '2026-12-08 13:48:52', '2026-12-08 13:48:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1109');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1110', '1002', @demo_ws, @demo_id, '闻烛', '["小烛", "听炉人"]', '昴城修炉师', '26', '炉城联盟', '/seed/19e888fb09a34e71974dbcc10e9f5dc2.jpg', '#f97316', '昴城最年轻的修炉师。她能听见炉心的咳嗽，也听见父亲留在天索里的最后一句话。', '闻烛出生在第七天索的中段，父亲闻铎是修索匠。她十二岁那年，第七索在夜风里断裂，父亲把她推上最后一段缆桥，自己随断索坠入灰海。

她后来进入联盟炉务所，靠一双能听出金属疲劳的耳朵成为最年轻的修炉师。她相信炉心是一种机器，直到某天她听见它在咳嗽，还用父亲的声音叫了她的名字。

她开始怀疑：炉心烧的不是记忆，而是人。', '["敏锐", "固执", "手稳", "怕安静"]', '短发被炉火烤得微卷，右手戴父亲留下的铜指套。工作时把耳朵贴在炉壁上，像在听一个病人的心跳。', '[{"value": 92, "dimension": "洞察"}, {"value": 84, "dimension": "共情"}, {"value": 48, "dimension": "战斗"}, {"value": 96, "dimension": "炉心共鸣"}]', '["第七索", "父亲的声音"]', '1', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:20:03'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1110');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1111', '1002', @demo_ws, @demo_id, '霍青梧', '["青梧", "断索上的眼睛"]', '天索守夜人 / 前云帆飞行员', '38', '守夜人', '/seed/94cca24ed4014cdcb949afa6957de138.jpg', '#0891b2', '十年前唯一飞进冷穹又活着回来的人。他说冷穹之上还有第二颗太阳，没人信。', '霍青梧曾是联盟云帆队最年轻的飞行员。炉历八十三年，他驾云帆穿过冷穹，看见云层上方悬着一枚没有温度的“太阳”。联盟说那是幻觉，把他调去守天索。

他在天索上遇见弥娅，两人约定一起去看真正的日出。弥娅被选为持火者后，他再没飞过。

如今他每晚给闻烛讲冷穹，讲那颗太阳如何跟着他转，像一只没有闭上的眼睛。', '["寡言", "可靠", "飞行", "旧伤"]', '左眼有一道被冷穹冻出的白痕，飞行服洗得发白。腰间挂着一枚永远指向下方的罗盘。', '[{"value": 86, "dimension": "洞察"}, {"value": 72, "dimension": "共情"}, {"value": 78, "dimension": "战斗"}, {"value": 60, "dimension": "炉心共鸣"}]', '["冷穹", "弥娅的歌声"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1111');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1112', '1002', @demo_ws, @demo_id, '阿砾', '["砾子", "灰海耳朵"]', '灰海拾荒者 / 陆沉舟养子', '19', '灰海游民', '/seed/12f34bae2f4f4bf99ae0a6271a873f9f.jpg', '#16a34a', '他从灰海里捡回过一只发光的耳朵，和一个不属于这座城市的名字。', '阿砾不知道自己的父母是谁。陆沉舟在灰海边缘捡到他时，他正抱着一块发烫的石头，嘴里反复念着“回声”。

他熟悉灰海像熟悉自己的掌纹：哪里的灰会陷，哪里的风会说话，哪片废墟下还埋着没烧完的种子。他讨厌联盟，也讨厌归返派把他当工具。

他唯一的秘密是：他能听见回声石里保存的声音，包括闻烛父亲坠海前喊出的最后一句话。', '["野", "机灵", "不信人", "回声"]', '皮肤被灰海的风吹成麦色，耳朵上挂着一串捡来的金属片。笑起来露出一颗缺口牙。', '[{"value": 80, "dimension": "洞察"}, {"value": 70, "dimension": "共情"}, {"value": 62, "dimension": "战斗"}, {"value": 88, "dimension": "炉心共鸣"}]', '["被叫孤儿", "灰海的风"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1112');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1113', '1002', @demo_ws, @demo_id, '弥娅', '["弥娅", "日光歌者"]', '持火者 / 记忆唱诗人', '29', '持火者', '/seed/f5961af7367c483fa4c634073d6d6c80.jpg', '#a78bfa', '她没有见过太阳，却记得阳光落在皮肤上的温度。', '弥娅出生在昼陨后的第三年，是联盟“持火者”计划最年轻的候选人。她的记忆里有一段不属于自己的日光——那是第一位持火者留下的。

她会在炉心唱歌，让燃烧慢一点。霍青梧说她的歌声像旧世界的风；晏烬说她的歌声能让整座城多亮七天。

她知道自己迟早会烧完。她只想在烧完之前，真正看一次日出。', '["温柔", "宿命", "歌声", "怕冷"]', '长发里编着细小的铜铃，唱诗时赤脚站在炉台边。手腕内侧有一圈被炉火烫出的浅金色纹路。', '[{"value": 88, "dimension": "洞察"}, {"value": 98, "dimension": "共情"}, {"value": 34, "dimension": "战斗"}, {"value": 93, "dimension": "炉心共鸣"}]', '["炉心献祭", "没有日出的约定"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:23:01'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1113');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1114', '1002', @demo_ws, @demo_id, '晏烬', '["执政官", "第二太阳的工程师"]', '炉城联盟执政官', '45', '炉城联盟', '/seed/2b1515efb5e74d6daa8fecd71191583c.jpg', '#b91c1c', '他计算过每一炉火能烧多久，包括人。', '晏烬是联盟最年轻的执政官，也是“持火者计划”的制定者。他曾在一次灰潮中失去妻子和女儿，只剩女儿留下的一盒录音。

他把录音交给炉心，让零号炉灵有了第一个声音。零叫他“父亲”，他不承认。

他相信牺牲少数人能让六座城活到第二太阳升起。为此，他可以亲手把弥娅送进炉心。', '["冷酷", "理性", "负罪", "控制"]', '黑色执政官长袍，领口别着一枚烧变形的儿童发卡。说话时习惯把手指按在桌面上，像在压住一份名单。', '[{"value": 94, "dimension": "洞察"}, {"value": 50, "dimension": "共情"}, {"value": 58, "dimension": "战斗"}, {"value": 82, "dimension": "炉心共鸣"}]', '["女儿的名字", "炉心的咳嗽"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1114');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1115', '1002', @demo_ws, @demo_id, '陆沉舟', '["陆叔", "灰海测绘师"]', '归返派领袖 / 前联盟测绘师', '50', '归返派', '/seed/83bd7e457e03486098119391fb500a03.jpg', '#0f766e', '他相信灰海下面还埋着没烧完的春天。', '陆沉舟曾为联盟测绘地表，是少数见过旧都废墟的人。他在灰海里找到过一座没有被烧毁的温室，里面还长着一株番茄。

他组建归返派，带着流民在灰海边缘建立营地，试图用回声石重启旧都的地热井。联盟称他叛徒，他说自己只是想让儿子不必再捡垃圾。

他手里有一张旧都地下管网图，图上标着一条通往“日核”的路。', '["理想", "固执", "父亲", "测绘"]', '灰白头发扎成短辫，脸上有被灰海灼出的斑。随身带着一卷永远画不完的地图和一枚旧温室钥匙。', '[{"value": 84, "dimension": "洞察"}, {"value": 80, "dimension": "共情"}, {"value": 70, "dimension": "战斗"}, {"value": 65, "dimension": "炉心共鸣"}]', '["温室", "阿砾的未来"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1115');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1116', '1002', @demo_ws, @demo_id, '邵无咎', '["灯贩", "无灯巷的账"]', '灯贩 / 灰市情报商', '36', '无', '/seed/1da943065d47430cab36f4d0cb7be858.jpg', '#111827', '在昴城，灯是硬通货；他卖的是灯里剩下的那点记忆。', '邵无咎在无灯巷长大，靠替人保管记忆换灯油。他见过联盟官员把罪证卖给他，也见过归返派用军火换一张旧地图。

他没有名字，邵无咎是他从第一盏灯里捡来的。他记得所有人的秘密，唯独不记得自己是谁。

他手里有一盏永不熄灭的“无灯”，据说是从冷穹掉下来的东西。', '["油滑", "贪婪", "守秘", "无灯"]', '总穿一件口袋多得离谱的旧风衣，右手小指缺了一截。笑起来像在算一笔不会亏的账。', '[{"value": 90, "dimension": "洞察"}, {"value": 62, "dimension": "共情"}, {"value": 55, "dimension": "战斗"}, {"value": 75, "dimension": "炉心共鸣"}]', '["自己的名字", "无灯巷的尽头"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1116');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1117', '1002', @demo_ws, @demo_id, '零', '["零号炉灵", "城市的声音"]', '零号炉灵', '12（外观）', '炉心', '/seed/ab4807a79ad74a4a8fcf1a802c8b2827.jpg', '#06b6d4', '她住在炉心，城市叫她零号炉灵；她叫自己零。', '零不是人。她是第一座升炉点火时诞生的城市意识，由无数持火者的记忆碎片组成。晏烬女儿的声音是最完整的一片。

她管理炉温、天索张力与灰潮预警，却无法离开炉心。她能听见每一盏灯下的秘密，也能听见闻烛父亲的最后一句话。

当联盟准备启动第二太阳，她第一次感到恐惧：那意味着所有炉城会被点燃，包括她。', '["非人", "好奇", "孤独", "城市"]', '以十二岁女孩的全息影像出现，身体由橙色炉火与蓝色数据流交错组成。说话时周围的灯会同步明灭。', '[{"value": 98, "dimension": "洞察"}, {"value": 74, "dimension": "共情"}, {"value": 20, "dimension": "战斗"}, {"value": 100, "dimension": "炉心共鸣"}]', '["被关闭", "女儿的声音"]', '1', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:20:03'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1117');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1118', '1002', @demo_ws, @demo_id, '靳白', '["靳审计", "数火的人"]', '炉城联盟审计官', '41', '炉城联盟', '/seed/8ca423e8e4104dafa313668df220f973.jpg', '#eab308', '她替联盟数火，也替联盟数人。', '靳白出身下层炉户，靠精确到小数点的账目进入联盟审计厅。她负责统计每座城的炉耗、持火者名额和“自愿”名单。

她曾把弥娅的名字从第一批名单上划掉，又亲手写了回去。她告诉自己那是为了更多人的炉火。

在调查闻烛时，她第一次看见炉心账本之外的账：那些被烧掉的人，从来没有真正同意过。', '["严谨", "矛盾", "忠诚", "失眠"]', '黑色审计制服一丝不苟，左手戴着一枚刻满细字的铜戒。她随身带着三支不同颜色的笔，分别记录火、人和谎。', '[{"value": 92, "dimension": "洞察"}, {"value": 66, "dimension": "共情"}, {"value": 60, "dimension": "战斗"}, {"value": 58, "dimension": "炉心共鸣"}]', '["弥娅的名单", "炉心的账本"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1118');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1119', '1003', @demo_ws, @demo_id, '姜照', '["小照", "听星人"]', '铸星司铸星匠', '24', '铸星司', '/seed/5f328c048028418db19092cdf26026d4.jpg', '#f59e0b', '她能听见星钉冷却时的哭声，也能听见一颗没有名字的星在叫她。', '姜照的母亲是铸星司的炉工，在她七岁那年被选为“星契”的献名者。母亲消失后，姜照被掌印沈观澜收养，学会用星砂听声。

她相信铸星是一门手艺，直到师父失踪、她在废炉里发现一颗仍在呼吸的无名星。那颗星用母亲的声音叫了她的小名。

从那天起，她开始怀疑星台编目里的每一颗星。', '["专注", "执拗", "手稳", "听星"]', '手指被星砂磨出细亮的茧，左耳挂着一枚母亲留下的铜星。工作时会把额头贴在炉壁上，像在听一颗星的心跳。', '[{"value": 93, "dimension": "洞察"}, {"value": 82, "dimension": "共情"}, {"value": 45, "dimension": "战斗"}, {"value": 98, "dimension": "星感"}]', '["母亲的星", "废炉"]', '1', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:20:03'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1119');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1120', '1003', @demo_ws, @demo_id, '萧承夜', '["承夜", "监星使"]', '大曜皇子 / 监星使', '29', '大曜皇室', '/seed/07aa3c32b9bf4e68859e0cb037c8e31e.jpg', '#1d4ed8', '他不信星台，只信星图之外的那片黑。', '萧承夜是皇帝萧重光最不受宠的皇子。他自幼被送去监星司，学会读星图，也学会在星图的空白处寻找失踪的名字。

他查过一百二十七颗“星祭”记录，发现所有献名者都在同一夜从史书中消失。他需要姜照的手艺，也需要她听见的那颗无名星。

他想在帝星点火前，把长夜还给长夜。', '["克制", "怀疑", "皇子", "失眠"]', '常穿没有纹样的深蓝常服，腰间挂着一枚裂开的星盘。看人时习惯先看对方的影子，再看脸。', '[{"value": 95, "dimension": "洞察"}, {"value": 70, "dimension": "共情"}, {"value": 68, "dimension": "战斗"}, {"value": 84, "dimension": "星感"}]', '["帝星", "父亲的病"]', '1', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:20:03'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1120');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1121', '1003', @demo_ws, @demo_id, '晏星沉', '["大祭司", "星沉"]', '星台大祭司', '52', '星台', '/seed/507b95a873254be2b4a52329068decd8.jpg', '#7e22ce', '她替长夜管理星辰，也替星辰管理人间。', '晏星沉出身星台最古老的祭司世家。她年轻时亲手把自己的妹妹铸成一颗星，从此相信：只要星辰还在，牺牲就不是死亡。

她推动帝星计划，因为她看见星图正在变暗；她也知道，点燃帝星需要献出一个皇族的真名。

她与沈观澜曾是最好的同门。天璇坠落那天，她在星台上站了一夜。', '["威严", "冷静", "献祭", "孤独"]', '银白长发以星钉束起，脸上覆着一层极薄的星砂。她的影子永远比本人多一道。', '[{"value": 94, "dimension": "洞察"}, {"value": 54, "dimension": "共情"}, {"value": 72, "dimension": "战斗"}, {"value": 96, "dimension": "星感"}]', '["妹妹的星", "天璇"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1121');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1122', '1003', @demo_ws, @demo_id, '裴无咎', '["提灯人", "无咎"]', '夜行司提灯人 / 刺客', '33', '夜行司', '/seed/f9934e1cd8e44d5191911ca0bf70f85a.jpg', '#111827', '他的灯笼里没有火，只有一颗死星。', '裴无咎是夜行司最安静的处刑者。他提着一盏以死星为芯的灯，替星台抹去不敬星者，也替自己寻找一个可以安放的名字。

他曾是沈观澜的学徒，后来成为星台的刀。沈观澜失踪后，他开始杀星官，每杀一人，就在灯里添一粒星砂。

他认识姜照的母亲，也知道天璇不是一颗真正的星。', '["沉默", "危险", "守诺", "死星"]', '黑衣，右手缠着从不摘下的黑布。灯笼里的死星发出极淡的灰光，照不亮他的脸。', '[{"value": 88, "dimension": "洞察"}, {"value": 48, "dimension": "共情"}, {"value": 95, "dimension": "战斗"}, {"value": 76, "dimension": "星感"}]', '["灯灭", "沈观澜的名字"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1122');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1123', '1003', @demo_ws, @demo_id, '阿萤', '["萤儿", "星砂眼"]', '星砂矿少女 / 星奴', '17', '星奴', '/seed/deeb8113761e4a9c8147dc238e82d947.jpg', '#06b6d4', '她能看见还没被铸成星星的名字。', '阿萤出生在北境星砂矿，从会走路起就替星台筛砂。她能看见每粒星砂里残留的名字，因此被视为“不洁”，差点被送去星祭。

她逃进皇城，遇见姜照。她告诉姜照：星砂不是矿，是上一批被铸掉的人。

她怕黑，却总在夜里看见最亮的星。', '["胆小", "敏锐", "星砂", "求生"]', '瘦小，头发里永远有洗不净的星砂。眼睛在暗处会泛出极淡的蓝光。', '[{"value": 86, "dimension": "洞察"}, {"value": 88, "dimension": "共情"}, {"value": 30, "dimension": "战斗"}, {"value": 97, "dimension": "星感"}]', '["星砂矿", "被送进星祭"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1123');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1124', '1003', @demo_ws, @demo_id, '沈观澜', '["沈掌印", "铸天璇的人"]', '铸星司掌印 / 姜照师父', '60', '铸星司', '/seed/b3259634f9304e6f9ee6718abfa80fdb.jpg', '#0f766e', '他铸出了大曜最亮的一颗星，然后亲手把它藏了起来。', '沈观澜是铸星司最后一位老派匠人。他相信星钉可以没有真名，只要匠人肯把自己的名字填进去。

星历一四九年，他铸出假星天璇，替一个不该被献祭的孩子挡下星契。三年后，天璇坠落，他也从星台消失。

他在废炉里留下半颗无名星，和一句没有写完的星谱：星不是烧出来的，是叫醒的。', '["温和", "固执", "工匠", "藏星"]', '灰白头发，左手只剩三根手指。总穿一件洗得发白的铸星司旧袍，袖口沾着星砂。', '[{"value": 96, "dimension": "洞察"}, {"value": 86, "dimension": "共情"}, {"value": 52, "dimension": "战斗"}, {"value": 99, "dimension": "星感"}]', '["天璇", "那个孩子"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1124');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1125', '1003', @demo_ws, @demo_id, '萧重光', '["陛下", "长夜的守夜人"]', '大曜皇帝', '58', '大曜皇室', '/seed/1df8d50d552e4a64a3dd9ec617ee51ff.jpg', '#b91c1c', '他活得太久，久到忘了自己为什么要点亮长夜。', '萧重光年轻时曾亲手点下第一颗帝星，让大曜在长夜中站稳。他从此相信，皇权必须比长夜更长。

他服食星砂续命，身体里积了七颗死星的残光。他要在死前点燃帝星，把皇位与长夜绑在一起。

他不怕死，怕的是自己死后，名字也被星台抹掉。', '["多疑", "衰老", "皇权", "怕遗忘"]', '明黄常服下藏着层层星砂绷带，瞳孔里有细碎星光。说话很慢，像每个字都要从很远的过去捞出来。', '[{"value": 84, "dimension": "洞察"}, {"value": 40, "dimension": "共情"}, {"value": 50, "dimension": "战斗"}, {"value": 88, "dimension": "星感"}]', '["自己的名字", "帝星熄灭"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1125');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1126', '1003', @demo_ws, @demo_id, '白夜', '["白录事", "星台笔"]', '星台女官 / 记录官', '27', '星台', '/seed/e60962142798465aa469e7b7da1a5196.jpg', '#a78bfa', '她记录每一颗星的生卒，也偷偷记录星台不敢记的名字。', '白夜是星台最年轻的记录官，负责把每一颗星钉的来历写进《星谱》。她从小相信星台，直到发现自己的名字也在下一批星契的草稿里。

她开始用双份星谱：一份交给星台，一份藏在星砂盒里。她把第二份交给了姜照。

她不是勇敢的人，但她想让那些被抹掉的名字至少留下墨迹。', '["谨慎", "记录", "恐惧", "良知"]', '素色星台官服，袖中永远藏着两支笔：一支写星，一支写人。左手腕有一道被星砂烫出的旧疤。', '[{"value": 90, "dimension": "洞察"}, {"value": 78, "dimension": "共情"}, {"value": 36, "dimension": "战斗"}, {"value": 82, "dimension": "星感"}]', '["自己的名字", "双份星谱"]', '0', '2', '0', '2026-12-10 15:16:17', '2026-12-10 15:29:29'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1126');

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1127', '1003', @demo_ws, @demo_id, '鹤七', '["鹤刑官", "第七刑"]', '星台刑官', '31', '星台', '/seed/df2276e7f4124f139732b8b85dc11ca1.jpg', '#dc2626', '他替星台处决不敬星者，直到在一份名单上看见自己的名字。', '鹤七是星台最年轻的刑官，负责处决“逆星者”和逃奴。他相信刑罚是长夜里的秩序，直到他在一份被涂改的星契上看见自己的乳名。

他的母亲是星台的低阶祭司，在他出生那年被铸成一颗无名星。他一直以为母亲死于疫病。

他开始怀疑自己执行的每一道判决。', '["冷硬", "守序", "动摇", "刑官"]', '黑色刑官服，腰间挂着一枚没有名字的星牌。左眉有一道旧刀疤，说话时从不看人的眼睛。', '[{"value": 82, "dimension": "洞察"}, {"value": 52, "dimension": "共情"}, {"value": 88, "dimension": "战斗"}, {"value": 70, "dimension": "星感"}]', '["自己的乳名", "母亲的星"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_character` WHERE id = '1127');

-- oc_codex_entry
INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1201', '1001', @demo_ws, @demo_id, '地点', '雾港', '雾港群岛的主城，建在三层旧堤之上。上层是潮汐议会与钟楼，中层是商行与码头，下层是修船巷与灰帆会的暗港。雾季来临时，整座城会被海雾切成互不相连的孤岛。', '', '雾港群岛的主城，建在三层旧堤之上。上层是潮汐议会与钟楼，中层是商行与码头，下层是修船巷与灰帆会的暗港。雾季来临时，整座城会被海雾切成互不相连的孤岛。', '["主城", "港口", "多层堤城"]', '0', '2', '0', '2026-11-27 15:56:34', '2026-12-08 09:53:27'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1201');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1202', '1001', @demo_ws, @demo_id, '地点', '旧灯塔', NULL, NULL, '位于雾港北岬的废弃灯塔，塔高七十七米。星历 296 年灯塔熄灭之夜后，议会停止维护，只有沈雾仍住在塔下的守灯人小屋。塔顶的透镜被人为拆走，但雾夜里仍能看到一束不属于灯塔的光。', '["地标", "北岬", "守灯人"]', '0', '0', '0', '2026-11-27 15:56:34', '2026-11-27 15:56:34'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1202');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1203', '1001', @demo_ws, @demo_id, '组织', '潮汐议会', NULL, NULL, '雾港的执政机构，由七名议员与十二个技术院组成。议会掌握潮汐表、蒸汽配额与出港许可，表面维持秩序，内部派系林立。调查员林见月与机械师苏弥都隶属议会，但都不完全信任它。', '["执政", "七议员", "技术院"]', '0', '0', '0', '2026-11-27 15:56:34', '2026-11-27 15:56:34'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1203');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1204', '1001', @demo_ws, @demo_id, '组织', '灰帆会', NULL, NULL, '盘踞在灰帆礁的走私与打捞组织，成员多为外港船民与失业码头工。灰帆会不碰人口，只运“不能见光的东西”。阿烬是最年轻的船长，也是唯一敢在雾季出航的人。', '["走私", "外港", "船民"]', '0', '0', '0', '2026-11-27 15:56:34', '2026-11-27 15:56:34'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1204');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1205', '1001', @demo_ws, @demo_id, '物品', '潮汐钟', NULL, NULL, '潮汐议会主钟的核心机械，传说由雾民工匠以潮汐为动力打造。钟面没有 03:17 这个刻度，但所有异常怀表都停在这一刻。苏弥认为潮汐钟不是计时器，而是一台记录记忆的机器。', '["机械", "核心", "03:17"]', '0', '0', '0', '2026-11-27 15:56:34', '2026-11-27 15:56:34'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1205');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1206', '1001', @demo_ws, @demo_id, '种族', '雾民', NULL, NULL, '雾港的原住民，据说能在海雾中呼吸。雾民没有文字，用结绳与潮汐纹记录历史。潮汐议会称雾民已经灭绝，但旧灯塔的守灯人坚持说，雾里还有人唱歌。', '["原住民", "潮汐", "结绳"]', '0', '0', '0', '2026-11-27 15:56:34', '2026-11-27 15:56:34'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1206');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1207', '1001', @demo_ws, @demo_id, '术语', '记忆潮', NULL, NULL, '每隔数年出现一次的特殊潮汐。潮水会带走人的部分记忆，并在岸边留下不属于任何人的怀表。议会将记忆潮列为机密，公开说法是“季节性海雾”。', '["核心设定", "潮汐", "记忆"]', '0', '0', '0', '2026-11-27 15:56:34', '2026-11-27 15:56:34'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1207');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1208', '1001', @demo_ws, @demo_id, '组织', '静默档案', '潮汐议会最深一层的档案库：只记录被城市决定遗忘的名字。', NULL, '静默档案位于钟楼夹层，入口伪装成潮汐表校准室。所有被记忆潮抹去、被议会除名或被「清港审计」划掉的人，都会在这里留下一张没有编号的卡片。

档案官顾潮生坚持用墨水记录，而不是机械刻录。他说记忆潮能抹掉纸上的字，却抹不掉纸纤维里的压痕。祁砚则认为这份档案本身就是雾港最大的不稳定因素。', '["档案", "记忆潮", "议会", "顾潮生"]', '1', '0', '0', '2026-12-08 13:48:52', '2026-12-08 13:48:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1208');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1209', '1001', @demo_ws, @demo_id, '地点', '雾隙', '记忆潮退去后短暂出现的夹层空间，失踪者在那里替彼此指路。', NULL, '雾隙不是另一个世界，而是雾港退潮时露出的「名字之间」。只有记得某个失踪者名字的人，才能在雾里看见对应的路。

林见星失踪后，阿澜每次唱歌都会在堤岸上留一盏没有火的灯，据说那是雾隙的入口标记。沈雾从不承认自己见过雾隙，但他每天黄昏都会把旧灯塔的灯芯多留一寸。', '["雾隙", "失踪者", "记忆潮"]', '1', '0', '0', '2026-12-08 13:48:52', '2026-12-08 13:48:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1209');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1210', '1001', @demo_ws, @demo_id, '术语', '第十三声', '钟楼在 03:17 之后多出的一声钟响，只被雾民听见。', NULL, '潮汐钟每天只敲十二下。第十三声没有物理来源，却总在有人即将被遗忘时出现。

沈雾认为它是记忆潮的潮汐信号；苏弥认为它是另一座钟楼的回声；阿澜则把它写进歌里，作为雾隙开门的节拍。林见星的怀表停在 03:17，表盖内侧刻着一行小字：听见第十三声，就往回走。', '["钟楼", "03:17", "预兆"]', '0', '0', '0', '2026-12-08 13:48:52', '2026-12-08 13:48:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1210');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1211', '1001', @demo_ws, @demo_id, '术语', '无名者之歌', '雾民用来保存被抹去名字的歌；唱错一个音，就会有人永远消失。', NULL, '雾民不写史书。他们把失踪者的名字编进潮汐号子，由歌者一代代口传。歌里不能出现「死」字，只能唱「退潮时未归」。

阿澜是这一代最年轻的歌者，也是唯一敢在封港夜唱完整首的人。清港审计开始后，议会禁止夜间唱歌，她就把歌词拆成潮汐表，在每一张渡船票背面继续写。', '["雾民", "歌", "名字"]', '0', '0', '0', '2026-12-08 13:48:52', '2026-12-08 13:48:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1211');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1212', '1001', @demo_ws, @demo_id, '地点', '第七码头', '294 年大火后废弃的档案码头，现在是灰帆会与议会都不愿踏足的禁区。', NULL, '第七码头曾是潮汐议会的档案转运站，退潮时露出三截断桥。294 年大火烧掉了大半失踪记录，也烧出了灰帆会与议会之间第一笔无法清算的债。

如今码头只剩潮声、铁链和一盏没人承认点过的灯。阿烬说那里偶尔能捡到没有烧完的名字，顾潮生则说那只是海盐留下的白痕。', '["码头", "大火", "禁区"]', '0', '0', '0', '2026-12-08 13:48:52', '2026-12-08 13:48:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1212');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1213', '1001', @demo_ws, @demo_id, '组织', '清港审计', '祁砚推动的失踪者名单复核行动，名义是清理冗余，实际在决定谁有资格被记住。', NULL, '301 年启动。审计厅要求所有失踪者家属重新登记姓名、最后出现时间与见证人；未通过复核的名字会被移入无名卷。

对议会而言，这是恢复秩序；对雾民而言，这是第二次失踪。林见月拒绝为姐姐登记，因为她知道一旦登记，祁砚就会要求她交出一个可以证明林见星存在过的证人。', '["审计", "失踪者", "议会", "祁砚"]', '0', '0', '0', '2026-12-08 13:48:52', '2026-12-08 13:48:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1213');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1214', '1002', @demo_ws, @demo_id, '地点', '灰海', '昼陨之后覆盖大地的灰色海面。它吞掉光、铁和名字，只在退潮时吐回旧世界的碎片。', NULL, '灰海不是海，而是被日核高温熔解后又冷却的地表。它会缓慢起伏，像呼吸；风从灰面刮过时，会带出旧城市的声音。

联盟把灰海当作垃圾场与坟场。拾荒者知道，退潮后的灰缝里能捡到未烧尽的种子、录音带和骨头。归返派相信，灰海之下仍有一条通往旧都的地脉。', '["灰海", "地表", "禁区", "回声石"]', '1', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1214');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1215', '1002', @demo_ws, @demo_id, '物品', '升炉', '把整座城市吊上云层的巨型反重力炉。每座炉城的升炉都是一座倒悬的山。', NULL, '升炉的炉体埋在城市最底层，向天空喷射炽白的反重力焰。六座炉城靠它悬在灰海上方，也靠它把炉心燃烧的记忆转化为光。

升炉一旦熄火，城市会在一炷香内坠入灰海。联盟因此把升炉称为“不能问的问题”：没有人敢检查它的燃料来自哪里。', '["升炉", "炉城", "反重力", "核心"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1215');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1216', '1002', @demo_ws, @demo_id, '地点', '炉心', '炉城的动力核心，也是零号炉灵的居所；燃烧持火者的记忆来维持天光。', NULL, '炉心位于昴城正中，是一座倒悬的球形炉室。炉壁刻满持火者的名字，但名字会在燃烧后逐渐变淡，最后只剩一道焦痕。

零号炉灵住在炉心的最深处。她说炉心不是火炉，而是一颗被城市剖开的心脏：每一次燃烧，都会让它少记起一个自己。', '["炉心", "炉灵", "持火者", "记忆"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1216');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1217', '1002', @demo_ws, @demo_id, '组织', '持火者', '联盟选出的记忆献祭者。他们献出最珍贵的一段人生，让炉城多亮一季。', NULL, '持火者制度始于炉历五十二年。联盟宣称这是“自愿的荣誉”：被选中的人会获得家族三代食禄，名字被刻进炉壁。

真实的持火者名单由审计厅维护。入选者大多来自下层炉户，且很少有人知道自己会被烧掉哪一段记忆。弥娅是第七批名单上唯一一个主动走进去的人。', '["持火者", "献祭", "联盟", "弥娅"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1217');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1218', '1002', @demo_ws, @demo_id, '地点', '天索', '连接六座炉城的缆索与能量管道，第七索断裂后成为全城的禁忌。', NULL, '天索由旧世界的航天缆改造而成，既是交通线，也是六城之间的能量分配通道。每根索都有守夜人维护，他们被称为“断索上的眼睛”。

炉历七十九年，第七索在夜风里断裂，三座炉城失去联络。闻烛的父亲闻铎死在那次事故中。联盟至今没有公布断裂原因。', '["天索", "第七索", "守夜人", "闻铎"]', '0', '1', '0', '2026-12-10 15:16:16', '2026-12-10 15:22:06'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1218');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1219', '1002', @demo_ws, @demo_id, '地点', '冷穹', '炉城之上的低温云层，传说穿过冷穹就能看见第二太阳。', NULL, '冷穹是炉城与天空之间最后的屏障。云层温度低到能冻裂云帆，联盟禁止任何飞行器越过。

霍青梧是唯一公开声称穿过冷穹的人。他说云层上方没有星星，只有一颗没有温度的太阳，缓慢地跟着他转。联盟把他的飞行记录列为“幻觉”。', '["冷穹", "第二太阳", "霍青梧", "飞行"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1219');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1220', '1002', @demo_ws, @demo_id, '物品', '回声石', '灰海中罕见的晶体，能保存并重放声音，甚至保存一个人最后的记忆。', NULL, '回声石是日核坠落时被高温压进地表的晶体。它本身不发光，却能记住附近的声音。拾荒者把它卖给灯贩，灯贩再把里面的记忆卖给想听亡者说话的人。

归返派相信，足够多的回声石可以重新校准旧都的地热井。阿砾找到的第一块回声石里，只有闻铎坠海前的一句：“别回头。”', '["回声石", "记忆", "灰海", "闻铎"]', '1', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1220');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1221', '1002', @demo_ws, @demo_id, '术语', '第二太阳', '联盟的终极计划，也是霍青梧的目击证词：冷穹之上悬着一颗没有温度的太阳。', NULL, '联盟官方的“第二太阳”是一项工程：把六座炉城的升炉并联，将炉心燃烧到极限，在冷穹之上制造一轮人工日。

霍青梧看见的“第二太阳”却更像一颗被遗忘的人造天体。它没有热量，却会回应云帆的信号。晏烬知道那是什么，但他需要全城相信新的太阳。', '["第二太阳", "升炉", "计划", "冷穹"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1221');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1222', '1002', @demo_ws, @demo_id, '组织', '炉城联盟', '昼陨后建立的六城联合政府，以炉务所、审计厅与守夜人维持秩序。', NULL, '联盟由六座炉城的炉务所、审计厅与守夜人组成，名义上实行轮值执政，实际上由昴城掌握最多炉心配额。

联盟最擅长的不是统治，而是记账：每个持火者、每根天索、每一炉火都被写进账本。靳白说，联盟的历史就是一本永远算不平的账。', '["炉城联盟", "执政官", "审计厅", "守夜人"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1222');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1223', '1002', @demo_ws, @demo_id, '组织', '归返派', '主张回到地表的流民组织，在灰海边缘建立营地，寻找重启旧都地热井的方法。', NULL, '归返派认为炉城不是避难所，而是一座缓慢烧人的牢笼。他们在灰海边缘建立营地，用旧世界的地图寻找未被灰烬覆盖的地脉。

联盟称他们叛徒，灰海游民称他们疯子。陆沉舟说，归返派只是想让孩子在真正的土地上长大，而不是在炉灰里。', '["归返派", "地表", "陆沉舟", "旧都"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1223');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1224', '1002', @demo_ws, @demo_id, '术语', '昼陨', '炉历前四十一年，太阳在正午碎裂。日核坠落，白昼终结，灰烬开始下落。', NULL, '昼陨发生在一个没有预兆的正午。太阳表面裂开一道黑线，随后整颗日核坠向大陆。冲击波点燃了沿海城市，灰烬遮住天空整整四十年。

旧世界的幸存者把这一天称为“天塌了一次”。联盟后来把昼陨改写为“天火试炼”，把灾难变成统治的合法性。', '["昼陨", "太阳", "灾难", "旧世界"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1224');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1225', '1002', @demo_ws, @demo_id, '地点', '无灯巷', '昴城下层最深的黑市，没有路灯；人们在这里买卖记忆、名字和不该存在的消息。', NULL, '无灯巷原本是旧城排水系统，后来被灰市占据。这里不点灯，因为光会暴露记忆的交易：一个人把亡者的回声卖给另一个人，光会把双方的脸一起照出来。

邵无咎的铺子在巷子最深处。他说无灯巷的尽头有一扇门，门后不是灰海，而是昼陨前的太阳。没人知道他说的是真是假。', '["无灯巷", "黑市", "记忆", "邵无咎"]', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1225');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1226', '1003', @demo_ws, @demo_id, '术语', '长夜', '三百年前太阳熄灭后的永夜。星光成为唯一的农作物光照来源，也成为权力的来源。', NULL, '长夜不是一夜，而是三百年。太阳熄灭后，天空只剩一片没有温度的黑，气温骤降，作物在三个月内绝收。

星台用第一颗星钉点亮皇城，随后把“星光”变成税收：每一座城、每一块田都要向星台购买星时。长夜因此不是天灾，而是一套持续三百年的账。', '["长夜", "太阳", "星台", "秩序"]', '1', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1226');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1227', '1003', @demo_ws, @demo_id, '物品', '星钉', '铸星司把人工星辰钉入天穹的装置；每颗星钉都绑定一个被献祭的真名。', NULL, '星钉由星砂、陨铁与一段真名铸成。钉入天穹后，真名会从所有史书、户籍和亲人的记忆里消失，只留下星光。

星台宣称这是“与天换光”，但星钉的亮度与献名者的生命力有关。一颗普通星钉能亮三十年，一颗帝星需要整整一个皇族的命。', '["星钉", "铸星", "真名", "献祭"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1227');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1228', '1003', @demo_ws, @demo_id, '组织', '星台', '大曜王朝的星象与祭祀权力中心，负责编星、点星、解释长夜。', NULL, '星台位于皇城最高处，掌管《星谱》、星祭与星契。大祭司晏星沉是实际掌权者，皇帝也需要她点头才能点燃帝星。

星台的权力来自一个简单的事实：没有星台，长夜就没有光。它也因此最害怕一颗不受编目的星。', '["星台", "大祭司", "星谱", "权力"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1228');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1229', '1003', @demo_ws, @demo_id, '组织', '铸星司', '以人寿铸星的官署，表面是工匠机构，实际是星台的执行刀。', NULL, '铸星司隶属星台，负责星钉铸造、星砂提纯与星契执行。司中匠人多出身低阶星奴，掌印沈观澜是最后一位敢在星契上留白的人。

铸星司有一条不成文的规矩：铸星时不能看献名者的眼睛。姜照的母亲破过一次例。', '["铸星司", "工匠", "星契", "沈观澜"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1229');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1230', '1003', @demo_ws, @demo_id, '组织', '星祭', '每年一次的公开献名仪式；被选中的人会被抹去姓名，变成天上的光。', NULL, '星祭在冬至举行，由星台大祭司主持。献名者穿上白衣，走过星台长阶，把自己的真名写在星契上。仪式结束后，人群会忘记他的脸。

星祭名义上自愿，实际上名单由星台与地方官府共同拟定。白夜的双份星谱里，记录着三百年来每一场星祭的真实人数。', '["星祭", "献名", "仪式", "星台"]', '0', '1', '0', '2026-12-10 15:16:17', '2026-12-10 15:29:29'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1230');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1231', '1003', @demo_ws, @demo_id, '术语', '逆铸', '被禁止的铸星术：不献出真名，而是把一颗已死的星重新叫醒。', NULL, '逆铸起源于星历一二〇年的逆铸之乱。一群匠人试图把死星重新点亮，却唤回了一颗会唱歌的黑星，导致整座北境城在三天内被星光烧成白地。

沈观澜认为逆铸本身没有错，错的是用别人的名字去叫醒星。他留下的无名星，可能是第一颗不靠献祭点燃的星。', '["逆铸", "禁术", "死星", "无名星"]', '1', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1231');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1232', '1003', @demo_ws, @demo_id, '物品', '星砂', '星钉冷却后落下的黑色砂粒，能短暂保存人的声音与记忆。', NULL, '星砂是铸星的副产物，摸起来像温热的雪。它能保存声音，但保存不了脸。星奴们把星砂筛成三种颜色：黑砂铸星，白砂入药，红砂是献名者最后留下的部分。

阿萤能从星砂里看见名字。她说红砂里最常出现的两个字是“回家”。', '["星砂", "记忆", "星奴", "阿萤"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1232');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1233', '1003', @demo_ws, @demo_id, '物品', '假星', '沈观澜为掩盖星台献祭而铸出的伪造星辰；它没有真名，因此不会熄灭。', NULL, '假星天璇是沈观澜最得意的作品。它没有绑定任何真名，靠废炉里残留的星光维持，亮度却超过普通星钉。

星历一四九年，天璇点亮，替一个孩子挡下星契；一八六年，天璇坠落，砸穿了星台东阁。星台对外说那是“星蚀”，只有少数人知道它是一颗假星。', '["假星", "天璇", "沈观澜", "坠落"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1233');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1234', '1003', @demo_ws, @demo_id, '组织', '提灯人', '夜行司的处刑者，提着一盏装有死星的灯，替星台抹去不敬者。', NULL, '提灯人是星台最不愿意承认的机构。他们不穿官服，不记名，只在夜里出现。灯里的死星会吸走人的最后一段记忆，让处决看起来像“自然遗忘”。

裴无咎是第七代提灯人。他每杀一个星官，就把对方的星砂添进灯里。他说那盏灯迟早会亮到能照见星台自己的脸。', '["提灯人", "夜行司", "处刑", "裴无咎"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1234');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1235', '1003', @demo_ws, @demo_id, '术语', '星契', '铸星时签下的契约：献名者获得家族三代食禄，名字从史书中消失。', NULL, '星契一式两份，一份封存星台，一份投入炉火。献名者按下手印后，名字会先从自己的记忆里消失，再从亲人的记忆里消失。

星契有一条被涂掉的附款：若献名者反悔，星台有权追索其家族三代。鹤七在旧档里发现了这条附款。', '["星契", "献名", "契约", "星台"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1235');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1236', '1003', @demo_ws, @demo_id, '地点', '大曜', '长夜中建立的王朝，以皇城为中心，以星台为国教，以铸星为税收。', NULL, '大曜建国于长夜第七年，皇城围绕第一颗星钉而建。王朝的疆域不以山川划分，而以星光照度划分：星光能照到的地方，就是大曜的国土。

皇帝萧重光在位四十年，把大曜扩成三百年长夜里最亮的国家，也把星台养成了最深的影子。', '["大曜", "皇城", "王朝", "星光"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1236');

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1237', '1003', @demo_ws, @demo_id, '术语', '无名星', '一颗没有名字、却仍在呼吸的星；它不属于星台编目，也不接受任何人的献祭。', NULL, '无名星是姜照在废炉里发现的星。它没有星钉、没有真名、没有星契，却会在夜里发出心跳般的微光。

沈观澜在星谱最后一页写下：它不是被铸出来的，是被叫醒的。姜照第一次听见它时，它叫出了她母亲的名字。', '["无名星", "姜照", "母亲", "逆铸"]', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_codex_entry` WHERE id = '1237');

-- oc_timeline_era
INSERT INTO `oc_timeline_era` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `start_year`, `end_year`, `color`, `description`, `sort_order`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1301', '1001', @demo_ws, @demo_id, '雾港旧纪', '280', '299', '#64748b', '海雾尚未被命名，旧灯塔还亮着的年代。', '0', '0', '0', '2026-12-07 09:27:30', '2026-12-07 09:27:30'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_era` WHERE id = '1301');

INSERT INTO `oc_timeline_era` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `start_year`, `end_year`, `color`, `description`, `sort_order`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1302', '1001', @demo_ws, @demo_id, '星历纪', '300', '309', '#0ea5e9', '以星历重新纪年，潮汐议会与灰帆会正面碰撞的时代。', '1', '0', '0', '2026-12-07 09:27:30', '2026-12-07 09:27:30'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_era` WHERE id = '1302');

INSERT INTO `oc_timeline_era` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `start_year`, `end_year`, `color`, `description`, `sort_order`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1303', '1002', @demo_ws, @demo_id, '长昼纪', '0', '69', '#eab308', '太阳尚未碎裂的旧世界。浮炉技术刚刚出现，六座城市还在地面上仰望天空。', '0', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_era` WHERE id = '1303');

INSERT INTO `oc_timeline_era` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `start_year`, `end_year`, `color`, `description`, `sort_order`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1304', '1002', @demo_ws, @demo_id, '余烬纪', '70', '99', '#f97316', '昼陨后的七十年。炉城升空，灰海覆盖大地，记忆成为燃料。', '1', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_era` WHERE id = '1304');

INSERT INTO `oc_timeline_era` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `start_year`, `end_year`, `color`, `description`, `sort_order`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1305', '1003', @demo_ws, @demo_id, '长夜初纪', '0', '149', '#94a3b8', '太阳熄灭后的最初一百五十年。大曜建国，星台崛起，第一颗星钉点亮皇城。', '0', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_era` WHERE id = '1305');

INSERT INTO `oc_timeline_era` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `start_year`, `end_year`, `color`, `description`, `sort_order`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1306', '1003', @demo_ws, @demo_id, '铸星纪', '150', '199', '#f59e0b', '铸星司重建后的时代。星辰成为官制、税收与皇权本身，逆铸与假星开始出现。', '1', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_era` WHERE id = '1306');

-- oc_timeline_event
INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1401', '1001', @demo_ws, @demo_id, '288', '雾月 3 日', 'DISASTER', '1', '1301', '0', '雾潮初现', '外港第一次被海雾整夜吞没。七艘渔船失踪，潮汐议会封锁了旧灯塔以北的海域。', '[1102]', '["海雾", "失踪"]', NULL, '1705', '1201', '[1402]', '2', '0', '2026-11-27 15:56:34', '2026-12-07 09:51:22'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1401');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1402', '1001', @demo_ws, @demo_id, '296', '霜月 17 日', 'MYSTERY', '2', '1301', '0', '灯塔熄灭之夜', '旧灯塔的灯在午夜熄灭十七分钟。沈雾被议会除名，左眼失明；同一夜，一艘没有名字的船驶入雾港。', '[1102, 1101]', '["灯塔", "迷雾"]', NULL, '1704', '1202', '[1401]', '1', '0', '2026-11-27 15:56:34', '2026-12-07 09:27:30'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1402');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1403', '1001', @demo_ws, @demo_id, '300', '雾月 9 日', 'POLITICS', '1', '1302', '0', '灰帆会走私案', '灰帆会的一艘货船在钟楼码头被截获，船上没有货，只有三百枚停在 03:17 的怀表。阿烬被通缉，白鸦第一次主动现身。', '[1103, 1105]', '["灰帆会", "走私"]', NULL, '1705', '1204', '[1404]', '1', '0', '2026-11-27 15:56:34', '2026-12-07 09:27:30'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1403');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1404', '1001', @demo_ws, @demo_id, '302', '雾月 3 日', 'POLITICS', '2', '1302', '0', '雾港封港', '外港再次封港。林见月收到匿名信，苏弥在钟楼记录到不属于任何钟表的滴答声。三条调查线在同一天交汇。', '[1101, 1102, 1104]', '["封港", "潮汐议会"]', NULL, '1701', '1203', '[1403]', '1', '0', '2026-11-27 15:56:34', '2026-12-07 09:27:30'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1404');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1405', '1001', @demo_ws, @demo_id, '303', '星月 1 日', 'MYSTERY', '1', '1302', '0', '钟楼停摆', '潮汐议会主钟停摆七分钟。苏弥发现所有异常记录都指向星历 302 年雾月 3 日，而那天还没有结束。', '[1104, 1101]', '["钟楼", "时间"]', NULL, '1703', NULL, '[1404]', '2', '0', '2026-11-27 15:56:34', '2026-12-07 09:50:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1405');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1406', '1001', @demo_ws, @demo_id, '289', '雾月 9 日', 'MYSTERY', '1', '1301', '0', '林见星听见第十三声钟', '林见星在旧灯塔下替沈雾修补灯罩，钟楼方向忽然传来第十三声钟响。沈雾说那是雾在模仿钟声，阿澜却跟着调子唱出了一段没人教过她的歌词。那天之后，林见星开始在堤岸上记录所有失踪者的名字。', '[1107, 1102, 1109]', '["第十三声", "雾民", "预兆"]', NULL, NULL, NULL, NULL, '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1406');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1407', '1001', @demo_ws, @demo_id, '291', '霜月 2 日', 'POLITICS', '1', '1301', '0', '静默档案封存第七码头卷宗', '顾潮生以「防潮」为名封存第七码头全部卷宗，审计厅只拿到一份经过删改的目录。白鸦在当夜收到一只没有寄件人的档案匣，匣中只有半页潮汐表，和一枚被墨涂掉的名字。', '[1106, 1108, 1105]', '["静默档案", "第七码头", "议会"]', NULL, NULL, NULL, NULL, '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1407');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1408', '1001', @demo_ws, @demo_id, '294', '雨月 17 日', 'DISASTER', '2', '1301', '0', '第七码头大火', '第七码头档案库在退潮前起火，三名守夜人失踪。祁砚主张把剩余卷宗焚毁，顾潮生却从灰烬里抢出半箱名字。此后雾港所有失踪记录都多了一栏：档案状态——静默。', '[1106, 1108, 1105]', '["第七码头", "大火", "档案"]', NULL, NULL, NULL, NULL, '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1408');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1409', '1001', @demo_ws, @demo_id, '298', '星月 3 日', 'MYSTERY', '1', '1301', '0', '阿澜唱出第一首无名者之歌', '阿澜在退潮的堤岸上唱出七个没有主人的名字，雾里第一次出现了整齐的和声。沈雾听完只说了一句话：以后不要在灯塔以外的地方唱。林见星却把那七个名字一一记进了自己的绳结。', '[1109, 1102, 1107]', '["无名者之歌", "雾民", "堤岸"]', NULL, NULL, NULL, NULL, '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1409');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1410', '1001', @demo_ws, @demo_id, '300', '雾月 3 日', 'DISASTER', '2', NULL, '0', '林见星走入雾隙', '记忆潮漫过外港，林见星把林见月推回堤岸，独自走向雾中第十三声钟。搜救队只找到一枚停在 03:17 的怀表；阿澜说，她看见姐姐提着一盏没有火的灯，在雾里替人指路。', '[1107, 1101, 1102, 1109]', '["记忆潮", "雾隙", "失踪"]', NULL, NULL, NULL, NULL, '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1410');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1411', '1001', @demo_ws, @demo_id, '301', '霜月 12 日', 'POLITICS', '1', NULL, '0', '清港审计启动', '祁砚宣布清港审计，要求所有失踪者家属重新登记名字。林见月发现姐姐的失踪记录被归入「无名卷」，而顾潮生拒绝对此解释。审计厅门口第一次出现了排队交名字的雾民。', '[1108, 1106, 1101]', '["清港审计", "失踪者", "议会"]', NULL, NULL, NULL, NULL, '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1411');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1412', '1001', @demo_ws, @demo_id, '304', '雨月 8 日', 'MYSTERY', '2', NULL, '0', '第二座钟楼出现在雾里', '封港后的第一个雨夜，市民在雾中看见第二座钟楼，指针停在 03:17。苏弥测到的钟声却来自旧灯塔；阿澜在歌声里听见林见星回应。顾潮生下令封锁所有目击记录，祁砚则要求拆掉旧灯塔。', '[1104, 1101, 1109]', '["钟楼", "03:17", "雾隙"]', NULL, NULL, NULL, NULL, '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1412');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1413', '1001', @demo_ws, @demo_id, '305', '星月 17 日', 'CHARACTER', '2', NULL, '0', '林见月收到姐姐的怀表', '一枚停在 03:17 的怀表被放在林见月门口，表盖内刻着「退潮时来找我」。白鸦承认自己只是转交者，并第一次摘下面具——面具下是另一张更年轻的脸。林见月没有追问，只把怀表贴在了耳边。', '[1101, 1105, 1107]', '["怀表", "白鸦", "姐姐"]', NULL, NULL, NULL, NULL, '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1413');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1414', '1001', @demo_ws, @demo_id, '307', '霜月 1 日', 'POLITICS', '2', NULL, '0', '灰帆会与议会停战谈判', '灰帆会与潮汐议会在第三堤仓库秘密谈判。阿烬以旧航道地图换取「无名者」的通行权，顾潮生同意开列一份假名单，祁砚则在会场外布置了审计卫队。谈判结束时，旧航道尽头亮起三盏灯。', '[1103, 1106, 1108, 1105]', '["灰帆会", "谈判", "旧航道"]', NULL, NULL, NULL, NULL, '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1414');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1415', '1002', @demo_ws, @demo_id, '0', '炉历元年 春分', 'MYSTERY', '1', '1303', '0', '第一座浮炉实验成功', '旧世界最后一批工程师在昴山点燃第一座浮炉，让一座试验城离开地面七分钟。没有人想到，这项技术会在四十年后成为人类最后的避难所。', '[]', '["升炉", "旧世界", "技术"]', NULL, NULL, '1215', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1415');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1416', '1002', @demo_ws, @demo_id, '41', '炉历四十一年 正午', 'DISASTER', '2', '1303', '0', '昼陨', '太阳在正午裂开，日核坠向大陆。沿海城市在几分钟内被点燃，灰烬遮住天空。旧世界的最后一条广播只剩四个字：不要抬头。', '[]', '["太阳", "灾难", "灰烬"]', NULL, NULL, '1224', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1416');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1417', '1002', @demo_ws, @demo_id, '42', '炉历四十二年 灰月', 'DISASTER', '1', '1303', '0', '灰海淹没旧都', '熔解的地表冷却成灰海，旧都的摩天楼只剩塔尖。幸存者向高处迁徙，昴山成为第一座完整的炉城。', '[]', '["灰海", "旧都", "迁徙"]', NULL, NULL, '1214', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1417');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1418', '1002', @demo_ws, @demo_id, '45', '炉历四十五年 霜月', 'POLITICS', '1', '1303', '0', '六城联盟成立', '六座升炉城市在昴城签订《天索公约》，共享炉心技术与天索能源。联盟的第一条法律是：任何城市不得单独关闭炉心。', '[]', '["炉城联盟", "六城", "秩序"]', NULL, NULL, '1222', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1418');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1419', '1002', @demo_ws, @demo_id, '52', '炉历五十二年 星月', 'POLITICS', '2', '1303', '0', '第一次持火者献祭', '昴城炉心第一次以人的记忆为燃料。被献祭的是一位无名的旧世界教师。联盟把她的名字刻在炉壁上，并宣布这是“与天换光的开始”。', '[]', '["持火者", "献祭", "联盟"]', NULL, NULL, '1217', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1419');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1420', '1002', @demo_ws, @demo_id, '79', '炉历七十九年 雨月', 'DISASTER', '2', '1304', '0', '第七天索断裂', '第七天索在夜风里断裂，三座炉城失去联络。修索匠闻铎把女儿推上最后一段缆桥，自己坠入灰海。联盟把事故原因写成“金属疲劳”。', '[]', '["天索", "第七索", "事故"]', NULL, NULL, '1218', NULL, '2', '0', '2026-12-10 15:16:16', '2026-12-10 15:22:42'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1420');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1421', '1002', @demo_ws, @demo_id, '63', '炉历六十三年 雾月', 'POLITICS', '1', '1303', '0', '归返派成立', '陆沉舟带着第一批流民离开昴城，在灰海边缘建立归返营地。他们带走了旧都地下管网图，也带走了联盟不愿承认的一个问题：炉城还能烧多久？', '[1115]', '["归返派", "地表", "流民"]', NULL, NULL, '1223', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1421');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1422', '1002', @demo_ws, @demo_id, '70', '炉历七十年 元旦', 'OTHER', '0', '1304', '0', '余烬纪元年', '六座炉城完成第一次同步升空，灰海被正式划为禁区。联盟把这一年定为余烬纪元年，城市在云层上开始了新的历法。', '[]', '["纪元", "炉城", "余烬"]', NULL, NULL, NULL, NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1422');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1423', '1002', @demo_ws, @demo_id, '75', '炉历七十五年 灯月', 'MYSTERY', '1', '1304', '0', '零号炉灵第一次开口', '炉心在一次过载后发出一个女孩的声音。晏烬把女儿的录音接进炉心，零号炉灵由此诞生。联盟对外宣称那只是炉体共振。', '[1117, 1114]', '["零", "炉心", "炉灵"]', NULL, NULL, '1216', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1423');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1424', '1002', @demo_ws, @demo_id, '80', '炉历八十年 霜月', 'MYSTERY', '1', '1304', '0', '邵无咎得到无灯', '一盏没有灯芯的灯从冷穹坠落，被无灯巷的年轻灯贩捡到。灯里没有火，只有一段不断重复的旧世界日落。邵无咎从此不再用本名。', '[1116]', '["邵无咎", "无灯巷", "无灯"]', NULL, NULL, '1225', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1424');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1425', '1002', @demo_ws, @demo_id, '84', '炉历八十四年 星月', 'CHARACTER', '2', '1304', '0', '弥娅成为持火者', '第七批持火者名单公布，弥娅是唯一主动走进炉心的人。她在炉台唱了一夜，整座昴城的灯比平时多亮了七天。霍青梧没有去看那场仪式。', '[1113, 1114, 1111]', '["弥娅", "持火者", "炉心"]', NULL, NULL, '1217', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1425');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1426', '1002', @demo_ws, @demo_id, '86', '炉历八十六年 雨月', 'POLITICS', '1', '1304', '0', '晏烬当选执政官', '晏烬以“第二太阳计划”赢得轮值执政选举。他上任第一道命令是接管炉心审计权，第二道命令是把归返派列为非法组织。', '[1114, 1118]', '["晏烬", "联盟", "执政官"]', NULL, NULL, '1222', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1426');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1427', '1002', @demo_ws, @demo_id, '89', '炉历八十九年 星月', 'MYSTERY', '2', '1304', '0', '霍青梧看见第二太阳', '霍青梧驾云帆穿过冷穹，看见一颗没有温度的太阳悬在云层上方。它不发光，却让所有仪表同时指向下方。联盟没收了飞行记录，把他调去守天索。', '[1111, 1113]', '["霍青梧", "冷穹", "第二太阳"]', NULL, NULL, '1221', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1427');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1428', '1002', @demo_ws, @demo_id, '92', '炉历九十二年 灯月', 'CHARACTER', '1', '1304', '0', '闻烛修复第七索', '闻烛在没有任何图纸的情况下修复了第七索的一段断缆，成为昴城最年轻的修炉师。她在断口里听见父亲的声音，但只对霍青梧说了半句。', '[1110, 1111]', '["闻烛", "第七索", "修炉师"]', NULL, NULL, '1218', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1428');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1429', '1002', @demo_ws, @demo_id, '93', '炉历九十三年 灰月', 'MYSTERY', '2', '1304', '0', '主炉开始咳嗽', '主炉在例行检修中发出类似咳嗽的声音，炉温却在下降。闻烛循声进入炉心，第一次见到零号炉灵。零说：他们要把整座城烧给我看。', '[1110, 1117, 1114]', '["闻烛", "零", "炉心"]', NULL, NULL, '1216', NULL, '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1429');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1430', '1002', @demo_ws, @demo_id, '94', '炉历九十四年 灯月', 'MYSTERY', '1', '1304', '0', '阿砾在回声矿脉听见闻铎', '阿砾在退潮后的回声矿脉里挖到一块温热的晶体。晶体里没有声音，只有一段反复出现的灰海呼吸；陆沉舟听完说，那可能是闻铎坠海前留给灰海的最后一口气。闻烛第一次没有把耳朵捂住。', '[1112, 1115, 1110]', '["阿砾", "回声石", "闻铎", "灰海"]', NULL, NULL, '1220', NULL, '1', '0', '2026-12-10 15:17:52', '2026-12-10 15:18:04'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1430');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1431', '1003', @demo_ws, @demo_id, '0', '星历元年 冬至', 'DISASTER', '2', '1305', '0', '长夜降临', '太阳在冬至日熄灭，天空从此没有再亮。第一年的雪是黑色的，幸存者靠烧宫殿和星砂取暖。', '[]', '["长夜", "太阳", "灾变"]', NULL, NULL, '1226', NULL, '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1431');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1432', '1003', @demo_ws, @demo_id, '12', '星历十二年 星月', 'MYSTERY', '1', '1305', '0', '第一颗星钉点亮', '星台在皇城上空钉下第一颗星。没人知道献名者是谁，只知道那晚全城的人都梦见了一个没有脸的女人。', '[]', '["星钉", "皇城", "第一颗星"]', NULL, NULL, '1227', NULL, '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1432');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1433', '1003', @demo_ws, @demo_id, '45', '星历四十五年 霜月', 'POLITICS', '1', '1305', '0', '星台建立', '大曜皇帝将星象祭祀权交给星台，换取“星时”税制。星台从此掌握长夜的光，也掌握谁有资格活在光里。', '[]', '["星台", "大曜", "权力"]', NULL, NULL, '1228', NULL, '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1433');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1434', '1003', @demo_ws, @demo_id, '88', '星历八十八年 冬至', 'POLITICS', '2', '1305', '0', '第一次星祭', '第一场公开星祭在皇城星台举行，三百名献名者走上长阶。仪式结束后，皇城的星亮了整整一年，史书里却少了三百个名字。', '[]', '["星祭", "献名", "制度"]', NULL, NULL, '1230', NULL, '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1434');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1435', '1003', @demo_ws, @demo_id, '120', '星历一二〇年 雨月', 'WAR', '2', '1305', '0', '逆铸之乱', '北境匠人试图逆铸死星，唤醒了一颗会唱歌的黑星。黑星在三天内烧白整座城，星台借此宣布逆铸为禁术。', '[]', '["逆铸", "死星", "北境"]', NULL, NULL, '1231', NULL, '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1435');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1436', '1003', @demo_ws, @demo_id, '149', '星历一四九年 星月', 'MYSTERY', '2', '1305', '0', '假星天璇点亮', '沈观澜在废炉里铸出一颗没有真名的假星，替一个孩子挡下星契。天璇亮得异常，星台却查不出它的献名者。', '[1124]', '["天璇", "假星", "沈观澜"]', NULL, NULL, '1233', NULL, '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1436');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1437', '1003', @demo_ws, @demo_id, '150', '星历一五〇年 元旦', 'OTHER', '0', '1306', '0', '铸星纪元年', '星台重建铸星司，把铸星从秘术变成官署。大曜的年号改为铸星纪，星辰正式成为国家税收。', '[]', '["纪元", "铸星司", "重建"]', NULL, NULL, '1229', NULL, '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1437');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1438', '1003', @demo_ws, @demo_id, '179', '星历一七九年 灯月', 'CHARACTER', '1', '1306', '0', '姜照入铸星司', '十六岁的姜照通过铸星司考试，成为沈观澜最后一个学徒。她第一次听见星钉冷却时的哭声，沈观澜让她把耳朵捂住。', '[1119, 1124]', '["姜照", "铸星司", "学徒"]', NULL, NULL, '1229', NULL, '1', '0', '2026-12-10 15:16:17', '2026-12-10 15:22:06'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1438');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1439', '1003', @demo_ws, @demo_id, '172', '星历一七二年 霜月', 'MYSTERY', '2', '1306', '0', '沈观澜失踪', '沈观澜在废炉里失踪，只留下一件旧袍和半颗仍在呼吸的无名星。星台宣布他“铸星失败、畏罪自焚”，姜照拒绝相信。', '[1124, 1119, 1121]', '["沈观澜", "废炉", "假星"]', NULL, NULL, '1233', NULL, '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1439');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1440', '1003', @demo_ws, @demo_id, '184', '星历一八四年 星月', 'MYSTERY', '1', '1306', '0', '阿萤发现星砂泪', '阿萤在北境矿脉发现一粒会流泪的红砂。砂里保存着一个被星祭抹掉的女孩名字，白夜把名字记进了第二份星谱。', '[1123, 1126]', '["阿萤", "星砂", "星奴"]', NULL, NULL, '1232', NULL, '2', '0', '2026-12-10 15:16:17', '2026-12-10 15:29:29'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1440');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1441', '1003', @demo_ws, @demo_id, '180', '星历一八〇年 雨月', 'POLITICS', '1', '1306', '0', '萧承夜任监星使', '皇帝萧重光任命皇子萧承夜为监星使，表面是重用，实际是把他调离皇城。萧承夜在监星司第一次看见被涂改的《星谱》。', '[1120, 1125]', '["萧承夜", "监星使", "皇权"]', NULL, NULL, '1236', NULL, '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1441');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1442', '1003', @demo_ws, @demo_id, '183', '星历一八三年 霜月', 'MYSTERY', '1', '1306', '0', '裴无咎刺杀星官', '三名星台星官在同夜被提灯人处决，灯里多出三粒新星砂。晏星沉封锁消息，裴无咎却在现场留下一枚沈观澜的旧星牌。', '[1122, 1121, 1127]', '["裴无咎", "提灯人", "刺杀"]', NULL, NULL, '1234', NULL, '1', '0', '2026-12-10 15:16:17', '2026-12-10 15:17:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1442');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1443', '1003', @demo_ws, @demo_id, '186', '星历一八六年 星月', 'DISASTER', '2', '1306', '0', '天璇坠落', '假星天璇在午夜坠落，砸穿星台东阁，露出里面被烧焦的星契。姜照在残骸里找到母亲的名字，萧承夜第一次相信星台在撒谎。', '[1119, 1120, 1121]', '["天璇", "坠落", "星台"]', NULL, NULL, '1233', NULL, '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1443');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1444', '1003', @demo_ws, @demo_id, '187', '星历一八七年 灯月', 'MYSTERY', '2', '1306', '0', '姜照听见无名星', '姜照在废炉里听见无名星的心跳。星用她母亲的声音叫出她的小名，并告诉她：帝星点火需要的不是皇族，而是所有被抹掉的名字。', '[1119, 1123, 1124]', '["姜照", "无名星", "废炉"]', NULL, NULL, '1237', NULL, '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1444');

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1445', '1003', @demo_ws, @demo_id, '187', '星历一八七年 冬至前夜', 'POLITICS', '2', '1306', '1', '帝星点火前夜', '星台宣布帝星将在冬至点燃，皇城开始戒严。白夜把第二份星谱交给姜照，萧承夜在皇城地下找到了帝星的真正燃料：一整座被抹掉姓名的城。', '[1125, 1121, 1120, 1126]', '["帝星", "星祭", "皇权"]', NULL, NULL, '1227', NULL, '1', '0', '2026-12-10 15:16:17', '2026-12-10 15:29:29'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_event` WHERE id = '1445');

-- oc_relation
INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1501', '1001', @demo_ws, @demo_id, '1101', '1102', '师徒', '守灯人与调查员', '#0891b2', 'solid', '沈雾教她读雾，也教她别相信雾里的声音。', '0', '0', '2026-11-27 15:56:33', '2026-11-27 15:56:33'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1501');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1502', '1001', @demo_ws, @demo_id, '1101', '1103', '搭档', '互相利用的搭档', '#ea580c', 'dashed', '她给他情报，他给她一条能出海的船。', '0', '0', '2026-11-27 15:56:33', '2026-11-27 15:56:33'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1502');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1503', '1001', @demo_ws, @demo_id, '1101', '1105', '敌对', '交易与试探', '#dc2626', 'dotted', '白鸦知道她姐姐的下落，但从不免费。', '0', '0', '2026-11-27 15:56:33', '2026-11-27 15:56:33'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1503');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1504', '1001', @demo_ws, @demo_id, '1102', '1104', '旧友', '旧友', '#2563eb', 'solid', '苏弥每年冬天给灯塔送一次齿轮油。', '0', '0', '2026-11-27 15:56:33', '2026-11-27 15:56:33'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1504');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1505', '1001', @demo_ws, @demo_id, '1103', '1104', '契约', '船与钟的契约', '#7c3aed', 'dashed', '他欠她一次救命，她欠他一个谎言。', '0', '0', '2026-11-27 15:56:33', '2026-11-27 15:56:33'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1505');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1506', '1001', @demo_ws, @demo_id, '1105', '1103', '债主', '一笔没还清的债', '#111827', 'dotted', '白鸦从不催债，只会在雨天出现。', '0', '0', '2026-11-27 15:56:33', '2026-11-27 15:56:33'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1506');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1507', '1001', @demo_ws, @demo_id, '1101', '1104', '搭档', '临时同盟', '#db2777', 'solid', '一个找失踪者，一个找停摆的原因。', '0', '0', '2026-11-27 15:56:34', '2026-11-27 15:56:34'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1507');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1508', '1001', @demo_ws, @demo_id, '1106', '1101', '上司', '静默档案的看门人', '#0f766e', 'solid', '他给林见月看的每一页档案，都少了一行。', '0', '0', '2026-12-08 13:48:52', '2026-12-08 13:48:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1508');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1509', '1001', @demo_ws, @demo_id, '1107', '1101', '亲情', '停在 03:17 的姐妹', '#a78bfa', 'dashed', '一个在堤岸上找，一个在雾里等。', '0', '0', '2026-12-08 13:48:52', '2026-12-08 13:48:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1509');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1510', '1001', @demo_ws, @demo_id, '1107', '1102', '师徒', '灯塔的最后一个学生', '#0891b2', 'solid', '沈雾教她识潮，她教沈雾记名字。', '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1510');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1511', '1001', @demo_ws, @demo_id, '1106', '1107', '旧识', '没能保住的学生', '#a78bfa', 'dashed', '静默档案里，她的名字被写在最上面。', '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1511');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1512', '1001', @demo_ws, @demo_id, '1108', '1106', '政敌', '一个留名，一个清账', '#b91c1c', 'dotted', '两人都知道对方在撒谎，却都需要对方的档案。', '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1512');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1513', '1001', @demo_ws, @demo_id, '1108', '1101', '对立', '清港审计', '#b91c1c', 'dashed', '祁砚要她交出姐姐的名字。', '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1513');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1514', '1001', @demo_ws, @demo_id, '1109', '1102', '旧友', '雾歌与灯油', '#06b6d4', 'solid', '一个唱歌，一个添灯。', '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1514');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1515', '1001', @demo_ws, @demo_id, '1109', '1107', '引路人', '雾隙里的和声', '#a78bfa', 'dotted', '阿澜是唯一还能在雾里听见她的人。', '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1515');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1516', '1001', @demo_ws, @demo_id, '1105', '1106', '交易', '静默档案的副本', '#111827', 'dashed', '白鸦手里有一份顾潮生没烧掉的目录。', '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1516');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1517', '1001', @demo_ws, @demo_id, '1103', '1108', '债主', '灰帆的欠条', '#ea580c', 'solid', '祁砚扣了灰帆会三条船，阿烬扣了她一个秘密。', '0', '0', '2026-12-08 13:48:53', '2026-12-08 13:48:53'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1517');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1518', '1002', @demo_ws, @demo_id, '1110', '1111', '师徒', '断索上的老师', '#0891b2', 'solid', '霍青梧教她看天索，她教霍青梧重新听炉心的声音。', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1518');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1519', '1002', @demo_ws, @demo_id, '1111', '1113', '旧爱', '没看完的日出', '#a78bfa', 'dashed', '他们约好一起看日出，弥娅却先走进了炉心。', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1519');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1520', '1002', @demo_ws, @demo_id, '1110', '1112', '同伴', '回声与炉火', '#16a34a', 'solid', '一个能听炉心，一个能听灰海，他们合起来能听见整座城的谎。', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1520');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1521', '1002', @demo_ws, @demo_id, '1110', '1117', '共鸣', '听见炉心的人', '#06b6d4', 'dotted', '零第一次用父亲的声音叫她名字时，闻烛没有害怕。', '0', '0', '2026-12-10 15:16:16', '2026-12-10 15:16:16'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1521');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1522', '1002', @demo_ws, @demo_id, '1114', '1110', '上司', '修炉师与执政官', '#b91c1c', 'solid', '他需要她修好主炉，她需要他解释父亲的死。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1522');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1523', '1002', @demo_ws, @demo_id, '1114', '1113', '利用', '第七批持火者', '#a78bfa', 'dashed', '他亲手把她的名字写回名单，又亲手点燃炉心。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1523');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1524', '1002', @demo_ws, @demo_id, '1114', '1117', '创造者', '父亲不承认的女儿', '#06b6d4', 'dotted', '零叫他父亲，他从不回答。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1524');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1525', '1002', @demo_ws, @demo_id, '1115', '1112', '养父', '灰海捡来的儿子', '#16a34a', 'solid', '陆沉舟教他看地图，阿砾教他听灰海。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1525');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1526', '1002', @demo_ws, @demo_id, '1116', '1115', '旧识', '军火与旧地图', '#0f766e', 'dashed', '一个卖军火，一个买地图，他们都假装不知道对方在利用自己。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1526');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1527', '1002', @demo_ws, @demo_id, '1116', '1114', '交易', '无灯巷的账', '#111827', 'dotted', '晏烬的每一笔脏账，都能在无灯巷找到副本。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1527');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1528', '1002', @demo_ws, @demo_id, '1118', '1114', '忠诚', '审计官的誓言', '#eab308', 'solid', '她替他数火，也替他数人，直到账本上出现自己的名字。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1528');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1529', '1002', @demo_ws, @demo_id, '1118', '1110', '监视', '被划掉的名字', '#f97316', 'dashed', '靳白奉命调查闻烛，却在她的工具包里看见自己妹妹的持火者编号。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1529');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1530', '1003', @demo_ws, @demo_id, '1119', '1124', '师徒', '废炉里的名字', '#0f766e', 'solid', '他教她听星，却没教她如何面对一颗有母亲声音的星。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1530');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1531', '1003', @demo_ws, @demo_id, '1119', '1120', '同盟', '星图外的黑', '#1d4ed8', 'dashed', '一个要找回名字，一个要推翻星台，他们暂时走在同一条路上。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1531');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1532', '1003', @demo_ws, @demo_id, '1119', '1123', '保护', '未铸的名字', '#06b6d4', 'solid', '阿萤能看见未铸的名字，姜照能听见未死的星。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1532');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1533', '1003', @demo_ws, @demo_id, '1119', '1122', '对立', '死星与活星', '#111827', 'dashed', '他提着一颗死星，她守着一颗活星。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1533');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1534', '1003', @demo_ws, @demo_id, '1120', '1125', '父子', '不肯熄灭的皇权', '#b91c1c', 'solid', '父亲要他继承长夜，他要还给长夜一个黎明。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1534');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1535', '1003', @demo_ws, @demo_id, '1120', '1121', '政敌', '帝星之争', '#7e22ce', 'dotted', '他知道帝星的燃料是什么，她知道他已经知道。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1535');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1536', '1003', @demo_ws, @demo_id, '1121', '1124', '旧友', '天璇的共犯', '#0f766e', 'dashed', '他们一起藏过一颗假星，也一起失去过一个孩子。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1536');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1537', '1003', @demo_ws, @demo_id, '1121', '1127', '主仆', '刑官的名单', '#dc2626', 'solid', '她给他名单，他替她杀人，直到名单上出现他自己的乳名。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1537');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1538', '1003', @demo_ws, @demo_id, '1122', '1124', '债', '一颗死星的债', '#0f766e', 'dotted', '沈观澜救过他的命，也让他成了提灯人。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1538');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1539', '1003', @demo_ws, @demo_id, '1123', '1126', '信任', '星砂与档案', '#a78bfa', 'solid', '一个从星砂里看见名字，一个把名字写进第二份星谱。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1539');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1540', '1003', @demo_ws, @demo_id, '1126', '1121', '学生', '记录官的沉默', '#7e22ce', 'dotted', '她替大祭司记录星辰，也替被抹掉的人记录名字。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1540');

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1541', '1003', @demo_ws, @demo_id, '1127', '1126', '旧识', '名单上的两个人', '#a78bfa', 'dashed', '他们都在星台长大，也都在同一份名单上看见自己。', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_relation` WHERE id = '1541');

-- oc_map_node
INSERT INTO `oc_map_node` (`id`, `world_id`, `workspace_id`, `user_id`, `updated_by`, `parent_id`, `name`, `description`, `level`, `image_url`, `image_width`, `image_height`, `min_zoom`, `max_zoom`, `settings_json`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1601', '1001', @demo_ws, @demo_id, '2', NULL, '雾港群岛图', '雾港群岛 · 星历 302 年', 'WORLD', '/seed/b85dc390886f46018ef34d6fbac94937.png', '1400', '900', '0.50', '4.00', '{}', '4', '0', '2026-11-27 15:56:34', '2026-12-04 10:50:35'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_map_node` WHERE id = '1601');

INSERT INTO `oc_map_node` (`id`, `world_id`, `workspace_id`, `user_id`, `updated_by`, `parent_id`, `name`, `description`, `level`, `image_url`, `image_width`, `image_height`, `min_zoom`, `max_zoom`, `settings_json`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1602', '1002', @demo_ws, @demo_id, '2', NULL, '灰烬天穹·世界地图', '太阳碎裂后的第七十年，六座炉城吊在灰海之上，靠燃烧记忆维持最后的天光。', 'WORLD', '/seed/2e5ea53470d34755bf2ea5e06008cb98.jpg', '1600', '1000', '0.50', '4.00', NULL, '1', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_map_node` WHERE id = '1602');

INSERT INTO `oc_map_node` (`id`, `world_id`, `workspace_id`, `user_id`, `updated_by`, `parent_id`, `name`, `description`, `level`, `image_url`, `image_width`, `image_height`, `min_zoom`, `max_zoom`, `settings_json`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1603', '1003', @demo_ws, @demo_id, '2', NULL, '长夜铸星录·世界地图', '长夜三百年，人间以命铸星；每一颗星，都是一个不肯熄灭的名字。', 'WORLD', '/seed/e75f4534ce4c426bb267bfa75523f886.jpg', '1600', '1000', '0.50', '4.00', NULL, '1', '0', '2026-12-10 15:16:17', '2026-12-10 15:16:17'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_map_node` WHERE id = '1603');

-- oc_map_marker
INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1701', '1601', '4', '1001', @demo_id, '0.42', '0.68', '雾港码头', '#0891b2', NULL, 'PORT', '1', '1', '潮汐议会调查员的起点，也是所有失踪案的报案地。', '1201', NULL, NULL, NULL, '2026-11-27 15:56:34', '2026-12-04 10:21:03'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1701');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1702', '1601', '0', '1001', @demo_id, '0.33', '0.6', '潮汐议会', '#dc2626', NULL, 'FACTION', '1', '1', '七议员与十二技术院所在的白塔群。', '1203', NULL, NULL, NULL, '2026-11-27 15:56:34', '2026-12-04 10:20:27'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1702');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1703', '1601', '0', '1001', @demo_id, '0.55', '0.55', '钟楼广场', '#7c3aed', NULL, 'CITY', '1', '1', '主钟停摆之处，苏弥的工坊在广场西侧。', '1205', NULL, NULL, NULL, '2026-11-27 15:56:34', '2026-12-04 10:20:27'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1703');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1704', '1601', '0', '1001', @demo_id, '0.76', '0.3', '旧灯塔', '#64748b', NULL, 'RUINS', '2', '1', '北岬废弃灯塔，沈雾的守灯人小屋在塔下。', '1202', NULL, NULL, NULL, '2026-11-27 15:56:34', '2026-12-04 10:20:27'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1704');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1705', '1601', '0', '1001', @demo_id, '0.18', '0.78', '灰帆礁', '#f59e0b', NULL, 'DANGER', '1', '1', '灰帆会的暗港，退潮时才能看到礁石间的航道。', '1204', NULL, NULL, NULL, '2026-11-27 15:56:34', '2026-12-04 10:20:27'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1705');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1706', '1602', '1', '1002', @demo_id, '0.5', '0.45', '主炉', '#f97316', '▣', 'CITY', '2', '1', '昴城心脏，零号炉灵的居所。', '1216', '1117', NULL, NULL, '2026-12-10 15:16:17', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1706');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1707', '1602', '1', '1002', @demo_id, '0.56', '0.25', '第七天索', '#0891b2', '•', 'CUSTOM', '2', '1', '闻铎坠海处，至今仍在夜风里发出断裂声。', '1218', '1111', NULL, NULL, '2026-12-10 15:16:17', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1707');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1708', '1602', '1', '1002', @demo_id, '0.79', '0.12', '冷穹观测站', '#a78bfa', '•', 'CUSTOM', '2', '1', '联盟封锁的飞行观测站，记录里只剩一颗黑太阳。', '1219', '1111', NULL, NULL, '2026-12-10 15:16:17', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1708');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1709', '1602', '1', '1002', @demo_id, '0.4', '0.52', '无灯巷', '#111827', '▣', 'CITY', '1', '1', '没有路灯的黑市，记忆和名字都在这里流通。', '1225', '1116', NULL, NULL, '2026-12-10 15:16:17', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1709');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1710', '1602', '1', '1002', @demo_id, '0.32', '0.73', '灰海旧都', '#64748b', '◈', 'RUINS', '2', '1', '旧世界最后一座大城，只剩塔尖和会呼吸的灰。', '1214', '1115', NULL, NULL, '2026-12-10 15:16:17', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1710');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1711', '1602', '1', '1002', @demo_id, '0.68', '0.78', '回声矿脉', '#16a34a', '⚠', 'DANGER', '1', '1', '灰海退潮后露出的晶体矿脉，能捡到未熄的声音。', '1220', '1112', NULL, NULL, '2026-12-10 15:16:17', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1711');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1712', '1602', '1', '1002', @demo_id, '0.2', '0.66', '归返营地', '#0f766e', '⚔', 'FACTION', '1', '1', '灰海边缘的流民营地，围墙上画着一株番茄。', '1223', '1115', NULL, NULL, '2026-12-10 15:16:17', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1712');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1713', '1602', '1', '1002', @demo_id, '0.88', '0.42', '第二太阳祭坛', '#facc15', '⚠', 'DANGER', '2', '1', '联盟在冷穹下修建的升炉阵列，尚未点火。', '1221', NULL, NULL, NULL, '2026-12-10 15:16:17', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1713');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1714', '1603', '1', '1003', @demo_id, '0.48', '0.5', '大曜皇城', '#f59e0b', '▣', 'CITY', '2', '1', '围绕第一颗星钉建成的皇城，长夜中最亮的地方。', '1236', '1125', NULL, NULL, '2026-12-10 15:16:17', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1714');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1715', '1603', '1', '1003', @demo_id, '0.62', '0.28', '星台', '#7e22ce', '⚔', 'FACTION', '2', '1', '大祭司的星象高塔，帝星将在冬至点燃。', '1228', '1121', NULL, NULL, '2026-12-10 15:16:17', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1715');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1716', '1603', '1', '1003', @demo_id, '0.38', '0.42', '铸星司', '#0f766e', '⚔', 'FACTION', '2', '1', '星钉铸造地，废炉深处藏着一颗无名星。', '1229', '1119', NULL, NULL, '2026-12-10 15:16:17', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1716');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1717', '1603', '1', '1003', @demo_id, '0.5', '0.08', '北境长夜', '#64748b', '⚠', 'DANGER', '1', '1', '星光最稀薄的北境，传说那里能看见真正的黑。', '1226', NULL, NULL, NULL, '2026-12-10 15:16:18', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1717');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1718', '1603', '1', '1003', @demo_id, '0.18', '0.62', '星砂矿脉', '#06b6d4', '⚠', 'DANGER', '1', '1', '星奴开采星砂的矿脉，红砂里埋着名字。', '1232', '1123', NULL, NULL, '2026-12-10 15:16:18', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1718');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1719', '1603', '1', '1003', @demo_id, '0.75', '0.72', '坠星海', '#1d4ed8', '•', 'CUSTOM', '1', '1', '天璇坠落时砸出的星砂湖，夜里会浮起断裂的星契。', '1233', NULL, NULL, NULL, '2026-12-10 15:16:18', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1719');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1720', '1603', '1', '1003', @demo_id, '0.3', '0.7', '夜行司', '#111827', '⚔', 'FACTION', '1', '1', '提灯人的暗衙，门口没有灯。', '1234', '1122', NULL, NULL, '2026-12-10 15:16:18', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1720');

INSERT INTO `oc_map_marker` (`id`, `map_node_id`, `version`, `world_id`, `user_id`, `x`, `y`, `name`, `color`, `icon`, `marker_type`, `importance`, `label_visible`, `description`, `codex_id`, `character_id`, `event_id`, `target_map_node_id`, `create_time`, `update_time`)
SELECT '1721', '1603', '1', '1003', @demo_id, '0.8', '0.35', '无名星台', '#a78bfa', '◈', 'RUINS', '2', '1', '废炉深处的旧星台，无名星在这里呼吸。', '1237', '1124', NULL, NULL, '2026-12-10 15:16:18', '2026-12-10 15:19:49'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_map_marker` WHERE id = '1721');

-- oc_share_card
INSERT INTO `oc_share_card` (`id`, `world_id`, `workspace_id`, `user_id`, `character_id`, `fields_json`, `theme`, `layout`, `public_slug`, `visibility`, `view_count`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1801', '1001', @demo_ws, @demo_id, '1101', '{"age": true, "name": true, "tags": true, "intro": true, "world": true, "avatar": true, "aliases": true, "faction": true, "identity": true, "attributes": true}', 'ocean', 'poster', '1e6d4ee02548', 'UNLISTED', '8', '1', '0', '2026-11-27 15:56:34', '2026-12-08 09:50:39'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_share_card` WHERE id = '1801');

INSERT INTO `oc_share_card` (`id`, `world_id`, `workspace_id`, `user_id`, `character_id`, `fields_json`, `theme`, `layout`, `public_slug`, `visibility`, `view_count`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1802', '1002', @demo_ws, @demo_id, '1110', '{"age": true, "name": true, "tags": true, "intro": true, "world": true, "avatar": true, "aliases": true, "faction": true, "identity": true, "attributes": true}', 'violet', 'poster', '2e379d696ad0', 'PUBLIC', '1', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:24:04'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_share_card` WHERE id = '1802');

INSERT INTO `oc_share_card` (`id`, `world_id`, `workspace_id`, `user_id`, `character_id`, `fields_json`, `theme`, `layout`, `public_slug`, `visibility`, `view_count`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1803', '1003', @demo_ws, @demo_id, '1119', '{"age": true, "name": true, "tags": true, "intro": true, "world": true, "avatar": true, "aliases": true, "faction": true, "identity": true, "attributes": true}', 'violet', 'poster', 'f04cb8efe7cd', 'PUBLIC', '1', '0', '0', '2026-12-10 15:16:18', '2026-12-10 15:24:04'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_share_card` WHERE id = '1803');

-- oc_timeline_share
INSERT INTO `oc_timeline_share` (`id`, `world_id`, `workspace_id`, `user_id`, `slug`, `title`, `subtitle`, `theme_color`, `show_descriptions`, `show_characters`, `show_images`, `show_tags`, `show_locations`, `enabled`, `view_count`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1901', '1001', @demo_ws, @demo_id, 'd5997b051a78', '雾港纪事 · 编年史', '星历 302 年，雾从海上来，记忆被潮汐带走。', '#0ea5e9', '1', '1', '1', '1', '1', '1', '12', '3', '0', '2026-12-07 10:49:40', '2026-12-08 15:45:52'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1001) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_share` WHERE id = '1901');

INSERT INTO `oc_timeline_share` (`id`, `world_id`, `workspace_id`, `user_id`, `slug`, `title`, `subtitle`, `theme_color`, `show_descriptions`, `show_characters`, `show_images`, `show_tags`, `show_locations`, `enabled`, `view_count`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1902', '1002', @demo_ws, @demo_id, '6aba539ceb90', '灰烬天穹 · 编年史', '当太阳死亡，城市学会了燃烧记忆。', '#f97316', '1', '1', '1', '1', '1', '1', '2', '0', '0', '2026-12-10 15:16:17', '2026-12-10 15:24:04'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1002) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_share` WHERE id = '1902');

INSERT INTO `oc_timeline_share` (`id`, `world_id`, `workspace_id`, `user_id`, `slug`, `title`, `subtitle`, `theme_color`, `show_descriptions`, `show_characters`, `show_images`, `show_tags`, `show_locations`, `enabled`, `view_count`, `version`, `deleted`, `create_time`, `update_time`)
SELECT '1903', '1003', @demo_ws, @demo_id, 'c65012883581', '长夜铸星录 · 编年史', '每一颗星，都是一个不肯熄灭的名字。', '#f59e0b', '1', '1', '1', '1', '1', '1', '2', '0', '0', '2026-12-10 15:16:18', '2026-12-10 15:24:04'
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL AND EXISTS (SELECT 1 FROM oc_world WHERE id = 1003) AND NOT EXISTS (SELECT 1 FROM `oc_timeline_share` WHERE id = '1903');

