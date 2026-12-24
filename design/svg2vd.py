"""tracking_logo1.svg -> Android VectorDrawable.

SVG yalnizca <path d fill transform="translate(x,y)"> iceriyor; M/L/C/Z komutlari
VectorDrawable'da birebir destekleniyor. Koordinat hassasiyeti 1 ondaliga indiriliyor
(2000 birimlik viewport'ta gorsel fark yok, dosya ~yariya iniyor).
"""
import re
import sys

SRC = "design/tracking_logo1.svg"

path_re = re.compile(
    r'<path\s+d="([^"]*)"\s+fill="([^"]*)"\s+transform="translate\(([-\d.]+),([-\d.]+)\)"\s*/>'
)
num_re = re.compile(r'-?\d+(?:\.\d+)?')


def round_path(d):
    return num_re.sub(lambda m: fmt(float(m.group())), d).strip()


def fmt(v):
    r = round(v, 1)
    if r == int(r):
        return str(int(r))
    return str(r)


def coords(d):
    """Path icindeki tum x,y ciftleri. M/L/C hepsinde sayilar cift cift ilerliyor."""
    nums = [float(n) for n in num_re.findall(d)]
    return list(zip(nums[0::2], nums[1::2]))


def main():
    svg = open(SRC).read()
    paths = path_re.findall(svg)
    if not paths:
        sys.exit("SVG'de beklenen path formati bulunamadi")

    # Ilk path tam sayfa beyaz zemin; on plan katmaninda istemiyoruz.
    background, artwork = paths[0], paths[1:]

    # Artwork'un 2000'lik uzaydaki sinir kutusu.
    xs, ys = [], []
    for d, _fill, tx, ty in artwork:
        tx, ty = float(tx), float(ty)
        for x, y in coords(d):
            xs.append(x + tx)
            ys.append(y + ty)
    bx, by = min(xs), min(ys)
    bw, bh = max(xs) - bx, max(ys) - by

    write_full(paths)
    write_foreground(artwork, bx, by, bw, bh)
    print(f"bbox x={bx:.0f} y={by:.0f} w={bw:.0f} h={bh:.0f}")
    print(f"zemin rengi {background[1]}, {len(artwork)} artwork path")


def path_xml(paths, indent):
    out = []
    for d, fill, tx, ty in paths:
        pad = " " * indent
        out.append(f'{pad}<group android:translateX="{fmt(float(tx))}" '
                   f'android:translateY="{fmt(float(ty))}">')
        out.append(f'{pad}    <path')
        out.append(f'{pad}        android:fillColor="{fill}"')
        out.append(f'{pad}        android:pathData="{round_path(d)}" />')
        out.append(f'{pad}</group>')
    return "\n".join(out)


def write_full(paths):
    """Uygulama ici kullanim: beyaz zemin dahil, kare logo."""
    xml = f'''<?xml version="1.0" encoding="utf-8"?>
<!-- design/tracking_logo1.svg'den design/svg2vd.py ile uretildi; elle duzenlemeyin. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="96dp"
    android:height="96dp"
    android:viewportWidth="2000"
    android:viewportHeight="2000">
{path_xml(paths, 4)}
</vector>
'''
    open("core/ui/src/main/res/drawable/tracking_logo1.xml", "w").write(xml)


def write_foreground(artwork, bx, by, bw, bh):
    """Adaptive icon on plani: 108'lik viewport, 72'lik guvenli alana olceklenir."""
    safe = 72.0
    scale = safe / max(bw, bh)
    tx = (108 - bw * scale) / 2 - bx * scale
    ty = (108 - bh * scale) / 2 - by * scale
    xml = f'''<?xml version="1.0" encoding="utf-8"?>
<!-- design/tracking_logo1.svg'den design/svg2vd.py ile uretildi; elle duzenlemeyin.
     Cizim, adaptive icon maskesi kirpmasin diye 108'lik tuvalin ortasindaki 72'lik
     guvenli alana olceklendi. Beyaz zemin path'i haric tutuldu; zemini
     ic_launcher_background sagliyor. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <group
        android:scaleX="{scale:.6f}"
        android:scaleY="{scale:.6f}"
        android:translateX="{tx:.3f}"
        android:translateY="{ty:.3f}">
{path_xml(artwork, 8)}
    </group>
</vector>
'''
    open("app/src/main/res/drawable/ic_launcher_foreground.xml", "w").write(xml)


main()
