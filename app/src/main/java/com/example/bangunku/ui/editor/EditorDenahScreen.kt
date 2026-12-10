package com.example.bangunku.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bangunku.BangunKuApp
import com.example.bangunku.data.JenisRuangan
import com.example.bangunku.data.RuanganEntity
import com.example.bangunku.domain.keDomain
import com.example.bangunku.ui.components.BangunKuTopBar
import com.example.bangunku.ui.components.PrimaryButton
import com.example.bangunku.ui.theme.BangunKuTheme
import com.example.bangunku.util.formatMeter

// TODO(7b): Dinding, pintu, dan jendela di database BELUM ikut berubah saat ruangan diedit (akan dibentuk ulang di 7b).

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorDenahScreen(
    proyekId: Long,
    onLanjutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val app = context.applicationContext as BangunKuApp
    val viewModel: EditorDenahViewModel = viewModel(
        factory = EditorDenahViewModel.pabrik(
            app.denahRepository,
            app.proyekRepository,
            proyekId,
        ),
    )

    val denahLengkap by viewModel.denahLengkap.collectAsState()
    val daftarTumpangTindih by viewModel.daftarTumpangTindih.collectAsState()
    val ruanganTerpilihId = viewModel.ruanganTerpilihId
    val drafGeser = viewModel.drafGeser

    var dialogTambahTampil by remember { mutableStateOf(false) }
    var dialogHapusTampil by remember { mutableStateOf(false) }

    val ruanganList = denahLengkap?.ruangan ?: emptyList()
    val ruanganTerpilih = ruanganList.firstOrNull { it.id == ruanganTerpilihId }

    Scaffold(
        topBar = {
            BangunKuTopBar(
                title = "Editor Denah",
                onBackClick = onBackClick,
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
            ) {
                PrimaryButton(
                    text = "Lanjut ke Pilih Material",
                    onClick = onLanjutClick,
                )
            }
        },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (daftarTumpangTindih.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            text = "Ruangan tumpang tindih (lantai akan terhitung ganda)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFF0F4F8)),
            ) {
                KanvasEditorDenah(
                    ruanganList = ruanganList,
                    ruanganTerpilihId = ruanganTerpilihId,
                    drafGeser = drafGeser,
                    daftarTumpangTindih = daftarTumpangTindih,
                    onPilihRuangan = { id -> viewModel.pilihRuangan(id) },
                    onMulaiGeser = { id -> viewModel.mulaiGeser(id) },
                    onGeserKe = { totalDx, totalDy -> viewModel.geserKe(totalDx, totalDy) },
                    onSelesaiGeser = { viewModel.selesaiGeser() },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = { dialogTambahTampil = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Tambah ruangan")
                }

                OutlinedButton(
                    onClick = { dialogHapusTampil = true },
                    enabled = ruanganTerpilih != null,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Hapus")
                }
            }

            if (ruanganTerpilih != null) {
                PanelPropertiRuangan(
                    ruangan = ruanganTerpilih,
                    daftarRuangan = ruanganList,
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }

    if (dialogTambahTampil) {
        DialogPilihJenisRuangan(
            onDismiss = { dialogTambahTampil = false },
            onPilihJenis = { jenis ->
                dialogTambahTampil = false
                viewModel.tambahRuangan(jenis)
            },
        )
    }

    if (dialogHapusTampil && ruanganTerpilih != null) {
        AlertDialog(
            onDismissRequest = { dialogHapusTampil = false },
            title = { Text("Hapus Ruangan") },
            text = { Text("Hapus \"${ruanganTerpilih.nama}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        dialogHapusTampil = false
                        viewModel.hapusRuangan(ruanganTerpilih.id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogHapusTampil = false }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
fun KanvasEditorDenah(
    ruanganList: List<RuanganEntity>,
    ruanganTerpilihId: Long?,
    drafGeser: Pair<Double, Double>?,
    daftarTumpangTindih: Set<Long>,
    onPilihRuangan: (Long?) -> Unit,
    onMulaiGeser: (Long) -> Unit,
    onGeserKe: (Double, Double) -> Unit,
    onSelesaiGeser: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val bodyTextStyle = MaterialTheme.typography.bodySmall

    val currentRuanganList by rememberUpdatedState(ruanganList)
    val currentRuanganTerpilihId by rememberUpdatedState(ruanganTerpilihId)
    val currentDrafGeser by rememberUpdatedState(drafGeser)

    val currentOnPilihRuangan by rememberUpdatedState(onPilihRuangan)
    val currentOnMulaiGeser by rememberUpdatedState(onMulaiGeser)
    val currentOnGeserKe by rememberUpdatedState(onGeserKe)
    val currentOnSelesaiGeser by rememberUpdatedState(onSelesaiGeser)

    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(40f) }

    var totalDragPxX by remember { mutableFloatStateOf(0f) }
    var totalDragPxY by remember { mutableFloatStateOf(0f) }
    var isDraggingRoom by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier) {
        val canvasWidthPx = constraints.maxWidth.toFloat()
        val canvasHeightPx = constraints.maxHeight.toFloat()
        val paddingPx = with(density) { 24.dp.toPx() }

        var autoFitDone by remember { mutableStateOf(false) }
        LaunchedEffect(currentRuanganList, canvasWidthPx, canvasHeightPx) {
            if (!autoFitDone && canvasWidthPx > 0f && canvasHeightPx > 0f) {
                if (currentRuanganList.isNotEmpty()) {
                    val xMin = currentRuanganList.minOf { it.x }
                    val xMax = currentRuanganList.maxOf { it.x + it.panjang }
                    val yMin = currentRuanganList.minOf { it.y }
                    val yMax = currentRuanganList.maxOf { it.y + it.lebar }
                    val contentW = maxOf(1.0, xMax - xMin)
                    val contentH = maxOf(1.0, yMax - yMin)

                    val availW = canvasWidthPx - (paddingPx * 2)
                    val availH = canvasHeightPx - (paddingPx * 2)

                    val zoomW = availW / contentW
                    val zoomH = availH / contentH
                    zoom = minOf(zoomW, zoomH).toFloat().coerceIn(15f, 100f)

                    panX = paddingPx - (xMin * zoom).toFloat()
                    panY = paddingPx - (yMin * zoom).toFloat()
                } else {
                    val availW = canvasWidthPx - (paddingPx * 2)
                    val availH = canvasHeightPx - (paddingPx * 2)
                    zoom = minOf(availW / 10f, availH / 8f).coerceIn(15f, 100f)
                    panX = paddingPx
                    panY = paddingPx
                }
                autoFitDone = true
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        val mX = (tapOffset.x - panX) / zoom
                        val mY = (tapOffset.y - panY) / zoom

                        val hit = currentRuanganList.lastOrNull { r ->
                            val rx = if (r.id == currentRuanganTerpilihId && currentDrafGeser != null) currentDrafGeser!!.first else r.x
                            val ry = if (r.id == currentRuanganTerpilihId && currentDrafGeser != null) currentDrafGeser!!.second else r.y
                            mX >= rx && mX <= rx + r.panjang && mY >= ry && mY <= ry + r.lebar
                        }

                        if (hit != null) {
                            currentOnPilihRuangan(hit.id)
                        } else {
                            currentOnPilihRuangan(null)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, zoomFactor, _ ->
                        val selectedId = currentRuanganTerpilihId
                        val selectedRoom = currentRuanganList.firstOrNull { it.id == selectedId }

                        val touchX = (centroid.x - panX) / zoom
                        val touchY = (centroid.y - panY) / zoom

                        val isInsideSelected = selectedRoom != null &&
                            touchX >= selectedRoom.x && touchX <= selectedRoom.x + selectedRoom.panjang &&
                            touchY >= selectedRoom.y && touchY <= selectedRoom.y + selectedRoom.lebar

                        if (isInsideSelected && zoomFactor == 1.0f && pan != Offset.Zero) {
                            if (!isDraggingRoom) {
                                isDraggingRoom = true
                                totalDragPxX = 0f
                                totalDragPxY = 0f
                                currentOnMulaiGeser(selectedId!!)
                            }
                            totalDragPxX += pan.x
                            totalDragPxY += pan.y

                            val dxMeters = totalDragPxX / zoom
                            val dyMeters = totalDragPxY / zoom
                            currentOnGeserKe(dxMeters.toDouble(), dyMeters.toDouble())
                        } else {
                            if (isDraggingRoom) {
                                isDraggingRoom = false
                                currentOnSelesaiGeser()
                            }
                            zoom = (zoom * zoomFactor).coerceIn(15f, 120f)
                            panX += pan.x
                            panY += pan.y
                        }
                    }
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridMeter = 1.0f
                val canvasW = size.width
                val canvasH = size.height

                var curX = panX % (gridMeter * zoom)
                var meterCountX = 0
                while (curX < canvasW) {
                    val isFiveMeter = (meterCountX % 5 == 0)
                    drawLine(
                        color = if (isFiveMeter) Color.Gray.copy(alpha = 0.5f) else Color.Gray.copy(alpha = 0.2f),
                        start = Offset(curX, 0f),
                        end = Offset(curX, canvasH),
                        strokeWidth = if (isFiveMeter) 2f else 1f,
                    )
                    curX += gridMeter * zoom
                    meterCountX++
                }

                var curY = panY % (gridMeter * zoom)
                var meterCountY = 0
                while (curY < canvasH) {
                    val isFiveMeter = (meterCountY % 5 == 0)
                    drawLine(
                        color = if (isFiveMeter) Color.Gray.copy(alpha = 0.5f) else Color.Gray.copy(alpha = 0.2f),
                        start = Offset(0f, curY),
                        end = Offset(canvasW, curY),
                        strokeWidth = if (isFiveMeter) 2f else 1f,
                    )
                    curY += gridMeter * zoom
                    meterCountY++
                }

                currentRuanganList.forEach { r ->
                    val isSelected = r.id == currentRuanganTerpilihId
                    val isOverlap = daftarTumpangTindih.contains(r.id)

                    val rx = if (isSelected && currentDrafGeser != null) currentDrafGeser!!.first else r.x
                    val ry = if (isSelected && currentDrafGeser != null) currentDrafGeser!!.second else r.y

                    val leftPx = panX + (rx * zoom).toFloat()
                    val topPx = panY + (ry * zoom).toFloat()
                    val widthPx = (r.panjang * zoom).toFloat()
                    val heightPx = (r.lebar * zoom).toFloat()

                    val fillColor = when {
                        isOverlap -> Color(0xFFFFCDD2)
                        else -> warnaUntukJenis(r.jenis)
                    }

                    drawRoundRect(
                        color = fillColor,
                        topLeft = Offset(leftPx, topPx),
                        size = Size(widthPx, heightPx),
                        cornerRadius = CornerRadius(4f, 4f),
                    )

                    val borderColor = when {
                        isOverlap -> Color(0xFFD32F2F)
                        isSelected -> Color(0xFF1E5AA8)
                        else -> Color.Gray
                    }
                    drawRoundRect(
                        color = borderColor,
                        topLeft = Offset(leftPx, topPx),
                        size = Size(widthPx, heightPx),
                        cornerRadius = CornerRadius(4f, 4f),
                        style = Stroke(width = if (isSelected) 6f else 2f),
                    )

                    if (isSelected) {
                        val handleRadius = 8f
                        val corners = listOf(
                            Offset(leftPx, topPx),
                            Offset(leftPx + widthPx, topPx),
                            Offset(leftPx, topPx + heightPx),
                            Offset(leftPx + widthPx, topPx + heightPx),
                        )
                        corners.forEach { corner ->
                            drawCircle(color = Color(0xFF1E5AA8), radius = handleRadius, center = corner)
                        }
                    }

                    val labelText = "${r.nama}\n${formatMeter(r.panjang)} x ${formatMeter(r.lebar)} m"
                    val measuredText = textMeasurer.measure(
                        text = labelText,
                        style = bodyTextStyle.copy(
                            color = if (isOverlap) Color(0xFFB71C1C) else Color(0xFF1A1C1E),
                        ),
                    )

                    if (widthPx > 30f && heightPx > 20f) {
                        drawText(
                            textLayoutResult = measuredText,
                            topLeft = Offset(
                                leftPx + (widthPx - measuredText.size.width) / 2f,
                                topPx + (heightPx - measuredText.size.height) / 2f,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelPropertiRuangan(
    ruangan: RuanganEntity,
    daftarRuangan: List<RuanganEntity>,
    viewModel: EditorDenahViewModel,
    modifier: Modifier = Modifier,
) {
    var namaInput by remember(ruangan.id) { mutableStateOf(ruangan.nama) }
    var panjangInput by remember(ruangan.id) { mutableStateOf(formatMeter(ruangan.panjang)) }
    var lebarInput by remember(ruangan.id) { mutableStateOf(formatMeter(ruangan.lebar)) }
    var xInput by remember(ruangan.id) { mutableStateOf(formatMeter(ruangan.x)) }
    var yInput by remember(ruangan.id) { mutableStateOf(formatMeter(ruangan.y)) }

    val domainList = remember(daftarRuangan) { daftarRuangan.map { it.keDomain() } }
    val rDomain = remember(ruangan) { ruangan.keDomain() }
    val jarakKiri = remember(rDomain, domainList) { GeometriRuangan.jarakKeKiri(rDomain, domainList) }
    var jarakInput by remember(ruangan.id, jarakKiri) { mutableStateOf(if (jarakKiri != null) formatMeter(jarakKiri) else "") }

    fun submitNama() {
        val ok = viewModel.simpanNama(ruangan.id, namaInput)
        if (!ok) namaInput = ruangan.nama
    }

    fun submitUkuran() {
        val ok = viewModel.simpanUkuran(ruangan.id, panjangInput, lebarInput)
        if (!ok) {
            panjangInput = formatMeter(ruangan.panjang)
            lebarInput = formatMeter(ruangan.lebar)
        }
    }

    fun submitPosisi() {
        val ok = viewModel.simpanPosisi(ruangan.id, xInput, yInput)
        if (!ok) {
            xInput = formatMeter(ruangan.x)
            yInput = formatMeter(ruangan.y)
        }
    }

    fun submitJarak() {
        if (jarakKiri != null) {
            val ok = viewModel.simpanJarakKiri(ruangan.id, jarakInput)
            if (!ok) jarakInput = formatMeter(jarakKiri)
        }
    }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Properti Ruangan", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

        OutlinedTextField(
            value = namaInput,
            onValueChange = { namaInput = it },
            label = { Text("Nama ruangan") },
            isError = viewModel.namaError != null,
            supportingText = viewModel.namaError?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submitNama() }),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { if (!it.isFocused) submitNama() },
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = panjangInput,
                onValueChange = { panjangInput = it },
                label = { Text("Panjang (m)") },
                isError = viewModel.panjangError != null,
                supportingText = viewModel.panjangError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitUkuran() }),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { if (!it.isFocused) submitUkuran() },
            )
            OutlinedTextField(
                value = lebarInput,
                onValueChange = { lebarInput = it },
                label = { Text("Lebar (m)") },
                isError = viewModel.lebarError != null,
                supportingText = viewModel.lebarError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitUkuran() }),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { if (!it.isFocused) submitUkuran() },
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = xInput,
                onValueChange = { xInput = it },
                label = { Text("Posisi X (m)") },
                isError = viewModel.xError != null,
                supportingText = viewModel.xError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitPosisi() }),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { if (!it.isFocused) submitPosisi() },
            )
            OutlinedTextField(
                value = yInput,
                onValueChange = { yInput = it },
                label = { Text("Posisi Y (m)") },
                isError = viewModel.yError != null,
                supportingText = viewModel.yError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitPosisi() }),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { if (!it.isFocused) submitPosisi() },
            )
        }

        OutlinedTextField(
            value = if (jarakKiri != null) jarakInput else "",
            onValueChange = { jarakInput = it },
            label = { Text("Jarak ke ruang sebelah kiri (m)") },
            enabled = jarakKiri != null,
            isError = viewModel.jarakError != null,
            supportingText = viewModel.jarakError?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submitJarak() }),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { if (!it.isFocused) submitJarak() },
        )
    }
}

@Composable
private fun DialogPilihJenisRuangan(
    onDismiss: () -> Unit,
    onPilihJenis: (JenisRuangan) -> Unit,
) {
    val opsiJenis = listOf(
        JenisRuangan.KAMAR_TIDUR to "Kamar Tidur (3 x 3 m)",
        JenisRuangan.KAMAR_MANDI_WC to "Kamar Mandi / WC (2 x 1.5 m)",
        JenisRuangan.DAPUR to "Dapur (2 x 1.5 m)",
        JenisRuangan.RUANG_TAMU to "Ruang Tamu (4 x 3 m)",
        JenisRuangan.KORIDOR to "Koridor (3 x 1 m)",
        JenisRuangan.LAINNYA to "Lainnya (3 x 3 m)",
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Ruangan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                opsiJenis.forEach { (jenis, label) ->
                    Card(
                        onClick = { onPilihJenis(jenis) },
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}

private fun warnaUntukJenis(jenis: JenisRuangan): Color = when (jenis) {
    JenisRuangan.KAMAR_TIDUR -> Color(0xFFE3F2FD)
    JenisRuangan.KAMAR_MANDI_WC -> Color(0xFFE0F7FA)
    JenisRuangan.DAPUR -> Color(0xFFFFF8E1)
    JenisRuangan.RUANG_TAMU -> Color(0xFFF3E5F5)
    JenisRuangan.KORIDOR -> Color(0xFFECEFF1)
    JenisRuangan.LAINNYA -> Color(0xFFF5F5F5)
}

@Preview(showBackground = true)
@Composable
fun EditorDenahScreenPreview() {
    BangunKuTheme {
        EditorDenahScreen(
            proyekId = 1L,
            onLanjutClick = {},
        )
    }
}
