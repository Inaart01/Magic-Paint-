# Dijalankan setelah `npx cap add android`: menambah intent filter .ipv/.drm dan mengganti MainActivity.
import re, shutil, sys
man = 'android/app/src/main/AndroidManifest.xml'
s = open(man, encoding='utf-8').read()
filters = '''
            <intent-filter>
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <category android:name="android.intent.category.BROWSABLE" />
                <data android:scheme="content" />
                <data android:scheme="file" />
                <data android:mimeType="*/*" />
                <data android:pathPattern=".*\\\\.ipv" />
                <data android:pathPattern=".*\\\\.drm" />
            </intent-filter>
            <intent-filter>
                <action android:name="android.intent.action.SEND" />
                <category android:name="android.intent.category.DEFAULT" />
                <data android:mimeType="application/octet-stream" />
                <data android:mimeType="application/zip" />
            </intent-filter>
'''
if 'android.intent.action.SEND' not in s:
    s = s.replace('</activity>', filters + '        </activity>', 1)
open(man, 'w', encoding='utf-8').write(s)
shutil.copy('android-patch/MainActivity.java', 'android/app/src/main/java/com/magicpaint/app/MainActivity.java')
print('patched')
