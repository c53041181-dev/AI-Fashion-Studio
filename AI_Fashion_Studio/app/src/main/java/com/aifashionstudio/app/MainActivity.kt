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
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FashionStudioApp() }
    }
}

private enum class Language { RU, EN, ZH }
private enum class Page { HOME, FIT, STYLIST, WARDROBE, GALLERY, COLORS }
private data class Garment(val name: String, val emoji: String, val category: String)
private data class TryOnLayer(val id: Int, val garment: Garment, val x: Float = 0f, val y: Float = 0f, val scale: Float = 1f, val rotation: Float = 0f)

private val garments = listOf(
    Garment("Платье", "👗", "Верх"), Garment("Блузка", "👚", "Верх"),
    Garment("Футболка", "👕", "Верх"), Garment("Куртка", "🧥", "Верх"),
    Garment("Джинсы", "👖", "Низ"), Garment("Юбка", "👗", "Низ"),
    Garment("Шорты", "🩳", "Низ"), Garment("Обувь", "👠", "Аксессуары"),
    Garment("Сумка", "👜", "Аксессуары"), Garment("Очки", "🕶️", "Аксессуары"),
    Garment("Шляпа", "👒", "Аксессуары"), Garment("Кроссовки", "👟", "Аксессуары")
)

@Composable
private fun FashionStudioApp() {
    var language by remember { mutableStateOf(Language.RU) }
    var page by remember { mutableStateOf(Page.HOME) }
    var photo by remember { mutableStateOf<Uri?>(null) }
    var selectedGarment by remember { mutableStateOf(garments[0]) }
    var tryOnLayers by remember { mutableStateOf(listOf<TryOnLayer>()) }
    var selectedLayerId by remember { mutableIntStateOf(-1) }
    var nextLayerId by remember { mutableIntStateOf(1) }
    var savedLooks by remember { mutableStateOf(listOf<String>()) }
    var selectedStyle by remember { mutableStateOf("Элегантный") }
    var bodyPreference by remember { mutableStateOf("Сбалансированный силуэт") }
    var occasion by remember { mutableStateOf("На каждый день") }
    var selectedColor by remember { mutableStateOf(Color(0xFFFF5C9A)) }
    var notice by remember { mutableStateOf("") }
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        photo = uri
        if (uri != null) { tryOnLayers = emptyList(); selectedLayerId = -1 }
    }

    val isRu = language == Language.RU
    val isZh = language == Language.ZH
    val tr: (String, String, String) -> String = { ru, en, zh -> if (isRu) ru else if (isZh) zh else en }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Color(0xFF8A45D6), secondary = Color(0xFFFF5C9A),
        background = Color(0xFFFFF8FC), surface = Color.White,
        onPrimary = Color.White, onSurface = Color(0xFF292235)
    )) {
        Scaffold(
            containerColor = Color(0xFFFFF8FC),
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    val nav = listOf(
                        Triple(Page.HOME, Icons.Default.Home, tr("Главная", "Home", "首页")),
                        Triple(Page.FIT, Icons.Default.Checkroom, tr("Примерка", "Try-on", "试衣")),
                        Triple(Page.STYLIST, Icons.Default.AutoAwesome, tr("Стилист", "Stylist", "造型师")),
                        Triple(Page.WARDROBE, Icons.Default.DryCleaning, tr("Гардероб", "Wardrobe", "衣橱")),
                        Triple(Page.GALLERY, Icons.Default.Collections, tr("Образы", "Looks", "造型"))
                    )
                    nav.forEach { (p, icon, label) ->
                        NavigationBarItem(selected = page == p, onClick = { page = p; notice = "" }, icon = { Icon(icon, null) }, label = { Text(label, fontSize = 10.sp) })
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("AI FASHION STUDIO", color = Color(0xFF8A45D6), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                        Text(pageTitle(page, tr), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color(0xFF292235))
                    }
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { expanded = true }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                            Icon(Icons.Default.Language, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text(if (language == Language.ZH) "中文" else language.name)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            DropdownMenuItem(text = { Text("Русский") }, onClick = { language = Language.RU; expanded = false })
                            DropdownMenuItem(text = { Text("English") }, onClick = { language = Language.EN; expanded = false })
                            DropdownMenuItem(text = { Text("中文") }, onClick = { language = Language.ZH; expanded = false })
                        }
                    }
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when (page) {
                        Page.HOME -> HomePage(tr, onTry = { page = Page.FIT }, onStyle = { page = Page.STYLIST }, onWardrobe = { page = Page.WARDROBE }, onColors = { page = Page.COLORS })
                        Page.FIT -> FitPage(
                            tr = tr, photo = photo, picker = picker, layers = tryOnLayers,
                            selectedLayerId = selectedLayerId,
                            onAdd = { item -> val layer = TryOnLayer(nextLayerId++, item); tryOnLayers = tryOnLayers + layer; selectedLayerId = layer.id },
                            onSelect = { selectedLayerId = it },
                            onTransform = { id, dx, dy, zoom, turn -> tryOnLayers = tryOnLayers.map { layer -> if (layer.id == id) layer.copy(x = layer.x + dx, y = layer.y + dy, scale = (layer.scale * zoom).coerceIn(.35f, 3f), rotation = (layer.rotation + turn).coerceIn(-180f, 180f)) else layer } },
                            onRemove = { id -> tryOnLayers = tryOnLayers.filterNot { it.id == id }; if (selectedLayerId == id) selectedLayerId = tryOnLayers.firstOrNull()?.id ?: -1 },
                            onReset = { id -> tryOnLayers = tryOnLayers.map { if (it.id == id) it.copy(x = 0f, y = 0f, scale = 1f, rotation = 0f) else it } },
                            onSave = { val names = tryOnLayers.joinToString(" + ") { it.garment.name }; if (names.isNotBlank()) { savedLooks = (savedLooks + "${selectedStyle}: $names").distinct(); notice = tr("Образ добавлен в галерею", "Look saved to gallery", "造型已保存到图库") } }
                        )
                        Page.STYLIST -> StylistPage(tr, photo, picker, selectedStyle, { selectedStyle = it }, occasion, { occasion = it }, bodyPreference, { bodyPreference = it }, onApply = { garment -> selectedGarment = garment; page = Page.FIT; notice = tr("Вещь выбрана — настрой её на фото", "Item selected — adjust it on your photo", "服装已选择，请在照片上调整") })
                        Page.WARDROBE -> WardrobePage(tr, onChoose = { selectedGarment = it; page = Page.FIT })
                        Page.GALLERY -> GalleryPage(tr, savedLooks, onClear = { savedLooks = emptyList() })
                        Page.COLORS -> ColorsPage(tr, selectedColor, { selectedColor = it })
                    }
                    if (notice.isNotBlank()) Text(notice, color = Color(0xFF7C3AC4), fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun HomePage(tr: (String, String, String) -> String, onTry: () -> Unit, onStyle: () -> Unit, onWardrobe: () -> Unit, onColors: () -> Unit) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color(0xFF8A45D6), Color(0xFFFF5C9A), Color(0xFFFFB36B)))).padding(22.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(tr("ТВОЙ СТИЛЬ — ТВОИ ПРАВИЛА", "YOUR STYLE, YOUR RULES", "你的风格，由你定义"), color = Color.White.copy(alpha = .9f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(tr("Создай образ,\nкоторый говорит за тебя", "Create a look\nthat speaks for you", "打造属于你的独特造型"), color = Color.White, fontSize = 26.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
            Text(tr("Примеряй сочетания, экспериментируй с цветом и сохраняй любимые образы.", "Try combinations, explore colors and save your favorite looks.", "尝试搭配、探索色彩，保存喜欢的造型。"), color = Color.White, fontSize = 13.sp)
            Button(onClick = onTry, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF7D39C7))) { Text(tr("Начать примерку", "Start fitting", "开始试衣"), fontWeight = FontWeight.Bold); Icon(Icons.Default.ArrowForward, null) }
        }
    }
    Text(tr("ТВОЯ СТУДИЯ", "YOUR STUDIO", "你的工作室"), fontWeight = FontWeight.ExtraBold, color = Color(0xFF777080), fontSize = 12.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FeatureCard("✨", tr("Персональный стилист", "Personal stylist", "私人造型师"), tr("Подбор образов", "Outfit ideas", "搭配建议"), Modifier.weight(1f), onStyle)
        FeatureCard("👚", tr("Гардероб", "Wardrobe", "衣橱"), tr("Каталог вещей", "Clothing catalog", "服装目录"), Modifier.weight(1f), onWardrobe)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FeatureCard("🎨", tr("Цветовая палитра", "Color palette", "色彩搭配"), tr("Найди сочетания", "Find combinations", "寻找配色"), Modifier.weight(1f), onColors)
        FeatureCard("📸", tr("Мои образы", "My looks", "我的造型"), tr("Сохраняй идеи", "Save your ideas", "保存灵感"), Modifier.weight(1f), onTry)
    }
    Text(tr("Как это работает", "How it works", "使用方法"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
    Text(tr("1. Загрузи фото.  2. Выбери вещь.  3. Перемести и настрой её на фото.  4. Сохрани идею.", "1. Upload a photo. 2. Pick an item. 3. Move and adjust it. 4. Save your idea.", "1. 上传照片。2. 选择服装。3. 调整位置和大小。4. 保存造型。"), color = Color(0xFF6E6877), fontSize = 13.sp)
}

@Composable
private fun FeatureCard(emoji: String, title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(20.dp)).background(Color.White).clickable(onClick = onClick).padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(emoji, fontSize = 26.sp); Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp); Text(subtitle, color = Color.Gray, fontSize = 11.sp)
    }
}

@Composable
private fun FitPage(
    tr: (String, String, String) -> String,
    photo: Uri?,
    picker: androidx.activity.compose.ManagedActivityResultLauncher<String, Uri?>,
    layers: List<TryOnLayer>,
    selectedLayerId: Int,
    onAdd: (Garment) -> Unit,
    onSelect: (Int) -> Unit,
    onTransform: (Int, Float, Float, Float, Float) -> Unit,
    onRemove: (Int) -> Unit,
    onReset: (Int) -> Unit,
    onSave: () -> Unit
) {
    var fullLookMode by remember { mutableStateOf(true) }
    Text(tr("ФОТОМОДЕЛЬ", "YOUR PHOTO", "你的照片"), color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    Box(Modifier.fillMaxWidth().height(390.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFFF0EAF5)), contentAlignment = Alignment.Center) {
        if (photo == null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AddAPhoto, null, tint = Color(0xFF8A45D6), modifier = Modifier.size(42.dp))
                Text(tr("Добавь своё фото", "Add your photo", "上传你的照片"), fontWeight = FontWeight.Bold)
                Text(tr("Лучше всего подойдёт фото в полный рост", "A full-body photo works best", "全身照片效果更好"), color = Color.Gray, fontSize = 11.sp)
                Button(onClick = { picker.launch("image/*") }) { Text(tr("Выбрать фото", "Choose photo", "选择照片")) }
            }
        } else {
            AndroidView(factory = { ctx -> ImageView(ctx).apply { scaleType = ImageView.ScaleType.FIT_CENTER } }, update = { it.setImageURI(photo) }, modifier = Modifier.fillMaxSize())
            layers.forEach { layer ->
                Text(
                    layer.garment.emoji,
                    fontSize = 76.sp,
                    modifier = Modifier
                        .graphicsLayer { translationX = layer.x; translationY = layer.y; scaleX = layer.scale; scaleY = layer.scale; rotationZ = layer.rotation }
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selectedLayerId == layer.id) Color.White.copy(alpha = .28f) else Color.Transparent)
                        .pointerInput(layer.id) { detectTransformGestures { _, pan, zoom, rotation -> onSelect(layer.id); onTransform(layer.id, pan.x, pan.y, zoom, rotation) } }
                )
            }
            Surface(Modifier.align(Alignment.TopCenter).padding(8.dp), color = Color.White.copy(alpha = .92f), shape = RoundedCornerShape(20.dp)) {
                Text(tr("Касайся вещи и двигай двумя пальцами", "Touch an item; use two fingers to adjust", "触碰服装并用双指调整"), Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 10.sp)
            }
        }
    }
    OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.PhotoLibrary, null); Spacer(Modifier.width(8.dp)); Text(tr("Выбрать / заменить фото", "Choose / replace photo", "选择/更换照片")) }
    Text(tr("РЕЖИМ ПРИМЕРКИ", "TRY-ON MODE", "试衣模式"), color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !fullLookMode, onClick = { fullLookMode = false }, label = { Text(tr("Одна вещь", "Single item", "单件服装")) })
        FilterChip(selected = fullLookMode, onClick = { fullLookMode = true }, label = { Text(tr("Полный комплект", "Full outfit", "整套搭配")) })
    }
    Text(if (fullLookMode) tr("Добавляй несколько вещей и настраивай каждую отдельно.", "Add multiple pieces and adjust each separately.", "添加多件服装并分别调整。") else tr("Выбери одну вещь. При добавлении новой она заменит текущую.", "Choose one piece. Adding another replaces the current one.", "选择一件服装，添加新服装时将替换当前服装。"), color = Color.Gray, fontSize = 11.sp)
    Text(tr("ВЫБЕРИ ВЕЩЬ", "CHOOSE AN ITEM", "选择服装"), color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(garments) { item -> FilterChip(selected = layers.any { it.garment == item }, onClick = { if (fullLookMode) onAdd(item) else { layers.forEach { onRemove(it.id) }; onAdd(item) } }, label = { Text("${item.emoji} ${item.name}") }) }
    }
    if (layers.isNotEmpty()) {
        Text(tr("ЭЛЕМЕНТЫ ОБРАЗА", "OUTFIT LAYERS", "搭配单品"), color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        layers.forEach { layer ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (selectedLayerId == layer.id) Color(0xFFF1E5FF) else Color.White).clickable { onSelect(layer.id) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(layer.garment.emoji, fontSize = 24.sp); Spacer(Modifier.width(8.dp)); Text(layer.garment.name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                TextButton(onClick = { onReset(layer.id) }) { Text(tr("Сброс", "Reset", "重置")) }
                IconButton(onClick = { onRemove(layer.id) }) { Icon(Icons.Default.DeleteOutline, tr("Удалить", "Remove", "删除")) }
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { layers.forEach { onRemove(it.id) } }, modifier = Modifier.weight(1f), enabled = layers.isNotEmpty()) { Text(tr("Очистить", "Clear", "清空")) }
        Button(onClick = onSave, modifier = Modifier.weight(1f), enabled = photo != null && layers.isNotEmpty()) { Icon(Icons.Default.Favorite, null); Spacer(Modifier.width(6.dp)); Text(tr("Сохранить", "Save", "保存")) }
    }
    Text(tr("Перемещение, масштаб и поворот выполняются жестами на выбранной вещи. Это ручная примерка с условными значками одежды, не реалистичная замена одежды на фото.", "Move, scale and rotate each item with touch gestures. This is a manual mock-up using clothing icons, not realistic garment replacement.", "可通过触控手势移动、缩放和旋转服装。这是使用服装图标的手动模拟，并非真实服装替换。"), color = Color.Gray, fontSize = 11.sp)
}

@Composable
private fun StylistPage(
    tr: (String, String, String) -> String, photo: Uri?,
    picker: androidx.activity.compose.ManagedActivityResultLauncher<String, Uri?>,
    style: String, onStyle: (String) -> Unit,
    occasion: String, onOccasion: (String) -> Unit,
    body: String, onBody: (String) -> Unit,
    onApply: (Garment) -> Unit
) {
    Text(tr("Сначала добавь фото — оно будет основой для ручной примерки.", "Add a photo first — it will be the base for manual try-on.", "先上传照片，作为手动试衣的基础。"), color = Color.Gray, fontSize = 13.sp)
    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (photo != null) AndroidView(factory = { ctx -> ImageView(ctx).apply { scaleType = ImageView.ScaleType.CENTER_CROP } }, update = { it.setImageURI(photo) }, modifier = Modifier.size(88.dp).clip(RoundedCornerShape(14.dp)))
            else Box(Modifier.size(88.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFFF2E8FA)), contentAlignment = Alignment.Center) { Icon(Icons.Default.AddAPhoto, null, tint = Color(0xFF8A45D6), modifier = Modifier.size(32.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (photo == null) tr("Фото ещё не выбрано", "No photo selected", "尚未选择照片") else tr("Фото добавлено", "Photo added", "照片已添加"), fontWeight = FontWeight.Bold)
                Text(tr("Желательно фото в полный рост", "A full-body photo works best", "全身照片效果更好"), color = Color.Gray, fontSize = 11.sp)
                TextButton(onClick = { picker.launch("image/*") }) { Text(tr("Выбрать / заменить", "Choose / replace", "选择/更换")) }
            }
        }
    }
    Text(tr("ВЫБЕРИ СТИЛЬ", "CHOOSE A STYLE", "选择风格"), fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
    val styles = listOf("Повседневный", "Элегантный", "Молодёжный", "Вечерний", "Спортивный")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(styles) { item -> FilterChip(selected = style == item, onClick = { onStyle(item) }, label = { Text("${styleEmoji(item)} $item") }) } }
    Text(tr("ПОВОД", "OCCASION", "场合"), fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("На каждый день", "Работа / учёба", "Встреча", "Праздник").chunked(2).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { row.forEach { item -> FilterChip(selected = occasion == item, onClick = { onOccasion(item) }, label = { Text(item) }) } } }
    }
    Text(tr("ПРЕДПОЧТЕНИЕ ПО КРОЮ", "FIT PREFERENCE", "版型偏好"), fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Сбалансированный силуэт", "Свободный крой", "Приталенный крой", "Акцент на талии", "Удлинённые линии").chunked(2).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { row.forEach { item -> FilterChip(selected = body == item, onClick = { onBody(item) }, label = { Text(item, fontSize = 11.sp) }) } } }
    }
    val recommendations = outfitSuggestions(style, occasion, body)
    Text(tr("ПЯТЬ ИДЕЙ ОБРАЗА", "FIVE OUTFIT IDEAS", "五套搭配灵感"), fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
    recommendations.forEachIndexed { index, item ->
        Card(colors = CardDefaults.cardColors(containerColor = if (index == 0) Color(0xFFF3E9FF) else Color.White)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) { Text(item.emoji, fontSize = 24.sp); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text(item.title, fontWeight = FontWeight.Bold); Text("${style} · ${occasion}", color = Color.Gray, fontSize = 10.sp) }; Text("№${index + 1}", color = Color(0xFF8A45D6), fontWeight = FontWeight.Bold) }
                Text(item.description, fontSize = 12.sp, color = Color(0xFF62596B))
                OutlinedButton(onClick = { onApply(item.garment) }, modifier = Modifier.fillMaxWidth()) { Text(tr("Выбрать вещь для примерки", "Choose item to try on", "选择服装试穿")) }
            }
        }
    }
    Text(tr("Подбор использует выбранный стиль, повод и предпочтение по крою. Фото показывается как основа примерки; автоматического распознавания фигуры пока нет.", "Suggestions use your selected style, occasion and fit preference. Your photo is the try-on canvas; automatic body recognition is not included yet.", "推荐根据你选择的风格、场合和版型偏好生成。照片用于试衣，目前不包含自动身形识别。"), color = Color.Gray, fontSize = 11.sp)
}

private data class OutfitIdea(val emoji: String, val title: String, val description: String, val garment: Garment)

private fun outfitSuggestions(style: String, occasion: String, fit: String): List<OutfitIdea> {
    val base = when (style) {
        "Элегантный" -> listOf("👗" to "Платье миди", "👚" to "Блузка и юбка", "👖" to "Брюки и жакет", "👠" to "Монохромный комплект", "👜" to "Образ с акцентной сумкой")
        "Молодёжный" -> listOf("👕" to "Футболка и джинсы", "🧥" to "Куртка и базовый топ", "🩳" to "Шорты и футболка", "👟" to "Уличный casual", "🧢" to "Образ с кепкой")
        "Вечерний" -> listOf("👗" to "Платье для выхода", "👚" to "Нарядный топ и юбка", "👖" to "Брюки и эффектная блузка", "✨" to "Лаконичный вечерний комплект", "👜" to "Образ с ярким аксессуаром")
        "Спортивный" -> listOf("👟" to "Спортивный комплект", "👕" to "Футболка и джоггеры", "🧥" to "Худи и легинсы", "🩳" to "Шорты и топ", "🎒" to "Образ для прогулки")
        else -> listOf("👕" to "Футболка и джинсы", "👚" to "Блузка и прямые брюки", "🧥" to "Лёгкая куртка и база", "👗" to "Простое платье", "👟" to "Комфортный комплект")
    }
    val descriptions = listOf(
        "Базовая вещь и спокойные аксессуары.",
        "Сочетание фактур и удобный крой.",
        "Можно дополнить верхним слоем.",
        "Собранный комплект с одним акцентом.",
        "Заверши образ подходящей обувью и сумкой."
    )
    return base.mapIndexed { i, pair -> OutfitIdea(pair.first, pair.second, "${descriptions[i]} ${if (fit == "Свободный крой") "Выбирай более свободную посадку." else if (fit == "Приталенный крой" || fit == "Акцент на талии") "Можно добавить пояс или подчеркнуть линию талии." else "Подбирай посадку так, чтобы тебе было комфортно."} ${if (occasion == "Праздник") "Для особого случая." else if (occasion == "Работа / учёба") "Подойдёт для деловой повседневности." else "Подстрой под свой день."}", when (i) { 0 -> styleGarment(style); 1 -> garments[1]; 2 -> garments[4]; 3 -> garments[0]; else -> garments[8] }) }
}

@Composable
private fun WardrobePage(tr: (String, String, String) -> String, onChoose: (Garment) -> Unit) {
    Text(tr("Каталог вещей для ручной примерки", "A catalog for manual fitting", "手动试衣服装目录"), color = Color.Gray, fontSize = 13.sp)
    garments.groupBy { it.category }.forEach { (category, items) ->
        Text(category, fontWeight = FontWeight.Bold, color = Color(0xFF7836B7))
        items.chunked(2).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { row.forEach { item -> Card(Modifier.weight(1f).clickable { onChoose(item) }, colors = CardDefaults.cardColors(containerColor = Color.White)) { Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Text(item.emoji, fontSize = 28.sp); Spacer(Modifier.width(10.dp)); Column { Text(item.name, fontWeight = FontWeight.Bold); Text(tr("Добавить в примерку", "Add to fitting", "添加到试衣"), color = Color.Gray, fontSize = 10.sp) } } } }; if (row.size == 1) Spacer(Modifier.weight(1f)) } }
    }
}

@Composable
private fun GalleryPage(tr: (String, String, String) -> String, looks: List<String>, onClear: () -> Unit) {
    Text(tr("Здесь будут твои сохранённые сочетания", "Your saved combinations will appear here", "保存的搭配会显示在这里"), color = Color.Gray, fontSize = 13.sp)
    if (looks.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(22.dp)).background(Color.White), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("🪄", fontSize = 40.sp); Text(tr("Пока нет сохранённых образов", "No saved looks yet", "还没有保存的造型"), fontWeight = FontWeight.Bold); Text(tr("Открой примерочную и сохрани первый образ", "Open Try-on and save your first look", "打开试衣并保存第一个造型"), color = Color.Gray, fontSize = 11.sp) } }
    } else {
        looks.forEachIndexed { index, look -> Card(colors = CardDefaults.cardColors(containerColor = Color.White)) { Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Text("👗", fontSize = 28.sp); Spacer(Modifier.width(12.dp)); Text(look, Modifier.weight(1f), fontWeight = FontWeight.SemiBold); Text("#${index + 1}", color = Color.Gray) } } }
        OutlinedButton(onClick = onClear, modifier = Modifier.fillMaxWidth()) { Text(tr("Очистить список", "Clear list", "清空列表")) }
    }
    Text(tr("Пока сохраняются названия комбинаций в текущем сеансе. Сохранение фото в память телефона добавим отдельно.", "For now, look names are kept during this app session. Saving rendered photos to device storage will be added separately.", "目前造型名称保存在当前应用会话中。将照片保存到手机相册的功能会另行添加。"), color = Color.Gray, fontSize = 11.sp)
}

@Composable
private fun ColorsPage(tr: (String, String, String) -> String, selected: Color, onSelect: (Color) -> Unit) {
    Text(tr("Выбери настроение палитры", "Choose a palette mood", "选择色彩氛围"), color = Color.Gray)
    val palettes = listOf("Розовый" to listOf(Color(0xFFFF5C9A), Color(0xFFFFB6C8), Color(0xFF8A45D6)), "Спокойный" to listOf(Color(0xFF8CA6A0), Color(0xFFD9C7B8), Color(0xFF657C89)), "Тёплый" to listOf(Color(0xFFFFB36B), Color(0xFFB85C38), Color(0xFFE8D3A8)), "Монохром" to listOf(Color(0xFF292235), Color(0xFF88838F), Color(0xFFE6E1E8)), "Яркий" to listOf(Color(0xFF22B8B0), Color(0xFFFFD447), Color(0xFFFF5C9A)))
    palettes.forEach { (name, colors) -> Card(colors = CardDefaults.cardColors(containerColor = Color.White)) { Column(Modifier.fillMaxWidth().padding(14.dp)) { Text(name, fontWeight = FontWeight.Bold); Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { colors.forEach { color -> Box(Modifier.size(48.dp).clip(CircleShape).background(color).clickable { onSelect(color) }) } } } } }
    Text(tr("Выбранный акцент", "Selected accent", "选定的强调色"), fontWeight = FontWeight.Bold)
    Box(Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(18.dp)).background(selected))
}

private fun pageTitle(page: Page, tr: (String, String, String) -> String): String = when (page) {
    Page.HOME -> tr("Твоя модная студия", "Your fashion studio", "你的时尚工作室")
    Page.FIT -> tr("Виртуальная примерка", "Virtual fitting room", "虚拟试衣间")
    Page.STYLIST -> tr("Персональный стилист", "Personal stylist", "私人造型师")
    Page.WARDROBE -> tr("Мой гардероб", "My wardrobe", "我的衣橱")
    Page.GALLERY -> tr("Мои образы", "My looks", "我的造型")
    Page.COLORS -> tr("Цветовые сочетания", "Color palettes", "色彩搭配")
}
private fun styleEmoji(style: String) = when (style) { "Повседневный" -> "👟"; "Элегантный" -> "✨"; "Молодёжный" -> "🧢"; "Вечерний" -> "🌙"; else -> "🏃" }
private fun styleGarment(style: String) = when (style) { "Повседневный" -> garments[2]; "Элегантный" -> garments[0]; "Молодёжный" -> garments[4]; "Вечерний" -> garments[0]; else -> garments[11] }
