package semicoloncolonel.mobilestream.patches.fawesome.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.fawesome.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// Fawesome for Android TV 19.7 and 21.7 sends to Firebase Analytics and to its own usage
// log (log.ifood.tv), which records each title you open and each button you
// press. It keeps OkHttp's public names, so both shared layers apply.
//
// Not touched: the title lists, favorites, and history (rapi.ifood.tv).

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking (experimental)",
    description = "Stops the app's analytics, ad measurement, and marketing services. Not yet tested on a device.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        blockTrackers()
    }
}
