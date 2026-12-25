# -*- coding: utf-8 -*-
"""编译并打包杀戮尖塔1「尖塔2移植」mod（使用游戏自带JRE + ecj）。"""
import os
import shutil
import subprocess
import sys
import zipfile

PROJECT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(PROJECT, 'src')
RES = os.path.join(PROJECT, 'resources')
OUT_JAR = os.path.join(PROJECT, 'Sts2Port.jar')

REPO = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
STS_HOME = os.environ.get('STS_HOME', r'D:\SteamLibrary\steamapps\common\SlayTheSpire')
WORKSHOP = os.path.join(os.path.dirname(os.path.dirname(STS_HOME)), 'workshop', 'content', '646570')
BUILD = os.path.join(os.environ.get('TEMP', r'C:\Temp'), 'sts2port_build')
ECJ = os.path.join(REPO, 'tools', 'ecj.jar')
JAVA = os.path.join(STS_HOME, 'jre', 'bin', 'java.exe')
GAME_JAR = os.path.join(STS_HOME, 'desktop-1.0.jar')
BASEMOD_JAR = os.path.join(WORKSHOP, '1605833019', 'BaseMod.jar')
MTS_JAR = os.path.join(WORKSHOP, '1605060445', 'ModTheSpire.jar')


def main():
    if os.path.isdir(BUILD):
        shutil.rmtree(BUILD)
    os.makedirs(os.path.join(BUILD, 'classes'))
    shutil.copytree(SRC, os.path.join(BUILD, 'src'))
    sources = []
    for root, dirs, files in os.walk(os.path.join(BUILD, 'src')):
        for f in files:
            if f.endswith('.java'):
                sources.append(os.path.join(root, f))
    cp = ';'.join([GAME_JAR, BASEMOD_JAR, MTS_JAR])
    args_file = os.path.join(BUILD, 'sources.txt')
    with open(args_file, 'w', encoding='utf-8') as af:
        for s in sources:
            af.write('"' + s.replace('\\', '/') + '"\n')
    cmd = [JAVA, '-Dfile.encoding=UTF-8', '-jar', ECJ, '-source', '1.8', '-target', '1.8',
           '-encoding', 'UTF-8', '-proc:none', '-nowarn', '-cp', cp,
           '-d', os.path.join(BUILD, 'classes'), '@' + args_file]
    r = subprocess.run(cmd, capture_output=True)
    out = (r.stdout + r.stderr).decode('utf-8', errors='replace')
    print(out)
    if r.returncode != 0:
        sys.exit(r.returncode)
    if os.path.exists(OUT_JAR):
        os.remove(OUT_JAR)
    z = zipfile.ZipFile(OUT_JAR, 'w', zipfile.ZIP_DEFLATED)
    z.writestr('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\r\nCreated-By: ecj\r\n\r\n')
    classes_dir = os.path.join(BUILD, 'classes')
    for root, dirs, files in os.walk(classes_dir):
        for f in files:
            if f.endswith('.class'):
                p = os.path.join(root, f)
                z.write(p, os.path.relpath(p, classes_dir).replace('\\', '/'))
    for root, dirs, files in os.walk(RES):
        for f in files:
            p = os.path.join(root, f)
            z.write(p, os.path.relpath(p, RES).replace('\\', '/'))
    z.close()
    print('built', OUT_JAR, os.path.getsize(OUT_JAR))


if __name__ == '__main__':
    main()
