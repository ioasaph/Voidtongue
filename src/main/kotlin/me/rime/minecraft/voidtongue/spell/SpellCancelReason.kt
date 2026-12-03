package me.rime.minecraft.voidtongue.spell

/// The reason a spell was cancelled.
enum class SpellCancelReason {
    /// The spell was cancelled because it has finished casting.
    Finished,
    /// The spell was cancelled because it was removed by external factors.
    Removed,
    /// The spell was cancelled because the server is shutting down or because of an error.
    Shutdown
}