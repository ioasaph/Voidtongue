package me.rime.minecraft.voidtongue.data

import me.rime.minecraft.voidtongue.Voidtongue.Companion.items
import me.rime.minecraft.voidtongue.util.*
import org.bukkit.Location
import org.bukkit.attribute.Attribute
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.MainHand
import org.bukkit.util.Vector
import org.vivecraft.api.VRAPI
import org.vivecraft.api.data.VRBodyPart
import org.vivecraft.api.data.VRBodyPartData

class Controls(private val _caster: Caster) {
    companion object {
        val vive: VRAPI by lazy { VRAPI.instance() }

        const val BUTTON_DISABLE_DURATION: Int = 5
        const val BUTTON_PRESS_DURATION: Int = 10

        const val SIZE_ITEM_DEFAULT: Double = 1.0
        const val SIZE_ITEM_MULT_VR: Double = 2.0
    }

    // Controls
    val disabled: Boolean; get() = !_disableDebounce()
    val swinging: Boolean; get() = !disabled && !_swingDebounce()
    val interacting: Boolean; get() = !disabled && !_interactDebounce()

    // Player
    val vr: Boolean; get() = vive.isVRPlayer(_player)
    val kbm: Boolean; get() = vive.getVRPose(_caster.player)?.isSeated ?: true

    // Limbs
    val head: Location; get() = VRBodyPart.HEAD.location ?: _player.eyeLocation

    val mainHand: Location; get() = getHandLocation(_player.mainHand)
    val offHand: Location; get() = getHandLocation(_player.offHand)

    // Items
    val mainHandExtreme: Location; get() = getHandExtreme(_player.mainHand)
    val offHandExtreme: Location; get() = getHandExtreme(_player.offHand)

    // Spells
    val castOrigin: Location; get() = if (kbm) head else mainHandExtreme
    val castDirection: Vector; get() = castOrigin.direction

    private var _disableDebounce: Debounce = debounce(0)
    private var _swingDebounce: Debounce = debounce(0)
    private var _interactDebounce: Debounce = debounce(0)

    private val _player: Player; get() = _caster.player

    fun disable(duration: Int = BUTTON_DISABLE_DURATION) {
        _disableDebounce = debounce(duration)
    }

    fun swing() {
        _swingDebounce = debounce(BUTTON_PRESS_DURATION)
    }

    fun interact() {
        _interactDebounce = debounce(BUTTON_PRESS_DURATION)
    }

    fun getHandLocation(hand: MainHand): Location {
        var loc: Location? = null
        if (!kbm)
            loc = (if (hand == _player.mainHand) VRBodyPart.MAIN_HAND else VRBodyPart.OFF_HAND).location

        return loc ?: _player.getHandLocation(hand)
    }

    fun getHandExtreme(hand: MainHand): Location {
        val handLoc: Location = getHandLocation(hand)
        var itemSize: Double = SIZE_ITEM_DEFAULT

        val heldItem: ItemStack = _player.getHeldItem(hand)
        if (heldItem.isEmpty)
            return handLoc

        itemSize = items.find { it.isInstance(heldItem) }?.modelLength ?: itemSize
        if (!kbm)
            itemSize *= SIZE_ITEM_MULT_VR

        val scale: Double = _player.getAttribute(Attribute.SCALE)?.value ?: 1.0
        itemSize *= scale

        if (kbm) {
            handLoc.add(handLoc.getDirection().multiply(itemSize))
            handLoc.add(0.0, -0.35 * scale, 0.0)
        } else
            handLoc.add(0.0, itemSize, 0.0)

        return handLoc
    }

    fun isPointingAtOppositeHand(hand: MainHand): Boolean
        = this.kbm || getHandExtreme(hand).isPointingAt(this.getHandLocation(_player.offHand), 0.85)
    
    val VRBodyPart.location: Location?; get() {
        val data: VRBodyPartData? = vive.getVRPose(_player)?.getBodyPartData(this)
        if (data != null)
            return Location(_player.world, data.pos.x, data.pos.y, data.pos.z).setDirection(data.dir)
        return null
    }
}