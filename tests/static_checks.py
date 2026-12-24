from pathlib import Path
from hashlib import sha256
from xml.etree import ElementTree as ET
import unittest

ROOT = Path(__file__).resolve().parents[1]
A = '{http://schemas.android.com/apk/res/android}'
SRC = ROOT / 'app/src/main'

class LauncherContract(unittest.TestCase):
    def test_manifest_only_launcher_no_permissions(self):
        m = ET.parse(SRC / 'AndroidManifest.xml').getroot()
        self.assertFalse(m.findall('uses-permission'))
        self.assertFalse(m.findall('.//service'))
        self.assertFalse(m.findall('.//receiver'))
        self.assertFalse(m.findall('.//provider'))
        app = m.find('application')
        self.assertEqual(app.get(A+'allowBackup'), 'false')
        self.assertEqual(app.get(A+'usesCleartextTraffic'), 'false')
        activity, = app.findall('activity')
        action, = activity.findall('intent-filter/action')
        category, = activity.findall('intent-filter/category')
        self.assertEqual(action.get(A+'name'), 'android.intent.action.MAIN')
        self.assertEqual(category.get(A+'name'), 'android.intent.category.LAUNCHER')
        self.assertFalse(activity.findall('intent-filter/data'))

    def test_canonical_uri_and_normal_browser(self):
        s = (SRC/'java/app/clarals/miautarefas/MainActivity.java').read_text()
        self.assertEqual(s.count('https://'), 1)
        self.assertIn('https://miau-tarefas.vercel.app/', s)
        self.assertIn('.launchUrl(this, PANEL)', s)
        self.assertIn('Intent.ACTION_VIEW, PANEL', s)
        self.assertIn('if (state == null)', s)
        self.assertNotIn('getIntent()', s)
        for unexpected in ('WebView', 'Ephemeral', 'CookieManager', 'SharedPreferences',
                           'onResume(', 'setPackage(', 'setData(', 'HttpURLConnection'):
            self.assertNotIn(unexpected, s)

    def test_icon_matches_web_png(self):
        p = SRC / 'res/drawable-nodpi/miau_icon.png'
        self.assertEqual(sha256(p.read_bytes()).hexdigest(),
            '60a8a2249fcb440ae1d1e1b4d3f4a9359e057440e6bf844b9ad5ee163277d622')
        self.assertEqual(p.read_bytes()[:8], b'\x89PNG\r\n\x1a\n')

    def test_resources_parse_and_theme_variants(self):
        for path in SRC.glob('res/**/*.xml'):
            ET.parse(path)
        for config in ['values', 'values-night']:
            colors = ET.parse(SRC / 'res' / config / 'colors.xml').getroot()
            self.assertEqual({c.get('name') for c in colors},
                             {'miau_background', 'miau_text', 'miau_accent'})

    def test_navigation_bar_only_uses_api27_attribute_in_qualified_resources(self):
        def style(config):
            return {
                item.get('name'): item.text
                for item in ET.parse(SRC / 'res' / config / 'styles.xml')
                .getroot().findall('style/item')
            }

        day26, night26 = style('values'), style('values-night')
        day27, night27 = style('values-v27'), style('values-night-v27')
        attr = 'android:windowLightNavigationBar'
        self.assertNotIn(attr, day26)
        self.assertNotIn(attr, night26)
        self.assertEqual(day27[attr], 'true')
        self.assertEqual(night27[attr], 'false')
        # API 26 only supports light navigation glyphs: keep the background dark.
        self.assertEqual(day26['android:navigationBarColor'], '#382640')
        self.assertEqual(night26['android:navigationBarColor'], '@color/miau_background')
        for theme in (day27, night27):
            self.assertEqual(theme['android:navigationBarColor'], '@color/miau_background')
            self.assertEqual(theme['android:windowBackground'], '@color/miau_background')

    def test_build_contract_no_signing_secret(self):
        s = (ROOT/'app/build.gradle').read_text()
        self.assertIn('minSdk 26', s)
        self.assertIn("applicationId 'app.clarals.miautarefas'", s)
        self.assertIn('androidx.browser:browser:1.8.0', s)
        self.assertNotIn('storePassword', s)
        self.assertNotIn('keyPassword', s)
        self.assertNotIn('signingConfigs', s)

if __name__ == '__main__':
    unittest.main()
