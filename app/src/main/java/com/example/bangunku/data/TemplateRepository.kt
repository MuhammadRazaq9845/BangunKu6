package com.example.bangunku.data

class TemplateRepository(private val dao: TemplateDao) {
    fun semuaTemplate() = dao.semuaTemplate()
    fun template(id: Long) = dao.template(id)
}
