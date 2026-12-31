package semicoloncolonel.mobilestream.patches.paramount.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.paramount.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking.
//
// Third-party SDKs in the 17.6.0 Android TV app: Conviva, Nielsen, comScore,
// Kochava, Adobe Analytics, New Relic, and Tealium (tiqcdn.com). Paramount+
// keeps OkHttp's public names, so both shared layers apply: URLConnection and
// OkHttp (see BlockTrackers.kt).
//
// Not touched: OneTrust consent, sign-in, ads/playback/DRM.
// ─────────────────────────────────────────────────────────────────────────────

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

    execute { blockTrackers() }
}
