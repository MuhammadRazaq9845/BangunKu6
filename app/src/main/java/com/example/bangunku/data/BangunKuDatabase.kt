package com.example.bangunku.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        PenggunaEntity::class,
        MaterialEntity::class,
        DenahEntity::class,
        RuanganEntity::class,
        DindingEntity::class,
        PintuEntity::class,
        JendelaEntity::class,
        TemplateEntity::class,
        ProyekEntity::class,
        PilihanMaterialEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
@TypeConverters(Konverter::class)
abstract class BangunKuDatabase : RoomDatabase() {
    abstract fun penggunaDao(): PenggunaDao
    abstract fun materialDao(): MaterialDao
    abstract fun templateDao(): TemplateDao
    abstract fun proyekDao(): ProyekDao
    abstract fun denahDao(): DenahDao
}
