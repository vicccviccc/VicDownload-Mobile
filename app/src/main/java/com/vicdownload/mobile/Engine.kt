package com.vicdownload.mobile
import android.app.Application
import android.content.ContentValues
import android.provider.MediaStore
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
data class Preview(val title:String,val author:String,val duration:Int,val thumbnail:String,val formats:List<Format>)
data class Progress(val bytes:Long=0,val total:Long=0,val speed:Double=0.0,val eta:Int=0,val stage:String="Baixando")
data class Saved(val url:String,val title:String,val platform:String,val quality:String,val uri:String,val size:Long,val date:Long)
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
        return Preview(j.getString("title"),j.getString("author"),j.getInt("duration"),j.getString("thumbnail"),formats)
    }
    fun download(url:String,p:Preview,f:Format,stopped:AtomicBoolean,report:(Progress)->Unit):Saved {
        val temp=File(app.cacheDir,"media-"+UUID.randomUUID()).apply{mkdirs()}
        try {
            val parts=JSONArray(module().callAttr("download",url,f.id,f.audioId,temp.absolutePath,DownloadListener(stopped,report)).toString())
            val result=if(parts.length()==2){
                report(Progress(stage="Unindo vídeo e áudio"))
                File(temp,"merged.mp4").also{Muxer.merge(File(parts.getString(0)),File(parts.getString(1)),it,stopped)}
            } else File(parts.getString(0))
            report(Progress(stage="Salvando arquivo"))
            check(!stopped.get()){"Cancelado"}
            val name=p.title.replace(Regex("[^\\p{L}\\p{N} ._-]"),"_").trim().take(100).ifBlank{"video"}+".mp4"
            val resolver=app.contentResolver
            val values=ContentValues().apply{
                put(MediaStore.MediaColumns.DISPLAY_NAME,name);put(MediaStore.MediaColumns.MIME_TYPE,"video/mp4")
                put(MediaStore.MediaColumns.RELATIVE_PATH,"Download/VicDownload");put(MediaStore.MediaColumns.IS_PENDING,1)
            }
            val uri=resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,values) ?: error("Destino indisponível")
            try {
                resolver.openOutputStream(uri)?.use{out->result.inputStream().use{input->
                    val buffer=ByteArray(128*1024)
                    while(true){check(!stopped.get()){"Cancelado"};val n=input.read(buffer);if(n<0)break;out.write(buffer,0,n)}
                }} ?: error("Destino indisponível")
                check(!stopped.get()){"Cancelado"}
                resolver.update(uri,ContentValues().apply{put(MediaStore.MediaColumns.IS_PENDING,0)},null,null)
                return Saved(url,p.title,platformOf(url)?:"",f.label,uri.toString(),result.length(),System.currentTimeMillis())
            }catch(e:Exception){resolver.delete(uri,null,null);throw e}
        }finally{temp.deleteRecursively()}
    }
}
class History(app:Application){
    private val prefs=app.getSharedPreferences("vicdownload",0)
    fun load():List<Saved> = runCatching{
        val a=JSONArray(prefs.getString("history","[]")?:"[]")
        (0 until a.length()).map{i->val o=a.getJSONObject(i);Saved(o.getString("url"),o.getString("title"),o.getString("platform"),o.getString("quality"),o.getString("uri"),o.getLong("size"),o.getLong("date"))}
    }.getOrDefault(emptyList())
    fun save(items:List<Saved>){val a=JSONArray();items.take(100).forEach{x->a.put(JSONObject().put("url",x.url).put("title",x.title).put("platform",x.platform).put("quality",x.quality).put("uri",x.uri).put("size",x.size).put("date",x.date))};prefs.edit().putString("history",a.toString()).apply()}
    var quality:Int
        get()=prefs.getInt("quality",1080)
        set(v){prefs.edit().putInt("quality",v).apply()}
}
