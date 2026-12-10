package com.example.bangunku.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bangunku.BangunKuApp
import com.example.bangunku.data.JenisRuangan
import com.example.bangunku.data.RuanganEntity
import com.example.bangunku.ui.components.BangunKuTopBar
import com.example.bangunku.ui.components.PrimaryButton
import com.example.bangunku.ui.theme.BangunKuTheme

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
            // Peringatan Tumpang Tindih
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

            // Kanvas 2D Editor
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
                    onGeser = { id, dx, dy -> viewModel.geser(id, dx, dy) },
                    onSelesaiGeser = { viewModel.selesaiGeser() },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Baris Alat (Tambah Ruangan & Hapus)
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

            // Panel Properti Ruangan (Bila ada yang dipilih)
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

    // Dialog Tambah Ruangan
    if (dialogTambahTampil) {
        DialogPilihJenisRuangan(
            onDismiss = { dialogTambahTampil = false },
            onPilihJenis = { jenis ->
                dialogTambahTampil = false
                viewModel.tambahRuangan(jenis)
            },
        )
    }

    // Dialog Hapus Ruangan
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
    onGeser: (Long, Double, Double) -> Unit,
    onSelesaiGeser: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()

    var panX by remember { mutableFloatStateOf(40f) }
    var panY by remember { mutableFloatStateOf(40f) }
    var zoom by remember { mutableFloatStateOf(40f) }

    var autoFitDone by remember { mutableStateOf(false) }
    LaunchedEffect(ruanganList) {
        if (!autoFitDone) {
            zoom = 40f
            panX = 40f
            panY = 40f
            autoFitDone = true
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline
    val bodyTextStyle = MaterialTheme.typography.bodySmall

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { tapOffset ->
                    val mX = (tapOffset.x - panX) / zoom
                    val mY = (tapOffset.y - panY) / zoom

                    val hit = ruanganList.lastOrNull { r ->
                        val rx = if (r.id == ruanganTerpilihId && drafGeser != null) drafGeser.first else r.x
                        val ry = if (r.id == ruanganTerpilihId && drafGeser != null) drafGeser.second else r.y
                        mX >= rx && mX <= rx + r.panjang && mY >= ry && mY <= ry + r.lebar
                    }

                    if (hit != null) {
                        onPilihRuangan(hit.id)
                    } else {
                        onPilihRuangan(null)
                    }
                }
            }
            .pointerInput(ruanganTerpilihId, drafGeser) {
                detectTransformGestures { _, pan, zoomFactor, _ ->
                    if (ruanganTerpilihId != null && pan != Offset.Zero) {
                        val dxMeters = pan.x / zoom
                        val dyMeters = pan.y / zoom
                        onGeser(ruanganTerpilihId, dxMeters.toDouble(), dyMeters.toDouble())
                        onSelesaiGeser()
                    } else {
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
                    color = if (isFiveMeter) outlineColor.copy(alpha = 0.5f) else outlineColor.copy(alpha = 0.2f),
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
                    color = if (isFiveMeter) outlineColor.copy(alpha = 0.5f) else outlineColor.copy(alpha = 0.2f),
                    start = Offset(0f, curY),
                    end = Offset(canvasW, curY),
                    strokeWidth = if (isFiveMeter) 2f else 1f,
                )
                curY += gridMeter * zoom
                meterCountY++
            }

            ruanganList.forEach { r ->
                val isSelected = r.id == ruanganTerpilihId
                val isOverlap = daftarTumpangTindih.contains(r.id)

                val rx = if (isSelected && drafGeser != null) drafGeser.first else r.x
                val ry = if (isSelected && drafGeser != null) drafGeser.second else r.y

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
                    isSelected -> primaryColor
                    else -> outlineColor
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
                        drawCircle(color = primaryColor, radius = handleRadius, center = corner)
                    }
                }

                val labelText = "${r.nama}\n${r.panjang} x ${r.lebar} m"
                val measuredText = textMeasurer.measure(
                    text = labelText,
                    style = bodyTextStyle.copy(color = if (isOverlap) Color(0xFFB71C1C) else Color(0xFF1A1C1E)),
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

@Composable
private fun PanelPropertiRuangan(
    ruangan: RuanganEntity,
    daftarRuangan: List<RuanganEntity>,
    viewModel: EditorDenahViewModel,
    modifier: Modifier = Modifier,
) {
    var namaInput by remember(ruangan.id, ruangan.nama) { mutableStateOf(ruangan.nama) }
    var panjangInput by remember(ruangan.id, ruangan.panjang) { mutableStateOf(ruangan.panjang.toString()) }
    var lebarInput by remember(ruangan.id, ruangan.lebar) { mutableStateOf(ruangan.lebar.toString()) }
    var xInput by remember(ruangan.id, ruangan.x) { mutableStateOf(ruangan.x.toString()) }
    var yInput by remember(ruangan.id, ruangan.y) { mutableStateOf(ruangan.y.toString()) }

    val jarakKiri = GeometriRuangan.jarakKeKiriEntity(ruangan, daftarRuangan)
    var jarakInput by remember(ruangan.id, jarakKiri) { mutableStateOf(jarakKiri?.toString() ?: "") }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Properti Ruangan", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

        OutlinedTextField(
            value = namaInput,
            onValueChange = {
                namaInput = it
                viewModel.ubahNama(ruangan.id, it)
            },
            label = { Text("Nama ruangan") },
            isError = viewModel.namaError != null,
            supportingText = viewModel.namaError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = panjangInput,
                onValueChange = {
                    panjangInput = it
                    viewModel.ubahUkuran(ruangan.id, it, lebarInput)
                },
                label = { Text("Panjang (m)") },
                isError = viewModel.panjangError != null,
                supportingText = viewModel.panjangError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = lebarInput,
                onValueChange = {
                    lebarInput = it
                    viewModel.ubahUkuran(ruangan.id, panjangInput, it)
                },
                label = { Text("Lebar (m)") },
                isError = viewModel.lebarError != null,
                supportingText = viewModel.lebarError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = xInput,
                onValueChange = {
                    xInput = it
                    viewModel.ubahPosisi(ruangan.id, it, yInput)
                },
                label = { Text("Posisi X (m)") },
                isError = viewModel.xError != null,
                supportingText = viewModel.xError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = yInput,
                onValueChange = {
                    yInput = it
                    viewModel.ubahPosisi(ruangan.id, xInput, it)
                },
                label = { Text("Posisi Y (m)") },
                isError = viewModel.yError != null,
                supportingText = viewModel.yError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }

        OutlinedTextField(
            value = if (jarakKiri != null) jarakInput else "",
            onValueChange = {
                jarakInput = it
                viewModel.ubahJarakKiri(ruangan.id, it)
            },
            label = { Text("Jarak ke ruang sebelah kiri (m)") },
            enabled = jarakKiri != null,
            isError = viewModel.jarakError != null,
            supportingText = viewModel.jarakError?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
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
