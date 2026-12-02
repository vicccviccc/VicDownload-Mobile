package com.vicdownload.mobile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import java.text.DateFormat
import java.util.Date

private val Bg=Color(0xFF15161C)
private val Card=Color(0xFF1C1D25)
private val Soft=Color(0xFF292238)
private val Field=Color(0xFF14151B)
private val Line=Color(0xFF2E303B)
private val Accent=Color(0xFFBEA6FF)
private val Ink=Color(0xFFF4F2FA)
private val Muted=Color(0xFFA6A6B8)
private val Green=Color(0xFF8ED7B0)
private val Red=Color(0xFFF4A0A0)

class MainActivity:ComponentActivity(){
    private var shared by mutableStateOf("")
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle=SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),navigationBarStyle=SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        shared=incoming(intent)
        setContent{MaterialTheme(colorScheme=darkColorScheme(primary=Accent,onPrimary=Bg,background=Bg,surface=Card,onSurface=Ink)){Mobile(shared){shared=""}}}
    }
    override fun onNewIntent(intent:Intent){super.onNewIntent(intent);shared=incoming(intent)}
    private fun incoming(intent:Intent)=if(intent.action==Intent.ACTION_SEND)intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty() else ""
}
@Composable private fun Label(s:String,color:Color=Muted,size:Int=13,bold:Boolean=false){
    Text(s,color=color,fontSize=size.sp,fontWeight=if(bold)FontWeight.SemiBold else FontWeight.Normal,lineHeight=(size*1.4).sp)
}
@Composable private fun Heading(s:String)=Label(s,Ink,26,true)
@Composable private fun Glyph(name:String,size:Int=20,tint:Color?=null){
    val ctx=LocalContext.current
    val loader=remember(ctx){ImageLoader.Builder(ctx).components{add(SvgDecoder.Factory())}.build()}
    AsyncImage(model="file:///android_asset/icons/$name.svg",imageLoader=loader,contentDescription=null,modifier=Modifier.size(size.dp),colorFilter=tint?.let{ColorFilter.tint(it)})
}
@Composable private fun Action(s:String,mod:Modifier=Modifier,primary:Boolean=false,enabled:Boolean=true,onClick:()->Unit){
    Button(onClick=onClick,enabled=enabled,modifier=mod.heightIn(min=48.dp),shape=RoundedCornerShape(8.dp),
        colors=ButtonDefaults.buttonColors(containerColor=if(primary)Accent else Color(0xFF242630),contentColor=if(primary)Bg else Ink,disabledContainerColor=Card,disabledContentColor=Muted),contentPadding=PaddingValues(8.dp)){
        Text(s,fontSize=13.sp,fontWeight=FontWeight.SemiBold)
    }
}
@Composable private fun Panel(mod:Modifier=Modifier,color:Color=Card,content:@Composable ColumnScope.()->Unit){
    Column(mod.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(color).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)
}
@Composable private fun Chip(s:String){Box(Modifier.clip(RoundedCornerShape(7.dp)).background(Soft).padding(horizontal=9.dp,vertical=5.dp)){Label(s,Accent,11,true)}}
@Composable private fun Thumb(url:String,mod:Modifier){
    if(url.startsWith("https://"))AsyncImage(model=url,contentDescription="Miniatura",contentScale=ContentScale.Crop,modifier=mod.clip(RoundedCornerShape(8.dp)).background(Soft))
    else Box(mod.clip(RoundedCornerShape(8.dp)).background(Soft),contentAlignment=Alignment.Center){Glyph("download",24,Accent)}
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun Mobile(shared:String,m:MobileModel=viewModel(),consume:()->Unit){
    val clipboard=LocalClipboardManager.current
    val ctx=LocalContext.current
    var sheet by remember{mutableStateOf("")}
    var clear by remember{mutableStateOf(false)}
    LaunchedEffect(shared){if(shared.isNotBlank()){m.importLink(shared);consume()}}
    val names=listOf("Novo","Histórico","Ajustes","Sobre")
    val icons=listOf("plus","history","settings","info")
    val titles=listOf("VicDownload","Histórico","Configurações","Sobre")
    fun open(uri:String,mime:String?=null){runCatching{ctx.startActivity(Intent(Intent.ACTION_VIEW).apply{if(mime==null)data=Uri.parse(uri) else setDataAndType(Uri.parse(uri),mime);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)})}}
    Scaffold(containerColor=Bg,contentWindowInsets=WindowInsets.safeDrawing,
        topBar={Row(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).padding(horizontal=20.dp,vertical=14.dp),verticalAlignment=Alignment.CenterVertically){
            Image(painterResource(R.drawable.ic_vicdownload),null,Modifier.size(32.dp));Spacer(Modifier.width(10.dp))
            Text(titles[m.tab],Modifier.weight(1f),fontSize=18.sp,fontWeight=FontWeight.SemiBold,color=Ink)
            if(m.tab==0)Chip("MOBILE") else Glyph(icons[m.tab],20,Accent)
        }},
        bottomBar={Row(Modifier.fillMaxWidth().background(Color(0xFF101116)).navigationBarsPadding().padding(vertical=8.dp),horizontalArrangement=Arrangement.SpaceEvenly){
            names.forEachIndexed{i,name->Column(Modifier.weight(1f).heightIn(min=56.dp).clickable{m.tab=i},horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)){
                Box(Modifier.size(54.dp,28.dp).clip(RoundedCornerShape(20.dp)).background(if(m.tab==i)Soft else Color.Transparent),contentAlignment=Alignment.Center){Glyph(icons[i],18,if(m.tab==i)Accent else Muted)}
                Label(name,if(m.tab==i)Accent else Muted,11)
            }}
        }}
    ){padding->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().padding(horizontal=20.dp)){
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(16.dp)){
                when(m.tab){
                    0->{
                        if(m.status in listOf("download","done","cancelled")){
                            Heading(when(m.status){"done"->"Tudo salvo.";"cancelled"->"Download cancelado.";else->"Quase no seu bolso."})
                            m.preview?.let{p->Panel{Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){Thumb(p.thumbnail,Modifier.size(88.dp,64.dp));Column{Label(p.title,Ink,15,true);Label((platformOf(m.url)?:"")+" · MP4 · "+(m.selected?.label?:""))}}}}
                            Panel{
                                val p=m.progress
                                val ratio=if(p.total>0)(p.bytes.toDouble()/p.total).toFloat().coerceIn(0f,1f) else 0f
                                Row(verticalAlignment=Alignment.CenterVertically){
                                    Column(Modifier.weight(1f)){Label(when(m.status){"done"->"CONCLUÍDO";"cancelled"->"CANCELADO";else->"EM ANDAMENTO"},Accent,11);Label(when(m.status){"done"->"Arquivo salvo";"cancelled"->"Interrompido";else->p.stage},Ink,13,true)}
                                    Label(if(m.status=="done")"100%" else if(p.total>0)(ratio*100).toInt().toString()+"%" else "—",Accent,32,true)
                                }
                                if(p.total>0||m.status=="done") LinearProgressIndicator(progress={if(m.status=="done")1f else ratio},modifier=Modifier.fillMaxWidth(),color=Accent,trackColor=Line)
                                else LinearProgressIndicator(Modifier.fillMaxWidth(),color=Accent,trackColor=Line)
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                                    Column{Label((p.bytes/1048576).toString()+" MB",Ink);Label("Arquivo",Muted,11)}
                                    Column{Label("%.1f MB/s".format(p.speed/1048576),Ink);Label("Velocidade",Muted,11)}
                                    Column{Label(p.eta.toString()+" s",Ink);Label("Restante",Muted,11)}
                                }
                            }
                            if(m.status=="download")Label("Mantenha o aplicativo aberto nesta versão de teste.")
                            if(m.message.isNotBlank())Label(m.message)
                        }else{
                            Heading(if(m.preview!=null)"Pronto para salvar." else "Seu conteúdo.\nNo seu ritmo.")
                            if(m.preview==null)Label("Vídeos e áudios que vão com você.")
                            Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
                                Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.weight(1f)){Label("Link do conteúdo",Muted,12)};platformOf(m.url)?.let{Chip(it)}}
                                OutlinedTextField(value=m.url,onValueChange=m::edit,enabled=!m.busy,modifier=Modifier.fillMaxWidth(),singleLine=true,leadingIcon={Glyph("link",20)},placeholder={Label("Cole um link para começar")},shape=RoundedCornerShape(10.dp),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Accent,unfocusedBorderColor=Line,focusedContainerColor=Field,unfocusedContainerColor=Field))
                                Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                                    Action("Colar link",Modifier.weight(1f),enabled=!m.busy){clipboard.getText()?.text?.let(m::importLink)}
                                    Action("Importar link",Modifier.weight(1f),enabled=!m.busy){sheet="import"}
                                }
                            }
                            if(m.status=="preview"){Panel{CircularProgressIndicator(color=Accent);Label("Obtendo informações…",Ink)}}
                            val p=m.preview
                            if(p==null&&m.status!="preview"){
                                Panel{Box(Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(Soft),contentAlignment=Alignment.Center){Glyph("download",32,Accent)}
                                    Label("Um link. Muitas possibilidades.",Ink,18,true)
                                    Label("Cole um endereço ou compartilhe direto de outro aplicativo.")
                                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("YouTube","TikTok","Instagram").forEach{Chip(it)}}
                                }
                                Label("Somente conteúdos próprios ou com permissão para baixar.",Muted,12)
                            }
                            if(p!=null){
                                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Card)){
                                    Thumb(p.thumbnail,Modifier.fillMaxWidth().height(112.dp))
                                    Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                                        Label(p.title,Ink,15,true);Label(p.author+" · "+(p.duration/60)+":"+(p.duration%60).toString().padStart(2,'0')+" · "+platformOf(m.url),Muted,12)
                                    }
                                }
                                Row{Box(Modifier.weight(1f)){Label("Salvar como",Muted,12)};Label("Vídeo + áudio",Accent,12)}
                                Row(Modifier.fillMaxWidth().background(Field,RoundedCornerShape(8.dp)).padding(4.dp)){
                                    Box(Modifier.weight(1f).height(40.dp).background(Soft,RoundedCornerShape(6.dp)),contentAlignment=Alignment.Center){Label("MP4",Accent,13,true)}
                                    Box(Modifier.weight(1f).height(40.dp).clickable{sheet="mp3"},contentAlignment=Alignment.Center){Label("MP3 · em breve",Muted,12)}
                                }
                                Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
                                    Column(Modifier.weight(1f)){Label("Qualidade",Muted,12);Action(m.selected?.resolution?:"Indisponível",Modifier.fillMaxWidth(),enabled=p.formats.isNotEmpty()){sheet="quality-current"}}
                                    Column(Modifier.weight(1f)){Label("FPS",Muted,12);Action(if(m.fpsChoice==0)"Automático" else m.fpsChoice.toString()+" FPS",Modifier.fillMaxWidth(),enabled=p.formats.isNotEmpty()){sheet="fps"}}
                                }
                                Panel{Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){Glyph("folder",21,Accent);Column{Label("Salvar em",Muted,11);Label("Downloads / VicDownload",Ink,13,true)}}}
                                Label("As opções dependem do conteúdo original. Não aumentamos artificialmente a resolução ou FPS.",Muted,11)
                            }
                            if(m.message.isNotBlank())Label(m.message,if(m.status=="error")Red else Muted)
                        }
                    }
                    1->{
                        Heading("Seu acervo, sempre perto.");Label("Seu histórico de conteúdo offline")
                        if(m.history.isEmpty())Panel{Glyph("history",32,Accent);Label("Nenhum download ainda.",Ink,18,true);Label("Seus arquivos aparecerão aqui.")}
                        m.history.forEach{x->Panel{
                            Label(x.title,Ink,15,true);Label(x.platform+" · MP4 · "+x.quality+" · "+(x.size/1048576)+" MB",Muted,11)
                            Row{Box(Modifier.weight(1f)){Label(DateFormat.getDateTimeInstance().format(Date(x.date)),Muted,11)};Label("✓ Concluído",Green,11)}
                            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                Action("Reusar",Modifier.weight(1f),enabled=!m.busy){m.importLink(x.url)}
                                Action("Abrir",Modifier.weight(1f)){open(x.uri,"video/mp4")}
                                Action("Remover",Modifier.weight(1f)){m.remove(x)}
                            }
                        }}
                    }
                    2->{
                        Heading("Do seu jeito.");Label("Suas escolhas, nos próximos downloads.")
                        Label("DOWNLOADS",Accent,12)
                        Panel{Label("Pasta padrão",Ink);Label("Downloads / VicDownload",Muted,12)}
                        Panel{Label("Formato padrão",Ink);Label("MP4",Muted,12)}
                        Panel(Modifier.clickable{sheet="quality"}){Label("Qualidade de vídeo",Ink);Label(m.quality.toString()+"p",Muted,12)}
                        Label("APLICATIVO",Accent,12);Panel{Label("Preferências",Ink);Label("Tema escuro · compartilhamento pelo Android")}
                        Label("MOTOR DE DOWNLOAD",Accent,12)
                        Panel{Label("yt-dlp · 2026.11.23",Ink);Label("Python via Chaquopy, QuickJS e união de faixas MP4 nativa. MP3 ainda não disponível.")}
                    }
                    3->{
                        Panel(color=Soft){Image(painterResource(R.drawable.ic_vicdownload),null,Modifier.size(64.dp));Heading("VicDownload Mobile");Label("Seu conteúdo. Onde você quiser.",Accent);Label("Versão 0.1.1 · Alpha")}
                        Label("Vídeos salvos com clareza e controle. Uma nova experiência Android, com a essência do VicDownload desktop.")
                        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("YouTube","TikTok","Instagram").forEach{Chip(it)}}
                        Panel{Label("Simples por fora. Potente por dentro.",Ink,15,true);Label("Android: Kotlin + Jetpack Compose");Label("Motor experimental: Python + yt-dlp")}
                        Label("CRÉDITOS",Accent,12);Label("Desenvolvido por Victor · VicDownload")
                        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                            Action("Repositório",Modifier.weight(1f)){open("https://github.com/vicccviccc/VicDownload-Mobile")}
                            Action("Licença",Modifier.weight(1f)){open("https://github.com/vicccviccc/VicDownload-Mobile/blob/main/LICENSE")}
                        }
                        Label("Baixe apenas conteúdos próprios, autorizados ou de uso permitido.")
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Column(Modifier.fillMaxWidth().padding(vertical=8.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
                if(m.tab==0)when(m.status){
                    "download"->Action("Cancelar download",Modifier.fillMaxWidth(),enabled=m.message.isBlank()){m.cancel()}
                    "done"->{Action("Abrir arquivo",Modifier.fillMaxWidth(),primary=true){m.saved?.let{open(it.uri,"video/mp4")}};Action("Novo download",Modifier.fillMaxWidth()){m.edit("")}}
                    "cancelled"->Action("Voltar",Modifier.fillMaxWidth(),primary=true){m.edit(m.url)}
                    "preview"->{}
                    else->if(m.preview!=null){
                        Action("Download"+(m.selected?.size?.takeIf{it>0}?.let{" · ~"+(it/1048576)+" MB"}?:""),Modifier.fillMaxWidth(),primary=true,enabled=m.selected!=null){m.start()}
                        if(m.selected==null)Action("Analisar novamente",Modifier.fillMaxWidth()){m.inspect()} else Action("Cancelar",Modifier.fillMaxWidth()){m.edit("")}
                    }else Action("Analisar link",Modifier.fillMaxWidth(),primary=true,enabled=m.url.isNotBlank()){m.inspect()}
                }
                if(m.tab==1&&m.history.isNotEmpty())Action("Limpar histórico",Modifier.fillMaxWidth()){clear=true}
            }
        }
    }
    if(clear)AlertDialog(onDismissRequest={clear=false},title={Text("Limpar seu histórico?")},text={Text("Os arquivos salvos no dispositivo não serão apagados.")},confirmButton={TextButton(onClick={m.clear();clear=false}){Text("Limpar")}},dismissButton={TextButton(onClick={clear=false}){Text("Manter")}})
    if(sheet.isNotBlank())ModalBottomSheet(onDismissRequest={sheet=""},containerColor=Card){
        Column(Modifier.fillMaxWidth().padding(20.dp).navigationBarsPadding().heightIn(max=520.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
            when(sheet){
                "import"->{Heading("Importar link");Label("No YouTube, TikTok ou Instagram, toque em Compartilhar e escolha VicDownload. Também é possível colar um link aqui.")}
                "mp3"->{Heading("MP3");Label("A conversão de áudio depende da integração do FFmpeg no Android. Não está disponível nesta versão.")}
                "quality-current"->{Heading("Qualidade do vídeo");Label("Resoluções disponíveis no conteúdo.");m.preview?.formats?.map{it.height}?.distinct()?.forEach{q->Action(if(q>0)q.toString()+"p" else "Original",Modifier.fillMaxWidth(),primary=m.selected?.height==q){m.chooseQuality(q);sheet=""}}}
                "fps"->{Heading("Quadros por segundo");Label("Disponível conforme a resolução selecionada.");val fs=m.preview?.formats.orEmpty().filter{it.height==m.selected?.height};listOf(0,30,60).forEach{n->Action(if(n==0)"Automático" else n.toString()+" FPS",Modifier.fillMaxWidth(),primary=m.fpsChoice==n,enabled=fs.any{m.fpsMatches(it,n)}){m.chooseFps(n);sheet=""}}}
                "quality"->{Heading("Qualidade padrão");listOf(2160,1440,1080,720,480,360).forEach{q->Action(q.toString()+"p",Modifier.fillMaxWidth(),primary=m.quality==q){m.setDefault(q);sheet=""}}}
            }
            Action("Fechar",Modifier.fillMaxWidth()){sheet=""}
        }
    }
}
