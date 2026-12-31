package semicoloncolonel.mobilestream.patches.shared.misc

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Makes every read of the static boolean [owner]->[name] read false. The app's
 * server can still store true in it, but nothing sees that value. Throws when
 * the app never reads the flag, so a renamed flag fails the patch.
 */
internal fun BytecodePatchContext.forceStaticFlagOff(owner: String, name: String) {
    fun Instruction.readsFlag(): Boolean {
        if (opcode != Opcode.SGET_BOOLEAN) return false
        val field = (this as ReferenceInstruction).reference as FieldReference
        return field.definingClass == owner && field.name == name
    }

    // Collect first, change after: mutableClassDefBy swaps the class map entry.
    val readers = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.methods.any { it.implementation?.instructions?.any { i -> i.readsFlag() } == true }) {
            readers += classDef.type
        }
    }
    if (readers.isEmpty()) throw PatchException("$owner->$name is never read")

    readers.forEach { type ->
        mutableClassDefBy(type).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                if (!instruction.readsFlag()) return@forEachIndexed
                val register = (instruction as OneRegisterInstruction).registerA
                method.replaceInstruction(index, "const/16 v$register, 0x0")
            }
        }
    }
}
