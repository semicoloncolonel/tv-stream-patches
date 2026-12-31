package semicoloncolonel.mobilestream.patches.discoveryplus.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.discoveryplus.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackersAtDns

// Third-party SDKs in the 22.2.0.69 Android TV build: AppsFlyer, Braze,
// comScore, and MediaMelon (video analytics). OkHttp is renamed in this build,
// so the shared OkHttp layer does not apply; every host lookup is checked
// instead.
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
