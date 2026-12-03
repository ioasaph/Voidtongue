package me.rime.minecraft.voidtongue.service.web

import kotlinx.serialization.Serializable

@Serializable data class IndexResponse(val ok: Boolean = true)

@Serializable data class SpellResponse(val name: String, val phrases: Array<String>)

@Serializable data class CastRequest(val spell: String)
@Serializable data class CastResponse(val ok: Boolean, val message: String)