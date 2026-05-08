from __future__ import annotations

import shutil
import subprocess
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (
    ListFlowable,
    ListItem,
    PageBreak,
    Paragraph,
    Preformatted,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)


ROOT = Path.cwd()
DOCS = ROOT / "docs"
PDF_PATH = DOCS / "redis-scenes-case.pdf"
VIDEO_PATH = DOCS / "redis-scenes-demo.mp4"
FRAMES_DIR = DOCS / ".frames"

FONT_REGULAR = Path(r"C:\Windows\Fonts\simhei.ttf")
FONT_FALLBACK = Path(r"C:\Windows\Fonts\arial.ttf")
FFMPEG = Path(r"C:\Program Files (x86)\Lenovo\LegionZone\2.0.23.3251\SEGamingAI\services\editor\ffmpeg.exe")


def register_pdf_font() -> str:
    if FONT_REGULAR.exists():
        pdfmetrics.registerFont(TTFont("SimHei", str(FONT_REGULAR)))
        return "SimHei"
    return "Helvetica"


def p(text: str, style: ParagraphStyle) -> Paragraph:
    return Paragraph(text, style)


def bullet_list(items: list[str], style: ParagraphStyle) -> ListFlowable:
    return ListFlowable(
        [ListItem(Paragraph(item, style), leftIndent=8) for item in items],
        bulletType="bullet",
        leftIndent=16,
    )


def build_pdf() -> None:
    DOCS.mkdir(parents=True, exist_ok=True)
    font = register_pdf_font()
    styles = getSampleStyleSheet()
    title = ParagraphStyle(
        "TitleCN",
        parent=styles["Title"],
        fontName=font,
        fontSize=24,
        leading=32,
        alignment=TA_CENTER,
        textColor=colors.HexColor("#12343b"),
        spaceAfter=14,
    )
    h2 = ParagraphStyle(
        "H2CN",
        parent=styles["Heading2"],
        fontName=font,
        fontSize=15,
        leading=22,
        textColor=colors.HexColor("#176b87"),
        spaceBefore=12,
        spaceAfter=8,
    )
    h3 = ParagraphStyle(
        "H3CN",
        parent=styles["Heading3"],
        fontName=font,
        fontSize=12,
        leading=18,
        textColor=colors.HexColor("#1f4e5f"),
        spaceBefore=8,
        spaceAfter=5,
    )
    body = ParagraphStyle(
        "BodyCN",
        parent=styles["BodyText"],
        fontName=font,
        fontSize=10.5,
        leading=17,
        alignment=TA_LEFT,
        spaceAfter=5,
    )
    code = ParagraphStyle(
        "Code",
        parent=styles["Code"],
        fontName="Courier",
        fontSize=8.5,
        leading=12,
        textColor=colors.HexColor("#17202a"),
        backColor=colors.HexColor("#f4f7f7"),
        borderPadding=6,
        spaceBefore=4,
        spaceAfter=8,
    )
    small = ParagraphStyle("SmallCN", parent=body, fontSize=9, leading=13)

    doc = SimpleDocTemplate(
        str(PDF_PATH),
        pagesize=A4,
        rightMargin=14 * mm,
        leftMargin=14 * mm,
        topMargin=14 * mm,
        bottomMargin=14 * mm,
        title="Redis 场景案例：点赞、统计、排行",
    )

    story = [
        p("Redis 场景案例：点赞、统计、排行", title),
        p("项目：springboot-week07　　技术：Spring Boot + Redis　　案例：点赞 / 统计 / 排行", body),
        Spacer(1, 5 * mm),
        p("1. 案例目标", h2),
        p("本案例仿照短信验证码案例的组织方式，继续使用 StringRedisTemplate 操作 Redis，围绕帖子业务实现三个常见场景。", body),
        bullet_list(
            [
                "点赞：同一个用户对同一帖子只能点赞一次，可以取消点赞，并能实时得到点赞数。",
                "统计：记录帖子的访问次数 PV、独立访问用户数 UV。",
                "排行：按照浏览和点赞形成热度分，生成帖子热度排行榜。",
            ],
            body,
        ),
        p("短信验证码案例使用 Redis String 存储验证码，并通过 TTL 控制有效期。本案例重点练习 Redis Set、String、ZSet 三类结构在真实业务中的组合使用。", body),
        p("2. Redis 数据结构设计", h2),
    ]

    key_table = Table(
        [
            ["场景", "Redis 类型", "key 规则", "说明"],
            ["点赞用户集合", "Set", "week07:scene:post:{postId}:like-users", "SADD 去重，SREM 取消点赞，SCARD 统计点赞数，SISMEMBER 判断是否已点赞。"],
            ["帖子浏览量 PV", "String", "week07:scene:post:{postId}:pv", "使用 INCR 原子自增，适合高频计数。"],
            ["独立访客 UV", "Set", "week07:scene:post:{postId}:uv-users", "把访问用户 id 放入集合，SCARD 即 UV。"],
            ["热度排行", "ZSet", "week07:scene:post:rank", "member 为帖子 id，score 为热度分；浏览 +1，点赞 +10。"],
        ],
        colWidths=[28 * mm, 24 * mm, 57 * mm, 59 * mm],
        repeatRows=1,
    )
    key_table.setStyle(table_style(font))
    story += [key_table, p("3. 接口设计", h2)]

    api_table = Table(
        [
            ["方法", "路径", "功能"],
            ["POST", "/api/redis-scenes/demo-data", "初始化演示数据。"],
            ["DELETE", "/api/redis-scenes/demo-data", "清空本案例 Redis 数据。"],
            ["POST", "/api/redis-scenes/posts/{postId}/likes/{userId}", "点赞。"],
            ["DELETE", "/api/redis-scenes/posts/{postId}/likes/{userId}", "取消点赞。"],
            ["GET", "/api/redis-scenes/posts/{postId}/likes/{userId}", "查询用户是否点赞。"],
            ["POST", "/api/redis-scenes/posts/{postId}/views", '记录一次浏览，body 示例：{"userId":"user-9"}。'],
            ["GET", "/api/redis-scenes/posts/{postId}/statistics", "查询 PV、UV、点赞数、热度分。"],
            ["GET", "/api/redis-scenes/posts/rank?size=5", "查询热度排行榜。"],
        ],
        colWidths=[23 * mm, 88 * mm, 57 * mm],
        repeatRows=1,
    )
    api_table.setStyle(table_style(font))
    story += [
        api_table,
        p("4. 实现思路", h2),
        p("4.1 点赞", h3),
        p("点赞接口把用户 id 写入 Set。Set 天然不允许重复 member，因此同一个用户重复点赞不会让点赞数重复增加。只有 added == 1 时，才给排行榜热度分增加 10 分。", body),
        Preformatted(
            """Long added = stringRedisTemplate.opsForSet().add(key, userId);
if (Objects.equals(added, 1L)) {
    stringRedisTemplate.opsForZSet()
        .incrementScore(SceneRedisKey.postRank(), postId.toString(), 10D);
}""",
            code,
        ),
        p("4.2 统计", h3),
        p("浏览统计分为 PV 和 UV：PV 每次浏览都执行 INCR，UV 把用户 id 放入 Set，同一用户多次访问只算一个独立访客。", body),
        Preformatted(
            """stringRedisTemplate.opsForValue().increment(SceneRedisKey.postPv(postId));
stringRedisTemplate.opsForSet().add(SceneRedisKey.postUvUsers(postId), userId);""",
            code,
        ),
        p("4.3 排行", h3),
        p("排行榜使用 ZSet：member 为帖子 id，score 为热度分；浏览 +1，点赞 +10，取消点赞 -10。查询排行榜时使用 reverseRangeWithScores，按 score 从高到低返回。", body),
        PageBreak(),
        p("5. 效果演示结果", h2),
        p("5.1 初始化演示数据", h3),
        Preformatted(
            """{
  "code": 0,
  "message": "success",
  "data": {
    "postCount": 3,
    "rankTop": [
      { "rankNo": 1, "postId": 1001, "score": 38.0 },
      { "rankNo": 2, "postId": 1003, "score": 32.0 },
      { "rankNo": 3, "postId": 1002, "score": 15.0 }
    ]
  }
}""",
            code,
        ),
        p("5.2 浏览并点赞帖子 1004", h3),
        Preformatted(
            """浏览一次：
{ "postId": 1004, "pv": 1, "uv": 1, "likeCount": 0, "rankScore": 1.0 }

点赞后：
{ "postId": 1004, "pv": 1, "uv": 1, "likeCount": 1, "rankScore": 11.0 }""",
            code,
        ),
        p("5.3 排行榜前 5", h3),
        Preformatted(
            """[
  { "rankNo": 1, "postId": 1001, "score": 38.0 },
  { "rankNo": 2, "postId": 1003, "score": 32.0 },
  { "rankNo": 3, "postId": 1002, "score": 15.0 },
  { "rankNo": 4, "postId": 1004, "score": 11.0 }
]""",
            code,
        ),
        p("6. 关键代码位置", h2),
        bullet_list(
            [
                "src/main/java/top/jxma/springbootweek07/scene/SceneRedisKey.java",
                "src/main/java/top/jxma/springbootweek07/scene/RedisScenePostService.java",
                "src/main/java/top/jxma/springbootweek07/scene/RedisScenePostController.java",
                "src/main/java/top/jxma/springbootweek07/scene/dto/",
            ],
            small,
        ),
        p("7. 小结", h2),
        bullet_list(
            [
                "Set 很适合处理“是否做过某件事”的去重场景，例如点赞、收藏、签到、UV。",
                "String 的 INCR 是简单可靠的计数器，适合 PV 等高频统计。",
                "ZSet 可以在写入时维护分数，在读取时直接得到排行，适合热榜、积分榜、销量榜。",
                "实际项目中要统一规划 key 前缀，避免不同业务互相污染；演示数据可以用统一前缀批量清理。",
            ],
            body,
        ),
    ]

    doc.build(story)


def table_style(font: str) -> TableStyle:
    return TableStyle(
        [
            ("FONTNAME", (0, 0), (-1, -1), font),
            ("FONTSIZE", (0, 0), (-1, -1), 8.5),
            ("LEADING", (0, 0), (-1, -1), 11),
            ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#e8f3f1")),
            ("TEXTCOLOR", (0, 0), (-1, 0), colors.HexColor("#12343b")),
            ("GRID", (0, 0), (-1, -1), 0.5, colors.HexColor("#b8c9c9")),
            ("VALIGN", (0, 0), (-1, -1), "TOP"),
            ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, colors.HexColor("#fbfdfc")]),
            ("LEFTPADDING", (0, 0), (-1, -1), 5),
            ("RIGHTPADDING", (0, 0), (-1, -1), 5),
            ("TOPPADDING", (0, 0), (-1, -1), 5),
            ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
        ]
    )


def load_font(size: int) -> ImageFont.FreeTypeFont:
    font_path = FONT_REGULAR if FONT_REGULAR.exists() else FONT_FALLBACK
    return ImageFont.truetype(str(font_path), size)


def wrap_text(draw: ImageDraw.ImageDraw, text: str, font: ImageFont.FreeTypeFont, max_width: int) -> list[str]:
    lines: list[str] = []
    for paragraph in text.split("\n"):
        current = ""
        for ch in paragraph:
            test = current + ch
            width = draw.textbbox((0, 0), test, font=font)[2]
            if width <= max_width or not current:
                current = test
            else:
                lines.append(current)
                current = ch
        lines.append(current)
    return lines


def draw_wrapped(
    draw: ImageDraw.ImageDraw,
    xy: tuple[int, int],
    text: str,
    font: ImageFont.FreeTypeFont,
    fill: str,
    max_width: int,
    line_gap: int = 10,
) -> int:
    x, y = xy
    for line in wrap_text(draw, text, font, max_width):
        draw.text((x, y), line, font=font, fill=fill)
        y += font.size + line_gap
    return y


def draw_bullets(draw: ImageDraw.ImageDraw, x: int, y: int, bullets: list[str], font: ImageFont.FreeTypeFont, max_width: int) -> int:
    for item in bullets:
        draw.ellipse((x, y + 14, x + 10, y + 24), fill="#d8892c")
        y = draw_wrapped(draw, (x + 24, y), item, font, "#243b4a", max_width - 24, 8) + 8
    return y


def draw_code(draw: ImageDraw.ImageDraw, x: int, y: int, w: int, h: int, text: str) -> None:
    draw.rounded_rectangle((x, y, x + w, y + h), radius=8, fill="#15232d")
    code_font = ImageFont.truetype(str(FONT_FALLBACK), 26)
    cy = y + 24
    for line in text.splitlines():
        draw.text((x + 24, cy), line, font=code_font, fill="#f4f7f7")
        cy += 36


def render_slide(index: int, total: int, title: str, bullets: list[str] | None = None, code_text: str | None = None, subtitle: str | None = None) -> Image.Image:
    img = Image.new("RGB", (1280, 720), "#f6faf8")
    draw = ImageDraw.Draw(img)
    draw.rectangle((0, 0, 1280, 86), fill="#176b87")
    draw.text((72, 24), "springboot-week07 · Redis 实战", font=load_font(23), fill="#ffffff")
    draw.rounded_rectangle((56, 684, 1224, 692), radius=4, fill="#d7e5e2")
    draw.rounded_rectangle((56, 684, 56 + int(1168 * (index + 1) / total), 692), radius=4, fill="#d8892c")

    title_font = load_font(48 if len(title) < 20 else 42)
    y = draw_wrapped(draw, (72, 118), title, title_font, "#12343b", 1040, 12)
    if subtitle:
        y += 12
        y = draw_wrapped(draw, (72, y), subtitle, load_font(28), "#243b4a", 1060, 12)
    if bullets:
        y += 24
        draw_bullets(draw, 88, y, bullets, load_font(29), 1030)
    if code_text:
        y += 26
        draw_code(draw, 72, y, 1088, min(430, 50 + len(code_text.splitlines()) * 38), code_text)
    return img


def build_video() -> None:
    if not FFMPEG.exists():
        raise FileNotFoundError(f"ffmpeg not found: {FFMPEG}")
    if FRAMES_DIR.exists():
        shutil.rmtree(FRAMES_DIR)
    FRAMES_DIR.mkdir(parents=True)

    slides = [
        {
            "title": "Redis 场景案例\n点赞、统计、排行",
            "subtitle": "仿照短信验证码案例，继续使用 StringRedisTemplate，把 Redis 用到更贴近业务的场景中。",
        },
        {
            "title": "从验证码案例迁移思路",
            "bullets": [
                "验证码：String + TTL，保存短期验证码。",
                "点赞与统计：Set 去重，String 计数。",
                "排行：ZSet 维护分数，实时返回 Top N。",
            ],
        },
        {
            "title": "点赞：Set 天然去重",
            "bullets": [
                "key：week07:scene:post:{postId}:like-users",
                "SADD 点赞，重复点赞不会重复增加。",
                "SREM 取消点赞，SCARD 获取点赞数。",
                "首次点赞时给 ZSet 热度分 +10。",
            ],
        },
        {
            "title": "统计：PV 与 UV 分开处理",
            "bullets": [
                "PV：每次浏览都用 String 的 INCR 自增。",
                "UV：把用户 id 放入 Set，同一用户多次访问只算一个独立访客。",
            ],
        },
        {
            "title": "排行：ZSet 实时热榜",
            "bullets": [
                "member 是帖子 id，score 是热度分。",
                "浏览 +1，点赞 +10，取消点赞 -10。",
                "查询时按 score 倒序返回排行榜。",
            ],
        },
        {
            "title": "效果：初始化演示数据",
            "code_text": "POST /api/redis-scenes/demo-data\n\n1001  score 38.0\n1003  score 32.0\n1002  score 15.0",
        },
        {
            "title": "效果：浏览并点赞 1004",
            "code_text": "POST /posts/1004/views\nPV=1, UV=1, likeCount=0, score=1.0\n\nPOST /posts/1004/likes/user-9\nPV=1, UV=1, likeCount=1, score=11.0",
        },
        {
            "title": "效果：排行榜更新",
            "code_text": "GET /api/redis-scenes/posts/rank?size=5\n\n1. post 1001   38.0\n2. post 1003   32.0\n3. post 1002   15.0\n4. post 1004   11.0",
        },
        {
            "title": "学习小结",
            "bullets": [
                "计数场景优先考虑 String 的原子自增。",
                "去重场景优先考虑 Set，例如点赞、签到、UV。",
                "排行场景优先考虑 ZSet，用 score 表达业务权重。",
                "统一 key 前缀，方便排查和清理演示数据。",
            ],
        },
    ]

    fps = 10
    frames_per_slide = 35
    frame_no = 1
    for idx, slide in enumerate(slides):
        image = render_slide(idx, len(slides), **slide)
        for _ in range(frames_per_slide):
            image.save(FRAMES_DIR / f"frame_{frame_no:04d}.png")
            frame_no += 1

    command = [
        str(FFMPEG),
        "-y",
        "-framerate",
        str(fps),
        "-i",
        str(FRAMES_DIR / "frame_%04d.png"),
        "-c:v",
        "mpeg4",
        "-q:v",
        "4",
        "-pix_fmt",
        "yuv420p",
        str(VIDEO_PATH),
    ]
    subprocess.run(command, check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    shutil.rmtree(FRAMES_DIR)


def main() -> None:
    build_pdf()
    build_video()
    print(f"PDF: {PDF_PATH}")
    print(f"Video: {VIDEO_PATH}")


if __name__ == "__main__":
    main()
