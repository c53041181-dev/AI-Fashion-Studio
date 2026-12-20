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
import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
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
private data class Garment(val name: String, val emoji: String, val category: String, val imageRes: Int = 0)
private data class TryOnLayer(val id: Int, val garment: Garment, val x: Float = 0f, val y: Float = 0f, val scale: Float = 1f, val rotation: Float = 0f)

private val garments = listOf(
    Garment("Платье", "👗", "Верх", R.drawable.dress_pink),
    Garment("Блузка", "👚", "Верх", R.drawable.blouse_ivory),
    Garment("Футболка", "👕", "Верх", R.drawable.tee_black),
    Garment("Куртка", "🧥", "Верх", R.drawable.blazer_cream),
    Garment("Джинсы", "👖", "Низ", R.drawable.jeans_blue),
    Garment("Юбка", "👗", "Низ", R.drawable.skirt_lilac),
    Garment("Шорты", "🩳", "Низ"),
    Garment("Туфли", "👠", "Аксессуары", R.drawable.heels_nude),
    Garment("Сумка", "👜", "Аксессуары", R.drawable.bag_pink),
    Garment("Очки", "🕶️", "Аксессуары"),
    Garment("Шляпа", "👒", "Аксессуары"),
    Garment("Платье изумрудное", "👗", "Верх", R.drawable.dress_emerald),
    Garment("Вечернее платье", "👗", "Верх", R.drawable.dress_navy),
    Garment("Летнее платье", "👗", "Верх", R.drawable.dress_yellow),
    Garment("Кардиган", "🧥", "Верх", R.drawable.cardigan_cream),
    Garment("Свитер бордовый", "🧶", "Верх", R.drawable.sweater_burgundy),
    Garment("Брюки широкие", "👖", "Низ", R.drawable.trousers_beige),
    Garment("Юбка чёрная", "👗", "Низ", R.drawable.skirt_black),
    Garment("Ботильоны", "👢", "Аксессуары", R.drawable.boots_tan),
    Garment("Украшения", "💎", "Аксессуары", R.drawable.jewelry_gold),
    Garment("Кроссовки", "👟", "Аксессуары", R.drawable.sneakers_white)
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
    val context = LocalContext.current
    val lookPrefs = remember { context.getSharedPreferences("fashion_studio", android.content.Context.MODE_PRIVATE) }
    val initialSavedLooks: List<String> = lookPrefs.getStringSet("saved_looks", emptySet<String>())?.toList()?.sorted() ?: listOf()
    var savedLooks by remember { mutableStateOf(initialSavedLooks) }
    var selectedStyle by remember { mutableStateOf("Элегантный") }
    var bodyPreference by remember { mutableStateOf("Сбалансированный силуэт") }
    var occasion by remember { mutableStateOf("На каждый день") }
    var selectedColor by remember { mutableStateOf(Color(0xFFFF5C9A)) }
    var notice by remember { mutableStateOf("") }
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
                            onSave = { val names = tryOnLayers.joinToString(" + ") { it.garment.name }; if (names.isNotBlank()) { savedLooks = (savedLooks + "${selectedStyle}: $names").distinct(); lookPrefs.edit().putStringSet("saved_looks", savedLooks.toSet()).apply(); notice = tr("Образ добавлен в галерею", "Look saved to gallery", "造型已保存到图库") } }
                        )
                        Page.STYLIST -> StylistPage(tr, photo, picker, selectedStyle, { selectedStyle = it }, occasion, { occasion = it }, bodyPreference, { bodyPreference = it }, onApply = { garment -> selectedGarment = garment; val layer = TryOnLayer(nextLayerId++, garment); tryOnLayers = if (tryOnLayers.any { it.garment == garment }) tryOnLayers else tryOnLayers + layer; selectedLayerId = tryOnLayers.last().id; page = Page.FIT; notice = tr("Вещь добавлена в примерку", "Item added to try-on", "服装已添加到试衣") })
                        Page.WARDROBE -> WardrobePage(tr, onChoose = { garment -> selectedGarment = garment; val layer = TryOnLayer(nextLayerId++, garment); tryOnLayers = if (tryOnLayers.any { it.garment == garment }) tryOnLayers else tryOnLayers + layer; selectedLayerId = tryOnLayers.last().id; page = Page.FIT })
                        Page.GALLERY -> GalleryPage(tr, savedLooks, onClear = { savedLooks = emptyList<String>(); lookPrefs.edit().remove("saved_looks").apply() })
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
                Box(
                    modifier = Modifier
                        .graphicsLayer { translationX = layer.x; translationY = layer.y; scaleX = layer.scale; scaleY = layer.scale; rotationZ = layer.rotation }
                        .size(width = 142.dp, height = 190.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selectedLayerId == layer.id) Color(0x228A45D6) else Color.Transparent)
                        .pointerInput(layer.id) { detectTransformGestures { _, pan, zoom, rotation -> onSelect(layer.id); onTransform(layer.id, pan.x, pan.y, zoom, rotation) } },
                    contentAlignment = Alignment.Center
                ) {
                    if (layer.garment.imageRes != 0) {
                        Image(painter = painterResource(layer.garment.imageRes), contentDescription = layer.garment.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                    } else {
                        Text(layer.garment.emoji, fontSize = 76.sp)
                    }
                }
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
        items(items = garments) { item: Garment -> FilterChip(selected = layers.any { it.garment == item }, onClick = { if (fullLookMode) onAdd(item) else { layers.forEach { onRemove(it.id) }; onAdd(item) } }, label = { Text("${item.emoji} ${item.name}") }) }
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
    val styles = listOf("Повседневный", "Элегантный", "Молодёжный", "Вечерний", "Спортивный", "Романтичный", "Деловой", "Минимализм", "Бохо")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(items = styles) { item: String -> FilterChip(selected = style == item, onClick = { onStyle(item) }, label = { Text("${styleEmoji(item)} $item") }) } }
    Text(tr("ПОВОД", "OCCASION", "场合"), fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("На каждый день", "Работа / учёба", "Встреча", "Праздник", "Путешествие", "Прогулка").chunked(2).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { row.forEach { item -> FilterChip(selected = occasion == item, onClick = { onOccasion(item) }, label = { Text(item) }) } } }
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
        "Романтичный" -> listOf("🌸" to "Платье с мягким силуэтом", "👚" to "Блузка и юбка", "🎀" to "Пастельный комплект", "👗" to "Лёгкое платье миди", "👜" to "Образ с нежными деталями")
        "Деловой" -> listOf("🧥" to "Жакет и брюки", "👚" to "Блузка и юбка миди", "👖" to "Прямые брюки и топ", "👗" to "Строгое платье", "👜" to "Лаконичный офисный образ")
        "Минимализм" -> listOf("⚪" to "Монохромный комплект", "👕" to "Базовый топ и джинсы", "🧥" to "Чистые линии и жакет", "👗" to "Лаконичное платье", "👟" to "Простой повседневный образ")
        "Бохо" -> listOf("🌿" to "Свободное платье", "👚" to "Мягкая блузка и юбка", "🧶" to "Фактурный верх", "👖" to "Свободные брюки", "👜" to "Образ с природными оттенками")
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
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Все") }
    val categories = listOf("Все", "Верх", "Низ", "Аксессуары")
    val filtered = garments.filter { (category == "Все" || it.category == category) && it.name.contains(query, ignoreCase = true) }
    Text(tr("Каталог вещей для ручной примерки", "A catalog for manual fitting", "手动试衣服装目录"), color = Color.Gray, fontSize = 13.sp)
    OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(tr("Поиск одежды", "Search clothing", "搜索服装")) }, leadingIcon = { Icon(Icons.Default.Search, null) }, trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, null) } })
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(items = categories) { item: String -> FilterChip(selected = category == item, onClick = { category = item }, label = { Text(when(item) { "Все" -> tr("Все", "All", "全部"); "Верх" -> tr("Верх", "Tops", "上装"); "Низ" -> tr("Низ", "Bottoms", "下装"); else -> tr("Аксессуары", "Accessories", "配饰") }) }) } }
    Text(tr("Найдено", "Items found", "找到服装") + ": ${filtered.size}", color = Color.Gray, fontSize = 11.sp)
    if (filtered.isEmpty()) Text(tr("Ничего не найдено. Попробуй изменить запрос.", "No items found. Try another search.", "没有找到服装，请尝试其他关键词。"), color = Color.Gray)
    filtered.chunked(2).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { row.forEach { item -> Card(Modifier.weight(1f).clickable { onChoose(item) }, colors = CardDefaults.cardColors(containerColor = Color.White)) { Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) { if (item.imageRes != 0) Image(painter = painterResource(item.imageRes), contentDescription = item.name, modifier = Modifier.fillMaxWidth().height(145.dp), contentScale = ContentScale.Fit) else Box(Modifier.fillMaxWidth().height(145.dp), contentAlignment = Alignment.Center) { Text(item.emoji, fontSize = 58.sp) }; Text(item.name, fontWeight = FontWeight.Bold); Text(item.category, color = Color.Gray, fontSize = 10.sp); Text(tr("Добавить в примерку", "Add to fitting", "添加到试衣"), color = Color(0xFF8A45D6), fontSize = 10.sp) } } }; if (row.size == 1) Spacer(Modifier.weight(1f)) } }
}

@Composable
private fun GalleryPage(tr: (String, String, String) -> String, looks: List<String>, onClear: () -> Unit) {
    Text(tr("Твои образы сохраняются на устройстве", "Your looks are saved on this device", "你的搭配保存在此设备上"), color = Color.Gray, fontSize = 13.sp)
    if (looks.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(22.dp)).background(Color.White), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("🪄", fontSize = 40.sp); Text(tr("Пока нет сохранённых образов", "No saved looks yet", "还没有保存的造型"), fontWeight = FontWeight.Bold); Text(tr("Открой примерочную и сохрани первый образ", "Open Try-on and save your first look", "打开试衣并保存第一个造型"), color = Color.Gray, fontSize = 11.sp) } }
    } else {
        looks.forEachIndexed { index, look -> Card(colors = CardDefaults.cardColors(containerColor = Color.White)) { Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Text("👗", fontSize = 28.sp); Spacer(Modifier.width(12.dp)); Text(look, Modifier.weight(1f), fontWeight = FontWeight.SemiBold); Text("#${index + 1}", color = Color.Gray) } } }
        OutlinedButton(onClick = onClear, modifier = Modifier.fillMaxWidth()) { Text(tr("Очистить список", "Clear list", "清空列表")) }
    }
    Text(tr("Названия образов сохраняются между запусками приложения. Фото-композиции пока не экспортируются в галерею телефона.", "Look names persist between app launches. Rendered photo compositions are not exported to the phone gallery yet.", "造型名称会在应用重启后保留。目前尚不能将合成照片导出到手机相册。"), color = Color.Gray, fontSize = 11.sp)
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
