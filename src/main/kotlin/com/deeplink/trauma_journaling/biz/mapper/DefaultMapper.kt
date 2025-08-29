package com.deeplink.trauma_journaling.biz.mapper

import org.apache.ibatis.annotations.Mapper

@Mapper
interface DefaultMapper<T> {
    fun count(search: T): Int
    fun findOne(search: T): T
    fun findOneBySeq(seq: Int): T
    fun findAll(search: T): List<T>
    fun findPage(search: T): List<T>
    fun insert(vo: T): Int
    fun update(vo: T): Int
    fun delete(vo: T): Int
    fun deleteBySeq(seq : Int): Int
}