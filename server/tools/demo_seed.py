import json
import math
import os
import sys
import urllib.error
import urllib.parse
import urllib.request
import uuid
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont

BASE = 'http://localhost:8080'
ROOT = Path(r'D:\企业级项目开发\TongRen\server\tools\demo-seed')
ROOT.mkdir(parents=True, exist_ok=True)

sys.stdout.reconfigure(encoding='utf-8')

# ---------------------------------------------------------------- fonts
FONT_REGULAR = r'C:\Windows\Fonts\msyh.ttc'
FONT_BOLD = r'C:\Windows\Fonts\msyhbd.ttc'


def font(size, bold=False):
    path = FONT_BOLD if bold else FONT_REGULAR
    if os.path.exists(path):
        try:
            return ImageFont.truetype(path, size)
        except Exception:
            pass
    return ImageFont.load_default()


def gradient(w, h, top, bottom):
    image = Image.new('RGB', (w, h))
    px = image.load()
    for y in range(h):
        t = y / max(h - 1, 1)
        color = tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3))
        for x in range(w):
            px[x, y] = color
    return image


def center_text(draw, cy, text, f, fill):
    box = draw.textbbox((0, 0), text, font=f)
    draw.text(((W - (box[2] - box[0])) / 2, cy), text, font=f, fill=fill)


# ---------------------------------------------------------------- cover
W, H = 1600, 900
cover = gradient(W, H, (6, 11, 26), (10, 53, 64)).convert('RGBA')
overlay = Image.new('RGBA', (W, H), (0, 0, 0, 0))
od = ImageDraw.Draw(overlay)

# moon and glow
od.ellipse((1120, 90, 1360, 330), fill=(235, 244, 255, 235))
glow = Image.new('RGBA', (W, H), (0, 0, 0, 0))
gd = ImageDraw.Draw(glow)
gd.ellipse((1040, 10, 1440, 410), fill=(180, 225, 255, 55))
glow = glow.filter(ImageFilter.GaussianBlur(55))
cover = Image.alpha_composite(cover, glow)
cover = Image.alpha_composite(cover, overlay)

d = ImageDraw.Draw(cover)
# distant skyline
sky = [
    (0, 640), (70, 640), (70, 600), (120, 600), (120, 630), (190, 630),
    (190, 570), (235, 570), (235, 640), (330, 640), (330, 600), (380, 600),
    (380, 560), (420, 560), (420, 640), (520, 640), (520, 610), (570, 610),
    (570, 580), (610, 580), (610, 640), (720, 640), (720, 600), (780, 600),
    (780, 630), (880, 630), (880, 590), (940, 590), (940, 640), (1600, 640),
]
d.polygon(sky, fill=(7, 15, 25, 255))
# cranes
for x, h in [(260, 150), (980, 130), (1090, 190)]:
    d.line((x, 640, x, 640 - h), fill=(18, 31, 40, 255), width=5)
    d.line((x - 55, 640 - h + 20, x + 80, 640 - h + 5), fill=(18, 31, 40, 255), width=4)
    d.line((x, 640 - h + 5, x + 55, 640 - h + 55), fill=(18, 31, 40, 255), width=2)
# sea
sea = Image.new('RGBA', (W, H - 640), (0, 0, 0, 0))
sd = ImageDraw.Draw(sea)
for i in range(H - 640):
    t = i / max(H - 640, 1)
    sd.line((0, i, W, i), fill=(7, 27, 34, 255), width=1)
cover.paste(Image.alpha_composite(Image.new('RGBA', (W, H - 640), (0, 0, 0, 0)), sea), (0, 640))

# fog bands
fog = Image.new('RGBA', (W, H), (0, 0, 0, 0))
fd = ImageDraw.Draw(fog)
for box, alpha in [((-100, 470, 1300, 560), 45), ((300, 560, 1800, 650), 55), ((-200, 680, 1100, 780), 38)]:
    fd.ellipse(box, fill=(205, 235, 240, alpha))
fog = fog.filter(ImageFilter.GaussianBlur(38))
cover = Image.alpha_composite(cover, fog)

d = ImageDraw.Draw(cover)
# subtle frame only; title/text are rendered by the app hero, not baked into the cover
d.rectangle((42, 42, W - 42, H - 42), outline=(230, 220, 190, 70), width=2)
cover.convert('RGB').save(ROOT / 'cover.png', quality=95)

# ---------------------------------------------------------------- avatars
CHARACTERS = [
    {
        'name': '林见月',
        'color': (124, 58, 237),
        'identity': '潮汐议会调查员',
        'aliases': ['见月', '雾港的耳朵'],
        'age': '27',
        'faction': '潮汐议会',
        'themeColor': '#7c3aed',
        'intro': '雾港调查员，擅长从潮汐留下的痕迹里找回失踪者。她相信每一场雾都藏着一个人没说出口的名字。',
        'longBio': '林见月出生在雾港外港的修船巷，母亲是潮汐议会最早的记录员。十七岁那年，她的姐姐林见星在一次雾潮中失踪，只留下一枚停在 03:17 的怀表。\n\n她加入潮汐议会，从最底层的档案抄写员做到调查员。她熟悉雾港每一条暗巷、每一张潮汐表，也熟悉如何在议会面前装傻。她怕黑，却总在夜里出门；她不信任何人，却总在替别人收尸。',
        'personalityTags': ['冷静', '敏锐', '嘴硬心软', '失眠'],
        'appearance': '黑发束起，常年穿一件洗得发白的风衣，左耳有一枚潮汐银环。右手指节有旧伤，握笔时会轻轻发抖。',
        'attributes': [
            {'dimension': '洞察', 'value': 92},
            {'dimension': '共情', 'value': 74},
            {'dimension': '战斗', 'value': 61},
            {'dimension': '潮汐亲和', 'value': 88},
        ],
        'taboos': ['姐姐的失踪', '深海钟声'],
    },
    {
        'name': '沈雾',
        'color': (8, 145, 178),
        'identity': '旧灯塔守夜人',
        'aliases': ['老沈', '守灯人'],
        'age': '58',
        'faction': '守灯人',
        'themeColor': '#0891b2',
        'intro': '旧灯塔最后一任守夜人。他记得每一次灯灭的夜晚，也记得每一个被雾带走的人。',
        'longBio': '沈雾在旧灯塔守了三十一年。没有人知道他为什么不肯搬进城里，也没有人知道他每天黄昏对着海面说的那句话是什么。\n\n他曾是潮汐议会的水文测量员，因“灯塔熄灭之夜”被除名。他收留过林见月，教她读雾、辨潮、在黑暗里不闭眼。他的左眼在那一夜之后再也看不见东西，但他坚持说，自己能看见雾里的船。',
        'personalityTags': ['温和', '神秘', '守旧', '记性极好'],
        'appearance': '银灰短发，旧海军大衣，左手戴一只停摆的机械表。左眼蒙着薄纱，右眼却亮得吓人。',
        'attributes': [
            {'dimension': '洞察', 'value': 86},
            {'dimension': '共情', 'value': 82},
            {'dimension': '战斗', 'value': 48},
            {'dimension': '潮汐亲和', 'value': 96},
        ],
        'taboos': ['灯塔熄灭之夜', '那艘没有名字的船'],
    },
    {
        'name': '阿烬',
        'color': (234, 88, 12),
        'identity': '灰帆会走私船长',
        'aliases': ['烬哥', '灰帆的野狗'],
        'age': '31',
        'faction': '灰帆会',
        'themeColor': '#ea580c',
        'intro': '灰帆会最年轻的船长，嘴上没有一句真话，却从没弄丢过一个答应带回来的人。',
        'longBio': '阿烬在灰帆礁长大，十二岁第一次跟船，十九岁抢了第一艘属于自己的船。他不信议会、不信法律、不信明天，只信潮汐和欠条。\n\n三年前，他替白鸦运过一只不能打开的箱子；两年前，他把苏弥从钟楼的火里拖出来；一年前，他开始替林见月跑一条不该跑的航线。他知道自己迟早会死在这片海上，但坚持要先把欠的债还清。',
        'personalityTags': ['桀骜', '重诺', '爱赌', '怕水母'],
        'appearance': '乱发被海盐粘成一缕一缕，右眉有一道旧疤，耳后纹着灰帆。总穿一件不合身的船长外套，口袋里塞满欠条和糖。',
        'attributes': [
            {'dimension': '洞察', 'value': 68},
            {'dimension': '共情', 'value': 57},
            {'dimension': '战斗', 'value': 89},
            {'dimension': '潮汐亲和', 'value': 72},
        ],
        'taboos': ['那口不能打开的箱子', '水母'],
    },
    {
        'name': '苏弥',
        'color': (37, 99, 235),
        'identity': '钟楼机械师',
        'aliases': ['小苏', '钟表匠'],
        'age': '24',
        'faction': '潮汐议会',
        'themeColor': '#2563eb',
        'intro': '钟楼最年轻的机械师。她能让停摆的钟重新走动，却修不好自己越来越短的睡眠。',
        'longBio': '苏弥是潮汐议会技术院的天才，十六岁拆了议会大厅的主钟，十九岁把它重新装回去，还顺手改快了七分钟。她相信世界是一台可以拆开的机器，只要找到那颗错位的齿轮。\n\n“钟楼停摆”之后，她开始听见不属于任何钟表的滴答声。她偷偷记录每一次异常，发现所有声音都指向同一天：星历 302 年，雾月 3 日。',
        'personalityTags': ['理性', '洁癖', '好奇', '毒舌'],
        'appearance': '深蓝短发，白色工装衬衫，袖口永远卷到手肘。手指细长，指腹有机油和细小的烫伤。',
        'attributes': [
            {'dimension': '洞察', 'value': 84},
            {'dimension': '共情', 'value': 45},
            {'dimension': '战斗', 'value': 52},
            {'dimension': '潮汐亲和', 'value': 66},
        ],
        'taboos': ['钟楼停摆', '03:17'],
    },
    {
        'name': '白鸦',
        'color': (17, 24, 39),
        'identity': '面具情报商',
        'aliases': ['鸦先生', '白面具'],
        'age': '未知',
        'faction': '无',
        'themeColor': '#111827',
        'intro': '雾港最贵的情报商，永远戴着一张白面具。没人知道他的脸，也没人知道他到底站在哪一边。',
        'longBio': '白鸦的情报从不出错，价格也从不便宜。他从不亲自取货，从不在同一个地方出现两次，从不摘下那张白面具。\n\n有人说他是潮汐议会失踪的档案官，有人说他是雾民最后的祭司，也有人说他根本不存在，只是雾港人为了解释坏运气编出来的名字。只有阿烬知道，白鸦的左手少了一根小指。',
        'personalityTags': ['狡黠', '优雅', '不可信', '收藏秘密'],
        'appearance': '黑色长外套，白色鸟嘴面具，手杖顶端是一只银制乌鸦。说话很轻，像在耳边，又像在很远的地方。',
        'attributes': [
            {'dimension': '洞察', 'value': 98},
            {'dimension': '共情', 'value': 38},
            {'dimension': '战斗', 'value': 70},
            {'dimension': '潮汐亲和', 'value': 91},
        ],
        'taboos': ['面具', '左手'],
    },
]

for index, character in enumerate(CHARACTERS, start=1):
    avatar = gradient(512, 512, character['color'], (8, 14, 28)).convert('RGBA')
    ad = ImageDraw.Draw(avatar)
    for r in range(240, 40, -18):
        ad.ellipse((256 - r, 256 - r, 256 + r, 256 + r), outline=(255, 255, 255, 10), width=2)
    ad.ellipse((70, 70, 442, 442), outline=(255, 255, 255, 55), width=3)
    initial = character['name'][0]
    f = font(220, True)
    box = ad.textbbox((0, 0), initial, font=f)
    ad.text(((512 - (box[2] - box[0])) / 2, 108), initial, font=f, fill=(255, 255, 255, 245))
    role_f = font(22)
    role = character['identity']
    box = ad.textbbox((0, 0), role, font=role_f)
    ad.text(((512 - (box[2] - box[0])) / 2, 410), role, font=role_f, fill=(255, 255, 255, 205))
    avatar.convert('RGB').save(ROOT / f'avatar_{index}.png', quality=95)

# ---------------------------------------------------------------- map
W2, H2 = 1400, 900
map_img = gradient(W2, H2, (5, 18, 27), (9, 48, 58)).convert('RGBA')
md = ImageDraw.Draw(map_img)
# grid
for x in range(0, W2, 100):
    md.line((x, 0, x, H2), fill=(180, 220, 220, 18), width=1)
for y in range(0, H2, 100):
    md.line((0, y, W2, y), fill=(180, 220, 220, 18), width=1)
# land
land = [
    (0, 900), (0, 640), (150, 600), (240, 620), (330, 570), (430, 600),
    (520, 535), (640, 565), (720, 520), (830, 550), (930, 510), (1040, 555),
    (1160, 540), (1260, 590), (1400, 615), (1400, 900),
]
md.polygon(land, fill=(28, 48, 43, 255))
md.line([(0, 640), (150, 600), (240, 620), (330, 570), (430, 600), (520, 535),
         (640, 565), (720, 520), (830, 550), (930, 510), (1040, 555), (1160, 540),
         (1260, 590), (1400, 615)], fill=(121, 166, 143, 230), width=3)
# inner land texture
for i in range(22):
    x = 60 + (i * 61) % 1280
    y = 640 + (i * 47) % 220
    md.arc((x - 50, y - 15, x + 50, y + 15), 0, 180, fill=(80, 120, 99, 90), width=1)
# islands
for box in [(980, 205, 1130, 315), (178, 670, 300, 750), (690, 405, 810, 485)]:
    md.ellipse(box, fill=(25, 44, 40, 255), outline=(125, 170, 145, 230), width=3)
# route lines
points = [(0.42, 0.68), (0.33, 0.60), (0.55, 0.55), (0.76, 0.30), (0.18, 0.78), (0.55, 0.40)]
for i in range(len(points) - 1):
    x1, y1 = points[i][0] * W2, points[i][1] * H2
    x2, y2 = points[i + 1][0] * W2, points[i + 1][1] * H2
    for j in range(0, 100, 14):
        t1, t2 = j / 100, min((j + 8) / 100, 1)
        md.line((x1 + (x2 - x1) * t1, y1 + (y2 - y1) * t1,
                 x1 + (x2 - x1) * t2, y1 + (y2 - y1) * t2),
                fill=(214, 184, 126, 100), width=2)
# labels with dots
labels = [
    ('雾港', 0.42, 0.68, (230, 240, 235)),
    ('潮汐议会', 0.33, 0.60, (186, 216, 235)),
    ('钟楼广场', 0.55, 0.55, (240, 206, 219)),
    ('旧灯塔', 0.76, 0.30, (177, 229, 240)),
    ('灰帆礁', 0.18, 0.78, (245, 189, 139)),
    ('外海', 0.80, 0.72, (120, 170, 180)),
]
for text, nx, ny, color in labels:
    cx, cy = nx * W2, ny * H2
    f = font(26, True)
    box = md.textbbox((0, 0), text, font=f)
    tw, th = box[2] - box[0], box[3] - box[1]
    bx, by = cx + 14, cy - th / 2 - 7
    md.rounded_rectangle((bx - 7, by - 5, bx + tw + 7, by + th + 6), radius=6,
                         fill=(5, 16, 22, 170), outline=(220, 230, 225, 40))
    md.text((bx, by), text, font=f, fill=color)
# title
md.text((46, 36), '雾港群岛', font=font(54, True), fill=(243, 238, 224))
md.text((50, 104), '星历 302 年 · 潮汐议会测绘', font=font(22), fill=(158, 200, 205))
md.line((50, 142, 520, 142), fill=(212, 180, 121, 180), width=2)
# compass
cx, cy = 1240, 120
md.ellipse((cx - 58, cy - 58, cx + 58, cy + 58), outline=(205, 225, 220, 110), width=2)
md.line((cx, cy - 44, cx, cy + 44), fill=(230, 235, 225, 180), width=2)
md.line((cx - 44, cy, cx + 44, cy), fill=(230, 235, 225, 100), width=1)
md.polygon([(cx, cy - 50), (cx - 9, cy - 10), (cx + 9, cy - 10)], fill=(224, 190, 130, 255))
md.text((cx - 7, cy - 90), 'N', font=font(22, True), fill=(230, 235, 225))
# legend
md.rounded_rectangle((44, 790, 410, 860), radius=10, fill=(4, 14, 20, 150), outline=(180, 210, 200, 55))
md.text((62, 802), '● 城市   ◆ 地标   ✦ 航线', font=font(20), fill=(190, 205, 200))
# frame
md.rectangle((18, 18, W2 - 18, H2 - 18), outline=(220, 210, 180, 75), width=2)
map_img.convert('RGB').save(ROOT / 'map.png', quality=94)

# ---------------------------------------------------------------- API
TOKEN = None


def call(method, path, payload=None):
    headers = {'Content-Type': 'application/json; charset=utf-8'}
    if TOKEN:
        headers['Authorization'] = f'Bearer {TOKEN}'
    data = None
    if payload is not None:
        data = json.dumps(payload, ensure_ascii=False).encode('utf-8')
    req = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            body = json.loads(resp.read().decode('utf-8'))
    except urllib.error.HTTPError as e:
        detail = e.read().decode('utf-8', errors='replace')
        raise RuntimeError(f'{method} {path} -> {e.code}: {detail}') from e
    if body.get('code') != 200:
        raise RuntimeError(f'{method} {path} -> {body}')
    return body.get('data')


def upload(path, workspace_id, biz_type):
    boundary = '----OCreateSeed' + uuid.uuid4().hex
    body = bytearray()

    def field(name, value):
        body.extend(f'--{boundary}\r\n'.encode())
        body.extend(f'Content-Disposition: form-data; name="{name}"\r\n\r\n'.encode())
        body.extend(str(value).encode('utf-8'))
        body.extend(b'\r\n')

    field('workspaceId', workspace_id)
    field('bizType', biz_type)
    filename = os.path.basename(path)
    body.extend(f'--{boundary}\r\n'.encode())
    body.extend(f'Content-Disposition: form-data; name="file"; filename="{filename}"\r\n'.encode())
    body.extend(b'Content-Type: image/png\r\n\r\n')
    body.extend(Path(path).read_bytes())
    body.extend(b'\r\n')
    body.extend(f'--{boundary}--\r\n'.encode())

    req = urllib.request.Request(
        BASE + '/api/user/assets/upload',
        data=bytes(body),
        headers={
            'Authorization': f'Bearer {TOKEN}',
            'Content-Type': f'multipart/form-data; boundary={boundary}',
        },
        method='POST',
    )
    try:
        with urllib.request.urlopen(req, timeout=60) as resp:
            result = json.loads(resp.read().decode('utf-8'))
    except urllib.error.HTTPError as e:
        detail = e.read().decode('utf-8', errors='replace')
        raise RuntimeError(f'upload {filename} -> {e.code}: {detail}') from e
    if result.get('code') != 200:
        raise RuntimeError(f'upload {filename} -> {result}')
    return result['data']['url']


login = call('POST', '/api/auth/login', {'account': 'demo@ocreate.local', 'password': 'Demo@123456'})
TOKEN = login['accessToken']
workspaces = call('GET', '/api/user/workspaces')
personal = next((w for w in workspaces if w['type'] == 'PERSONAL'), workspaces[0])
workspace_id = personal['id']

existing = call('GET', '/api/user/worlds?' + urllib.parse.urlencode({
    'workspaceId': workspace_id, 'current': 1, 'size': 20, 'keyword': '雾港纪事'
}))
if existing['records']:
    current = existing['records'][0]
    world_id = current['id']
    new_cover = upload(ROOT / 'cover.png', workspace_id, 'COVER')
    call('PUT', f'/api/user/worlds/{world_id}', {
        'workspaceId': workspace_id,
        'name': current['name'],
        'tagline': current.get('tagline'),
        'genreTags': current.get('genreTags') or [],
        'era': current.get('era'),
        'calendarName': current.get('calendarName'),
        'calendarStart': current.get('calendarStart'),
        'coverUrl': new_cover,
        'description': current.get('description'),
        'visibility': current.get('visibility') or 'PRIVATE',
        'version': current.get('version') or 0,
    })
    node = call('GET', f'/api/user/worlds/{world_id}/map')
    new_map = upload(ROOT / 'map.png', workspace_id, 'COVER')
    call('PUT', f"/api/user/map-nodes/{node['id']}", {
        'name': node.get('name') or '雾港群岛图',
        'imageUrl': new_map,
        'version': node.get('version') or 0,
    })
    print('UPDATED existing world', world_id)
    sys.exit(0)

cover_url = upload(ROOT / 'cover.png', workspace_id, 'COVER')
world = call('POST', '/api/user/worlds', {
    'workspaceId': workspace_id,
    'name': '雾港纪事',
    'tagline': '星历 302 年，雾从海上来，记忆被潮汐带走。',
    'genreTags': ['奇幻', '悬疑', '蒸汽朋克'],
    'era': '蒸汽纪元',
    'calendarName': '星历',
    'calendarStart': 288,
    'coverUrl': cover_url,
    'description': (
        '雾港是一座被潮汐与海雾共同统治的港口城市。白天，潮汐议会用蒸汽与律法维持秩序；'
        '入夜之后，雾里会传来不属于这个时代的钟声。\n\n'
        '三年前，外港开始有人失踪。失踪者没有尸体，没有遗书，只在床头留下一枚停在 03:17 的怀表。'
        '潮汐议会称其为“记忆潮”，并封锁了旧灯塔以北的海域。\n\n'
        '星历 302 年，雾月 3 日，雾港再次封港。调查员林见月接到一封没有署名的信，'
        '信上只有一句话：\n\n“别相信灯塔上的光。”'
    ),
    'visibility': 'PRIVATE',
    'version': 0,
})
world_id = world['id']
print('WORLD', world_id)

characters = []
for i, item in enumerate(CHARACTERS, start=1):
    avatar_url = upload(ROOT / f'avatar_{i}.png', workspace_id, 'AVATAR')
    payload = {k: v for k, v in item.items() if k not in ('color',)}
    payload['avatarUrl'] = avatar_url
    payload['version'] = 0
    characters.append(call('POST', f'/api/user/worlds/{world_id}/characters', payload))
    print('CHAR', characters[-1]['id'], characters[-1]['name'])

by_name = {c['name']: c['id'] for c in characters}

relations = [
    ('林见月', '沈雾', '师徒', '守灯人与调查员', '#0891b2', 'solid', '沈雾教她读雾，也教她别相信雾里的声音。'),
    ('林见月', '阿烬', '搭档', '互相利用的搭档', '#ea580c', 'dashed', '她给他情报，他给她一条能出海的船。'),
    ('林见月', '白鸦', '敌对', '交易与试探', '#dc2626', 'dotted', '白鸦知道她姐姐的下落，但从不免费。'),
    ('沈雾', '苏弥', '旧友', '旧友', '#2563eb', 'solid', '苏弥每年冬天给灯塔送一次齿轮油。'),
    ('阿烬', '苏弥', '契约', '船与钟的契约', '#7c3aed', 'dashed', '他欠她一次救命，她欠他一个谎言。'),
    ('白鸦', '阿烬', '债主', '一笔没还清的债', '#111827', 'dotted', '白鸦从不催债，只会在雨天出现。'),
    ('林见月', '苏弥', '搭档', '临时同盟', '#db2777', 'solid', '一个找失踪者，一个找停摆的原因。'),
]
for source, target, rtype, label, color, line_style, note in relations:
    call('POST', f'/api/user/worlds/{world_id}/relations', {
        'sourceId': by_name[source], 'targetId': by_name[target],
        'type': rtype, 'label': label, 'color': color,
        'lineStyle': line_style, 'note': note,
    })
print('RELATIONS', len(relations))

timeline = [
    (288, '雾月 3 日', '雾潮初现', '外港第一次被海雾整夜吞没。七艘渔船失踪，潮汐议会封锁了旧灯塔以北的海域。', ['沈雾']),
    (296, '霜月 17 日', '灯塔熄灭之夜', '旧灯塔的灯在午夜熄灭十七分钟。沈雾被议会除名，左眼失明；同一夜，一艘没有名字的船驶入雾港。', ['沈雾', '林见月']),
    (300, '雾月 9 日', '灰帆会走私案', '灰帆会的一艘货船在钟楼码头被截获，船上没有货，只有三百枚停在 03:17 的怀表。阿烬被通缉，白鸦第一次主动现身。', ['阿烬', '白鸦']),
    (302, '雾月 3 日', '雾港封港', '外港再次封港。林见月收到匿名信，苏弥在钟楼记录到不属于任何钟表的滴答声。三条调查线在同一天交汇。', ['林见月', '沈雾', '苏弥']),
    (303, '星月 1 日', '钟楼停摆', '潮汐议会主钟停摆七分钟。苏弥发现所有异常记录都指向星历 302 年雾月 3 日，而那天还没有结束。', ['苏弥', '林见月']),
]
for year, date, title, desc, names in timeline:
    call('POST', f'/api/user/worlds/{world_id}/timeline-events', {
        'calendarYear': year, 'displayDate': date, 'title': title,
        'description': desc, 'characterIds': [by_name[n] for n in names],
    })
print('TIMELINE', len(timeline))

codex_data = [
    ('地点', '雾港', '雾港群岛的主城，建在三层旧堤之上。上层是潮汐议会与钟楼，中层是商行与码头，下层是修船巷与灰帆会的暗港。雾季来临时，整座城会被海雾切成互不相连的孤岛。', ['主城', '港口', '多层堤城']),
    ('地点', '旧灯塔', '位于雾港北岬的废弃灯塔，塔高七十七米。星历 296 年灯塔熄灭之夜后，议会停止维护，只有沈雾仍住在塔下的守灯人小屋。塔顶的透镜被人为拆走，但雾夜里仍能看到一束不属于灯塔的光。', ['地标', '北岬', '守灯人']),
    ('组织', '潮汐议会', '雾港的执政机构，由七名议员与十二个技术院组成。议会掌握潮汐表、蒸汽配额与出港许可，表面维持秩序，内部派系林立。调查员林见月与机械师苏弥都隶属议会，但都不完全信任它。', ['执政', '七议员', '技术院']),
    ('组织', '灰帆会', '盘踞在灰帆礁的走私与打捞组织，成员多为外港船民与失业码头工。灰帆会不碰人口，只运“不能见光的东西”。阿烬是最年轻的船长，也是唯一敢在雾季出航的人。', ['走私', '外港', '船民']),
    ('物品', '潮汐钟', '潮汐议会主钟的核心机械，传说由雾民工匠以潮汐为动力打造。钟面没有 03:17 这个刻度，但所有异常怀表都停在这一刻。苏弥认为潮汐钟不是计时器，而是一台记录记忆的机器。', ['机械', '核心', '03:17']),
    ('种族', '雾民', '雾港的原住民，据说能在海雾中呼吸。雾民没有文字，用结绳与潮汐纹记录历史。潮汐议会称雾民已经灭绝，但旧灯塔的守灯人坚持说，雾里还有人唱歌。', ['原住民', '潮汐', '结绳']),
    ('术语', '记忆潮', '每隔数年出现一次的特殊潮汐。潮水会带走人的部分记忆，并在岸边留下不属于任何人的怀表。议会将记忆潮列为机密，公开说法是“季节性海雾”。', ['核心设定', '潮汐', '记忆']),
]
codex = {}
for category, title, content, tags in codex_data:
    entry = call('POST', f'/api/user/worlds/{world_id}/codex-entries', {
        'category': category, 'title': title, 'content': content, 'tags': tags,
    })
    codex[title] = entry['id']
print('CODEX', len(codex))

map_node = call('GET', f'/api/user/worlds/{world_id}/map')
map_url = upload(ROOT / 'map.png', workspace_id, 'COVER')
call('PUT', f"/api/user/map-nodes/{map_node['id']}", {
    'name': '雾港群岛图',
    'imageUrl': map_url,
    'version': map_node['version'],
})
markers = [
    ('雾港码头', 0.42, 0.68, '#7c3aed', '潮汐议会调查员的起点，也是所有失踪案的报案地。', '雾港'),
    ('潮汐议会', 0.33, 0.60, '#2563eb', '七议员与十二技术院所在的白塔群。', '潮汐议会'),
    ('钟楼广场', 0.55, 0.55, '#db2777', '主钟停摆之处，苏弥的工坊在广场西侧。', '潮汐钟'),
    ('旧灯塔', 0.76, 0.30, '#0891b2', '北岬废弃灯塔，沈雾的守灯人小屋在塔下。', '旧灯塔'),
    ('灰帆礁', 0.18, 0.78, '#ea580c', '灰帆会的暗港，退潮时才能看到礁石间的航道。', '灰帆会'),
]
for name, x, y, color, desc, codex_title in markers:
    call('POST', f"/api/user/map-nodes/{map_node['id']}/markers", {
        'x': x, 'y': y, 'name': name, 'color': color,
        'description': desc, 'codexId': codex[codex_title],
    })
print('MARKERS', len(markers))

share = call('POST', f"/api/user/characters/{by_name['林见月']}/share-card", {
    'characterId': by_name['林见月'],
    'fields': {'avatar': True, 'name': True, 'identity': True, 'intro': True, 'tags': True, 'world': True},
    'theme': 'ocean',
    'layout': 'long',
    'visibility': 'UNLISTED',
})
print('SHARE', share['publicSlug'])
print('PUBLIC', 'http://localhost:5174/share/' + share['publicSlug'])
print('DONE', json.dumps({'worldId': world_id, 'characters': len(characters), 'codex': len(codex),
                          'markers': len(markers), 'share': share['publicPath']}, ensure_ascii=False))
