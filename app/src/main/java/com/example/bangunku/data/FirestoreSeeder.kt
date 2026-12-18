package com.example.bangunku.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/**
 * Seeding awal idempoten ke Cloud Firestore untuk koleksi `materials` dan `templates`.
 * Aman dipanggil saat aplikasi dibuka; error jaringan/izin tidak akan membuat aplikasi crash.
 */
object FirestoreSeeder {

    private const val KOLEKSI_MATERIALS = "materials"
    private const val KOLEKSI_TEMPLATES = "templates"
    private const val TEBAL_DINDING = 0.15
    private const val TINGGI_DINDING = 3.0
    private const val LEBAR_PINTU = 0.9
    private const val TINGGI_PINTU = 2.1
    private const val LEBAR_JENDELA = 1.2
    private const val TINGGI_JENDELA = 1.0

    suspend fun isiJikaKosong(firestore: FirebaseFirestore) {
        try {
            val materialsSnapshot = firestore.collection(KOLEKSI_MATERIALS).limit(1).get().await()
            if (materialsSnapshot.isEmpty) {
                val now = System.currentTimeMillis()
                val batch = firestore.batch()
                DataAwal.MATERIAL_AWAL.forEachIndexed { index, m ->
                    val id = (index + 1).toLong()
                    val entity = MaterialEntity(
                        id = id,
                        nama = m.nama,
                        komponen = m.komponen,
                        satuan = m.satuan,
                        hargaSatuan = m.hargaSatuan,
                        tanggalHarga = now,
                    )
                    val docRef = firestore.collection(KOLEKSI_MATERIALS).document(id.toString())
                    batch.set(docRef, FirestoreMapper.materialKeMap(entity))
                }
                batch.commit().await()
            }

            val templatesSnapshot = firestore.collection(KOLEKSI_TEMPLATES).limit(1).get().await()
            if (templatesSnapshot.isEmpty) {
                val batch = firestore.batch()
                DataAwal.TEMPLATE_AWAL.forEachIndexed { index, templateAwal ->
                    val templateId = (index + 1).toLong()
                    val rencana = DataAwal.rencanakan(templateAwal)

                    val ruangan = templateAwal.ruangan.mapIndexed { i, r ->
                        RuanganEntity(
                            id = (i + 1).toLong(),
                            denahId = templateId,
                            nama = r.nama,
                            jenis = r.jenis,
                            x = r.x,
                            y = r.y,
                            panjang = r.panjang,
                            lebar = r.lebar,
                        )
                    }

                    val dinding = rencana.dinding.mapIndexed { i, d ->
                        DindingEntity(
                            id = (i + 1).toLong(),
                            denahId = templateId,
                            x1 = d.x1,
                            y1 = d.y1,
                            x2 = d.x2,
                            y2 = d.y2,
                            tebal = TEBAL_DINDING,
                            tinggi = TINGGI_DINDING,
                        )
                    }

                    val pintu = rencana.pintu.mapIndexed { i, p ->
                        PintuEntity(
                            id = (i + 1).toLong(),
                            denahId = templateId,
                            dindingId = p.indeksDinding + 1L,
                            posisi = p.posisi,
                            lebar = LEBAR_PINTU,
                            tinggi = TINGGI_PINTU,
                        )
                    }

                    val jendela = rencana.jendela.mapIndexed { i, j ->
                        JendelaEntity(
                            id = (i + 1).toLong(),
                            denahId = templateId,
                            dindingId = j.indeksDinding + 1L,
                            posisi = j.posisi,
                            lebar = LEBAR_JENDELA,
                            tinggi = TINGGI_JENDELA,
                        )
                    }

                    val templateDenganDenah = TemplateDenganDenah(
                        template = TemplateEntity(
                            id = templateId,
                            nama = templateAwal.nama,
                            luasM2 = templateAwal.luasM2,
                            denahId = templateId,
                        ),
                        ruangan = ruangan,
                        dinding = dinding,
                        pintu = pintu,
                        jendela = jendela,
                    )

                    val docRef = firestore.collection(KOLEKSI_TEMPLATES).document(templateId.toString())
                    batch.set(docRef, FirestoreMapper.templateKeMap(templateDenganDenah))
                }
                batch.commit().await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Abaikan error offline / izin tulis agar aplikasi tetap berjalan normal.
        }
    }
}
