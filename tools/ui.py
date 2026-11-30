"""解析 uiautomator dump 的 xml，输出可点击元素的文本与中心坐标。

用法: python ui.py <ui.xml> [关键字]
"""
import re
import sys
import xml.etree.ElementTree as ET

BOUNDS = re.compile(r"\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]")


def main() -> None:
    path = sys.argv[1]
    keyword = sys.argv[2] if len(sys.argv) > 2 else None

    root = ET.parse(path).getroot()
    for node in root.iter("node"):
        m = BOUNDS.match(node.get("bounds", ""))
        if not m:
            continue
        x1, y1, x2, y2 = (int(v) for v in m.groups())
        if x2 <= x1 or y2 <= y1:
            continue
        text = node.get("text", "") or node.get("content-desc", "")
        if not text:
            continue
        if keyword and keyword not in text:
            continue
        print(f"{text!r:36} center=({(x1 + x2) // 2}, {(y1 + y2) // 2})  y[{y1},{y2}]")


if __name__ == "__main__":
    main()
