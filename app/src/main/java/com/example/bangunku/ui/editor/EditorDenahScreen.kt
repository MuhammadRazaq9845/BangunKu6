package com.example.bangunku.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.material3.SmallFloatingActionButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bangunku.BangunKuApp
import com.example.bangunku.data.DataAwal
import com.example.bangunku.data.DindingEntity
import com.example.bangunku.data.JendelaEntity
import com.example.bangunku.data.JenisRuangan
import com.example.bangunku.data.PintuEntity
import com.example.bangunku.data.RuanganEntity
import com.example.bangunku.domain.keDomain
import com.example.bangunku.ui.components.BangunKuTopBar
import com.example.bangunku.ui.components.PrimaryButton
import com.example.bangunku.ui.theme.BangunKuTheme
import com.example.bangunku.util.formatMeter
import com.example.bangunku.util.formatRupiah
import kotlin.math.hypot
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorDenahScreen(
    proyekId: Long,
    onLanjutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    templateId: Long? = null,
    judul: String = "Editor Denah",
    teksTombolLanjut: String = "Lanjut ke Pilih Material",
) {
    val context = LocalContext.current
    val app = context.applicationContext as BangunKuApp
    val viewModel: EditorDenahViewModel = viewModel(
        key = if (templateId != null) "editor_template_$templateId" else "editor_proyek_$proyekId",
        factory = EditorDenahViewModel.pabrik(
            app.denahRepository,
            app.proyekRepository,
            app.materialRepository,
            proyekId,
            templateRepository = app.templateRepository,
            templateId = templateId,
        ),
    )

    val denahLengkap by viewModel.denahLengkap.collectAsState()
    val daftarTumpangTindih by viewModel.daftarTumpangTindih.collectAsState()
    val estimasi by viewModel.estimasi.collectAsState()
    val ruanganTerpilihId = viewModel.ruanganTerpilihId
    val dindingTerpilihId = viewModel.dindingTerpilihId
    val bukaanTerpilih = viewModel.bukaanTerpilih
    val drafGeser = viewModel.drafGeser

    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    var dialogTambahTampil by remember { mutableStateOf(false) }
    var dialogHapusTampil by remember { mutableStateOf(false) }
    var dialogKeluarTampil by remember { mutableStateOf(false) }

    val mintaKeluar: () -> Unit = {
        scope.launch {
            focusManager.clearFocus(force = true)
            withFrameNanos { }
            dialogKeluarTampil = true
        }
    }

    BackHandler(enabled = !dialogKeluarTampil && !dialogTambahTampil && !dialogHapusTampil) {
        mintaKeluar()
    }

    val dataSudahDimuat = denahLengkap != null
    val ruanganList = denahLengkap?.ruangan ?: emptyList()
    val dindingList = denahLengkap?.dinding ?: emptyList()
    val pintuList = denahLengkap?.pintu ?: emptyList()
    val jendelaList = denahLengkap?.jendela ?: emptyList()
    val ruanganTerpilih = ruanganList.firstOrNull { it.id == ruanganTerpilihId }
    val dindingTerpilih = dindingList.firstOrNull { it.id == dindingTerpilihId }
    val pintuTerpilih = if (bukaanTerpilih?.jenis == JenisBukaan.PINTU) pintuList.firstOrNull { it.id == bukaanTerpilih.id } else null
    val jendelaTerpilih = if (bukaanTerpilih?.jenis == JenisBukaan.JENDELA) jendelaList.firstOrNull { it.id == bukaanTerpilih.id } else null

    Scaffold(
        topBar = {
            BangunKuTopBar(
                title = judul,
                onBackClick = mintaKeluar,
                actions = {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(end = 16.dp),
                    ) {
                        Text(
                            text = "Estimasi",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val teksHarga = estimasi?.let { formatRupiah(it.totalBiaya) } ?: "-"
                        Text(
                            text = teksHarga,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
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
                    text = teksTombolLanjut,
                    onClick = {
                        scope.launch {
                            focusManager.clearFocus(force = true)
                            withFrameNanos { }
                            if (templateId != null) {
                                viewModel.sinkronLuasTemplate()
                            } else {
                                viewModel.sinkronTotalEstimasi()
                            }
                            onLanjutClick()
                        }
                    },
                )
            }
        },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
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
                    dataSudahDimuat = dataSudahDimuat,
                    ruanganList = ruanganList,
                    dindingList = dindingList,
                    pintuList = pintuList,
                    jendelaList = jendelaList,
                    ruanganTerpilihId = ruanganTerpilihId,
                    dindingTerpilihId = dindingTerpilihId,
                    bukaanTerpilih = bukaanTerpilih,
                    drafGeser = drafGeser,
                    daftarTumpangTindih = daftarTumpangTindih,
                    onPilihRuangan = { id ->
                        scope.launch {
                            focusManager.clearFocus(force = true)
                            withFrameNanos { }
                            viewModel.pilihRuangan(id)
                        }
                    },
                    onPilihDinding = { id ->
                        scope.launch {
                            focusManager.clearFocus(force = true)
                            withFrameNanos { }
                            viewModel.pilihDinding(id)
                        }
                    },
                    onPilihBukaan = { jenis, id ->
                        scope.launch {
                            focusManager.clearFocus(force = true)
                            withFrameNanos { }
                            viewModel.pilihBukaan(jenis, id)
                        }
                    },
                    onMulaiGeser = { id -> viewModel.mulaiGeser(id) },
                    onGeserKe = { totalDx, totalDy -> viewModel.geserKe(totalDx, totalDy) },
                    onSelesaiGeser = { viewModel.selesaiGeser() },
                    onBatalGeser = { viewModel.batalGeser() },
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
            } else if (dindingTerpilih != null) {
                PanelPropertiDinding(
                    dinding = dindingTerpilih,
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
            } else if (pintuTerpilih != null) {
                val dinding = dindingList.firstOrNull { it.id == pintuTerpilih.dindingId }
                if (dinding != null) {
                    PanelPropertiBukaan(
                        jenis = JenisBukaan.PINTU,
                        id = pintuTerpilih.id,
                        lebar = pintuTerpilih.lebar,
                        tinggi = pintuTerpilih.tinggi,
                        posisi = pintuTerpilih.posisi,
                        panjangDinding = hypot(dinding.x2 - dinding.x1, dinding.y2 - dinding.y1),
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            } else if (jendelaTerpilih != null) {
                val dinding = dindingList.firstOrNull { it.id == jendelaTerpilih.dindingId }
                if (dinding != null) {
                    PanelPropertiBukaan(
                        jenis = JenisBukaan.JENDELA,
                        id = jendelaTerpilih.id,
                        lebar = jendelaTerpilih.lebar,
                        tinggi = jendelaTerpilih.tinggi,
                        posisi = jendelaTerpilih.posisi,
                        panjangDinding = hypot(dinding.x2 - dinding.x1, dinding.y2 - dinding.y1),
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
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

    if (dialogKeluarTampil) {
        AlertDialog(
            onDismissRequest = { dialogKeluarTampil = false },
            title = { Text("Keluar dari Editor?") },
            text = { Text("Semua perubahan denah sudah tersimpan otomatis.") },
            confirmButton = {
                Button(
                    onClick = {
                        dialogKeluarTampil = false
                        if (templateId != null) {
                            viewModel.sinkronLuasTemplate()
                        } else {
                            viewModel.sinkronTotalEstimasi()
                        }
                        onBackClick()
                    },
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogKeluarTampil = false }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
fun KanvasEditorDenah(
    dataSudahDimuat: Boolean,
    ruanganList: List<RuanganEntity>,
    dindingList: List<DindingEntity>,
    pintuList: List<PintuEntity>,
    jendelaList: List<JendelaEntity>,
    ruanganTerpilihId: Long?,
    dindingTerpilihId: Long?,
    bukaanTerpilih: BukaanTerpilih?,
    drafGeser: Pair<Double, Double>?,
    daftarTumpangTindih: Set<Long>,
    onPilihRuangan: (Long?) -> Unit,
    onPilihDinding: (Long?) -> Unit,
    onPilihBukaan: (JenisBukaan, Long?) -> Unit,
    onMulaiGeser: (Long) -> Unit,
    onGeserKe: (Double, Double) -> Unit,
    onSelesaiGeser: () -> Unit,
    onBatalGeser: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val bodyTextStyle = MaterialTheme.typography.bodySmall

    val currentRuanganList by rememberUpdatedState(ruanganList)
    val currentDindingList by rememberUpdatedState(dindingList)
    val currentPintuList by rememberUpdatedState(pintuList)
    val currentJendelaList by rememberUpdatedState(jendelaList)
    val currentRuanganTerpilihId by rememberUpdatedState(ruanganTerpilihId)
    val currentDindingTerpilihId by rememberUpdatedState(dindingTerpilihId)
    val currentBukaanTerpilih by rememberUpdatedState(bukaanTerpilih)
    val currentDrafGeser by rememberUpdatedState(drafGeser)

    val currentOnPilihRuangan by rememberUpdatedState(onPilihRuangan)
    val currentOnPilihDinding by rememberUpdatedState(onPilihDinding)
    val currentOnPilihBukaan by rememberUpdatedState(onPilihBukaan)
    val currentOnMulaiGeser by rememberUpdatedState(onMulaiGeser)
    val currentOnGeserKe by rememberUpdatedState(onGeserKe)
    val currentOnSelesaiGeser by rememberUpdatedState(onSelesaiGeser)
    val currentOnBatalGeser by rememberUpdatedState(onBatalGeser)

    val dindingPerId = remember(dindingList) { dindingList.associateBy { it.id } }

    val drafDindingList = remember(ruanganList, drafGeser, ruanganTerpilihId) {
        if (drafGeser != null) {
            val persegiList = ruanganList.map { r ->
                val rx = if (r.id == ruanganTerpilihId) drafGeser.first else r.x
                val ry = if (r.id == ruanganTerpilihId) drafGeser.second else r.y
                DataAwal.Persegi(rx, ry, r.panjang, r.lebar)
            }
            DataAwal.bentukDinding(persegiList)
        } else {
            emptyList()
        }
    }

    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(40f) }

    BoxWithConstraints(modifier = modifier) {
        val canvasWidthPx = constraints.maxWidth.toFloat()
        val canvasHeightPx = constraints.maxHeight.toFloat()
        val paddingPx = with(density) { 24.dp.toPx() }

        fun terapkanFitKeLayar() {
            if (canvasWidthPx <= 0f || canvasHeightPx <= 0f) return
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
        }

        var autoFitDone by remember { mutableStateOf(false) }
        LaunchedEffect(dataSudahDimuat, canvasWidthPx, canvasHeightPx) {
            if (!autoFitDone && dataSudahDimuat && canvasWidthPx > 0f && canvasHeightPx > 0f) {
                terapkanFitKeLayar()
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

                        if (currentDrafGeser == null) {
                            val toleransiPx = with(density) { 14.dp.toPx() }
                            val toleransiMeter = (toleransiPx / zoom).toDouble()
                            val bukaanRes = GeometriBukaan.cariBukaanTerdekat(
                                x = mX.toDouble(),
                                y = mY.toDouble(),
                                dinding = currentDindingList,
                                pintu = currentPintuList,
                                jendela = currentJendelaList,
                                toleransiMeter = toleransiMeter,
                            )
                            if (bukaanRes != null) {
                                currentOnPilihBukaan(bukaanRes.jenis, bukaanRes.id)
                                return@detectTapGestures
                            }

                            val dindingId = GeometriDinding.cariDindingTerdekat(
                                x = mX.toDouble(),
                                y = mY.toDouble(),
                                dinding = currentDindingList,
                                toleransiMeter = toleransiMeter,
                            )
                            if (dindingId != null) {
                                currentOnPilihDinding(dindingId)
                                return@detectTapGestures
                            }
                        }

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
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downPos = down.position
                        val selectedId = currentRuanganTerpilihId

                        val selectedRoom = currentRuanganList.firstOrNull { it.id == selectedId }
                        val touchMetersX = (downPos.x - panX) / zoom
                        val touchMetersY = (downPos.y - panY) / zoom

                        val isInsideSelected = selectedRoom != null && run {
                            val rx = currentDrafGeser?.first ?: selectedRoom.x
                            val ry = currentDrafGeser?.second ?: selectedRoom.y
                            touchMetersX >= rx && touchMetersX <= rx + selectedRoom.panjang &&
                                touchMetersY >= ry && touchMetersY <= ry + selectedRoom.lebar
                        }

                        var mode = if (isInsideSelected) 1 else 0 // 1 = GESER_RUANGAN, 0 = PAN, 2 = ZOOM_PAN
                        var hasStartedDragRoom = false
                        var totalDragPxX = 0f
                        var totalDragPxY = 0f

                        do {
                            val event = awaitPointerEvent()
                            val pressedPointers = event.changes.filter { it.pressed }

                            if (pressedPointers.size > 1) {
                                if (mode == 1) {
                                    if (hasStartedDragRoom) {
                                        currentOnBatalGeser()
                                    }
                                    hasStartedDragRoom = false
                                }
                                mode = 2
                            }

                            when (mode) {
                                1 -> {
                                    if (pressedPointers.size == 1) {
                                        val change = event.changes.firstOrNull { it.pressed }
                                        if (change != null) {
                                            val delta = change.position - change.previousPosition
                                            totalDragPxX += delta.x
                                            totalDragPxY += delta.y

                                            val dist = kotlin.math.hypot(totalDragPxX, totalDragPxY)
                                            if (!hasStartedDragRoom && dist > touchSlop) {
                                                hasStartedDragRoom = true
                                                currentOnMulaiGeser(selectedId!!)
                                            }

                                            if (hasStartedDragRoom) {
                                                change.consume()
                                                val dxMeters = totalDragPxX / zoom
                                                val dyMeters = totalDragPxY / zoom
                                                currentOnGeserKe(dxMeters.toDouble(), dyMeters.toDouble())
                                            }
                                        }
                                    }
                                }
                                0, 2 -> {
                                    val zoomFactor = event.calculateZoom()
                                    val panDelta = event.calculatePan()

                                    if (zoomFactor != 1.0f || panDelta != Offset.Zero) {
                                        zoom = (zoom * zoomFactor).coerceIn(15f, 120f)
                                        panX += panDelta.x
                                        panY += panDelta.y
                                        event.changes.forEach { it.consume() }
                                    }
                                }
                            }
                        } while (event.changes.any { it.pressed })

                        if (mode == 1 && hasStartedDragRoom) {
                            currentOnSelesaiGeser()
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

                if (currentDrafGeser != null) {
                    drafDindingList.forEach { s ->
                        val x1Px = panX + (s.x1 * zoom).toFloat()
                        val y1Px = panY + (s.y1 * zoom).toFloat()
                        val x2Px = panX + (s.x2 * zoom).toFloat()
                        val y2Px = panY + (s.y2 * zoom).toFloat()
                        drawLine(
                            color = Color(0xFF37474F),
                            start = Offset(x1Px, y1Px),
                            end = Offset(x2Px, y2Px),
                            strokeWidth = 3f,
                        )
                    }
                } else {
                    currentDindingList.forEach { d ->
                        val isSelected = d.id == currentDindingTerpilihId
                        val x1Px = panX + (d.x1 * zoom).toFloat()
                        val y1Px = panY + (d.y1 * zoom).toFloat()
                        val x2Px = panX + (d.x2 * zoom).toFloat()
                        val y2Px = panY + (d.y2 * zoom).toFloat()
                        val baseWidth = maxOf(3f, (d.tebal * zoom).toFloat())
                        val strokeWidth = if (isSelected) baseWidth + 3f else baseWidth
                        val color = if (isSelected) Color(0xFF1E5AA8) else Color(0xFF37474F)

                        drawLine(
                            color = color,
                            start = Offset(x1Px, y1Px),
                            end = Offset(x2Px, y2Px),
                            strokeWidth = strokeWidth,
                        )
                    }

                    currentPintuList.forEach { p ->
                        val d = dindingPerId[p.dindingId] ?: return@forEach
                        val dx = d.x2 - d.x1
                        val dy = d.y2 - d.y1
                        if (dx * dx + dy * dy == 0.0) return@forEach
                        val (start, end) = GeometriBukaan.segmenBukaan(d, p.posisi, p.lebar)
                        val x1Px = panX + (start.first * zoom).toFloat()
                        val y1Px = panY + (start.second * zoom).toFloat()
                        val x2Px = panX + (end.first * zoom).toFloat()
                        val y2Px = panY + (end.second * zoom).toFloat()
                        val baseDindingTebal = d.tebal.toFloat()
                        val isSelected = currentBukaanTerpilih?.let { it.jenis == JenisBukaan.PINTU && it.id == p.id } == true
                        val baseStroke = maxOf(4f, baseDindingTebal * zoom) + 2f
                        val strokeWidth = if (isSelected) baseStroke + 3f else baseStroke
                        val color = if (isSelected) Color(0xFFFF8F00) else Color(0xFF8D6E63)

                        drawLine(
                            color = color,
                            start = Offset(x1Px, y1Px),
                            end = Offset(x2Px, y2Px),
                            strokeWidth = strokeWidth,
                        )
                    }

                    currentJendelaList.forEach { j ->
                        val d = dindingPerId[j.dindingId] ?: return@forEach
                        val dx = d.x2 - d.x1
                        val dy = d.y2 - d.y1
                        if (dx * dx + dy * dy == 0.0) return@forEach
                        val (start, end) = GeometriBukaan.segmenBukaan(d, j.posisi, j.lebar)
                        val x1Px = panX + (start.first * zoom).toFloat()
                        val y1Px = panY + (start.second * zoom).toFloat()
                        val x2Px = panX + (end.first * zoom).toFloat()
                        val y2Px = panY + (end.second * zoom).toFloat()
                        val baseDindingTebal = d.tebal.toFloat()
                        val isSelected = currentBukaanTerpilih?.let { it.jenis == JenisBukaan.JENDELA && it.id == j.id } == true
                        val baseStroke = maxOf(4f, baseDindingTebal * zoom) + 2f
                        val strokeWidth = if (isSelected) baseStroke + 3f else baseStroke
                        val color = if (isSelected) Color(0xFFFF8F00) else Color(0xFF29B6F6)

                        drawLine(
                            color = color,
                            start = Offset(x1Px, y1Px),
                            end = Offset(x2Px, y2Px),
                            strokeWidth = strokeWidth,
                        )
                    }
                }
            }
        }

        SmallFloatingActionButton(
            onClick = { terapkanFitKeLayar() },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Pas ke layar",
            )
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
    val domainList = remember(daftarRuangan) { daftarRuangan.map { it.keDomain() } }
    val rDomain = remember(ruangan) { ruangan.keDomain() }
    val jarakKiri = remember(rDomain, domainList) { GeometriRuangan.jarakKeKiri(rDomain, domainList) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Properti Ruangan", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

        // Nama
        FieldProperti(
            key = ruangan.id,
            label = "Nama ruangan",
            valueFormatted = ruangan.nama,
            error = viewModel.namaError,
            onSave = { text -> viewModel.simpanNama(ruangan.id, text) },
            isNameField = true,
        )

        // Panjang & Lebar
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FieldProperti(
                key = ruangan.id,
                label = "Panjang (m)",
                valueFormatted = formatMeter(ruangan.panjang),
                error = viewModel.panjangError,
                keyboardType = KeyboardType.Number,
                onSave = { text -> viewModel.simpanUkuran(ruangan.id, text, formatMeter(ruangan.lebar)) },
                modifier = Modifier.weight(1f),
            )
            FieldProperti(
                key = ruangan.id,
                label = "Lebar (m)",
                valueFormatted = formatMeter(ruangan.lebar),
                error = viewModel.lebarError,
                keyboardType = KeyboardType.Number,
                onSave = { text -> viewModel.simpanUkuran(ruangan.id, formatMeter(ruangan.panjang), text) },
                modifier = Modifier.weight(1f),
            )
        }

        // Posisi X & Y
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FieldProperti(
                key = ruangan.id,
                label = "Posisi X (m)",
                valueFormatted = formatMeter(ruangan.x),
                error = viewModel.xError,
                keyboardType = KeyboardType.Number,
                onSave = { text -> viewModel.simpanPosisi(ruangan.id, text, formatMeter(ruangan.y)) },
                modifier = Modifier.weight(1f),
            )
            FieldProperti(
                key = ruangan.id,
                label = "Posisi Y (m)",
                valueFormatted = formatMeter(ruangan.y),
                error = viewModel.yError,
                keyboardType = KeyboardType.Number,
                onSave = { text -> viewModel.simpanPosisi(ruangan.id, formatMeter(ruangan.x), text) },
                modifier = Modifier.weight(1f),
            )
        }

        // Jarak ke ruang sebelah kiri
        FieldProperti(
            key = ruangan.id,
            label = "Jarak ke ruang sebelah kiri (m)",
            valueFormatted = if (jarakKiri != null) formatMeter(jarakKiri) else "",
            error = viewModel.jarakError,
            enabled = jarakKiri != null,
            keyboardType = KeyboardType.Number,
            onSave = { text -> viewModel.simpanJarakKiri(ruangan.id, text) },
        )
    }
}

@Composable
private fun PanelPropertiDinding(
    dinding: DindingEntity,
    viewModel: EditorDenahViewModel,
    modifier: Modifier = Modifier,
) {
    val panjang = hypot(dinding.x2 - dinding.x1, dinding.y2 - dinding.y1)
    val tebalCmFormatted = formatMeter(dinding.tebal * 100)
    val tinggiFormatted = formatMeter(dinding.tinggi)

    val key = remember(dinding.id, dinding.tebal, dinding.tinggi) {
        Triple(dinding.id, dinding.tebal, dinding.tinggi)
    }

    var tebalInput by remember(key) { mutableStateOf(tebalCmFormatted) }
    var tinggiInput by remember(key) { mutableStateOf(tinggiFormatted) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Dinding (panjang ${formatMeter(panjang)} m)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FieldProperti(
                key = key,
                label = "Tebal (cm)",
                valueFormatted = tebalCmFormatted,
                error = viewModel.tebalError,
                keyboardType = KeyboardType.Number,
                onValueChange = { tebalInput = it },
                onSave = { text ->
                    tebalInput = text
                    viewModel.simpanDinding(dinding.id, text, tinggiInput)
                },
                modifier = Modifier.weight(1f),
            )
            FieldProperti(
                key = key,
                label = "Tinggi (m)",
                valueFormatted = tinggiFormatted,
                error = viewModel.tinggiError,
                keyboardType = KeyboardType.Number,
                onValueChange = { tinggiInput = it },
                onSave = { text ->
                    tinggiInput = text
                    viewModel.simpanDinding(dinding.id, tebalInput, text)
                },
                modifier = Modifier.weight(1f),
            )
        }

        OutlinedButton(
            onClick = {
                viewModel.terapkanKeSemuaDinding(tebalInput, tinggiInput)
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Terapkan ke semua dinding")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { viewModel.tambahBukaan(JenisBukaan.PINTU, dinding.id) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Tambah pintu")
            }
            OutlinedButton(
                onClick = { viewModel.tambahBukaan(JenisBukaan.JENDELA, dinding.id) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Tambah jendela")
            }
        }

        if (viewModel.infoBukaanError != null) {
            Text(
                text = viewModel.infoBukaanError!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun PanelPropertiBukaan(
    jenis: JenisBukaan,
    id: Long,
    lebar: Double,
    tinggi: Double,
    posisi: Double,
    panjangDinding: Double,
    viewModel: EditorDenahViewModel,
    modifier: Modifier = Modifier,
) {
    val namaJenis = if (jenis == JenisBukaan.PINTU) "Pintu" else "Jendela"
    val lebarFormatted = formatMeter(lebar)
    val tinggiFormatted = formatMeter(tinggi)
    val posisiFormatted = formatMeter(posisi)

    val key = remember(jenis, id, lebar, tinggi, posisi) {
        listOf(jenis, id, lebar, tinggi, posisi)
    }

    var lebarInput by remember(key) { mutableStateOf(lebarFormatted) }
    var tinggiInput by remember(key) { mutableStateOf(tinggiFormatted) }
    var posisiInput by remember(key) { mutableStateOf(posisiFormatted) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = namaJenis,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Dinding sepanjang ${formatMeter(panjangDinding)} m",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FieldProperti(
                key = key,
                label = "Lebar (m)",
                valueFormatted = lebarFormatted,
                error = viewModel.lebarBukaanError,
                keyboardType = KeyboardType.Number,
                onValueChange = { lebarInput = it },
                onSave = { text ->
                    lebarInput = text
                    viewModel.simpanBukaan(jenis, id, text, tinggiInput, posisiInput)
                },
                modifier = Modifier.weight(1f),
            )
            FieldProperti(
                key = key,
                label = "Tinggi (m)",
                valueFormatted = tinggiFormatted,
                error = viewModel.tinggiBukaanError,
                keyboardType = KeyboardType.Number,
                onValueChange = { tinggiInput = it },
                onSave = { text ->
                    tinggiInput = text
                    viewModel.simpanBukaan(jenis, id, lebarInput, text, posisiInput)
                },
                modifier = Modifier.weight(1f),
            )
        }

        FieldProperti(
            key = key,
            label = "Posisi tengah dari awal dinding (m)",
            valueFormatted = posisiFormatted,
            error = viewModel.posisiBukaanError,
            keyboardType = KeyboardType.Number,
            onValueChange = { posisiInput = it },
            onSave = { text ->
                posisiInput = text
                viewModel.simpanBukaan(jenis, id, lebarInput, tinggiInput, text)
            },
        )

        OutlinedButton(
            onClick = { viewModel.hapusBukaan(jenis, id) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Default.Delete, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("Hapus ${namaJenis.lowercase()}")
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FieldProperti(
    key: Any,
    label: String,
    valueFormatted: String,
    error: String?,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    isNameField: Boolean = false,
    onValueChange: ((String) -> Unit)? = null,
    onSave: (String) -> Boolean,
    modifier: Modifier = Modifier,
) {
    var text by remember(key, valueFormatted) { mutableStateOf(valueFormatted) }
    var isFocused by remember { mutableStateOf(false) }
    var hasBeenFocused by remember { mutableStateOf(false) }

    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()

    val currentText by rememberUpdatedState(text)
    val currentValueFormatted by rememberUpdatedState(valueFormatted)

    LaunchedEffect(valueFormatted) {
        if (!isFocused) {
            text = valueFormatted
        }
    }

    fun submit() {
        if (currentText != currentValueFormatted && (isNameField || currentText.trim() != currentValueFormatted.trim())) {
            val ok = onSave(currentText)
            if (!ok) {
                text = currentValueFormatted
            }
        }
    }

    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
            onValueChange?.invoke(it)
        },
        label = { Text(label) },
        enabled = enabled,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { submit() }),
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringIntoViewRequester)
            .onFocusChanged { focusState ->
                val wasFocused = isFocused
                isFocused = focusState.isFocused
                if (focusState.isFocused) {
                    hasBeenFocused = true
                    scope.launch {
                        delay(300)
                        bringIntoViewRequester.bringIntoView()
                    }
                } else if (wasFocused && hasBeenFocused) {
                    submit()
                }
            },
    )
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
