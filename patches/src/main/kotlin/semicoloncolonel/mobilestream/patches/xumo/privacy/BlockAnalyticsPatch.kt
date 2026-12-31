package semicoloncolonel.mobilestream.patches.xumo.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.xumo.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackersAtDns

// Xumo Play for Android TV 4.9.147 sends to Kochava, Braze, Firebase Analytics,
// and Xumo's own beacon server (android-tv-beacons.xumo.com). Its OkHttp is
// renamed, so the blocklist is applied where OkHttp looks up a host.
//
// Not touched: OneTrust consent, the channel and title lists, and playback.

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
        blockTrackersAtDns()
    }
}
