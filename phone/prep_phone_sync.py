# -*- coding: utf-8 -*-
"""把三个 mod 的构建产物与更新后的 optional_mod_index.json 暂存到 %TEMP%/sts_phone_sync/，并打印 adb 推送命令。

用法：先在 mods/Sts2Port、mods/CardEnchant、mods/BlackFlash 各自运行 python build.py，再运行本脚本。
环境变量：ADB 可指定 adb 可执行文件路径（默认使用 PATH 里的 adb）。
"""
import json
import os
import shutil
import time

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BASE = os.path.join(REPO, 'phone', 'optional_mod_index.base.json')
STAGE = os.path.join(os.environ.get('TEMP', r'C:\Temp'), 'sts_phone_sync')
ADB = os.environ.get('ADB', 'adb')

MODS = [
    ("Sts2Port", os.path.join(REPO, 'mods', 'Sts2Port', 'Sts2Port.jar'),
     os.path.join(REPO, 'mods', 'Sts2Port', 'resources', 'ModTheSpire.json')),
    ("CardEnchant", os.path.join(REPO, 'mods', 'CardEnchant', 'CardEnchant.jar'),
     os.path.join(REPO, 'mods', 'CardEnchant', 'resources', 'ModTheSpire.json')),
    ("BlackFlash", os.path.join(REPO, 'mods', 'BlackFlash', 'BlackFlash.jar'),
     os.path.join(REPO, 'mods', 'BlackFlash', 'resources', 'ModTheSpire.json')),
]


def main():
    os.makedirs(STAGE, exist_ok=True)
    idx = json.load(open(BASE, encoding='utf-8'))
    now = int(time.time() * 1000)
    for mod_id, jar, mts_path in MODS:
        if not os.path.exists(jar):
            print('缺少构建产物，请先在该 mod 目录运行 build.py:', jar)
            continue
        mts = json.load(open(mts_path, encoding='utf-8'))
        hit = False
        for e in idx['entries']:
            if e.get('rawModId') == mod_id:
                hit = True
                e['length'] = os.path.getsize(jar)
                e['lastModified'] = now
                e['name'] = mts['name']
                e['version'] = mts['version']
                e['description'] = mts['description']
                e['dependencies'] = mts['dependencies']
                print(mod_id, '->', mts['version'], os.path.getsize(jar))
        if not hit:
            print('WARN not found in index:', mod_id)
        shutil.copy2(jar, os.path.join(STAGE, os.path.basename(jar)))
    out = os.path.join(STAGE, 'optional_mod_index.json')
    open(out, 'w', encoding='utf-8').write(json.dumps(idx, ensure_ascii=False, separators=(',', ':')))
    print('staged', out)
    print('--- 手机推送命令（ADB 路径按本机修改）---')
    print(ADB, 'shell "mkdir -p /data/local/tmp/upd"')
    print(ADB, 'push "%s" /data/local/tmp/upd/' % os.path.join(STAGE, 'Sts2Port.jar'))
    print(ADB, 'push "%s" /data/local/tmp/upd/' % out)
    print(ADB, 'shell "J=/storage/emulated/0/Android/data/io.stamethyst/files/sts/mod_packages/local/'
               '99aee2ac-4d22-4075-b619-65bd02103eaa/content/Sts2Port.jar; '
               'I=/storage/emulated/0/Android/data/io.stamethyst/files/sts/optional_mod_index.json; '
               'cat /data/local/tmp/upd/Sts2Port.jar > $J; cat /data/local/tmp/upd/optional_mod_index.json > $I; '
               'rm -rf /data/local/tmp/upd; sha256sum $J $I"')


if __name__ == '__main__':
    main()
