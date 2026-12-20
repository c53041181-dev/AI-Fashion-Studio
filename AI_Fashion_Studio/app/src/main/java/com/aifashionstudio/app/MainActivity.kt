package com.aifashionstudio.app

import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudioScreen() }
    }
}

private enum class Lang { RU, EN, ZH }

@Composable
private fun StudioScreen() {
    var lang by remember { mutableStateOf(Lang.RU) }
    var photo by remember { mutableStateOf<Uri?>(null) }
    var pose by remember { mutableIntStateOf(0) }
    var outfit by remember { mutableIntStateOf(0) }
    var prompt by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { photo = it }

    val title = when(lang) { Lang.RU -> "Виртуальная примерочная и фотостудия"; Lang.EN -> "Virtual fitting room & photo studio"; Lang.ZH -> "虚拟试衣与摄影工作室" }
    val upload = when(lang) { Lang.RU -> "Загрузить фотографию"; Lang.EN -> "Upload a photo"; Lang.ZH -> "上传照片" }
    val poseTitle = when(lang) { Lang.RU -> "Выбери позу"; Lang.EN -> "Choose a pose"; Lang.ZH -> "选择姿势" }
    val outfitTitle = when(lang) { Lang.RU -> "Стиль одежды"; Lang.EN -> "Outfit style"; Lang.ZH -> "服装风格" }
    val promptTitle = when(lang) { Lang.RU -> "Опиши желаемый результат"; Lang.EN -> "Describe your desired result"; Lang.ZH -> "描述你想要的效果" }
    val hint = when(lang) { Lang.RU -> "Например: сидит на стуле, ноги скрещены, чёрное платье…"; Lang.EN -> "Example: sitting on a chair, legs crossed, black dress…"; Lang.ZH -> "例如：坐在椅子上，双腿交叉，穿黑色连衣裙……" }
    val create = when(lang) { Lang.RU -> "Создать фото"; Lang.EN -> "Create photo"; Lang.ZH -> "生成照片" }
    val poses = when(lang) { Lang.RU -> listOf("Стоя", "Сидя на стуле", "Идёт", "У стены", "По описанию"); Lang.EN -> listOf("Standing", "Sitting", "Walking", "By a wall", "Custom"); Lang.ZH -> listOf("站立", "坐姿", "行走", "靠墙", "自定义") }
    val outfits = when(lang) { Lang.RU -> listOf("Элегантный", "Повседневный", "Кожаный", "Вечерний", "Спортивный"); Lang.EN -> listOf("Elegant", "Casual", "Leather", "Evening", "Sport"); Lang.ZH -> listOf("优雅", "休闲", "皮革", "晚装", "运动") }

    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFE7B7A5), background = Color(0xFF111116), surface = Color(0xFF22212A))) {
        Scaffold(containerColor = Color(0xFF111116)) { pad ->
            Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("AI FASHION STUDIO", color = Color(0xFFE7B7A5), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { expanded = true }) { Icon(Icons.Default.Language, null); Text(when(lang) { Lang.RU -> "RU"; Lang.EN -> "EN"; Lang.ZH -> "中文" }) }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            DropdownMenuItem(text = { Text("Русский") }, onClick = { lang = Lang.RU; expanded = false })
                            DropdownMenuItem(text = { Text("English") }, onClick = { lang = Lang.EN; expanded = false })
                            DropdownMenuItem(text = { Text("中文") }, onClick = { lang = Lang.ZH; expanded = false })
                        }
                    }
                }
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFF25232D)).clickable { picker.launch("image/*") }.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (photo == null) {
                        Icon(Icons.Default.AddAPhoto, null, tint = Color(0xFFE7B7A5), modifier = Modifier.size(40.dp))
                        Text(upload, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("JPG / PNG", color = Color.LightGray, fontSize = 12.sp)
                    } else {
                        AndroidView(factory = { ctx -> ImageView(ctx).apply { scaleType = ImageView.ScaleType.FIT_CENTER } }, update = { it.setImageURI(photo) }, modifier = Modifier.fillMaxWidth().height(280.dp))
                        Text(upload, color = Color(0xFFE7B7A5))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Face, null, tint = Color(0xFFE7B7A5)); Spacer(Modifier.width(8.dp)); Text(poseTitle, color = Color.White, fontWeight = FontWeight.Bold) }
                ChoiceRow(poses, pose) { pose = it }
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Checkroom, null, tint = Color(0xFFE7B7A5)); Spacer(Modifier.width(8.dp)); Text(outfitTitle, color = Color.White, fontWeight = FontWeight.Bold) }
                ChoiceRow(outfits, outfit) { outfit = it }
                Text(promptTitle, color = Color.White, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = prompt, onValueChange = { prompt = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text(hint) }, minLines = 3)
                Button(onClick = {
                    message = when {
                        photo == null -> when(lang) { Lang.RU -> "Сначала загрузите фотографию."; Lang.EN -> "Please upload a photo first."; Lang.ZH -> "请先上传照片。" }
                        else -> when(lang) { Lang.RU -> "Макет готов. Для генерации фото нужно подключить ИИ-сервис."; Lang.EN -> "The app prototype is ready. Connect an AI provider to generate images."; Lang.ZH -> "应用原型已就绪。连接 AI 服务后即可生成图片。" }
                    }
                }, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE7B7A5), contentColor = Color(0xFF241A1A))) {
                    Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(8.dp)); Text(create, fontWeight = FontWeight.Bold)
                }
                if (message.isNotBlank()) Text(message, color = Color(0xFFE7B7A5))
                Text("v0.1.0 • Android • RU / EN / 中文", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
private fun ChoiceRow(items: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items.chunked(3).forEachIndexed { row, chunk ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                chunk.forEachIndexed { col, label ->
                    val idx = row * 3 + col
                    FilterChip(selected = selected == idx, onClick = { onSelect(idx) }, label = { Text(label) })
                }
            }
        }
    }
}
