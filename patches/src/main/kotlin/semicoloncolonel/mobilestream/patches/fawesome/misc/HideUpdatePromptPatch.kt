package semicoloncolonel.mobilestream.patches.fawesome.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import semicoloncolonel.mobilestream.patches.fawesome.shared.Constants

// At launch, SplashActivity.checkCurrentAppVersion reads the newest version
// code from Firebase Remote Config and compares it with the app's own, which
// is a number in the code (189 in 19.7). When the server's is higher, the app
// shows "New version Available" before it opens. The app's side of that
// comparison is now the highest possible number, so no update is ever due. The
// method's other work, which reads settings and opens the app, still runs.
//
// In 21.7 (213) the comparison is in the splash screen's view model, whose
// names are changed by R8. It takes the server's version code and message.

internal object CheckCurrentAppVersionFingerprint : Fingerprint(
    definingClass = "Lcom/future/moviesByFawesomeAndroidTV/SplashActivity;",
    name = "checkCurrentAppVersion",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("versioncode_androidtv_googletv"),
)

internal object CheckServerVersionFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;"),
    strings = listOf("message"),
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/future/moviesByFawesomeAndroidTV/ui/splash/") &&
            method.implementation?.instructions?.any { it.opcode == Opcode.IF_LE } == true
    },
)

@Suppress("unused")
val hideUpdatePromptPatch = bytecodePatch(
    name = "Hide update prompt",
    description = "Stops the app from asking for an update each time it opens.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val method = CheckCurrentAppVersionFingerprint.methodOrNull ?: CheckServerVersionFingerprint.method
        val instructions = method.implementation!!.instructions.toList()
        // The method's only "server version <= app version" comparison.
        val compare = instructions.indices.singleOrNull { instructions[it].opcode == Opcode.IF_LE }
            ?: throw PatchException("Fawesome version comparison not found")
        val appVersion = (instructions[compare] as TwoRegisterInstruction).registerB
        method.addInstruction(compare, "const v$appVersion, 0x7fffffff")
    }
}
