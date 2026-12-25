# -*- coding: utf-8 -*-
import os, subprocess, sys, zipfile

PROJECT = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(PROJECT))
SRC = os.path.join(PROJECT, 'src')
RES = os.path.join(PROJECT, 'resources')
OUT = os.path.join(PROJECT, 'EnchantDiag.jar')
BUILD = os.path.join(PROJECT, 'build')
STS_HOME = os.environ.get('STS_HOME', r'D:\SteamLibrary\steamapps\common\SlayTheSpire')
WORKSHOP = os.path.join(os.path.dirname(os.path.dirname(STS_HOME)), 'workshop', 'content', '646570')
JAVA = os.path.join(STS_HOME, 'jre', 'bin', 'java.exe')
ECJ = os.path.join(REPO, 'tools', 'ecj.jar')
CP = ';'.join([
    os.path.join(STS_HOME, 'desktop-1.0.jar'),
    os.path.join(WORKSHOP, '1605833019', 'BaseMod.jar'),
    os.path.join(WORKSHOP, '1605060445', 'ModTheSpire.jar'),
    os.path.join(WORKSHOP, '1609158507', 'StSLib.jar'),
    os.path.join(WORKSHOP, '2814267979', 'loadout.jar'),
    os.path.join(STS_HOME, 'mods', 'CardEnchant.jar'),
])

import shutil
if os.path.isdir(BUILD):
    shutil.rmtree(BUILD)
os.makedirs(os.path.join(BUILD, 'classes'), exist_ok=True)
sources = []
for root, dirs, files in os.walk(SRC):
    for f in files:
        if f.endswith('.java'):
            sources.append(os.path.join(root, f))
cmd = [JAVA, '-Dfile.encoding=UTF-8', '-jar', ECJ, '-source', '1.8', '-target', '1.8', '-encoding', 'UTF-8', '-proc:none', '-nowarn', '-cp', CP, '-d', os.path.join(BUILD, 'classes')] + sources
r = subprocess.run(cmd, capture_output=True)
print((r.stdout + r.stderr).decode('utf-8', errors='replace'))
if r.returncode != 0:
    sys.exit(r.returncode)
if os.path.exists(OUT):
    os.remove(OUT)
z = zipfile.ZipFile(OUT, 'w', zipfile.ZIP_DEFLATED)
z.writestr('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\r\nCreated-By: ecj\r\n\r\n')
for root, dirs, files in os.walk(os.path.join(BUILD, 'classes')):
    for f in files:
        if f.endswith('.class'):
            p = os.path.join(root, f)
            z.write(p, os.path.relpath(p, os.path.join(BUILD, 'classes')).replace('\\', '/'))
for root, dirs, files in os.walk(RES):
    for f in files:
        p = os.path.join(root, f)
        z.write(p, os.path.relpath(p, RES).replace('\\', '/'))
z.close()
print('built', OUT, os.path.getsize(OUT))
