# Adds the four home screen widgets, the Talk link (dailyactions://talk) and the microphone permission to the generated manifest.
import re, sys
p = sys.argv[1]
s = open(p, encoding="utf-8").read()
names = {1: "Actions: one line", 2: "Actions: two lines", 3: "Actions: three lines", 4: "Actions: full page"}
recv = "".join(f'''
        <receiver android:name=".DaWidget{i}" android:label="{n}" android:exported="true">
            <intent-filter><action android:name="android.appwidget.action.APPWIDGET_UPDATE" /></intent-filter>
            <meta-data android:name="android.appwidget.provider" android:resource="@xml/da_w{i}_info" />
        </receiver>''' for i, n in names.items())
talk = '''
            <intent-filter>
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <category android:name="android.intent.category.BROWSABLE" />
                <data android:scheme="dailyactions" />
            </intent-filter>'''
i = s.index("</activity>")
s = s[:i] + talk + "\n        " + s[i:]
i = s.rindex("</application>")
s = s[:i] + recv + "\n    " + s[i:]
s = s.replace('<uses-permission android:name="android.permission.INTERNET" />', '<uses-permission android:name="android.permission.INTERNET" />\n    <uses-permission android:name="android.permission.RECORD_AUDIO" />\n    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />\n    <uses-permission android:name="android.permission.VIBRATE" />')
open(p, "w", encoding="utf-8").write(s)
print(s)
