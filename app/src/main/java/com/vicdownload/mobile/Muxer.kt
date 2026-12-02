package com.vicdownload.mobile
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.File
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicBoolean

/** Junta H.264/H.265 e AAC sem recodificar. */
object Muxer {
    fun merge(video:File,audio:File,output:File,stopped:AtomicBoolean){
        val v=MediaExtractor();val a=MediaExtractor()
        var mux:MediaMuxer?=null
        try{
            v.setDataSource(video.absolutePath);a.setDataSource(audio.absolutePath)
            fun track(e:MediaExtractor,prefix:String):Int=(0 until e.trackCount).firstOrNull{
                e.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith(prefix)==true
            } ?: error("Faixa de mídia não encontrada")
            val vi=track(v,"video/");val ai=track(a,"audio/")
            val writer=MediaMuxer(output.absolutePath,MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            mux=writer
            val vf=v.getTrackFormat(vi);val af=a.getTrackFormat(ai)
            if(vf.containsKey(MediaFormat.KEY_ROTATION))writer.setOrientationHint(vf.getInteger(MediaFormat.KEY_ROTATION))
            val vt=writer.addTrack(vf);val at=writer.addTrack(af)
            v.selectTrack(vi);a.selectTrack(ai);writer.start()
            var buf=ByteBuffer.allocateDirect(1024*1024)
            val info=MediaCodec.BufferInfo()
            while(v.sampleTime>=0 || a.sampleTime>=0){
                check(!stopped.get()){"Cancelado"}
                val useVideo=a.sampleTime<0 || (v.sampleTime>=0 && v.sampleTime<=a.sampleTime)
                val e=if(useVideo)v else a
                val size=e.sampleSize
                check(size in 0..(64L*1024*1024)){"Amostra grande demais"}
                if(size>buf.capacity())buf=ByteBuffer.allocateDirect(size.toInt())
                buf.clear()
                val n=e.readSampleData(buf,0)
                check(n>=0){"Amostra incompleta"}
                info.set(0,n,e.sampleTime,if(e.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC!=0)MediaCodec.BUFFER_FLAG_KEY_FRAME else 0)
                buf.position(0);buf.limit(n)
                writer.writeSampleData(if(useVideo)vt else at,buf,info);e.advance()
            }
            writer.stop()
        }finally{mux?.release();v.release();a.release()}
    }
}
