package me.rime.minecraft.voidtongue.spell

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class SpellMeta(
    val id: String,
    val policy: Array<SpellPolicy> = [SpellPolicy.Online],
    val phrases: Array<String> = [],
    val colour: String = "#FFFFFF"
)