package semicoloncolonel.mobilestream.patches.fawesome.ads

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.fawesome.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.forceStaticFlagOff

// Fawesome for Android TV 19.7. Its server switches ads on and off through two
// flags in GlobalObject, and both now read false:
//
//   showAds               the video ads. The player checks it before every
//                         pre-roll, in the timer that starts the mid-rolls,
//                         and when it lays out the ad breaks. With it off, the
//                         player loads the video directly.
//   FIRETV_BUGAD_ENABLED  the banner ads: over a playing video, on the pause
//                         screen, and in the home screen's rows.

private const val GLOBAL_OBJECT = "Lcom/future/moviesByFawesomeAndroidTV/GlobalObject;"

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads (experimental)",
    description = "Removes the video ads, the pause ads, and the banner ads. Not yet tested on a device.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        forceStaticFlagOff(GLOBAL_OBJECT, "showAds")
        forceStaticFlagOff(GLOBAL_OBJECT, "FIRETV_BUGAD_ENABLED")
    }
}
