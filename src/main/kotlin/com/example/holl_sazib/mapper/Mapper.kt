package com.example.holl_sazib.mapper

interface Mapper<D, E> {
    fun toEntity(dto: D): E
    fun toDto(entity: E): D
}