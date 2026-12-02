package com.vicdownload.mobile
import android.app.Application
import android.content.ContentValues
import android.provider.MediaStore
import android.provider.DocumentsContract
import android.net.Uri
import java.util.concurrent.TimeUnit
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import java.io.File
import java.net.URI
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import org.json.JSONArray
import org.json.JSONObject

data class Format(val id:String,val height:Int,val fps:Double,val size:Long,val audioId:String="") {
    val resolution get() = if(height>0) height.toString()+"p" else "Original"
    val label get() = resolution+if(fps>0) " · "+fps.toInt()+" FPS" else ""
}
data class AudioFormat(val id:String,val size:Long)
data class Preview(val title:String,val author:String,val duration:Int,val thumbnail:String,val formats:List<Format>,val audio:AudioFormat?=null)
data class Progress(val bytes:Long=0,val total:Long=0,val speed:Double=0.0,val eta:Int=0,val stage:String="Baixando")
data class Saved(val url:String,val title:String,val platform:String,val quality:String,val uri:String,val size:Long,val date:Long,val format:String="MP4",val thumbnail:String="")
fun platformOf(input:String):String? = runCatching {
    val u=URI(input.trim())
    if(u.scheme!="https" || u.userInfo!=null || (u.port!=-1 && u.port!=443)) return null
    val host=u.host?.lowercase() ?: return null
    fun match(d:String)=host==d || host.endsWith("."+d)
    when { match("youtube.com") || match("youtu.be")->"YouTube";match("tiktok.com")->"TikTok";match("instagram.com")->"Instagram";else->null }
}.getOrNull()
class DownloadListener(private val stopped:AtomicBoolean,private val report:(Progress)->Unit) {
    private var current="Baixando"
    fun cancelled()=stopped.get()
    fun stage(value:String){current=value;report(Progress(stage=value))}
    fun progress(bytes:Long,total:Long,speed:Double,eta:Int)=report(Progress(bytes,total,speed,eta,current))
}
class Engine(private val app:Application) {
    private fun module():com.chaquo.python.PyObject {
        synchronized(Python::class.java){if(!Python.isStarted()) Python.start(AndroidPlatform(app))}
        return Python.getInstance().getModule("engine").also { it.callAttr("configure",File(app.applicationInfo.nativeLibraryDir,"libvicqjs.so").absolutePath) }
    }
    fun preview(url:String):Preview {
        val j=JSONObject(module().callAttr("preview",url).toString());val a=j.getJSONArray("formats")
        val formats=(0 until a.length()).map { i-> val x=a.getJSONObject(i);Format(x.getString("id"),x.getInt("height"),x.getDouble("fps"),x.getLong("size"),x.optString("audio_id")) }.distinctBy{it.id}.sortedWith(compareByDescending<Format>{it.height}.thenByDescending{it.fps})
        val a0=j.optJSONArray("audio")?.optJSONObject(0)
        return Preview(j.getString("title"),j.getString("author"),j.getInt("duration"),j.getString("thumbnail"),formats,a0?.let{AudioFormat(it.getString("id"),it.getLong("size"))})
    }
    fun download(request:DownloadRequest,stopped:AtomicBoolean,report:(Progress)->Unit):Saved {
        val url=request.url;val p=request.preview;val f=request.video
        val temp=File(app.cacheDir,"media-"+UUID.randomUUID()).apply{mkdirs()}
        val audio=request.mode=="MP3"
        try {
            val result=if(audio){
                val source=File(module().callAttr("download_audio",url,requireNotNull(p.audio).id,temp.absolutePath,DownloadListener(stopped,report)).toString())
                report(Progress(stage="Convertendo para MP3"))
                File(temp,"audio.mp3").also{convert(source,it,request.bitrate,stopped)}
            }else{
                requireNotNull(f)
                val parts=JSONArray(module().callAttr("download",url,f.id,f.audioId,temp.absolutePath,DownloadListener(stopped,report)).toString())
                if(parts.length()==2){
                    report(Progress(stage="Unindo vídeo e áudio"))
                    File(temp,"merged.mp4").also{Muxer.merge(File(parts.getString(0)),File(parts.getString(1)),it,stopped)}
                }else File(parts.getString(0))
            }
            report(Progress(stage="Salvando arquivo"))
            check(!stopped.get()){"Cancelado"}
            val ext=if(audio)"mp3" else "mp4"
            val mime=if(audio)"audio/mpeg" else "video/mp4"
            val name=p.title.replace(Regex("[^\\p{L}\\p{N} ._-]"),"_").trim().take(100).ifBlank{"download"}+"."+ext
            val resolver=app.contentResolver
            val tree=request.folder.takeIf{it.isNotBlank()}?.let(Uri::parse)
            val uri=if(tree!=null){
                val doc=DocumentsContract.buildDocumentUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree))
                DocumentsContract.createDocument(resolver,doc,mime,name)
            }else{
                val values=ContentValues().apply{
                    put(MediaStore.MediaColumns.DISPLAY_NAME,name);put(MediaStore.MediaColumns.MIME_TYPE,mime)
                    put(MediaStore.MediaColumns.RELATIVE_PATH,"Download/VicDownload");put(MediaStore.MediaColumns.IS_PENDING,1)
                }
                resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,values)
            } ?: error("Destino indisponível")
            try {
                resolver.openOutputStream(uri)?.use{out->result.inputStream().use{input->
                    val buffer=ByteArray(128*1024)
                    while(true){check(!stopped.get()){"Cancelado"};val n=input.read(buffer);if(n<0)break;out.write(buffer,0,n)}
                }} ?: error("Destino indisponível")
                check(!stopped.get()){"Cancelado"}
                if(tree==null) check(resolver.update(uri,ContentValues().apply{put(MediaStore.MediaColumns.IS_PENDING,0)},null,null)>0){"Não foi possível finalizar o arquivo"}
                return Saved(url,p.title,platformOf(url)?:"",if(audio)request.bitrate.toString()+" kbps" else requireNotNull(f).label,uri.toString(),result.length(),System.currentTimeMillis(),request.mode,p.thumbnail)
            }catch(e:Exception){
                runCatching{if(tree!=null)DocumentsContract.deleteDocument(resolver,uri) else resolver.delete(uri,null,null)}
                throw e
            }
        }finally{temp.deleteRecursively()}
    }
    private fun convert(input:File,output:File,bitrate:Int,stopped:AtomicBoolean){
        require(bitrate in listOf(128,192,320))
        val binary=File(app.applicationInfo.nativeLibraryDir,"libvicffmpeg.so")
        check(binary.canExecute()){"FFmpeg indisponível"}
        val log=File(output.parentFile,"conversion.log")
        val process=ProcessBuilder(binary.absolutePath,"-nostdin","-hide_banner","-loglevel","error","-y","-i",input.absolutePath,
            "-map","0:a:0","-vn","-sn","-dn","-map_metadata","-1","-c:a","libmp3lame","-b:a",bitrate.toString()+"k","-ar","44100","-ac","2",output.absolutePath)
            .redirectErrorStream(true).redirectOutput(log).start()
        try{
            while(!process.waitFor(200,TimeUnit.MILLISECONDS))check(!stopped.get()){"Cancelado"}
            check(!stopped.get()){"Cancelado"}
            check(process.exitValue()==0 && output.isFile && output.length()>0){"Falha na conversão MP3"}
        }finally{if(process.isAlive){process.destroyForcibly();process.waitFor(2,TimeUnit.SECONDS)}}
    }
}
class History(app:Application){
    private val prefs=app.getSharedPreferences("vicdownload",0)
    fun load():List<Saved> = runCatching{
        val a=JSONArray(prefs.getString("history","[]")?:"[]")
        (0 until a.length()).map{i->val o=a.getJSONObject(i);Saved(o.getString("url"),o.getString("title"),o.getString("platform"),o.getString("quality"),o.getString("uri"),o.getLong("size"),o.getLong("date"),o.optString("format","MP4"),o.optString("thumbnail"))}
    }.getOrDefault(emptyList())
    fun save(items:List<Saved>){val a=JSONArray();items.take(100).forEach{x->a.put(JSONObject().put("url",x.url).put("title",x.title).put("platform",x.platform).put("quality",x.quality).put("uri",x.uri).put("size",x.size).put("date",x.date).put("format",x.format).put("thumbnail",x.thumbnail))};prefs.edit().putString("history",a.toString()).apply()}
    var folder:String
        get()=prefs.getString("folder","")?:""
        set(v){prefs.edit().putString("folder",v).apply()}
    var mode:String
        get()=prefs.getString("mode","MP4")?:"MP4"
        set(v){prefs.edit().putString("mode",v).apply()}
    var bitrate:Int
        get()=prefs.getInt("bitrate",192)
        set(v){prefs.edit().putInt("bitrate",v).apply()}
    var quality:Int
        get()=prefs.getInt("quality",1080)
        set(v){prefs.edit().putInt("quality",v).apply()}
}
