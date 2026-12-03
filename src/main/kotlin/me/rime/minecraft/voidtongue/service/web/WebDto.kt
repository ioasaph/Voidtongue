package me.rime.minecraft.voidtongue.service.web

import kotlinx.serialization.Serializable

@Serializable data class RecogniserData(val token: String, val api: String)

@Serializable data class StatusResponse(val ok: Boolean = true, val message: String? = null)

@Serializable data class SpellResponse(val name: String, val phrases: Array<String>)

@Serializable data class CastRequest(val spell: String)
@Serializable data class CastResponse(val success: Boolean, val message: String)