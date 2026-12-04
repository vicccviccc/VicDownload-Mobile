package com.vicdownload.mobile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.semantics.Role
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
    val folderPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()){uri->
        if(uri!=null)runCatching{
            ctx.contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            m.chooseFolder(uri.toString())
        }.onFailure{android.widget.Toast.makeText(ctx,"Não foi possível acessar a pasta",android.widget.Toast.LENGTH_SHORT).show()}
    }
    val notifications=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){m.start()}
    fun startDownload(){
        if(android.os.Build.VERSION.SDK_INT>=33 && ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)
            notifications.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        else m.start()
    }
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
        bottomBar={Row(Modifier.fillMaxWidth().background(Color(0xFF101116)).navigationBarsPadding().padding(vertical=8.dp).selectableGroup(),horizontalArrangement=Arrangement.SpaceEvenly){
            names.forEachIndexed{i,name->
                val interactions=remember{MutableInteractionSource()}
                val selected=m.tab==i
                Column(Modifier.weight(1f).heightIn(min=56.dp).selectable(
                    selected=selected,interactionSource=interactions,indication=null,role=Role.Tab,onClick={m.tab=i}
                ),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)){
                    Box(Modifier.size(54.dp,28.dp).clip(RoundedCornerShape(20.dp))
                        .background(if(selected)Soft else Color.Transparent)
                        .indication(interactions,ripple(bounded=false,radius=32.dp,color=Accent)),
                        contentAlignment=Alignment.Center){Glyph(icons[i],18,if(selected)Accent else Muted)}
                    Label(name,if(selected)Accent else Muted,11)
                }
            }
        }}
    ){padding->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().padding(horizontal=20.dp)){
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(16.dp)){
                when(m.tab){
                    0->{
                        if(m.status in listOf("download","done","cancelled")){
                            Heading(when(m.status){"done"->"Download concluído";"cancelled"->"Download cancelado";else->"Download em andamento"})
                            m.preview?.let{p->Panel{Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){Thumb(p.thumbnail,Modifier.size(88.dp,64.dp));Column{Label(p.title,Ink,15,true);Label((platformOf(m.url)?:"")+" · "+m.mode+" · "+(if(m.mode=="MP3")m.bitrate.toString()+" kbps" else m.selected?.label?:""))}}}}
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
                            if(m.status=="download")Label("O download continua em segundo plano.")
                            if(m.message.isNotBlank())Label(m.message)
                        }else{
                            Heading(if(m.preview!=null)"Opções de download" else "Novo download")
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
                                    Label("Plataformas suportadas",Ink,18,true)
                                    Label("Cole ou compartilhe o link de um vídeo.")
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
                                Row{Box(Modifier.weight(1f)){Label("Salvar como",Muted,12)};Label(if(m.mode=="MP3")"Somente áudio" else "Vídeo + áudio",Accent,12)}
                                Row(Modifier.fillMaxWidth().background(Field,RoundedCornerShape(8.dp)).padding(4.dp)){
                                    Box(Modifier.weight(1f).height(48.dp).background(if(m.mode=="MP4")Soft else Field,RoundedCornerShape(6.dp)).clickable{m.selectMode("MP4")},contentAlignment=Alignment.Center){Label("MP4",if(m.mode=="MP4")Accent else Muted,13,true)}
                                    Box(Modifier.weight(1f).height(48.dp).background(if(m.mode=="MP3")Soft else Field,RoundedCornerShape(6.dp)).clickable{m.selectMode("MP3")},contentAlignment=Alignment.Center){Label("MP3",if(m.mode=="MP3")Accent else Muted,13,true)}
                                }
                                if(m.mode=="MP3"){
                                    Label("Qualidade do áudio",Muted,12);Action(m.bitrate.toString()+" kbps",Modifier.fillMaxWidth()){sheet="audio"}
                                    if(p.audio==null)Label("Áudio indisponível para este conteúdo.",Red)
                                }else Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
                                    Column(Modifier.weight(1f)){Label("Qualidade",Muted,12);Action(m.selected?.resolution?:"Indisponível",Modifier.fillMaxWidth(),enabled=p.formats.isNotEmpty()){sheet="quality-current"}}
                                    Column(Modifier.weight(1f)){Label("FPS",Muted,12);Action(if(m.fpsChoice==0)"Automático" else m.fpsChoice.toString()+" FPS",Modifier.fillMaxWidth(),enabled=p.formats.isNotEmpty()){sheet="fps"}}
                                }
                                Panel(Modifier.clickable{sheet="folder"}){Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){Glyph("folder",21,Accent);Column(Modifier.weight(1f)){Label("Salvar em",Muted,11);Label(m.destination,Ink,13,true)};Glyph("chevron",18)}}
                                Label("As opções dependem do conteúdo original. Não aumentamos artificialmente a resolução ou FPS.",Muted,11)
                            }
                            if(m.message.isNotBlank())Label(m.message,if(m.status=="error")Red else Muted)
                        }
                    }
                    1->{
                        Heading("Downloads anteriores")
                        OutlinedTextField(value=m.filter,onValueChange={m.filter=it},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Label("Buscar no histórico")})
                        if(m.history.isEmpty())Panel{Glyph("history",32,Accent);Label("Nenhum download registrado",Ink,18,true)}
                        m.history.filter{m.filter.isBlank() || (it.title+" "+it.platform+" "+it.format).contains(m.filter,true)}.forEach{x->Panel{
                            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){Thumb(x.thumbnail,Modifier.size(64.dp));Column(Modifier.weight(1f)){Label(x.title,Ink,15,true);Label(x.platform+" · "+x.format+" · "+x.quality+" · "+(x.size/1048576)+" MB",Muted,11)}}
                            Row{Box(Modifier.weight(1f)){Label(DateFormat.getDateTimeInstance().format(Date(x.date)),Muted,11)};Label("✓ Concluído",Green,11)}
                            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                Action("Reusar",Modifier.weight(1f),enabled=!m.busy){m.importLink(x.url);m.selectMode(x.format);m.inspect()}
                                Action("Abrir",Modifier.weight(1f)){open(x.uri,if(x.format=="MP3")"audio/mpeg" else "video/mp4")}
                                Action("Remover",Modifier.weight(1f)){m.remove(x)}
                            }
                        }}
                    }
                    2->{
                        Heading("Preferências de download")
                        Label("DOWNLOADS",Accent,12)
                        Panel(Modifier.clickable{sheet="folder"}){Label("Pasta padrão",Ink);Label(m.destination,Muted,12)}
                        Panel(Modifier.clickable{sheet="default-format"}){Label("Formato",Ink);Label(m.mode,Muted,12)}
                        Panel(Modifier.clickable{sheet="default-audio"}){Label("Qualidade de áudio",Ink);Label(m.bitrate.toString()+" kbps",Muted,12)}
                        Panel(Modifier.clickable{sheet="quality"}){Label("Qualidade de vídeo",Ink);Label(m.quality.toString()+"p",Muted,12)}
                        Label("APLICATIVO",Accent,12);Panel{Label("Preferências",Ink);Label("Tema escuro · compartilhamento pelo Android")}
                        Label("MOTOR DE DOWNLOAD",Accent,12)
                        Panel{Label("yt-dlp · 2026.11.23",Ink);Label("QuickJS · FFmpeg · LAME");Action("Verificar atualização",Modifier.fillMaxWidth(),enabled=!m.checkingEngine){m.checkEngine()};if(m.engineCheck.isNotBlank())Label(m.engineCheck);Action("Versões do aplicativo",Modifier.fillMaxWidth()){open("https://github.com/vicccviccc/VicDownload-Mobile/releases")}}
                    }
                    3->{
                        Panel(color=Soft){Image(painterResource(R.drawable.ic_vicdownload),null,Modifier.size(64.dp));Heading("VicDownload Mobile");Label("Versão 0.2.1 · Alpha")}
                        Label("Aplicativo para baixar vídeos e áudios do YouTube, TikTok e Instagram.")
                        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("YouTube","TikTok","Instagram").forEach{Chip(it)}}
                        Panel{Label("Tecnologias",Ink,15,true);Label("Android: Kotlin + Jetpack Compose");Label("Motor experimental: Python + yt-dlp")}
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
                    "done"->{Action("Abrir arquivo",Modifier.fillMaxWidth(),primary=true){m.saved?.let{open(it.uri,if(it.format=="MP3")"audio/mpeg" else "video/mp4")}};Action("Novo download",Modifier.fillMaxWidth()){m.edit("")}}
                    "cancelled"->Action("Voltar",Modifier.fillMaxWidth(),primary=true){m.edit(m.url)}
                    "preview"->{}
                    else->if(m.preview!=null){
                        Action(if(m.mode=="MP3")"Baixar áudio" else "Download"+(m.selected?.size?.takeIf{it>0}?.let{" · ~"+(it/1048576)+" MB"}?:""),Modifier.fillMaxWidth(),primary=true,enabled=m.canDownload){startDownload()}
                        if(!m.canDownload)Action("Analisar novamente",Modifier.fillMaxWidth()){m.inspect()} else Action("Cancelar",Modifier.fillMaxWidth()){m.edit("")}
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
                "audio","default-audio"->{Heading("Qualidade do áudio");listOf(128,192,320).forEach{n->Action(n.toString()+" kbps",Modifier.fillMaxWidth(),primary=m.bitrate==n){if(sheet=="default-audio")m.defaultBitrate(n) else m.selectBitrate(n);sheet=""}}}
                "default-format"->{Heading("Formato padrão");listOf("MP4","MP3").forEach{value->Action(value,Modifier.fillMaxWidth(),primary=m.mode==value){m.defaultMode(value);sheet=""}}}
                "folder"->{Heading("Salvar em");Label(m.destination);Action("Escolher pasta",Modifier.fillMaxWidth(),enabled=!m.busy){sheet="";folderPicker.launch(null)};Action("Usar pasta padrão",Modifier.fillMaxWidth(),enabled=!m.busy){m.chooseFolder("");sheet=""}}
                "quality-current"->{Heading("Qualidade do vídeo");Label("Resoluções disponíveis no conteúdo.");m.preview?.formats?.map{it.height}?.distinct()?.forEach{q->Action(if(q>0)q.toString()+"p" else "Original",Modifier.fillMaxWidth(),primary=m.selected?.height==q){m.chooseQuality(q);sheet=""}}}
                "fps"->{Heading("Quadros por segundo");Label("Disponível conforme a resolução selecionada.");val fs=m.preview?.formats.orEmpty().filter{it.height==m.selected?.height};listOf(0,30,60).forEach{n->Action(if(n==0)"Automático" else n.toString()+" FPS",Modifier.fillMaxWidth(),primary=m.fpsChoice==n,enabled=fs.any{m.fpsMatches(it,n)}){m.chooseFps(n);sheet=""}}}
                "quality"->{Heading("Qualidade padrão");listOf(2160,1440,1080,720,480,360).forEach{q->Action(q.toString()+"p",Modifier.fillMaxWidth(),primary=m.quality==q){m.setDefault(q);sheet=""}}}
            }
            Action("Fechar",Modifier.fillMaxWidth()){sheet=""}
        }
    }
}
