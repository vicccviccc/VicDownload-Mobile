"""Alpha: apenas MP4 com áudio e vídeo já combinados."""
import json
import pathlib
import re
from urllib.parse import urlsplit
import yt_dlp
DOMAINS = {"youtube.com", "youtu.be", "tiktok.com", "instagram.com"}
def validate(url):
    u = urlsplit(url)
    host = (u.hostname or "").lower()
    if u.scheme != "https" or u.username or u.password or u.port not in (None,443):
        raise ValueError("Use um link HTTPS válido.")
    if not any(host == d or host.endswith("." + d) for d in DOMAINS):
        raise ValueError("Plataforma não suportada.")
    return url
def options():
    return {"quiet":True,"no_warnings":True,"noplaylist":True,"socket_timeout":20,
            "retries":2,"cachedir":False,"allowed_extractors":["youtube.*","tiktok.*","instagram.*"],
            "js_runtimes":{},"enable_file_urls":False}
def combined(info):
    return [f for f in info.get("formats",[]) if f.get("ext")=="mp4"
            and f.get("vcodec") not in (None,"none") and f.get("acodec") not in (None,"none")
            and f.get("protocol") in ("http","https") and not f.get("has_drm")]
def preview(url):
    with yt_dlp.YoutubeDL(options()) as ydl:
        info = ydl.extract_info(validate(url), download=False)
    if not info or info.get("_type") in ("playlist","multi_video") or info.get("is_live"):
        raise ValueError("Selecione um vídeo individual.")
    formats = [{"id":str(f["format_id"]),"height":int(f.get("height") or 0),
                "fps":float(f.get("fps") or 0),"size":int(f.get("filesize") or f.get("filesize_approx") or 0)}
               for f in combined(info) if f.get("format_id") and f.get("height")]
    thumb=info.get("thumbnail") or ""
    return json.dumps({"title":info.get("title") or "Vídeo","author":info.get("uploader") or info.get("channel") or "",
                       "duration":int(info.get("duration") or 0),"thumbnail":thumb if thumb.startswith("https://") else "",
                       "formats":formats})
def download(url,format_id,folder,listener):
    if not re.fullmatch(r"[A-Za-z0-9_.-]+",format_id):
        raise ValueError("Formato inválido.")
    root=pathlib.Path(folder).resolve()
    root.mkdir(parents=True,exist_ok=True)
    def hook(d):
        if listener.cancelled():
            raise yt_dlp.utils.DownloadCancelled("Cancelado")
        listener.progress(int(d.get("downloaded_bytes") or 0),int(d.get("total_bytes") or d.get("total_bytes_estimate") or 0),
                          float(d.get("speed") or 0),int(d.get("eta") or 0))
    def pick(ctx):
        for f in combined(ctx):
            if str(f.get("format_id"))==format_id:
                yield f
                return
        raise ValueError("Formato indisponível.")
    opts=options()
    opts.update({"format":pick,"outtmpl":str(root/"media.%(ext)s"),"progress_hooks":[hook],"fixup":"never","overwrites":True})
    with yt_dlp.YoutubeDL(opts) as ydl:
        ydl.extract_info(validate(url),download=True)
    result=root/"media.mp4"
    if listener.cancelled():
        raise yt_dlp.utils.DownloadCancelled("Cancelado")
    if not result.is_file() or result.stat().st_size==0:
        raise ValueError("O motor não produziu um MP4.")
    return str(result)
