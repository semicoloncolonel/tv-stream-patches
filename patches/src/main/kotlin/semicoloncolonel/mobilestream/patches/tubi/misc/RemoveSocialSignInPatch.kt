package semicoloncolonel.mobilestream.patches.tubi.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.tubi.shared.Constants

// Tubi 10.43.1's only social sign-in is "Continue with Google" (classic
// GoogleSignIn). One composable draws the button and owns its launcher, and
// all seven sign-in and sign-up screens call it, so returning before it
// composes removes it everywhere. The Facebook and Amazon SDKs in the app are
// not used for sign-in. R8 renames the composable (p39.a in 10.43.1, zh9.a in
// 10.49.5000), but its test tag literal is stable. 10.50.5001 moved the
// drawing into a second composable with its own leading parameters, so the
// match checks only the test tag and the last parameters, which have not
// changed.
private val GOOGLE_SIGN_IN_BUTTON_TRAILING_PARAMETERS = listOf(
    "Lkotlin/jvm/functions/Function0;",
    "Landroidx/compose/runtime/Composer;",
    "I",
    "I",
)

internal object GoogleSignInButtonFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("google_sign_in_button"),
    custom = { method, _ ->
        val parameters = method.parameterTypes.map { it.toString() }
        parameters.takeLast(4) == GOOGLE_SIGN_IN_BUTTON_TRAILING_PARAMETERS
    },
)

@Suppress("unused")
val removeSocialSignInPatch = bytecodePatch(
    name = "Remove social sign-in",
    description = "Removes the Continue with Google sign-in option.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        GoogleSignInButtonFingerprint.method.addInstructions(0, "return-void")
    }
}
