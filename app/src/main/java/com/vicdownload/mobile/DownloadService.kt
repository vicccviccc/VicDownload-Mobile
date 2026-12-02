package com.vicdownload.mobile

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.atomic.AtomicBoolean

data class DownloadRequest(val url:String,val preview:Preview,val video:Format?,val mode:String,val bitrate:Int,val folder:String)
data class Transfer(val request:DownloadRequest?=null,val status:String="idle",val progress:Progress=Progress(),val saved:Saved?=null,val message:String="")
object Transfers {
    val state=MutableStateFlow(Transfer())
    val cancelled=AtomicBoolean(false)
    fun start(context:Context,request:DownloadRequest){
        check(state.value.status!="download")
        cancelled.set(false);state.value=Transfer(request,"download",Progress(stage="Preparando"))
        try{context.startForegroundService(Intent(context,DownloadService::class.java))}
        catch(e:Exception){state.value=Transfer(request,"error",message="Não foi possível iniciar o serviço de download.")}
    }
    fun cancel(){cancelled.set(true)}
    fun reset(){if(state.value.status!="download")state.value=Transfer()}
}
class DownloadService:Service(){
    private val scope=CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)
    private var job:Job?=null
    private var lock:PowerManager.WakeLock?=null
    private var lastUpdate=0L
    private val manager get()=getSystemService(NotificationManager::class.java)
    override fun onBind(intent:Intent?):IBinder?=null
    override fun onCreate(){
        super.onCreate()
        manager.createNotificationChannel(NotificationChannel("downloads","Downloads",NotificationManager.IMPORTANCE_LOW))
        manager.createNotificationChannel(NotificationChannel("results","Downloads concluídos",NotificationManager.IMPORTANCE_DEFAULT))
    }
    private fun pending(action:String):PendingIntent = PendingIntent.getService(this,2,Intent(this,DownloadService::class.java).setAction(action),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun notification(t:Transfer,finished:Boolean=false):Notification{
        val open=PendingIntent.getActivity(this,1,Intent(this,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val title=when(t.status){"done"->"Download concluído";"error"->"Erro no download";"cancelled"->"Download cancelado";else->"VicDownload"}
        val b=Notification.Builder(this,if(finished)"results" else "downloads").setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title).setContentText(if(finished)t.request?.preview?.title?:"" else t.progress.stage).setContentIntent(open).setOnlyAlertOnce(true).setOngoing(!finished).setAutoCancel(finished)
        if(!finished){
            val p=t.progress;val percent=if(p.total>0)(100.0*p.bytes/p.total).toInt().coerceIn(0,100) else 0
            b.setProgress(100,percent,p.total<=0).addAction(Notification.Action.Builder(null,"Cancelar",pending("cancel")).build())
        }
        return b.build()
    }
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
        if(intent?.action=="cancel"){Transfers.cancel();if(job==null)stopSelf();return START_NOT_STICKY}
        if(job!=null)return START_NOT_STICKY
        val t=Transfers.state.value;val request=t.request
        if(request==null||t.status!="download"){stopSelf();return START_NOT_STICKY}
        try{startForeground(41,notification(t),ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)}
        catch(e:Exception){Transfers.state.value=t.copy(status="error",message="Não foi possível iniciar o download em segundo plano.");stopSelf();return START_NOT_STICKY}
        lock=getSystemService(PowerManager::class.java).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"VicDownload:transfer").apply{acquire(6*60*60*1000L)}
        job=scope.launch{
            try{
                val item=withContext(Dispatchers.IO){Engine(application).download(request,Transfers.cancelled){p->
                    Transfers.state.value=Transfers.state.value.copy(progress=p)
                    val now=android.os.SystemClock.elapsedRealtime()
                    if(now-lastUpdate>700){lastUpdate=now;runCatching{manager.notify(41,notification(Transfers.state.value))}}
                }}
                val store=History(application);store.save(listOf(item)+store.load().take(99))
                Transfers.state.value=Transfers.state.value.copy(status="done",saved=item)
            }catch(e:Exception){
                val stopped=Transfers.cancelled.get()
                Transfers.state.value=Transfers.state.value.copy(status=if(stopped)"cancelled" else "error",message=if(stopped)"Download cancelado." else (e.message?:"Falha no download.").replace(Regex("https?://\\S+"),"[link]").take(350))
            }finally{
                releaseLock()
                stopForeground(STOP_FOREGROUND_REMOVE)
                runCatching{manager.notify(42,notification(Transfers.state.value,true))}
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }
    override fun onTimeout(startId:Int,fgsType:Int){
        Transfers.cancel();Transfers.state.value=Transfers.state.value.copy(status="error",message="Limite de execução em segundo plano do Android atingido.")
        releaseLock();stopForeground(STOP_FOREGROUND_REMOVE);stopSelf()
    }
    private fun releaseLock(){lock?.let{if(it.isHeld)it.release()};lock=null}
    override fun onDestroy(){if(Transfers.state.value.status=="download"){Transfers.cancel();Transfers.state.value=Transfers.state.value.copy(status="error",message="Download interrompido pelo sistema.")};releaseLock();scope.cancel();super.onDestroy()}
}
