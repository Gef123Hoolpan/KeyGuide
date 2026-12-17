package com.keyguide.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect as AndroidRect
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect as ComposeRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val Accent = Color(0xFF9B91FF)
private val Amber = Color(0xFF9CCBFF)
private val CardBg = Color(0xFF151B24)
private val ScreenBg = Color(0xFF0B0E14)
private val DimText = Color(0xFFA0A9B8)
private val White = Color(0xFFFFFFFF)
private val FrameColor = Color(0x669B91FF)

data class Frag(val text: String, val box: AndroidRect)

private fun downscale(source: Bitmap, maxSize: Int = 1280): Bitmap {
    val largest = maxOf(source.width, source.height)
    if (largest <= maxSize) return source
    val k = maxSize.toFloat() / largest
    val w = (source.width * k).roundToInt().coerceAtLeast(1)
    val h = (source.height * k).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(source, w, h, true)
}

private fun decodeScaled(context: Context, uri: Uri, maxSize: Int = 1600): Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > maxSize) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(onBack: () -> Unit, onSymbol: (String) -> Unit) {
    val context = LocalContext.current

    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var fragments by remember { mutableStateOf(listOf<Frag>()) }
    var scanning by remember { mutableStateOf(false) }
    var visibleCount by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<Frag?>(null) }
    var marker by remember { mutableStateOf<Offset?>(null) }
    var showManual by remember { mutableStateOf(false) }
    var manualChar by remember { mutableStateOf("") }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

    DisposableEffect(Unit) {
        onDispose { recognizer.close() }
    }

    LaunchedEffect(bitmap) {
        val bmp = bitmap ?: return@LaunchedEffect
        scanning = true
        fragments = emptyList()
        visibleCount = 0
        marker = null
        runCatching {
            recognizer.process(InputImage.fromBitmap(bmp, 0))
                .addOnSuccessListener { result ->
                    val found = mutableListOf<Frag>()
                    for (block in result.textBlocks) {
                        for (line in block.lines) {
                            if (line.text.isNotBlank()) {
                                found.add(Frag(line.text, line.boundingBox ?: AndroidRect()))
                            }
                        }
                    }
                    fragments = found
                    scanning = false
                }
                .addOnFailureListener {
                    scanning = false
                    Toast.makeText(context, "Не получилось распознать — попробуйте другой снимок", Toast.LENGTH_SHORT).show()
                }
        }.onFailure {
            scanning = false
        }
    }

    LaunchedEffect(fragments) {
        visibleCount = 0
        for (i in fragments.indices) {
            delay(40)
            visibleCount = i + 1
        }
    }

    // Снимок приходит прямо в память: ничего не сохраняется на диск и не попадает в галерею
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { shot ->
        if (shot != null) {
            bitmap = downscale(shot)
        } else {
            Toast.makeText(context, "Снимок не получен", Toast.LENGTH_SHORT).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val decoded = decodeScaled(context, uri)
        if (decoded != null) {
            bitmap = downscale(decoded)
        } else {
            Toast.makeText(context, "Файл не читается", Toast.LENGTH_SHORT).show()
        }
    }

    val scanTrans = rememberInfiniteTransition(label = "scan")
    val scanY by scanTrans.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
        label = "scanY"
    )

    val pulseTrans = rememberInfiniteTransition(label = "pulse")
    val pulseT by pulseTrans.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "pulseT"
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("Назад", color = Accent) }
            Spacer(Modifier.width(8.dp))
            Text("Сканер символа", fontSize = 20.sp, color = White)
        }

        if (bitmap == null) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Сфотографируйте надпись или символ —\nи КлавГид покажет, как его набрать",
                    color = DimText,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(28.dp))
                Button(
                    onClick = {
                        try {
                            cameraLauncher.launch(null)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Камера недоступна", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) { Text("Сделать фото") }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) { Text("Из галереи") }
            }
        } else {
            val fit = remember(bitmap, boxSize) {
                val bmp = bitmap
                if (bmp == null || boxSize.width == 0 || boxSize.height == 0) {
                    Triple(1f, 0f, 0f)
                } else {
                    val s = minOf(
                        boxSize.width.toFloat() / bmp.width,
                        boxSize.height.toFloat() / bmp.height
                    )
                    Triple(
                        s,
                        (boxSize.width - bmp.width * s) / 2f,
                        (boxSize.height - bmp.height * s) / 2f
                    )
                }
            }

            val imageBitmap = remember(bitmap) { bitmap?.asImageBitmap() }

            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0B0B0F))
                    .onSizeChanged { boxSize = it }
                    .pointerInput(fragments, fit) {
                        detectTapGestures { offset ->
                            val s = fit.first
                            if (s <= 0f) return@detectTapGestures
                            val ix = ((offset.x - fit.second) / s).roundToInt()
                            val iy = ((offset.y - fit.third) / s).roundToInt()
                            marker = offset
                            val hit = fragments.firstOrNull { it.box.contains(ix, iy) }
                            if (hit != null) selected = hit
                        }
                    }
            ) {
                bitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                    val s = fit.first
                    if (s <= 0f) return@Canvas
                    fragments.take(visibleCount).forEach { f ->
                        if (f.box.width() > 0 && f.box.height() > 0) {
                            val l = fit.second + f.box.left * s
                            val t = fit.third + f.box.top * s
                            val r = fit.second + f.box.right * s
                            val b = fit.third + f.box.bottom * s
                            drawRect(
                                color = FrameColor,
                                topLeft = Offset(l, t),
                                size = Size(r - l, b - t),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }

                if (scanning) {
                    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                        val y = scanY * size.height
                        drawLine(Accent, Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                        drawLine(
                            Accent.copy(alpha = 0.25f),
                            Offset(0f, y - 6f),
                            Offset(size.width, y - 6f),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                }

                androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                    marker?.let { m ->
                        val r = 14f + pulseT * 26f
                        drawCircle(
                            color = Amber.copy(alpha = 1f - pulseT),
                            radius = r,
                            center = m,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(color = Amber, radius = 5.dp.toPx(), center = m)
                    }
                }

                marker?.let { m ->
                    val bmp = bitmap
                    if (bmp != null && imageBitmap != null) {
                        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                            val s = fit.first
                            if (s <= 0f) return@Canvas
                            val loupeR = 56.dp.toPx()
                            val ix = ((m.x - fit.second) / s).roundToInt()
                            val iy = ((m.y - fit.third) / s).roundToInt()
                            val half = (loupeR / s).roundToInt().coerceAtLeast(4)
                            val srcL = (ix - half).coerceIn(0, bmp.width - 1)
                            val srcT = (iy - half).coerceIn(0, bmp.height - 1)
                            val srcR = (ix + half).coerceIn(srcL + 1, bmp.width)
                            val srcB = (iy + half).coerceIn(srcT + 1, bmp.height)
                            val cx = m.x.coerceIn(loupeR, size.width - loupeR)
                            val cy = m.y.coerceIn(loupeR, size.height - loupeR)
                            val circle = Path().apply {
                                addOval(ComposeRect(cx - loupeR, cy - loupeR, cx + loupeR, cy + loupeR))
                            }
                            clipPath(circle) {
                                drawImage(
                                    image = imageBitmap,
                                    srcOffset = IntOffset(srcL, srcT),
                                    srcSize = IntSize(srcR - srcL, srcB - srcT),
                                    dstOffset = IntOffset((cx - loupeR).roundToInt(), (cy - loupeR).roundToInt()),
                                    dstSize = IntSize((loupeR * 2f).roundToInt(), (loupeR * 2f).roundToInt())
                                )
                            }
                            drawCircle(color = White, radius = loupeR, center = Offset(cx, cy), style = Stroke(width = 3.dp.toPx()))
                            drawCircle(color = White, radius = 2.dp.toPx(), center = Offset(cx, cy))
                            drawLine(White, Offset(cx - 10.dp.toPx(), cy), Offset(cx + 10.dp.toPx(), cy), strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)
                            drawLine(White, Offset(cx, cy - 10.dp.toPx()), Offset(cx, cy + 10.dp.toPx()), strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                if (scanning) "Распознаю..."
                else if (fragments.isEmpty()) "Символы не найдены — тапните по фото и введите символ вручную"
                else "Найдено фрагментов: ${fragments.size}. Тапните по рамке или по фото — откроется лупа",
                color = DimText,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        try {
                            cameraLauncher.launch(null)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Камера недоступна", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Сделать фото") }
                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.weight(1f)
                ) { Text("Из галереи") }
                Button(
                    onClick = { showManual = true },
                    modifier = Modifier.weight(1f)
                ) { Text("Вручную") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    selected?.let { frag ->
        ModalBottomSheet(onDismissRequest = { selected = null }) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text("Фрагмент:", fontSize = 13.sp, color = DimText)
                Text(frag.text, fontSize = 18.sp, color = White)
                Spacer(Modifier.height(12.dp))
                Text("Какой из символов нужен?", fontSize = 13.sp, color = DimText)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    frag.text
                        .filter { !it.isWhitespace() }
                        .toCharArray()
                        .distinct()
                        .take(12)
                        .forEach { ch ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    selected = null
                                    onSymbol(ch.toString())
                                },
                                label = { Text(ch.toString(), fontSize = 16.sp) },
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }
                }
                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = {
                        selected = null
                        showManual = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Ввести символ вручную") }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showManual) {
        AlertDialog(
            onDismissRequest = { showManual = false },
            title = { Text("Введите символ") },
            text = {
                OutlinedTextField(
                    value = manualChar,
                    onValueChange = { v -> manualChar = v.take(1) },
                    singleLine = true,
                    placeholder = { Text("Например, @") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val c = manualChar.firstOrNull()
                    if (c != null) {
                        showManual = false
                        manualChar = ""
                        onSymbol(c.toString())
                    } else {
                        Toast.makeText(context, "Сначала введите символ", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Показать") }
            },
            dismissButton = {
                TextButton(onClick = { showManual = false }) { Text("Отмена") }
            }
        )
    }
}
