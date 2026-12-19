-- Seed for the 雷雨 / 海绵宝宝 relationship worlds.

-- Idempotent: skips when the demo worlds already exist; child rows are inserted only for the seeded world ids.

-- Images are served from /seed/ (server/src/main/resources/static/seed).


SET @demo_id = (SELECT id FROM sys_user WHERE email = 'demo@ocreate.local' LIMIT 1);

SET @demo_ws = (SELECT id FROM oc_workspace WHERE owner_user_id = @demo_id ORDER BY id LIMIT 1);


-- World 雷雨 (seed id 5001)

INSERT INTO `oc_world` (`id`, `workspace_id`, `user_id`, `name`, `tagline`, `genre_tags`, `era`, `calendar_name`, `calendar_start`, `cover_url`, `description`, `visibility`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5001, @demo_ws, @demo_id, '雷雨', '周公馆的雷雨之夜：八个人，三十年旧债，一张 2D 人物关系图。', '["话剧", "家族", "悲剧", "伦理", "群像"]', '民国初年 · 周公馆', '雷雨夜', 0, '/seed/8f51266f2f924f3197cb81526d7c134c.jpg', '曹禺《雷雨》人物关系图谱。以周朴园与鲁侍萍三十年前的旧情为暗线，周萍、蘩漪、四凤、周冲、鲁大海、鲁贵在周公馆的雷雨之夜被血缘、阶级与情欲缠在一起。关系图已按「周家—鲁家」排布为 2D 图谱，打开人物关系图即可查看；也可切换 3D 星图从立体视角观察。', 'PRIVATE', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 OR (name = '雷雨' AND user_id = @demo_id));


-- World 海绵宝宝 (seed id 5002)

INSERT INTO `oc_world` (`id`, `workspace_id`, `user_id`, `name`, `tagline`, `genre_tags`, `era`, `calendar_name`, `calendar_start`, `cover_url`, `description`, `visibility`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5002, @demo_ws, @demo_id, '海绵宝宝', '比奇堡的日常与秘密：11 个角色，一张 3D 人物关系星图。', '["动画", "喜剧", "海底", "日常", "群像"]', '现代 · 比奇堡海底', '比奇堡日历', 0, '/seed/2d0061defbe4411e9cbf4014a0ba34fe.jpg', '比奇堡人物关系星图。海绵宝宝、派大星、章鱼哥、蟹老板、珊迪、痞老板等 11 个角色，围绕蟹堡王、海之霸与比奇堡的日常展开。关系图已排布 3D 星图：进入人物关系图后点击右上角「3D 星图」即可查看；2D 图谱也保留了备用排布。', 'PRIVATE', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 OR (name = '海绵宝宝' AND user_id = @demo_id));


-- Characters

INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5101, 5001, @demo_ws, @demo_id, '周朴园', '["周老爷", "朴园"]', '周公馆老爷 · 矿场董事长', '55', '周家', '/seed/dbaa3b3551f5497c89679dd3c85dcb81.jpg', '#8f1d2c', '三十年前抛弃侍萍的周家大少爷，如今是讲究体面与秩序的矿主、家长。', '周朴园年轻时在无锡与女佣梅侍萍相爱，生下两个儿子。为娶门当户对的小姐，他在年三十夜把侍萍和刚出生的大海赶出周家。三十年后，他仍保留着侍萍的照片与旧家具，却在认出她时只想用钱封口。矿场罢工、长子与继母的丑闻、四凤与周萍的恋情，在雷雨之夜一起撕开他的体面。', '["专制", "体面", "愧疚", "控制欲"]', '长衫礼帽，神情威严；说话缓慢，习惯用规矩压人。', '[{"value": 95, "dimension": "威权"}, {"value": 88, "dimension": "城府"}, {"value": 62, "dimension": "愧疚"}, {"value": 30, "dimension": "温情"}]', '["提起三十年前的无锡旧事", "承认鲁大海是自己的儿子"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5101);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5102, 5001, @demo_ws, @demo_id, '蘩漪', '["周太太", "蘩漪"]', '周朴园之妻 · 周冲生母', '35', '周家', '/seed/11a213dc9db342df9087b6b8c2340d4c.jpg', '#6d28d9', '被周公馆困住的继母，爱与恨都像暴雨前的闷雷。', '蘩漪出身书香门第，被周朴园娶进门后，在沉闷的周公馆里日渐窒息。她把周萍当作逃离牢笼的唯一出口，却遭到周萍的退缩与背叛。她喝下苦药、跟踪四凤、在雷雨夜锁窗，用最激烈的方式报复这个把她逼疯的家。', '["压抑", "炽烈", "反抗", "偏执"]', '深色旗袍，面色苍白，眼神里有压不住的火焰。', '[{"value": 90, "dimension": "生命力"}, {"value": 88, "dimension": "压抑"}, {"value": 86, "dimension": "决绝"}, {"value": 45, "dimension": "理智"}]', '["喝周朴园逼她喝的药", "被当作疯子关起来"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5102);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5103, 5001, @demo_ws, @demo_id, '周萍', '["大少爷", "萍"]', '周朴园长子 · 周公馆大少爷', '27', '周家', '/seed/36e5844d836c4ca7926c9c4d63f51bae.jpg', '#1d4ed8', '在父亲阴影里长大，既想逃离又不断重复父辈的错。', '周萍是周朴园与鲁侍萍的长子，从小在周公馆长大，被当作继承人培养。他先是与继母蘩漪私通，又爱上女佣四凤，想借四凤的纯真洗净自己。面对父亲的威权、蘩漪的纠缠和四凤的身世真相，他始终软弱、逃避，最后在雷雨之夜选择开枪自尽。', '["软弱", "挣扎", "负疚", "逃避"]', '白衬衫、背带裤，眉目清秀，常避开别人的目光。', '[{"value": 35, "dimension": "责任感"}, {"value": 88, "dimension": "负疚"}, {"value": 62, "dimension": "冲动"}, {"value": 28, "dimension": "勇气"}]', '["面对父亲的质问", "承认自己既爱过蘩漪又爱四凤"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5103);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5104, 5001, @demo_ws, @demo_id, '周冲', '["二少爷", "冲"]', '周朴园与蘩漪之子', '19', '周家', '/seed/b950bbc94c0940d19d8feb6d76a39083.jpg', '#0f766e', '唯一还相信爱与明天的少年，把四凤当作走出周公馆的光。', '周冲是周朴园与蘩漪的小儿子，单纯、善良，活在书本与幻想里。他爱慕四凤，愿意带她一起离开周公馆，甚至愿意把一半学费分给她。他不知道四凤爱的是哥哥周萍，也不知道这个家正在崩塌。雷雨之夜，他冲向被电倒的四凤，也倒在了花园里。', '["天真", "理想", "善良", "不谙世事"]', '学生装，眼睛明亮，讲话时总带着一点害羞的笑。', '[{"value": 95, "dimension": "善意"}, {"value": 90, "dimension": "理想"}, {"value": 30, "dimension": "成熟"}, {"value": 70, "dimension": "勇气"}]', '["看见四凤受苦", "相信父亲口中的体面"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5104);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5105, 5001, @demo_ws, @demo_id, '鲁侍萍', '["侍萍", "鲁妈", "梅侍萍"]', '周萍、鲁大海生母 · 四凤母亲', '50', '鲁家', '/seed/bb1f6a3c08a14e708f95b025c8460fce.jpg', '#a16207', '三十年前被赶出周公馆，带着孩子改嫁鲁贵，如今又回到周家。', '鲁侍萍是无锡周公馆梅妈的女儿，年轻时与周朴园相爱，生下周萍与鲁大海。她被赶出周家后投河未死，带着大海改嫁鲁贵，又生下四凤。三十年后再到周公馆，她认出周朴园、认出周萍，也发现四凤正与同母异父的周萍相爱。她想带四凤离开，却终究没能挡住雷雨之夜。', '["坚韧", "隐忍", "母爱", "宿命"]', '素色布衫，鬓角已有风霜，手里常攥着一块旧手帕。', '[{"value": 95, "dimension": "隐忍"}, {"value": 95, "dimension": "母爱"}, {"value": 72, "dimension": "清醒"}, {"value": 60, "dimension": "怨恨"}]', '["再进周公馆", "让四凤重走自己的老路"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5105);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5106, 5001, @demo_ws, @demo_id, '鲁贵', '["鲁管家", "贵"]', '周公馆管家 · 鲁家父亲', '50', '鲁家', '/seed/9591561b8a5f4626b65f6414cddbe866.jpg', '#475569', '精于算计的周家管家，知道太多秘密，也把女儿当成筹码。', '鲁贵在周公馆做了多年管家，惯于察言观色、顺手牵羊。他知道周萍与蘩漪的私情，也知道四凤与周萍的关系，却只想用这些秘密换钱和体面。他怕侍萍回来坏事，又不敢真正得罪周家。', '["市侩", "贪婪", "精明", "欺软怕硬"]', '灰布长衫，袖口油亮，笑的时候眼角总在打量人。', '[{"value": 85, "dimension": "精明"}, {"value": 82, "dimension": "贪婪"}, {"value": 35, "dimension": "胆量"}, {"value": 40, "dimension": "父爱"}]', '["丢了周公馆的差事", "被人翻出私吞的钱"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5106);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5107, 5001, @demo_ws, @demo_id, '鲁大海', '["大海", "海儿"]', '矿工代表 · 周朴园与鲁侍萍次子', '25', '鲁家', '/seed/75afe737f860414697ecd52d84f473c1.jpg', '#c2410c', '在矿场带头罢工的工人，不知自己的生父正是矿主周朴园。', '鲁大海是周朴园与鲁侍萍的次子，出生三天就被母亲带出周家。他跟着鲁贵长大，只知道自己姓鲁，把鲁贵当作父亲。他在周家矿场做苦工，带头组织罢工，与矿主周朴园当面谈判、痛骂其血腥发家史，却不知道站在对面的正是自己的生父。', '["刚烈", "反抗", "耿直", "粗粝"]', '粗布短打，肩膀宽厚，手上全是矿灰和旧伤。', '[{"value": 95, "dimension": "反抗"}, {"value": 90, "dimension": "骨气"}, {"value": 20, "dimension": "城府"}, {"value": 70, "dimension": "亲情"}]', '["向周家低头", "被工友当成工贼"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5107);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5108, 5001, @demo_ws, @demo_id, '鲁四凤', '["四凤", "凤儿"]', '周公馆女佣 · 鲁贵与鲁侍萍之女', '18', '鲁家', '/seed/74cbd952b49749cf9e6b84d093e83ac6.jpg', '#be185d', '在周公馆做事的少女，爱着周萍，却不知道两人流着同一个母亲的血。', '鲁四凤是鲁贵与鲁侍萍的女儿，在周公馆做女佣。她单纯、勤快，爱上周萍，并怀了他的孩子。她不知道周萍是母亲鲁侍萍与周朴园所生的长子，也不知道自己与周萍是同母异父的兄妹。雷雨之夜，她在知道真相后冲进雨里，碰到断落的电线而死。', '["纯真", "热烈", "无辜", "顺从"]', '蓝布褂子、两条辫子，笑起来眼睛弯弯的。', '[{"value": 95, "dimension": "纯真"}, {"value": 85, "dimension": "热烈"}, {"value": 65, "dimension": "顺从"}, {"value": 25, "dimension": "清醒"}]', '["离开周公馆", "听母亲讲三十年前的旧事"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5108);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5111, 5002, @demo_ws, @demo_id, '海绵宝宝', '["SpongeBob", "小海绵"]', '蟹堡王煎炸厨师 · 比奇堡居民', '20+', '蟹堡王', '/seed/ce0f0b59677241abbb03bb84fbee5004.jpg', '#facc15', '比奇堡最乐观的煎炸厨师，把每一天都当成新的冒险。', '海绵宝宝住在凤梨屋里，在蟹堡王做煎炸厨师，梦想成为最棒的蟹黄堡大师。他爱吹泡泡、抓水母、跟派大星胡闹，也总把章鱼哥惹得跳脚。虽然经常闯祸，但他的善良和认真总能把朋友拉回正轨。', '["乐观", "热情", "认真", "冒失"]', '黄色方形海绵，大眼睛，露出两颗门牙，总穿白衬衫和棕色短裤。', '[{"value": 100, "dimension": "乐观"}, {"value": 98, "dimension": "热情"}, {"value": 80, "dimension": "专注"}, {"value": 35, "dimension": "常识"}]', '["让蟹堡王倒闭", "朋友被欺负"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5111);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5112, 5002, @demo_ws, @demo_id, '派大星', '["Patrick", "派大星"]', '海绵宝宝最好的朋友 · 石头屋居民', '20+', '比奇堡', '/seed/fcc00436668f4ac58ae0f087f4ce758d.jpg', '#f472b6', '海绵宝宝最好的朋友，脑回路清奇，关键时刻却意外靠谱。', '派大星住在海绵宝宝隔壁的石头屋里，是海绵宝宝最铁的哥们。他看起来懒散、迟钝，常常把简单的事情搞砸，却总在朋友最需要的时候给出最真诚的陪伴。他喜欢躺在沙滩上发呆，也喜欢和海绵宝宝一起抓水母、吹泡泡。', '["憨直", "忠诚", "懒散", "脑洞大"]', '粉红色海星，绿色短裤，永远一副没睡醒的表情。', '[{"value": 98, "dimension": "忠诚"}, {"value": 95, "dimension": "脑洞"}, {"value": 35, "dimension": "行动力"}, {"value": 20, "dimension": "常识"}]', '["海绵宝宝不理他", "被逼着动脑子"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5112);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5113, 5002, @demo_ws, @demo_id, '章鱼哥', '["Squidward", "章鱼哥"]', '蟹堡王收银员 · 单簧管演奏者', '40+', '蟹堡王', '/seed/ae196246795c4239806e7527fed05d3d.jpg', '#2dd4bf', '梦想成为艺术家的收银员，最大的愿望是安静地吹单簧管。', '章鱼哥在蟹堡王做收银员，住在海绵宝宝和派大星中间。他自认是高雅艺术家，讨厌吵闹的邻居和枯燥的工作，却总被海绵宝宝的热情拖进各种麻烦。他嘴上刻薄，关键时刻却并不真的忍心丢下朋友。', '["愤世嫉俗", "敏感", "有艺术梦", "外冷内热"]', '青绿色章鱼，大鼻子，穿棕色短袖，常翻白眼。', '[{"value": 90, "dimension": "艺术感"}, {"value": 25, "dimension": "耐心"}, {"value": 88, "dimension": "毒舌"}, {"value": 60, "dimension": "善良"}]', '["海绵宝宝在耳边吹泡泡", "被蟹老板扣工资"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5113);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5114, 5002, @demo_ws, @demo_id, '蟹老板', '["Mr. Krabs", "蟹老板"]', '蟹堡王老板 · 珍珍的父亲', '50+', '蟹堡王', '/seed/7a3379ab39a247fca8bde71a389b0546.jpg', '#ef4444', '把一分钱掰成两半花的餐厅老板，蟹黄堡秘方的守护者。', '蟹老板是蟹堡王的老板，靠蟹黄堡秘方把一家小餐厅经营成比奇堡最受欢迎的地方。他爱钱如命，听到硬币声就会两眼放光，对员工工资斤斤计较；但他也重情义，尤其疼爱女儿珍珍，绝不允许痞老板抢走秘方。', '["吝啬", "精明", "重情", "守财"]', '红色螃蟹，大钳子，穿浅蓝衬衫和棕色裤子，脖子上挂着硬币。', '[{"value": 95, "dimension": "商业头脑"}, {"value": 100, "dimension": "吝啬"}, {"value": 80, "dimension": "父爱"}, {"value": 15, "dimension": "慷慨"}]', '["有人碰蟹黄堡秘方", "员工要求涨工资"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5114);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5115, 5002, @demo_ws, @demo_id, '珊迪', '["Sandy", "珊迪"]', '海底科学家 · 珊迪树屋', '30+', '比奇堡', '/seed/0321e7cf731f4bda964970bbc9b9eb62.jpg', '#b45309', '从陆地来到海底的松鼠科学家，靠氧气罩和发明在比奇堡生活。', '珊迪是来自德克萨斯州的松鼠科学家，住在比奇堡的玻璃树屋里。她靠氧气罩和一身发明在海底生活，擅长空手道、机械与各种实验。她好奇、勇敢、自律，是海绵宝宝最信赖的科学家朋友。', '["聪明", "勇敢", "好奇", "自律"]', '棕色松鼠，穿白色宇航服式潜水服，戴透明氧气头盔。', '[{"value": 98, "dimension": "智力"}, {"value": 90, "dimension": "勇气"}, {"value": 92, "dimension": "自律"}, {"value": 65, "dimension": "社交"}]', '["氧气罩出问题", "别人嘲笑她的德州口音"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5115);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5116, 5002, @demo_ws, @demo_id, '痞老板', '["Plankton", "痞老板"]', '海之霸老板 · 蟹老板宿敌', '50+', '海之霸', '/seed/ed876228030a46ebad08a1c04818b2a4.jpg', '#22c55e', '只有一只眼睛的浮游生物，毕生梦想是偷到蟹黄堡秘方。', '痞老板是海之霸餐厅的老板，体型微小却野心巨大。他毕生执念就是偷到蟹黄堡秘方，让海之霸超越蟹堡王。他屡败屡战，发明了各种奇怪的机器，也常常被自己的自负和凯伦的吐槽打回原形。', '["执着", "狡猾", "野心", "自恋"]', '绿色单眼浮游生物，两根触角，穿深色西装，常露出邪恶笑容。', '[{"value": 100, "dimension": "野心"}, {"value": 98, "dimension": "执着"}, {"value": 75, "dimension": "计划性"}, {"value": 8, "dimension": "成功率"}]', '["被蟹老板嘲笑", "承认自己离不开凯伦"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5116);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5117, 5002, @demo_ws, @demo_id, '凯伦', '["Karen", "凯伦"]', '痞老板的电脑妻子 · 海之霸系统', '系统年龄', '海之霸', '/seed/2555e335287443e0bdf5dd82554afc04.jpg', '#38bdf8', '海之霸的电脑主机，也是痞老板的妻子与军师。', '凯伦是海之霸的电脑主机，也是痞老板的妻子。她负责管理餐厅、分析计划、吐槽痞老板的失败，偶尔也会提出真正靠谱的建议。她嘴上冷淡，实际上一直在痞老板身边收拾烂摊子。', '["冷静", "毒舌", "理智", "忠诚"]', '蓝色显示器主机，屏幕上有简笔脸，连着键盘与摄像头。', '[{"value": 98, "dimension": "理智"}, {"value": 95, "dimension": "毒舌"}, {"value": 80, "dimension": "忠诚"}, {"value": 45, "dimension": "耐心"}]', '["被拔掉电源", "听痞老板重复同一个失败计划"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5117);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5118, 5002, @demo_ws, @demo_id, '小蜗', '["Gary", "小蜗"]', '海绵宝宝的宠物蜗牛', '宠物', '比奇堡', '/seed/e08d1bbf47214e20a04050231770798a.jpg', '#60a5fa', '海绵宝宝最忠实的宠物，最爱看喜欢的电视节目和吃狗粮。', '小蜗是海绵宝宝的宠物蜗牛，背上有粉紫色花纹的壳，平时慢吞吞地跟在海绵宝宝身后。它聪明、安静，会在关键时刻提醒海绵宝宝，也最爱看自己最喜欢的电视节目。', '["安静", "黏人", "贪吃", "忠诚"]', '蓝色蜗牛，粉紫色壳，大眼睛，总是慢悠悠地爬。', '[{"value": 98, "dimension": "忠诚"}, {"value": 80, "dimension": "智慧"}, {"value": 5, "dimension": "速度"}, {"value": 85, "dimension": "贪吃"}]', '["没有狗粮", "错过喜欢的电视节目"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5118);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5119, 5002, @demo_ws, @demo_id, '珍珍', '["Pearl", "珍珍"]', '蟹老板的女儿 · 比奇堡高中生', '16', '蟹堡王', '/seed/9376acd4373f47e09cdf6cdd2a425cfe.jpg', '#f472b6', '蟹老板的鲸鱼女儿，爱购物、爱潮流，也爱老爸。', '珍珍是蟹老板的鲸鱼女儿，比奇堡的高中生。她爱逛街、爱漂亮衣服、爱和朋友聚会，常常让吝啬的老爸为她的开销头疼。她有点任性，但心地善良，也很在乎蟹老板。', '["时髦", "任性", "善良", "爱美"]', '粉红色小鲸鱼，金色长发，穿 cheerleader 风格的衣服。', '[{"value": 95, "dimension": "时尚"}, {"value": 88, "dimension": "社交"}, {"value": 75, "dimension": "任性"}, {"value": 80, "dimension": "善良"}]', '["老爸不给零花钱", "被当成小孩子"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5119);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5120, 5002, @demo_ws, @demo_id, '泡芙老师', '["Mrs. Puff", "泡芙老师"]', '比奇堡驾校教练', '40+', '比奇堡', '/seed/4be79f79f3f74b32b2fb99d1603f1db7.jpg', '#f59e0b', '海绵宝宝屡考不过的驾校教练，一见到他就头疼。', '泡芙老师是比奇堡驾校的教练，负责教海绵宝宝开车。每次海绵宝宝上路，她都要经历一场灾难，甚至被送进监狱或医院。她努力保持专业与耐心，却总在“海绵宝宝又来了”时崩溃。', '["耐心", "紧张", "严厉", "负责"]', '圆滚滚的河豚，橙黄色皮肤，穿蓝色驾校制服，常带着疲惫的笑。', '[{"value": 40, "dimension": "耐心"}, {"value": 90, "dimension": "责任感"}, {"value": 20, "dimension": "心理承受力"}, {"value": 95, "dimension": "驾驶技术"}]', '["海绵宝宝坐进驾驶座", "又一次路考失败"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5120);


INSERT INTO `oc_character` (`id`, `world_id`, `workspace_id`, `user_id`, `name`, `aliases_json`, `identity`, `age`, `faction`, `avatar_url`, `theme_color`, `intro`, `long_bio`, `personality_tags`, `appearance`, `attributes_json`, `taboos_json`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5121, 5002, @demo_ws, @demo_id, '虾霸', '["Larry", "虾霸"]', '比奇堡救生员 · 健身教练', '30+', '比奇堡', '/seed/dc7d6b1d64664e448fa81bc35f5a1225.jpg', '#fb7185', '比奇堡最强壮的龙虾，海滩上的救生员与健身偶像。', '虾霸是比奇堡海滩的救生员和健身教练，以一身肌肉和自信的笑容闻名。他热心、爱表现，喜欢在海滩上展示力量，也乐于帮助别人锻炼。海绵宝宝很崇拜他，常把他的生活方式当成目标。', '["自信", "强壮", "热心", "爱秀"]', '红色龙虾，肌肉发达，常戴墨镜和救生员哨子。', '[{"value": 100, "dimension": "力量"}, {"value": 98, "dimension": "自信"}, {"value": 85, "dimension": "热心"}, {"value": 20, "dimension": "谦虚"}]', '["被人说不够强壮", "海滩上有人溺水"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_character WHERE id = 5121);


-- Relations

INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5201, 5001, @demo_ws, @demo_id, 5101, 5105, '旧情', '三十年前的旧情人', '#be123c', 'dashed', '周朴园年轻时与女佣侍萍相爱，生下周萍与鲁大海；侍萍被赶出周家。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5201);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5202, 5001, @demo_ws, @demo_id, 5101, 5102, '夫妻', '夫妻 / 控制', '#7c3aed', 'solid', '周朴园把蘩漪当作体面的周太太，却用冷漠与规矩把她困在周公馆。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5202);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5203, 5001, @demo_ws, @demo_id, 5101, 5103, '父子', '父子', '#2563eb', 'solid', '周朴园对长子寄予厚望，周萍却在恐惧与愧疚中复制了父亲的错误。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5203);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5204, 5001, @demo_ws, @demo_id, 5101, 5104, '父子', '父子', '#0d9488', 'solid', '周朴园不理解周冲的天真，周冲也害怕父亲的权威。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5204);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5205, 5001, @demo_ws, @demo_id, 5101, 5107, '父子', '生父 / 矿主与罢工者', '#ea580c', 'dashed', '鲁大海是周朴园与侍萍的次子，却以矿工代表身份与生父对峙；两人都不知真相。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5205);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5206, 5001, @demo_ws, @demo_id, 5101, 5106, '主仆', '雇主与管家', '#64748b', 'dotted', '鲁贵是周家管家，靠揣摩老爷心思在周公馆立足。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5206);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5207, 5001, @demo_ws, @demo_id, 5102, 5103, '爱情', '继母与情人', '#db2777', 'solid', '蘩漪把周萍当作逃离周公馆的唯一出口；周萍却想抽身。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5207);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5208, 5001, @demo_ws, @demo_id, 5102, 5104, '母子', '母子', '#0d9488', 'solid', '蘩漪爱周冲，却无法阻止他一步步走进周家的悲剧。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5208);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5209, 5001, @demo_ws, @demo_id, 5103, 5108, '爱情', '同母异父的恋人', '#db2777', 'solid', '周萍爱上女佣四凤，却不知她是自己同母异父的妹妹；这段乱伦之爱把所有人推向雷雨之夜。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5209);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5210, 5001, @demo_ws, @demo_id, 5104, 5108, '暗恋', '少年心事', '#f59e0b', 'dashed', '周冲单纯地爱慕四凤，愿意带她离开周公馆，却不知道四凤爱的是周萍。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5210);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5211, 5001, @demo_ws, @demo_id, 5105, 5103, '母子', '生母与长子', '#2563eb', 'dashed', '侍萍认出周萍是自己的儿子，却只能在周家以“鲁妈”的身份看着他。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5211);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5212, 5001, @demo_ws, @demo_id, 5105, 5107, '母子', '母子', '#ea580c', 'solid', '侍萍带着大海改嫁鲁贵；大海一直把鲁贵当作父亲。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5212);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5213, 5001, @demo_ws, @demo_id, 5105, 5108, '母女', '母女', '#db2777', 'solid', '侍萍最担心四凤重走自己的老路，拼命想带她离开周公馆。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5213);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5214, 5001, @demo_ws, @demo_id, 5105, 5106, '夫妻', '夫妻', '#64748b', 'solid', '侍萍嫁给鲁贵，换来一个家，也换来半生委屈。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5214);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5215, 5001, @demo_ws, @demo_id, 5106, 5108, '父女', '父女', '#db2777', 'solid', '鲁贵是四凤的父亲，却更习惯把女儿当作攀附周家的筹码。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5215);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5216, 5001, @demo_ws, @demo_id, 5106, 5107, '养父子', '养父子 / 继父子', '#ea580c', 'dashed', '鲁贵把鲁大海养大；大海并不知道自己的生父是周朴园。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5216);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5217, 5001, @demo_ws, @demo_id, 5107, 5103, '兄弟', '同父异母的兄弟', '#2563eb', 'dashed', '两人在矿场与周公馆的对立中相遇，却不知彼此是兄弟。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5217);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5218, 5001, @demo_ws, @demo_id, 5107, 5108, '兄妹', '同母异父的兄妹', '#db2777', 'solid', '大海疼惜四凤，却无法阻止她走进周公馆。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5218);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5219, 5001, @demo_ws, @demo_id, 5104, 5103, '兄弟', '同父异母的兄弟', '#2563eb', 'solid', '周冲敬爱大哥周萍，却不知道周萍正与四凤相爱。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5219);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5221, 5002, @demo_ws, @demo_id, 5111, 5112, '挚友', '最好的朋友', '#f472b6', 'solid', '海绵宝宝和派大星是比奇堡最出名的好朋友，一起抓水母、吹泡泡、闯祸。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5221);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5222, 5002, @demo_ws, @demo_id, 5111, 5113, '邻居', '邻居 / 同事', '#14b8a6', 'solid', '住在隔壁，在蟹堡王一起工作；章鱼哥嫌他吵，却总被卷进他的冒险。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5222);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5223, 5002, @demo_ws, @demo_id, 5111, 5114, '雇佣', '员工与老板', '#ef4444', 'solid', '海绵宝宝是蟹堡王煎炸厨师，蟹老板最依赖也最常压榨的员工。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5223);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5224, 5002, @demo_ws, @demo_id, 5111, 5115, '友情', '跨物种好友', '#a16207', 'solid', '珊迪是海绵宝宝在海底最信赖的科学家朋友。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5224);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5225, 5002, @demo_ws, @demo_id, 5111, 5118, '宠物', '主人与宠物', '#60a5fa', 'solid', '小蜗是海绵宝宝最忠实的宠物蜗牛。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5225);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5226, 5002, @demo_ws, @demo_id, 5111, 5120, '师生', '驾校学生与教练', '#f59e0b', 'solid', '海绵宝宝屡考不过，泡芙老师屡次崩溃。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5226);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5227, 5002, @demo_ws, @demo_id, 5111, 5119, '朋友', '朋友 / 同事', '#f9a8d4', 'solid', '蟹老板的女儿，海绵宝宝的朋友。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5227);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5228, 5002, @demo_ws, @demo_id, 5111, 5121, '偶像', '健身偶像', '#fb7185', 'dashed', '海绵宝宝崇拜的比奇堡救生员。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5228);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5229, 5002, @demo_ws, @demo_id, 5112, 5115, '朋友', '朋友', '#a16207', 'solid', '派大星和珊迪也是好朋友，常一起闹出笑话。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5229);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5230, 5002, @demo_ws, @demo_id, 5113, 5114, '雇佣', '收银员与老板', '#ef4444', 'solid', '章鱼哥在蟹堡王做收银员，对蟹老板的吝啬与海绵宝宝的吵闹同样不满。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5230);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5231, 5002, @demo_ws, @demo_id, 5113, 5112, '邻居', '邻居', '#f472b6', 'dotted', '派大星常来串门，章鱼哥只想安静吹单簧管。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5231);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5232, 5002, @demo_ws, @demo_id, 5114, 5119, '父女', '父女', '#f472b6', 'solid', '蟹老板最舍得花钱的地方就是女儿珍珍。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5232);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5233, 5002, @demo_ws, @demo_id, 5114, 5116, '宿敌', '宿敌 / 竞争对手', '#22c55e', 'dashed', '蟹堡王与海之霸的老板，围绕蟹黄堡秘方斗了几十年。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5233);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5234, 5002, @demo_ws, @demo_id, 5116, 5117, '搭档', '搭档 / 夫妻', '#38bdf8', 'solid', '凯伦是痞老板的电脑妻子，也是他偷秘方计划里最清醒的搭档。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5234);


INSERT INTO `oc_relation` (`id`, `world_id`, `workspace_id`, `user_id`, `source_id`, `target_id`, `type`, `label`, `color`, `line_style`, `note`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5235, 5002, @demo_ws, @demo_id, 5116, 5111, '敌对', '秘方争夺', '#22c55e', 'dashed', '痞老板屡次利用海绵宝宝接近蟹黄堡秘方。', 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation WHERE id = 5235);


-- Relationship layouts

INSERT INTO `oc_relation_layout` (`id`, `world_id`, `view_type`, `scope`, `user_id`, `layout_json`, `pinned_json`, `updated_by`, `version`, `create_time`, `update_time`)
SELECT 5301, 5001, '2D', 'TEAM', 0, '{"5101":{"x":-316.19,"y":-24.29,"z":0.0},"5102":{"x":-175.24,"y":533.81,"z":0.0},"5103":{"x":354.04,"y":285.86,"z":0.0},"5104":{"x":-88.34,"y":348.64,"z":0.0},"5105":{"x":305.75,"y":166.02,"z":0.0},"5106":{"x":705.13,"y":74.49,"z":0.0},"5107":{"x":551.61,"y":636.31,"z":0.0},"5108":{"x":846.68,"y":461.74,"z":0.0}}', '[]', @demo_id, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation_layout WHERE id = 5301);


INSERT INTO `oc_relation_layout` (`id`, `world_id`, `view_type`, `scope`, `user_id`, `layout_json`, `pinned_json`, `updated_by`, `version`, `create_time`, `update_time`)
SELECT 5302, 5002, '2D', 'TEAM', 0, '{"5111":{"x":370.0,"y":220.0,"z":0.0},"5112":{"x":620.0,"y":160.0,"z":0.0},"5113":{"x":80.0,"y":160.0,"z":0.0},"5114":{"x":600.0,"y":390.0,"z":0.0},"5115":{"x":80.0,"y":360.0,"z":0.0},"5116":{"x":60.0,"y":500.0,"z":0.0},"5117":{"x":270.0,"y":500.0,"z":0.0},"5118":{"x":340.0,"y":440.0,"z":0.0},"5119":{"x":700.0,"y":270.0,"z":0.0},"5120":{"x":330.0,"y":40.0,"z":0.0},"5121":{"x":560.0,"y":40.0,"z":0.0}}', '[]', @demo_id, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation_layout WHERE id = 5302);


INSERT INTO `oc_relation_layout` (`id`, `world_id`, `view_type`, `scope`, `user_id`, `layout_json`, `pinned_json`, `updated_by`, `version`, `create_time`, `update_time`)
SELECT 5303, 5002, '3D', 'TEAM', 0, '{"5111":{"x":3.21,"y":-2.8202,"z":7.0995},"5112":{"x":3.6035,"y":-0.4241,"z":-8.5339},"5113":{"x":-0.6208,"y":-4.5,"z":-0.8987},"5114":{"x":0.0,"y":3.5,"z":-1.0},"5115":{"x":10.6192,"y":-1.2444,"z":1.78},"5116":{"x":-7.2899,"y":0.2864,"z":6.4324},"5117":{"x":-4.4752,"y":-4.5,"z":-1.2764},"5118":{"x":-2.7745,"y":-1.9176,"z":2.4275},"5119":{"x":4.8,"y":-2.2,"z":-1.5},"5120":{"x":6.5522,"y":3.8905,"z":3.6962},"5121":{"x":-5.0,"y":3.5,"z":1.2}}', '[5120,5115,5112,5111,5117,5113,5116,5118]', @demo_id, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_relation_layout WHERE id = 5303);


-- Codex entries

INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5401, 5001, @demo_ws, @demo_id, '地点', '周公馆', '一座被旧规矩和旧秘密封住的公馆，雷雨之夜所有关系在此爆发。', NULL, '周公馆是周朴园的宅邸，也是《雷雨》几乎全部冲突的发生地。客厅里的旧家具、侍萍的照片、紧闭的窗户与反复出现的药碗，都是周朴园维持体面与控制的道具。雷雨之夜，周萍、四凤、周冲与蘩漪的命运在这里同时走向终点。', '["周家", "公馆", "雷雨夜"]', 1, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_codex_entry WHERE id = 5401);


INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5402, 5001, @demo_ws, @demo_id, '地点', '鲁家', '鲁贵、侍萍与四凤的住处，也是四凤与周萍关系的起点。', NULL, '鲁家住在周公馆之外，是侍萍改嫁鲁贵后撑起的家。鲁贵想靠周公馆的差事往上爬，四凤在周家做女佣，大海在矿场做工；这个家既是侍萍的避风港，也是她最想带四凤逃离的地方。', '["鲁家", "底层", "旧居"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_codex_entry WHERE id = 5402);


INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5403, 5001, @demo_ws, @demo_id, '物品', '旧相片', '周朴园保留的三十年前旧物，也是侍萍身份被认出的线索。', NULL, '周朴园一直保留着侍萍年轻时的相片与旧家具，嘴上说怀念，实际上是在怀念自己记忆里那个“规矩”的梅侍萍。当真正的鲁侍萍站在他面前，他首先想到的是用钱封口、保住体面。', '["旧物", "记忆", "身份"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_codex_entry WHERE id = 5403);


INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5404, 5001, @demo_ws, @demo_id, '术语', '矿场罢工', '鲁大海代表矿工与周朴园谈判，父子在不知情中正面对立。', NULL, '周朴园的矿场发生罢工，鲁大海作为工人代表闯进周公馆谈判。他痛骂周朴园靠血腥发家，周朴园则用警察与收买瓦解罢工；两人都不知道彼此是父子。', '["罢工", "阶级", "父子"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_codex_entry WHERE id = 5404);


INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5411, 5002, @demo_ws, @demo_id, '地点', '蟹堡王', '比奇堡最受欢迎的餐厅，海绵宝宝与章鱼哥工作的地方，蟹黄堡秘方是故事的核心。', NULL, '蟹堡王是蟹老板经营的快餐店，招牌是蟹黄堡。海绵宝宝在这里做煎炸厨师，章鱼哥做收银员。餐厅不仅是比奇堡的日常舞台，也是痞老板一生想攻破的目标。', '["餐厅", "蟹老板", "蟹黄堡"]', 1, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_codex_entry WHERE id = 5411);


INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5412, 5002, @demo_ws, @demo_id, '地点', '海之霸', '蟹老板宿敌痞老板的餐厅，就在蟹堡王对面，生意冷清却从不放弃偷秘方。', NULL, '海之霸是痞老板开的餐厅，主打“海霸堡”，却几乎没有客人。痞老板和凯伦在这里策划了一次又一次偷蟹黄堡秘方的计划，也一次次以失败告终。', '["餐厅", "痞老板", "对手"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_codex_entry WHERE id = 5412);


INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5413, 5002, @demo_ws, @demo_id, '物品', '蟹黄堡秘方', '蟹堡王的立店之本，也是痞老板一生执念。', NULL, '蟹黄堡秘方被蟹老板锁在保险柜里，是蟹堡王无法被复制的核心。痞老板想尽办法潜入蟹堡王、伪装、发明机器，却始终拿不到完整配方。', '["秘方", "核心", "争夺"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_codex_entry WHERE id = 5413);


INSERT INTO `oc_codex_entry` (`id`, `world_id`, `workspace_id`, `user_id`, `category`, `title`, `summary`, `cover_url`, `content`, `tags`, `pinned`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5414, 5002, @demo_ws, @demo_id, '组织', '比奇堡', '海底小镇，海绵宝宝、派大星、珊迪与邻居们的日常舞台。', NULL, '比奇堡是故事发生的小镇，住着海绵、海星、章鱼、螃蟹、松鼠、浮游生物等各种各样的居民。海滩、驾校、树屋、石头屋与凤梨屋共同构成了这里的日常。', '["海底", "小镇", "日常"]', 0, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_codex_entry WHERE id = 5414);


-- Timeline events

INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5501, 5001, @demo_ws, @demo_id, 0, '三十年前 · 无锡', 'CHARACTER', 2, NULL, 0, '侍萍被赶出周公馆', '周朴园为娶门当户对的小姐，在年三十夜把侍萍和刚出生三天的大海赶出周家。周萍留在周家，侍萍投河被救后带着大海改嫁鲁贵。', '[5101, 5105, 5103, 5107]', '["三十年前", "旧债", "无锡"]', NULL, NULL, NULL, NULL, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_timeline_event WHERE id = 5501);


INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5502, 5001, @demo_ws, @demo_id, 1, '民国某年 · 雷雨夜', 'DISASTER', 2, NULL, 1, '雷雨之夜', '四凤得知自己与周萍是同母异父的兄妹，冲进雨中触电；周冲为救她也触电身亡；周萍开枪自尽；蘩漪彻底崩溃。三十年前的旧债在一个雷雨夜全部清算。', '[5101, 5102, 5103, 5104, 5105, 5106, 5107, 5108]', '["雷雨夜", "高潮", "悲剧"]', NULL, NULL, NULL, NULL, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5001 AND name = '雷雨' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_timeline_event WHERE id = 5502);


INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5511, 5002, @demo_ws, @demo_id, 1, '比奇堡的普通一天', 'DAILY', 1, NULL, 0, '蟹堡王的一天', '海绵宝宝早早起床喂小蜗、准备上班，在蟹堡王煎出完美的蟹黄堡；章鱼哥只想安静下班；蟹老板数着硬币；派大星在石头屋里等海绵宝宝一起去抓水母。', '[5111, 5113, 5114, 5112, 5118]', '["日常", "蟹堡王", "比奇堡"]', NULL, NULL, NULL, NULL, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_timeline_event WHERE id = 5511);


INSERT INTO `oc_timeline_event` (`id`, `world_id`, `workspace_id`, `user_id`, `calendar_year`, `display_date`, `event_type`, `importance`, `era_id`, `sort_order`, `title`, `description`, `character_ids`, `tags`, `image_url`, `location_marker_id`, `codex_id`, `related_event_ids`, `version`, `deleted`, `create_time`, `update_time`)
SELECT 5512, 5002, @demo_ws, @demo_id, 1, '又一次失败的偷秘方计划', 'MYSTERY', 2, NULL, 1, '秘方争夺战', '痞老板和凯伦又制定了一个偷蟹黄堡秘方的新计划：伪装、潜入、机器失控。海绵宝宝在不知情中打乱了计划，蟹老板再次保住秘方，海之霸照旧没有客人。', '[5116, 5117, 5114, 5111]', '["秘方", "冲突", "海之霸"]', NULL, NULL, NULL, NULL, 0, 0, NOW(), NOW()
WHERE @demo_id IS NOT NULL AND @demo_ws IS NOT NULL
  AND EXISTS (SELECT 1 FROM oc_world WHERE id = 5002 AND name = '海绵宝宝' AND user_id = @demo_id)
  AND NOT EXISTS (SELECT 1 FROM oc_timeline_event WHERE id = 5512);
