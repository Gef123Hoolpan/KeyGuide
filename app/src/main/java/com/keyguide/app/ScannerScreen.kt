package com.keyguide.app

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Rect
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class OcrEl(val text: String, val rect: Rect)

fun decodeBitmap(file: File, maxDim: Int = 1600): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxDim) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    val bmp = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null
    val rot = when (
        ExifInterface(file.absolutePath)
            .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    ) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    return if (rot != 0f) Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(rot) }, true) else bmp
}

@Composable
fun ScannerScreen(onBack: () -> Unit, onChar: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var elements by remember { mutableStateOf<List<OcrEl>>(emptyList()) }
    var ocrState by remember { mutableStateOf("idle") } // idle | running | done | fail
    var selectedEl by remember { mutableStateOf<OcrEl?>(null) }
    var sheetEl by remember { mutableStateOf<OcrEl?>(null) }
    var manualMarker by remember { mutableStateOf<Offset?>(null) } // в координатах фото
    var manualInput by remember { mutableStateOf("") }
    var showManual by remember { mutableStateOf(false) }

    fun resetAll() {
        bitmap = null
        elements = emptyList()
        ocrState = "idle"
        selectedEl = null
        sheetEl = null
        manualMarker = null
        manualInput = ""
        showManual = false
    }

    fun startOcr(bmp: Bitmap) {
        bitmap = bmp
        elements = emptyList()
        selectedEl = null
        sheetEl = null
        manualMarker = null
        showManual = false
        ocrState = "running"
        val image = InputImage.fromBitmap(bmp, 0)
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            .process(image)
            .addOnSuccessListener { vt ->
                val els = mutableListOf<OcrEl>()
                for (block in vt.textBlocks) {
                    for (line in block.lines) {
                        for (el in line.elements) {
                            val bb = el.boundingBox ?: continue
                            if (el.text.isNotBlank()) els.add(OcrEl(el.text, bb))
                        }
                    }
                }
                elements = els
                ocrState = if (els.isEmpty()) "fail" else "done"
            }
            .addOnFailureListener { ocrState = "fail" }
    }

    fun loadFromFile(file: File) {
        ocrState = "running"
        scope.launch {
            val bmp = withContext(Dispatchers.IO) { decodeBitmap(file) }
            if (bmp != null) startOcr(bmp) else ocrState = "fail"
        }
    }

    val cameraFile = remember { mutableStateOf<File?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val f = cameraFile.value
        if (res.resultCode == Activity.RESULT_OK && f != null && f.exists()) loadFromFile(f)
    }
    val pickLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val uri: Uri? = res.data?.data
        if (res.resultCode == Activity.RESULT_OK && uri != null) {
            scope.launch {
                val file = withContext(Dispatchers.IO) {
                    val dir = File(context.cacheDir, "shared").apply { mkdirs() }
                    val f = File(dir, "pick_" + System.currentTimeMillis() + ".jpg")
                    context.contentResolver.openInputStream(uri)?.use { ins ->
                        f.outputStream().use { ins.copyTo(it) }
                    }
                    f
                }
                loadFromFile(file)
            }
        }
    }

    fun takePhoto() {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val f = File(dir, "scan_" + System.currentTimeMillis() + ".jpg")
        cameraFile.value = f
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", f)
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        if (intent.resolveActivity(context.packageManager) != null) {
            cameraLauncher.launch(intent)
        } else {
            ocrState = "fail"
        }
    }

    Column(Modifier.fillMaxSize().background(KGColors.bg)) {
        // Шапка
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "←",
                color = KGColors.text,
                fontSize = 22.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onBack() }
                    .padding(10.dp)
            )
            Spacer(Modifier.size(4.dp))
            Column {
                Text("Сканер символа", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = KGColors.text)
                Text("Фото → тап по символу → куда жать на ПК", fontSize = 12.sp, color = KGColors.dim)
            }
        }

        if (bitmap == null) {
            // Экран выбора источника
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val inf = rememberInfiniteTransition(label = "hint")
                val pulse by inf.animateFloat(
                    0f, 1f,
                    infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
                    label = "pulse"
                )
                Box(
                    Modifier.size(120.dp).clip(CircleShape).background(KGColors.gradientSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.size((92 + 14 * pulse).dp).clip(CircleShape)
                            .border(2.dp, KGColors.accent.copy(alpha = 1f - pulse), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📷", fontSize = 40.sp)
                    }
                }
                Spacer(Modifier.height(28.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(KGColors.gradient)
                        .clickable { takePhoto() }
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Сделать фото", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(KGColors.card)
                        .border(1.dp, KGColors.keyBorder, RoundedCornerShape(18.dp))
                        .clickable {
                            val intent = Intent(Intent.ACTION_GET_CONTENT)
                                .addCategory(Intent.CATEGORY_OPENABLE)
                                .setType("image/*")
                            pickLauncher.launch(Intent.createChooser(intent, "Выберите фото"))
                        }
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Из галереи", color = KGColors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    "Наведите камеру на надпись или код — например, страницу с символом. Затем коснитесь нужного знака на снимке, и КлавГид покажет, как его набрать на клавиатуре ПК.",
                    color = KGColors.dim,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
                if (ocrState == "fail") {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Не удалось получить фото. Попробуйте ещё раз.",
                        color = KGColors.amber,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            val bmp = bitmap!!
            val density = LocalDensity.current
            val inf = rememberInfiniteTransition(label = "scan")
            val lineY by inf.animateFloat(
                0f, 1f,
                infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
                label = "line"
            )
            val ringPulse by inf.animateFloat(
                0f, 1f,
                infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
                label = "ring"
            )

            fun onTap(o: Offset) {
                val ix = (o.x / scale).roundToInt()
                val iy = (o.y / scale).roundToInt()
                if (ix !in 0 until bmp.width || iy !in 0 until bmp.height) return
                var best: OcrEl? = null
                var bestD = Float.MAX_VALUE
                for (el in elements) {
                    val r = el.rect
                    if (ix >= r.left && ix <= r.right && iy >= r.top && iy <= r.bottom) {
                        best = el
                        bestD = 0f
                        break
                    }
                    val cx = r.centerX()
                    val cy = r.centerY()
                    val d = sqrt((cx - ix) * (cx - ix) + (cy - iy) * (cy - iy))
                    if (d < bestD) {
                        bestD = d
                        best = el
                    }
                }
                if (best != null && bestD < 130f) {
                    selectedEl = best
                    sheetEl = best
                    manualMarker = null
                    showManual = false
                } else {
                    manualMarker = Offset(ix.toFloat(), iy.toFloat())
                    showManual = true
                    manualInput = ""
                    selectedEl = null
                    sheetEl = null
                }
            }

            BoxWithConstraints(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                val maxW = constraints.maxWidth.toFloat()
                val maxH = constraints.maxHeight.toFloat()
                val scale = minOf(maxW / bmp.width, maxH / bmp.height)
                val imgW = bmp.width * scale
                val imgH = bmp.height * scale
                val offX = (maxW - imgW) / 2f
                val offY = (maxH - imgH) / 2f

                Column(
                    Modifier
                        .offset { IntOffset(offX.roundToInt(), offY.roundToInt()) }
                        .size(with(density) { imgW.toDp() }, with(density) { imgH.toDp() })
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    Box(Modifier.fillMaxSize()) {
                        Image(
                            bmp.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Оверлей: рамки распознанных фрагментов, линия сканирования, маркер
                        Canvas(
                            Modifier
                                .fillMaxSize()
                                .pointerInput(bmp) {
                                    detectTapGestures { o -> onTap(o) }
                                }
                        ) {
                            if (ocrState == "running") {
                                val y = size.height * lineY
                                drawLine(
                                    KGColors.accent.copy(alpha = 0.18f),
                                    Offset(0f, y),
                                    Offset(size.width, y),
                                    strokeWidth = 22f
                                )
                                drawLine(
                                    KGColors.accent.copy(alpha = 0.65f),
                                    Offset(0f, y),
                                    Offset(size.width, y),
                                    strokeWidth = 3f,
                                    cap = StrokeCap.Round
                                )
                            }
                            for (el in elements) {
                                val l = el.rect.left * scale
                                val t = el.rect.top * scale
                                val w = (el.rect.right - el.rect.left) * scale
                                val h = (el.rect.bottom - el.rect.top) * scale
                                val sel = el == selectedEl
                                drawRoundRect(
                                    color = if (sel) Color.White else KGColors.accent,
                                    topLeft = Offset(l, t),
                                    size = Size(w, h),
                                    cornerRadius = CornerRadius(8f, 8f),
                                    style = Stroke(
                                        width = if (sel) 4f else 2f,
                                        cap = StrokeCap.Round
                                    )
                                )
                                drawRoundRect(
                                    color = (if (sel) Color.White else KGColors.accent).copy(alpha = 0.12f),
                                    topLeft = Offset(l, t),
                                    size = Size(w, h),
                                    cornerRadius = CornerRadius(8f, 8f)
                                )
                            }
                            manualMarker?.let { m ->
                                val cx = m.x * scale
                                val cy = m.y * scale
                                val rad = 12f + 16f * ringPulse
                                drawCircle(
                                    color = KGColors.amber.copy(alpha = 1f - ringPulse),
                                    radius = rad,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 3f)
                                )
                                drawCircle(
                                    color = KGColors.amber,
                                    radius = 6f,
                                    center = Offset(cx, cy)
                                )
                            }
                        }

                        // Лупа у маркера
                        manualMarker?.let { m ->
                            val r = 110
                            val lx = (m.x.roundToInt() - r).coerceIn(0, (bmp.width - 2 * r).coerceAtLeast(0))
                            val ly = (m.y.roundToInt() - r).coerceIn(0, (bmp.height - 2 * r).coerceAtLeast(0))
                            val w2 = minOf(2 * r, bmp.width - lx)
                            val h2 = minOf(2 * r, bmp.height - ly)
                            if (w2 > 0 && h2 > 0) {
                                val loupe = remember(m, bmp) { Bitmap.createBitmap(bmp, lx, ly, w2, h2) }
                                Box(
                                    Modifier
                                        .align(Alignment.TopCenter)
                                        .offset { IntOffset(0, 36) }
                                        .size(150.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, KGColors.amber, CircleShape)
                                ) {
                                    Image(loupe.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize())
                                    Canvas(Modifier.fillMaxSize()) {
                                        drawLine(
                                            KGColors.amber,
                                            Offset(size.width / 2, 0f),
                                            Offset(size.width / 2, size.height),
                                            strokeWidth = 1.5f
                                        )
                                        drawLine(
                                            KGColors.amber,
                                            Offset(0f, size.height / 2),
                                            Offset(size.width, size.height / 2),
                                            strokeWidth = 1.5f
                                        )
                                        drawCircle(KGColors.amber, radius = 5f, center = Offset(size.width / 2, size.height / 2))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Панель ручного ввода
            AnimatedVisibility(visible = showManual, enter = slideInVertically { it / 2 } + fadeIn(), exit = fadeOut()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(KGColors.card)
                        .border(1.dp, KGColors.amber.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Text("Не распознали этот фрагмент автоматически", color = KGColors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("Посмотрите на символ в лупе и введите его вручную — покажем клавиши.", color = KGColors.dim, fontSize = 12.sp, lineHeight = 17.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BasicTextField(
                            value = manualInput,
                            onValueChange = { if (it.length <= 2) manualInput = it },
                            textStyle = TextStyle(color = KGColors.text, fontSize = 18.sp, textAlign = TextAlign.Center),
                            modifier = Modifier
                                .size(width = 64.dp, height = 46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(KGColors.key)
                                .border(1.dp, KGColors.accent, RoundedCornerShape(10.dp))
                                .wrapContentSize(Alignment.Center)
                        )
                        Spacer(Modifier.size(10.dp))
                        Button(
                            onClick = {
                                val c = manualInput.trim().firstOrNull()
                                if (c != null) {
                                    showManual = false
                                    manualMarker = null
                                    onChar(c.toString())
                                }
                            },
                            enabled = manualInput.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = KGColors.accent),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Показать на клавиатуре", color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
            }

            // Статус и кнопки
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(10.dp).clip(CircleShape).background(
                        when (ocrState) {
                            "running" -> KGColors.accent
                            "done" -> KGColors.ok
                            else -> KGColors.amber
                        }
                    )
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    when (ocrState) {
                        "running" -> "Сканирую надписи…"
                        "done" -> "Найдено фрагментов: ${elements.size}. Коснитесь нужного."
                        else -> "Не нашёл текст. Коснитесь символа — покажу лупу и подскажу клавиши."
                    },
                    color = KGColors.dim,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Другое фото",
                    color = KGColors.accentSoft,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { resetAll() }
                        .padding(8.dp)
                )
            }
        }
    }

    // Шторка с распознанным фрагментом: символы-чипы
    sheetEl?.let { el ->
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { sheetEl = null },
            containerColor = KGColors.card
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("Фрагмент: «${el.text}»", color = KGColors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text("Какой из символов нужен?", color = KGColors.dim, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                val chars = el.text.toCharArray()
                    .distinct()
                    .filter { ch -> ch.isLetterOrDigit() || "!@#$%^&*()_+-=[]{};:'\"\\|,.<>/?№«»~".contains(ch) }
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chars.forEach { ch ->
                        Box(
                            Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(KGColors.key)
                                .border(1.dp, KGColors.accent, RoundedCornerShape(12.dp))
                                .clickable { sheetEl = null; onChar(ch.toString()) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(ch.toString(), color = KGColors.text, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
