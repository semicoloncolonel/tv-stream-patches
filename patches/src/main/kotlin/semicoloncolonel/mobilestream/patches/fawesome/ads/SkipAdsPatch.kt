package semicoloncolonel.mobilestream.patches.fawesome.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.fawesome.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.forceStaticFlagOff

// Fawesome for Android TV. Its server switches ads on and off through flags in
// GlobalObject, and they now read false:
//
//   adActivation      the video ads. The player checks it before the
//                     pre-rolls, in the timer that starts the mid-rolls, and
//                     when it lays out the ad breaks. With it off, the player
//                     loads the video directly.
//   bugadenabled      the banner ads over a playing video.
//   enableItgOverlay  21.7 only: the overlay and pause ads of the In The Game
//                     SDK. With it off, the player never creates the SDK.
//
// 19.7 has the flags under their own names (showAds, FIRETV_BUGAD_ENABLED). In
// 21.7 they are renamed by R8, so each is found as the GlobalObject field that
// the config parser fills from that setting. The config class keeps its names.
//
// 21.7 also plays a pre-roll without asking the flag, when a title is opened
// after its trailer played on the home screen. That branch sends the player's
// "play the ad" event, and now sends its "load the video" event instead, as
// the app does elsewhere when ads are off.

private const val GLOBAL_OBJECT = "Lcom/future/moviesByFawesomeAndroidTV/GlobalObject;"
private const val CONFIG = "Lcom/future/moviesByFawesomeAndroidTV/data/model/index/MainIndexCallResponse;"

internal object AutoplayHandOffFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("autoplay hand-off: base="),
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads (experimental)",
    description = "Removes the video ads, the pause ads, and the banner ads. Not yet tested on a device.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        if (classDefBy(GLOBAL_OBJECT).fields.any { it.name == "showAds" }) {
            forceStaticFlagOff(GLOBAL_OBJECT, "showAds")
            forceStaticFlagOff(GLOBAL_OBJECT, "FIRETV_BUGAD_ENABLED")
            return@execute
        }

        // Find every flag before changing any code.
        listOf("getAdActivation", "getBugadenabled", "getEnableItgOverlay")
            .map { flagFilledFrom(it) }
            .forEach { forceStaticFlagOff(GLOBAL_OBJECT, it) }
        skipPreRollAfterTrailer()
    }
}

private val Instruction.methodReference get() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** The name of the GlobalObject flag that the config parser fills from the setting [getter] returns. */
private fun BytecodePatchContext.flagFilledFrom(getter: String): String {
    fun Instruction.reads(name: String?) = methodReference?.let {
        it.definingClass == CONFIG && it.name.startsWith("get") && (name == null || it.name == name)
    } == true

    fun Instruction.storedFlag() = takeIf { opcode == Opcode.SPUT_BOOLEAN }
        ?.let { (it as ReferenceInstruction).reference as FieldReference }
        ?.takeIf { it.definingClass == GLOBAL_OBJECT }?.name

    // R8 moved some of the stores into static setters of another class.
    fun Instruction.flagOfSetter(): String? {
        val setter = methodReference?.takeIf {
            opcode == Opcode.INVOKE_STATIC && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Z")
        } ?: return null
        return classDefByOrNull(setter.definingClass)?.methods
            ?.firstOrNull { it.name == setter.name && it.parameterTypes.map { type -> type.toString() } == listOf("Z") }
            ?.implementation?.instructions?.firstNotNullOfOrNull { it.storedFlag() }
    }

    val flags = mutableSetOf<String>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            val read = instructions.indexOfFirst { it.reads(getter) }
            if (read < 0) return@forEach
            // The stores for this setting end where the next setting is read.
            instructions.drop(read + 1)
                .takeWhile { !it.reads(null) || it.reads(getter) }
                .firstNotNullOfOrNull { it.storedFlag() ?: it.flagOfSetter() }
                ?.let { flags += it }
        }
    }
    return flags.singleOrNull() ?: throw PatchException("Fawesome $getter fills ${flags.size} flags, expected 1")
}

private fun BytecodePatchContext.skipPreRollAfterTrailer() {
    val method = AutoplayHandOffFingerprint.method
    val instructions = method.implementation!!.instructions.toList()

    fun constructorCalls(vararg parameters: String) = instructions.indices.filter { index ->
        instructions[index].opcode == Opcode.INVOKE_DIRECT && instructions[index].methodReference!!.let {
            it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == parameters.toList()
        }
    }

    // new PlayAd(true), and the LoadVideo(position, resume) that the other branches send.
    val playAd = constructorCalls("Z").singleOrNull()
        ?: throw PatchException("Fawesome pre-roll after a trailer not found")
    val loadVideo = constructorCalls("Ljava/lang/Integer;", "Z")
        .map { instructions[it].methodReference!!.definingClass }.distinct().singleOrNull()
        ?: throw PatchException("Fawesome load video event not found")
    val call = instructions[playAd] as FiveRegisterInstruction
    val create = (playAd - 1 downTo 0).first {
        instructions[it].opcode == Opcode.NEW_INSTANCE &&
            (instructions[it] as OneRegisterInstruction).registerA == call.registerC
    }
    // The branch's own condition. It is not used again before the method returns.
    val condition = (create - 1 downTo 0).first { instructions[it].opcode == Opcode.IF_EQZ }
    val scratch = (instructions[condition] as OneRegisterInstruction).registerA
    if (scratch > 15 || scratch == call.registerC || scratch == call.registerD) {
        throw PatchException("Fawesome pre-roll after a trailer: unexpected registers")
    }

    method.replaceInstruction(
        playAd,
        "invoke-direct { v${call.registerC}, v$scratch, v${call.registerD} }, " +
            "$loadVideo-><init>(Ljava/lang/Integer;Z)V",
    )
    method.addInstruction(playAd, "const/4 v$scratch, 0x0")
    method.replaceInstruction(create, "new-instance v${call.registerC}, $loadVideo")
}
