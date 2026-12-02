import sys
import unittest
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/"app/src/main/python"))
import engine
from yt_dlp import YoutubeDL

class EngineTests(unittest.TestCase):
    def test_tiktok_short_extractor(self):
        with YoutubeDL(engine.options()) as ydl:
            self.assertTrue(ydl.get_info_extractor("TikTokVM").suitable("https://vt.tiktok.com/Zexample/"))
            self.assertIn("TikTokVM",ydl._ies)
    def test_formats(self):
        v=dict(format_id="137",ext="mp4",protocol="https",vcodec="avc1.640028",acodec="none",height=1080,width=1920,fps=30)
        a=dict(format_id="140",ext="m4a",protocol="https",vcodec="none",acodec="mp4a.40.2",abr=128)
        self.assertEqual(engine.choices({"formats":[v,a]})[0]["audio_id"],"140")
        self.assertEqual(engine.choices({"formats":[v]}),[])
        c=dict(v,format_id="18",acodec="aac",height=1280,width=720,fps=60)
        x=engine.choices({"formats":[c]})[0]
        self.assertEqual((x["height"],x["fps"],x["audio_id"]),(720,60.0,""))
    def test_unknown_metadata(self):
        c=dict(format_id="direct",ext="mp4",protocol="https",width=720,height=1280)
        self.assertEqual(engine.choices({"formats":[c]})[0]["height"],720)
    def test_invalid_url(self):
        with self.assertRaises(ValueError):engine.validate("https://youtube.com.invalid/a")

    def test_audio_choices(self):
        combined=dict(format_id="18",ext="mp4",protocol="https",vcodec="avc1",acodec="aac",abr=96)
        audio=dict(format_id="251",ext="webm",protocol="https",vcodec="none",acodec="opus",abr=128)
        self.assertEqual(engine.audio_choices({"formats":[combined,audio]})[0]["id"],"251")
        self.assertEqual(engine.audio_choices({"formats":[dict(audio,has_drm=True)]}),[])
