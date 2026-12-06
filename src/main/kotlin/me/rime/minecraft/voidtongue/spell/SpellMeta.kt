package me.rime.minecraft.voidtongue.spell

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class SpellMeta(
    val id: String,
    val name: String,
    val phrases: Array<String> = [],
    val policy: Array<SpellPolicy> = [SpellPolicy.Online],
    val colour: String = "#FFFFFF"
)