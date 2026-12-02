package com.vicdownload.mobile
import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

class MobileModel(app:Application):AndroidViewModel(app){
    private val engine=Engine(app);private val store=History(app)
    var url by mutableStateOf("")
    var preview by mutableStateOf<Preview?>(null)
    var selected by mutableStateOf<Format?>(null)
    var fpsChoice by mutableIntStateOf(0)
    var status by mutableStateOf("idle")
    var message by mutableStateOf("")
    var progress by mutableStateOf(Progress())
    var saved by mutableStateOf<Saved?>(null)
    var history by mutableStateOf(store.load())
    var quality by mutableIntStateOf(store.quality)
    var tab by mutableIntStateOf(0)
    var mode by mutableStateOf(store.mode)
    var bitrate by mutableIntStateOf(store.bitrate)
    var folder by mutableStateOf(store.folder)
    var filter by mutableStateOf("")
    var engineCheck by mutableStateOf("")
    var checkingEngine by mutableStateOf(false)
    val canDownload get()=if(mode=="MP3")preview?.audio!=null else selected!=null
    val destination get()=if(folder.isBlank())"Downloads / VicDownload" else runCatching{android.provider.DocumentsContract.getTreeDocumentId(android.net.Uri.parse(folder)).substringAfter(':').ifBlank{"Pasta selecionada"}}.getOrDefault("Pasta selecionada")
    init{
        viewModelScope.launch{
            Transfers.state.collect{t->
                val request=t.request ?: return@collect
                if(status=="preview")return@collect
                if(t.status=="download" || status=="download" || (url.isBlank() && t.status!="idle")){
                    url=request.url;preview=request.preview;selected=request.video;mode=request.mode;bitrate=request.bitrate
                    status=t.status;progress=t.progress;message=t.message;saved=t.saved
                    if(t.status=="done")history=store.load()
                }
            }
        }
    }
    val busy get()=status=="preview" || status=="download"
    fun edit(s:String){if(busy)return;Transfers.reset();url=s;preview=null;selected=null;fpsChoice=0;status="idle";message="";saved=null}
    fun importLink(s:String){if(busy)return;val candidate=Regex("https://[^\\s<>]+").findAll(s).map{it.value.trimEnd('.',',',')')}.firstOrNull{platformOf(it)!=null};edit(candidate?:s.trim());tab=0}
    fun inspect(){
        if(busy)return
        val link=url.trim()
        if(platformOf(link)==null){status="error";message="Use um link HTTPS do YouTube, TikTok ou Instagram.";return}
        status="preview";message="";preview=null;selected=null
        viewModelScope.launch{
            try{val p=withContext(Dispatchers.IO){engine.preview(link)};preview=p;selected=p.formats.firstOrNull{it.height<=quality}?:p.formats.firstOrNull();fpsChoice=0;status="ready";if(selected==null && p.audio==null)message="Nenhum formato compatível foi retornado. Tente outro vídeo ou analise novamente."}
            catch(e:Exception){status="error";message="Não foi possível obter as informações. "+detail(e)}
        }
    }
    fun start(){
        val p=preview?:return
        if(busy||!canDownload)return
        saved=null;message="";progress=Progress(stage="Preparando");status="download";tab=0
        Transfers.start(getApplication<Application>(),DownloadRequest(url.trim(),p,selected,mode,bitrate,folder))
    }
    fun selectMode(value:String){if(!busy && value in listOf("MP4","MP3")){mode=value;message=""}}
    fun selectBitrate(value:Int){if(!busy && value in listOf(128,192,320))bitrate=value}
    fun defaultMode(value:String){selectMode(value);store.mode=value}
    fun defaultBitrate(value:Int){selectBitrate(value);store.bitrate=value}
    fun chooseFolder(value:String){if(!busy){folder=value;store.folder=value}}
    fun checkEngine(){
        if(checkingEngine)return
        checkingEngine=true;engineCheck="Verificando…"
        viewModelScope.launch{
            engineCheck=withContext(Dispatchers.IO){
                runCatching{
                    val c=(java.net.URL("https://api.github.com/repos/yt-dlp/yt-dlp/releases/latest").openConnection() as java.net.HttpURLConnection)
                    c.connectTimeout=8000;c.readTimeout=8000;c.setRequestProperty("Accept","application/vnd.github+json")
                    c.setRequestProperty("User-Agent","VicDownload-Mobile")
                    try{
                        check(c.responseCode==200)
                        val tag=org.json.JSONObject(c.inputStream.bufferedReader().use{it.readText()}).getString("tag_name")
                        if(tag=="2026.11.23")"Motor atualizado: "+tag else "Versão disponível: "+tag+". Atualize pelo APK oficial quando publicado."
                    }finally{c.disconnect()}
                }.getOrElse{"Não foi possível verificar a versão do motor."}
            }
            checkingEngine=false
        }
    }
    private fun detail(e:Exception):String = (e.message ?: "Verifique a conexão.").replace(Regex("https?://\\S+"),"[link]").take(350)
    fun chooseQuality(q:Int){val fs=preview?.formats.orEmpty().filter{it.height==q};selected=fs.firstOrNull{fpsChoice!=0 && fpsMatches(it,fpsChoice)}?:fs.firstOrNull();if(selected==null || !fpsMatches(selected!!,fpsChoice))fpsChoice=0}
    fun fpsMatches(f:Format,n:Int)=n==0 || kotlin.math.abs(f.fps-n)<1.5
    fun chooseFps(n:Int){val h=selected?.height?:return;val fs=preview?.formats.orEmpty().filter{it.height==h};val found=fs.firstOrNull{fpsMatches(it,n)}?:return;selected=found;fpsChoice=n}
    fun cancel(){if(status=="download"){Transfers.cancel();message="Cancelando…"}}
    fun setDefault(q:Int){quality=q;store.quality=q}
    fun remove(x:Saved){history=history.filterNot{it==x};store.save(history)}
    fun clear(){history=emptyList();store.save(history)}
}
