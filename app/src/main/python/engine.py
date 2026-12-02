"""Motor Android: MP4 direto ou vídeo e áudio MP4 separados."""
import json
import os
import pathlib
import re
from urllib.parse import urlsplit
import yt_dlp
from yt_dlp.utils import DownloadCancelled

DOMAINS = {"youtube.com", "youtu.be", "tiktok.com", "instagram.com"}
EXTRACTORS = [r"youtube.*", r"tiktok.*", r"vm\.tiktok", r"instagram.*"]
QJS = ""

def configure(path):
    global QJS
    QJS = path if os.path.isfile(path) else ""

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
            "retries":2,"cachedir":False,"allowed_extractors":EXTRACTORS,
            "js_runtimes":{"quickjs":{"path":QJS}} if QJS else {},
            "enable_file_urls":False, "fixup":"never"}

def eligible(f):
    return (bool(f.get("format_id")) and f.get("protocol") in ("http","https")
            and not f.get("has_drm"))

def is_audio(f):
    return (eligible(f) and f.get("vcodec")=="none" and f.get("ext") in ("m4a","mp4")
            and str(f.get("acodec") or "").startswith(("mp4a","aac")))

def is_video(f):
    return (eligible(f) and f.get("ext")=="mp4"
            and str(f.get("vcodec") or "").startswith(("avc","h264","h265","hevc","hvc1","hev1")))

def size(f):
    return int(f.get("filesize") or f.get("filesize_approx") or 0)

def choices(info):
    formats=info.get("formats") or [info]
    audios=[f for f in formats if is_audio(f)]
    audio=max(audios,key=lambda f:f.get("abr") or f.get("tbr") or 0,default=None)
    result=[]
    for f in formats:
        if not is_video(f):
            continue
        ac=f.get("acodec")
        separate=ac=="none"
        if separate and audio is None:
            continue
        if not separate and ac and not str(ac).startswith(("aac","mp4a")):
            continue
        # Some TikTok/Instagram entries omit codec metadata; allow direct MP4 below.
        w,h=int(f.get("width") or 0),int(f.get("height") or 0)
        res=min(w,h) if w and h else h or w
        estimate=size(f)
        if separate:
            estimate=estimate+size(audio) if estimate and size(audio) else 0
        result.append({"id":str(f["format_id"]),"audio_id":str(audio["format_id"]) if separate else "",
                       "height":res,"fps":float(f.get("fps") or 0),"size":estimate})
    for f in formats:
        if eligible(f) and f.get("ext")=="mp4" and f.get("vcodec") is None and f.get("acodec")!="none":
            w,h=int(f.get("width") or 0),int(f.get("height") or 0)
            result.append({"id":str(f["format_id"]),"audio_id":"","height":min(w,h) if w and h else h or w,
                           "fps":float(f.get("fps") or 0),"size":size(f)})
    # Prefer known resolutions/FPS, combined tracks at otherwise identical quality.
    result.sort(key=lambda x:(x["height"],x["fps"],not x["audio_id"]),reverse=True)
    seen=set()
    return [x for x in result if not ((x["height"],x["fps"]) in seen or seen.add((x["height"],x["fps"])))]

def audio_choices(info):
    formats=info.get("formats") or [info]
    candidates=[f for f in formats if eligible(f) and f.get("acodec") not in (None,"none")
                and f.get("ext") in ("m4a","mp4","webm","opus","mp3","ogg","aac")]
    candidates.sort(key=lambda f:(f.get("vcodec")=="none",f.get("abr") or f.get("tbr") or 0),reverse=True)
    return [{"id":str(f["format_id"]),"size":size(f)} for f in candidates[:1]]

def preview(url):
    opts=options()
    opts["ignore_no_formats_error"]=True
    with yt_dlp.YoutubeDL(opts) as ydl:
        info=ydl.extract_info(validate(url),download=False)
    if not info or info.get("_type") in ("playlist","multi_video") or info.get("is_live"):
        raise ValueError("Selecione um vídeo individual.")
    thumb=info.get("thumbnail") or ""
    return json.dumps({"title":info.get("title") or "Vídeo","author":info.get("uploader") or info.get("channel") or "",
                       "duration":int(info.get("duration") or 0),"thumbnail":thumb if thumb.startswith("https://") else "",
                       "formats":choices(info),"audio":audio_choices(info)})

def download(url,format_id,audio_id,folder,listener):
    root=pathlib.Path(folder).resolve()
    root.mkdir(parents=True,exist_ok=True)
    parts=[]
    for index, selected in enumerate([format_id]+([audio_id] if audio_id else [])):
        if not selected or len(selected)>200 or listener.cancelled():
            raise DownloadCancelled("Cancelado ou formato inválido")
        listener.stage("Baixando vídeo" if index==0 else "Baixando áudio")
        def hook(d):
            if listener.cancelled():
                raise DownloadCancelled("Cancelado")
            listener.progress(int(d.get("downloaded_bytes") or 0),int(d.get("total_bytes") or d.get("total_bytes_estimate") or 0),
                              float(d.get("speed") or 0),int(d.get("eta") or 0))
        def pick(ctx):
            for f in ctx.get("formats",[]):
                if str(f.get("format_id"))==selected and eligible(f):
                    if (index==1 and is_audio(f)) or (index==0 and f.get("ext")=="mp4" and f.get("vcodec")!="none"
                            and ((bool(audio_id) and is_video(f) and f.get("acodec")=="none") or
                                 (not audio_id and f.get("acodec")!="none"))):
                        yield f
                        return
            raise ValueError("Formato não está mais disponível. Analise o link novamente.")
        name="audio" if index else "video"
        opts=options()
        opts.update({"format":pick,"outtmpl":str(root/(name+".%(ext)s")),
                     "progress_hooks":[hook],"overwrites":True})
        with yt_dlp.YoutubeDL(opts) as ydl:
            ydl.extract_info(validate(url),download=True)
        files=[p for p in root.glob(name+".*") if p.suffix in (".mp4",".m4a") and p.stat().st_size>0]
        if len(files)!=1:
            raise ValueError("Arquivo incompleto.")
        parts.append(str(files[0]))
    if listener.cancelled():
        raise DownloadCancelled("Cancelado")
    return json.dumps(parts)


def download_audio(url,format_id,folder,listener):
    root=pathlib.Path(folder).resolve()
    root.mkdir(parents=True,exist_ok=True)
    listener.stage("Baixando áudio")
    def hook(d):
        if listener.cancelled():
            raise DownloadCancelled("Cancelado")
        listener.progress(int(d.get("downloaded_bytes") or 0),int(d.get("total_bytes") or d.get("total_bytes_estimate") or 0),
                          float(d.get("speed") or 0),int(d.get("eta") or 0))
    def pick(ctx):
        for f in ctx.get("formats",[]) or [ctx]:
            if str(f.get("format_id"))==format_id and eligible(f) and f.get("acodec") not in (None,"none"):
                yield f
                return
        raise ValueError("Áudio não está mais disponível. Analise novamente.")
    opts=options()
    opts.update({"format":pick,"outtmpl":str(root/"source.%(ext)s"),"progress_hooks":[hook],"overwrites":True})
    with yt_dlp.YoutubeDL(opts) as ydl:
        ydl.extract_info(validate(url),download=True)
    files=[p for p in root.glob("source.*") if p.suffix in (".mp4",".m4a",".webm",".opus",".mp3",".ogg",".aac") and p.stat().st_size>0]
    if len(files)!=1:
        raise ValueError("Áudio incompleto.")
    if listener.cancelled():
        raise DownloadCancelled("Cancelado")
    return str(files[0])
