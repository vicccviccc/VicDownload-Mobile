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
    private val stopped=AtomicBoolean(false)
    val busy get()=status=="preview" || status=="download"
    fun edit(s:String){if(busy)return;url=s;preview=null;selected=null;fpsChoice=0;status="idle";message="";saved=null}
    fun importLink(s:String){if(busy)return;val candidate=Regex("https://[^\\s<>]+").findAll(s).map{it.value.trimEnd('.',',',')')}.firstOrNull{platformOf(it)!=null};edit(candidate?:s.trim());tab=0}
    fun inspect(){
        if(busy)return
        val link=url.trim()
        if(platformOf(link)==null){status="error";message="Use um link HTTPS do YouTube, TikTok ou Instagram.";return}
        status="preview";message="";preview=null;selected=null
        viewModelScope.launch{
            try{val p=withContext(Dispatchers.IO){engine.preview(link)};preview=p;selected=p.formats.firstOrNull{it.height<=quality}?:p.formats.firstOrNull();fpsChoice=0;status="ready";if(selected==null)message="Nenhum formato compatível foi retornado. Tente outro vídeo ou analise novamente."}
            catch(e:Exception){status="error";message="Não foi possível obter as informações. "+detail(e)}
        }
    }
    fun start(){
        val p=preview?:return;val f=selected?:return;if(busy)return
        val link=url.trim();stopped.set(false);progress=Progress();saved=null;message="";status="download";tab=0
        viewModelScope.launch{
            try{val item=withContext(Dispatchers.IO){engine.download(link,p,f,stopped){value->viewModelScope.launch{progress=value}}};saved=item;history=listOf(item)+history.take(99);store.save(history);status="done"}
            catch(e:Exception){status=if(stopped.get())"cancelled" else "error";message=if(stopped.get())"Download cancelado." else "Não foi possível salvar o vídeo. "+detail(e)}
        }
    }
    private fun detail(e:Exception):String = (e.message ?: "Verifique a conexão.").replace(Regex("https?://\\S+"),"[link]").take(350)
    fun chooseQuality(q:Int){val fs=preview?.formats.orEmpty().filter{it.height==q};selected=fs.firstOrNull{fpsChoice!=0 && fpsMatches(it,fpsChoice)}?:fs.firstOrNull();if(selected==null || !fpsMatches(selected!!,fpsChoice))fpsChoice=0}
    fun fpsMatches(f:Format,n:Int)=n==0 || kotlin.math.abs(f.fps-n)<1.5
    fun chooseFps(n:Int){val h=selected?.height?:return;val fs=preview?.formats.orEmpty().filter{it.height==h};val found=fs.firstOrNull{fpsMatches(it,n)}?:return;selected=found;fpsChoice=n}
    fun cancel(){if(status=="download"){stopped.set(true);message="Cancelando…"}}
    fun setDefault(q:Int){quality=q;store.quality=q}
    fun remove(x:Saved){history=history.filterNot{it==x};store.save(history)}
    fun clear(){history=emptyList();store.save(history)}
}
