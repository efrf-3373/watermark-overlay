# 按 MainActivity / WatermarkCanvas 实际数值 1:1 还原界面
import asyncio
from playwright.async_api import async_playwright

TPL = """<!doctype html><html><head><meta charset="utf-8"><style>
* {{ box-sizing: border-box; margin: 0; padding: 0; }}
body {{ width: {bw}px; height: {bh}px; overflow: hidden; background: {bg};
  font-family: "Noto Sans CJK SC", "Helvetica Neue", Arial, sans-serif; -webkit-font-smoothing: antialiased; }}
.wrap {{ width: {cw}px; margin: 0 auto; padding: 8px 20px 40px 20px; }}
.title {{ font-size: 28px; font-weight: 700; color: {label}; }}
.h {{ font-size: 12px; color: {secondary}; letter-spacing: .5px; padding: 0 16px; }}
.hbox {{ margin-top: 24px; margin-bottom: 7px; }}
.card {{ background: {card}; border-radius: 10px; overflow: hidden; }}
.row {{ min-height: 48px; padding: 0 16px; display: flex; align-items: center; }}
.row .grow {{ flex: 1; }}
.lbl {{ font-size: 15px; color: {label}; }}
.val {{ font-size: 15px; color: {secondary}; }}
.sep {{ height: 1px; background: {sep}; margin-left: 16px; }}
.x {{ font-size: 17px; color: {secondary}; padding-left: 10px; }}
.add {{ font-size: 15px; color: {accent}; }}
.prev {{ margin: 12px; height: {ph}px; border-radius: 10px; overflow: hidden; background: {prevbg}; }}
.sw {{ width: 51px; height: 31px; border-radius: 16px; background: {accent}; position: relative; }}
.sw .knob {{ position: absolute; top: 2px; left: 22px; width: 27px; height: 27px; border-radius: 50%; background: #fff; }}
.slrow {{ padding: 0 16px; height: 48px; display: flex; align-items: center; }}
.sl {{ position: relative; width: 100%; height: 4px; border-radius: 2px; background: {off}; }}
.sl .fill {{ position: absolute; left: 0; top: 0; height: 4px; border-radius: 2px; background: {accent}; }}
.sl .kn {{ position: absolute; top: -12px; width: 28px; height: 28px; border-radius: 50%;
  background: #fff; box-shadow: 0 1px 3px rgba(0,0,0,.28), 0 0 0 0.5px rgba(0,0,0,.12); }}
.stbar {{ height: 24px; }}
</style></head><body>
<div class="stbar"></div>
<div class="wrap">
  <div class="title">屏幕水印</div>

  <div class="hbox"><div class="h">水印文字</div></div>
  <div class="card">
    <div class="row"><span class="lbl grow">预览文字</span><span class="x">×</span></div>
    <div class="sep"></div>
    <div class="row"><span class="lbl grow">预览文字</span><span class="x">×</span></div>
    <div class="sep"></div>
    <div class="row" style="min-height:44px"><span class="add">添加一条</span></div>
  </div>

  <div class="hbox"><div class="h">字号</div></div>
  <div class="card">
    <div class="row"><span class="lbl grow">水印字号</span><span class="val">{size}</span></div>
    <div class="sep"></div>
    <div class="slrow"><div class="sl"><div class="fill" style="width:{pct}%"></div><div class="kn" style="left:calc({pct}% - 14px)"></div></div></div>
    <div class="sep"></div>
    <div class="row"><span class="lbl grow">第 1 条</span><span class="val">{size}</span></div>
    <div class="slrow"><div class="sl"><div class="fill" style="width:{pct}%"></div><div class="kn" style="left:calc({pct}% - 14px)"></div></div></div>
    <div class="sep"></div>
    <div class="row"><span class="lbl grow">第 2 条</span><span class="val">{size2}</span></div>
    <div class="slrow"><div class="sl"><div class="fill" style="width:{pct2}%"></div><div class="kn" style="left:calc({pct2}% - 14px)"></div></div></div>
  </div>

  <div class="hbox"><div class="h">密度</div></div>
  <div class="card">
    <div class="row"><span class="lbl grow">水印密度</span><span class="val">{den}%</span></div>
    <div class="sep"></div>
    <div class="slrow"><div class="sl"><div class="fill" style="width:{pctd}%"></div><div class="kn" style="left:calc({pctd}% - 14px)"></div></div></div>
    <div class="sep"></div>
    <div class="row"><span class="lbl grow">左右间距</span><span class="val">{gap}dp</span></div>
    <div class="sep"></div>
    <div class="slrow"><div class="sl"><div class="fill" style="width:{pctg}%"></div><div class="kn" style="left:calc({pctg}% - 14px)"></div></div></div>
  </div>

  <div class="hbox"><div class="h">预览</div></div>
  <div class="card"><div class="prev">{svg}</div></div>

  <div class="hbox"><div class="h">显示</div></div>
  <div class="card">
    <div class="row"><span class="lbl grow">显示水印</span><div class="sw"><div class="knob"></div></div></div>
    <div class="sep"></div>
    <div class="row"><span class="lbl grow">状态</span><span class="val" style="color:{accent}">显示中</span></div>
  </div>

  <div class="hbox"><div class="h">更多</div></div>
  <div class="card">
    <div class="row"><span class="lbl grow">图片加水印</span><span class="val">›</span></div>
    <div class="sep"></div>
    <div class="row"><span class="lbl grow">录屏加水印</span></div>
  </div>
</div></body></html>"""

TEXTS = ["预览文字", "预览文字"]


def svg(texts, w, h, size, size2=None, den=130, gap=36):
    parts = []
    n = len(texts)
    for i, t in enumerate(texts):
        k = 100.0 / den
        step = 96 * k
        gapx = gap
        s_i = size if (size2 is None or i == 0) else size2
        tw = s_i * len(t) + gapx
        oy = 0 if n == 1 else step * i / n
        ox = 0 if n == 1 else gapx * i / n
        parts.append(f'''<pattern id="wm{i}" width="{tw}" height="{step}" patternUnits="userSpaceOnUse"
  patternTransform="translate({ox:.1f},{oy:.1f}) rotate(-28)">
<text x="0" y="{step*0.62:.0f}" font-family="Noto Sans CJK SC" font-size="{s_i}" font-weight="700"
 fill="rgba(255,255,255,.32)" stroke="rgba(0,0,0,.28)" stroke-width="1">{t}</text></pattern>''')
    rects = "".join(f'<rect width="100%" height="100%" fill="url(#wm{i})"/>' for i in range(n))
    return f'<svg width="{w}" height="{h}" viewBox="0 0 {w} {h}"><defs>{"".join(parts)}</defs>{rects}</svg>'


LIGHT = dict(bg="#F2F2F7", card="#FFFFFF", label="#000000", secondary="#8E8E93",
             sep="#E5E5EA", accent="#007AFF", prevbg="#1C1C1E", off="#E9E9EA")
DARK = dict(bg="#000000", card="#1C1C1E", label="#FFFFFF", secondary="#98989F",
            sep="#38383A", accent="#0A84FF", prevbg="#2C2C2E", off="#39393D")


async def shot(colors, size, name, size2=None, landscape=False, den=130, tall=0, gap=36):
    if landscape:
        bw, bh = 852, 393
        cw = min(852, 460)
        ph = min(190, max(120, int(393 * 0.34)))
    else:
        bw, bh = 393, 852
        cw = 393
        ph = min(190, max(120, int(852 * 0.34)))
    if tall:
        bh = tall
    s2 = size if size2 is None else size2
    pct = (size - 10) / 22 * 100
    pct2 = (s2 - 10) / 22 * 100
    inner_w = cw - 40 - 24
    pctd = (den - 50) / 150 * 100
    pctg = gap / 120 * 100
    html = TPL.format(svg=svg(TEXTS, inner_w, ph, size, size2, den, gap), size=size, size2=s2,
                      pct=pct, pct2=pct2, pctd=pctd, den=den, pctg=pctg, gap=gap,
                      bw=bw, bh=bh, cw=cw, ph=ph, **colors)
    path = f"/tmp/{name}.html"
    open(path, "w", encoding="utf-8").write(html)
    async with async_playwright() as p:
        b = await p.chromium.launch(executable_path="/usr/local/bin/chromium")
        pg = await b.new_page(viewport={"width": bw, "height": bh}, device_scale_factor=3)
        await pg.goto("file://" + path)
        await pg.wait_for_timeout(250)
        await pg.screenshot(path=f"{name}.png")
        await b.close()


async def main():
    await shot(LIGHT, 16, "界面-密度130-整页", den=130, tall=1180)
    await shot(LIGHT, 16, "界面-浅色-字号16")
    await shot(LIGHT, 16, "界面-浅色-每条字号", 24)
    await shot(DARK, 16, "界面-深色-字号16")
    await shot(LIGHT, 16, "界面-横屏", 16, landscape=True)


asyncio.run(main())
print("preview done")
