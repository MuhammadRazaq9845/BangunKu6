package com.example.bangunku.data

/**
 * Pemetaan murni Kotlin/JVM antara model data lokal (Material, Denah, Template)
 * dan struktur Map untuk dokumen Cloud Firestore.
 */
object FirestoreMapper {

    fun materialKeMap(material: MaterialEntity): Map<String, Any> = mapOf(
        "id" to material.id,
        "nama" to material.nama,
        "komponen" to material.komponen.name,
        "satuan" to material.satuan.name,
        "hargaSatuan" to material.hargaSatuan,
        "tanggalHarga" to material.tanggalHarga,
    )

    fun materialDariMap(docId: String, data: Map<String, Any?>?): MaterialEntity? {
        if (data == null) return null
        val id = (data["id"] as? Number)?.toLong() ?: docId.toLongOrNull() ?: return null
        val nama = (data["nama"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val komponen = (data["komponen"] as? String)
            ?.let { runCatching { JenisKomponen.valueOf(it) }.getOrNull() }
            ?: return null
        val satuan = (data["satuan"] as? String)
            ?.let { runCatching { SatuanHarga.valueOf(it) }.getOrNull() }
            ?: return null
        val hargaSatuan = (data["hargaSatuan"] as? Number)?.toLong() ?: return null
        val tanggalHarga = (data["tanggalHarga"] as? Number)?.toLong() ?: 0L

        return MaterialEntity(
            id = id,
            nama = nama,
            komponen = komponen,
            satuan = satuan,
            hargaSatuan = hargaSatuan,
            tanggalHarga = tanggalHarga,
        )
    }

    fun denahKeMap(denah: DenahLengkap): Map<String, Any> = mapOf(
        "sudutAtap" to denah.denah.sudutAtap,
        "ruangan" to denah.ruangan.map { r ->
            mapOf(
                "id" to r.id,
                "nama" to r.nama,
                "jenis" to r.jenis.name,
                "x" to r.x,
                "y" to r.y,
                "panjang" to r.panjang,
                "lebar" to r.lebar,
            )
        },
        "dinding" to denah.dinding.map { d ->
            mapOf(
                "id" to d.id,
                "x1" to d.x1,
                "y1" to d.y1,
                "x2" to d.x2,
                "y2" to d.y2,
                "tebal" to d.tebal,
                "tinggi" to d.tinggi,
            )
        },
        "pintu" to denah.pintu.map { p ->
            mapOf(
                "id" to p.id,
                "dindingId" to p.dindingId,
                "posisi" to p.posisi,
                "lebar" to p.lebar,
                "tinggi" to p.tinggi,
            )
        },
        "jendela" to denah.jendela.map { j ->
            mapOf(
                "id" to j.id,
                "dindingId" to j.dindingId,
                "posisi" to j.posisi,
                "lebar" to j.lebar,
                "tinggi" to j.tinggi,
            )
        },
    )

    fun denahDariMap(denahId: Long, data: Map<String, Any?>?): DenahLengkap {
        val sudutAtap = (data?.get("sudutAtap") as? Number)?.toDouble() ?: 30.0

        val ruangan = (data?.get("ruangan") as? List<*>).orEmpty().mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val id = (m["id"] as? Number)?.toLong() ?: 0L
            val nama = (m["nama"] as? String) ?: return@mapNotNull null
            val jenis = (m["jenis"] as? String)
                ?.let { runCatching { JenisRuangan.valueOf(it) }.getOrNull() }
                ?: JenisRuangan.RUANG_TAMU
            val x = (m["x"] as? Number)?.toDouble() ?: return@mapNotNull null
            val y = (m["y"] as? Number)?.toDouble() ?: return@mapNotNull null
            val panjang = (m["panjang"] as? Number)?.toDouble() ?: return@mapNotNull null
            val lebar = (m["lebar"] as? Number)?.toDouble() ?: return@mapNotNull null
            RuanganEntity(
                id = id,
                denahId = denahId,
                nama = nama,
                jenis = jenis,
                x = x,
                y = y,
                panjang = panjang,
                lebar = lebar,
            )
        }

        val dinding = (data?.get("dinding") as? List<*>).orEmpty().mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val id = (m["id"] as? Number)?.toLong() ?: 0L
            val x1 = (m["x1"] as? Number)?.toDouble() ?: return@mapNotNull null
            val y1 = (m["y1"] as? Number)?.toDouble() ?: return@mapNotNull null
            val x2 = (m["x2"] as? Number)?.toDouble() ?: return@mapNotNull null
            val y2 = (m["y2"] as? Number)?.toDouble() ?: return@mapNotNull null
            val tebal = (m["tebal"] as? Number)?.toDouble() ?: 0.15
            val tinggi = (m["tinggi"] as? Number)?.toDouble() ?: 3.0
            DindingEntity(
                id = id,
                denahId = denahId,
                x1 = x1,
                y1 = y1,
                x2 = x2,
                y2 = y2,
                tebal = tebal,
                tinggi = tinggi,
            )
        }

        val pintu = (data?.get("pintu") as? List<*>).orEmpty().mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val id = (m["id"] as? Number)?.toLong() ?: 0L
            val dindingId = (m["dindingId"] as? Number)?.toLong() ?: return@mapNotNull null
            val posisi = (m["posisi"] as? Number)?.toDouble() ?: return@mapNotNull null
            val lebar = (m["lebar"] as? Number)?.toDouble() ?: 0.9
            val tinggi = (m["tinggi"] as? Number)?.toDouble() ?: 2.1
            PintuEntity(
                id = id,
                denahId = denahId,
                dindingId = dindingId,
                posisi = posisi,
                lebar = lebar,
                tinggi = tinggi,
            )
        }

        val jendela = (data?.get("jendela") as? List<*>).orEmpty().mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val id = (m["id"] as? Number)?.toLong() ?: 0L
            val dindingId = (m["dindingId"] as? Number)?.toLong() ?: return@mapNotNull null
            val posisi = (m["posisi"] as? Number)?.toDouble() ?: return@mapNotNull null
            val lebar = (m["lebar"] as? Number)?.toDouble() ?: 1.2
            val tinggi = (m["tinggi"] as? Number)?.toDouble() ?: 1.0
            JendelaEntity(
                id = id,
                denahId = denahId,
                dindingId = dindingId,
                posisi = posisi,
                lebar = lebar,
                tinggi = tinggi,
            )
        }

        return DenahLengkap(
            denah = DenahEntity(id = denahId, sudutAtap = sudutAtap),
            ruangan = ruangan,
            dinding = dinding,
            pintu = pintu,
            jendela = jendela,
        )
    }

    fun templateKeMap(template: TemplateDenganDenah): Map<String, Any> {
        val denahLengkap = DenahLengkap(
            denah = DenahEntity(id = template.template.denahId),
            ruangan = template.ruangan,
            dinding = template.dinding,
            pintu = template.pintu,
            jendela = template.jendela,
        )
        return mapOf(
            "id" to template.template.id,
            "nama" to template.template.nama,
            "luasM2" to template.template.luasM2,
            "denah" to denahKeMap(denahLengkap),
        )
    }

    fun templateDariMap(docId: String, data: Map<String, Any?>?): TemplateDenganDenah? {
        if (data == null) return null
        val id = (data["id"] as? Number)?.toLong() ?: docId.toLongOrNull() ?: return null
        val nama = (data["nama"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val luasM2 = (data["luasM2"] as? Number)?.toDouble() ?: return null
        @Suppress("UNCHECKED_CAST")
        val mapDenah = data["denah"] as? Map<String, Any?>
        val denahLengkap = denahDariMap(denahId = id, data = mapDenah)

        return TemplateDenganDenah(
            template = TemplateEntity(
                id = id,
                nama = nama,
                luasM2 = luasM2,
                denahId = id,
            ),
            ruangan = denahLengkap.ruangan,
            dinding = denahLengkap.dinding,
            pintu = denahLengkap.pintu,
            jendela = denahLengkap.jendela,
        )
    }

    fun proyekKeMap(dok: ProyekDokumenFirestore): Map<String, Any?> = mapOf(
        "idProyek" to dok.proyek.idProyek,
        "penggunaUid" to dok.penggunaUid,
        "namaProyek" to dok.proyek.namaProyek,
        "faktorCadangan" to dok.proyek.faktorCadangan,
        "tanggalDibuat" to dok.proyek.tanggalDibuat,
        "tanggalUbah" to dok.proyek.tanggalUbah,
        "anggaran" to dok.proyek.anggaran,
        "totalEstimasi" to dok.proyek.totalEstimasi,
        "pilihanMaterial" to dok.pilihan.associate { it.komponen.name to it.materialId },
        "denah" to denahKeMap(dok.denah),
    )

    fun proyekDariMap(docId: String, data: Map<String, Any?>?): ProyekDokumenFirestore? {
        if (data == null) return null
        val idProyek = (data["idProyek"] as? Number)?.toLong() ?: docId.toLongOrNull() ?: return null
        val penggunaUid = (data["penggunaUid"] as? String).orEmpty()
        val namaProyek = (data["namaProyek"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: "Proyek"
        val faktorCadangan = (data["faktorCadangan"] as? Number)?.toDouble() ?: 0.05
        val tanggalDibuat = (data["tanggalDibuat"] as? Number)?.toLong() ?: 0L
        val tanggalUbah = (data["tanggalUbah"] as? Number)?.toLong() ?: tanggalDibuat
        val anggaran = (data["anggaran"] as? Number)?.toLong()
        val totalEstimasi = (data["totalEstimasi"] as? Number)?.toLong() ?: 0L

        val pilihanMapRaw = data["pilihanMaterial"] as? Map<*, *>
        val pilihan = pilihanMapRaw.orEmpty().entries.mapNotNull { (k, v) ->
            val komponen = (k as? String)?.let { runCatching { JenisKomponen.valueOf(it) }.getOrNull() }
                ?: return@mapNotNull null
            val materialId = (v as? Number)?.toLong() ?: return@mapNotNull null
            PilihanMaterialEntity(
                proyekId = idProyek,
                komponen = komponen,
                materialId = materialId,
            )
        }

        @Suppress("UNCHECKED_CAST")
        val mapDenah = data["denah"] as? Map<String, Any?>
        val denah = denahDariMap(denahId = idProyek, data = mapDenah)

        return ProyekDokumenFirestore(
            proyek = ProyekEntity(
                idProyek = idProyek,
                idPengguna = 0L,
                namaProyek = namaProyek,
                denahId = idProyek,
                faktorCadangan = faktorCadangan,
                tanggalDibuat = tanggalDibuat,
                tanggalUbah = tanggalUbah,
                anggaran = anggaran,
                totalEstimasi = totalEstimasi,
            ),
            penggunaUid = penggunaUid,
            pilihan = pilihan,
            denah = denah,
        )
    }

    fun terapkanHasilSinkron(denah: DenahLengkap, hasil: HasilSinkron): DenahLengkap {
        val denahId = denah.denah.id
        val dindingBaru = hasil.dinding.mapIndexed { idx, d ->
            d.copy(id = (idx + 1).toLong(), denahId = denahId)
        }
        val pintuBaru = hasil.pintu.mapIndexed { idx, p ->
            PintuEntity(
                id = (idx + 1).toLong(),
                denahId = denahId,
                dindingId = p.indeksDinding + 1L,
                posisi = p.posisi,
                lebar = p.lebar,
                tinggi = p.tinggi,
            )
        }
        val jendelaBaru = hasil.jendela.mapIndexed { idx, j ->
            JendelaEntity(
                id = (idx + 1).toLong(),
                denahId = denahId,
                dindingId = j.indeksDinding + 1L,
                posisi = j.posisi,
                lebar = j.lebar,
                tinggi = j.tinggi,
            )
        }
        return denah.copy(
            dinding = dindingBaru,
            pintu = pintuBaru,
            jendela = jendelaBaru,
        )
    }
}

data class ProyekDokumenFirestore(
    val proyek: ProyekEntity,
    val penggunaUid: String,
    val pilihan: List<PilihanMaterialEntity>,
    val denah: DenahLengkap,
)
