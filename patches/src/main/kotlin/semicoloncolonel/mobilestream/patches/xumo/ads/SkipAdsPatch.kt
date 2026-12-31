package semicoloncolonel.mobilestream.patches.xumo.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.forceStaticFlagOff
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.shared.misc.returnUnitSmali
import semicoloncolonel.mobilestream.patches.xumo.shared.Constants

// Xumo Play for Android TV 4.9.147. The app requests its own video ads and
// plays them in the same player as the show. The patch uses the paths the app
// takes when no ad is available:
//
//   1. isAllowPlayAd is the app's limit on how often ads play. It now always
//      says no, so a title starts at once, and seeking past a break or
//      reaching the end carries on without an ad.
//   2. getVastAdXmlPullParserResult asks the ad server for an ad. It now
//      reports that there is none, which covers the pre-roll that does not ask
//      isAllowPlayAd first.
//   3. playOrPreloadCurrentAdSpotAd loads the next ad 10 seconds before a
//      break. It has its own copy of the limit, so it now does nothing.
//
// The pause ads and the banner ads over a playing video each have a feature
// flag, and both flags now read false.
//
// Not covered: ads that the server has already put into a stream, which is how
// live channels work.

private const val PLAYER_MANAGER = "Lcom/xumo/xumo/tv/manager/BaseExoPlayerManager"
private const val APP_FLAGS = "Lcom/xumo/xumo/tv/base/XfinityConstantsKt;"

internal object IsAllowPlayAdFingerprint : Fingerprint(
    definingClass = "$PLAYER_MANAGER;",
    name = "isAllowPlayAd",
    returnType = "Z",
)

internal object RequestAdFingerprint : Fingerprint(
    definingClass = "$PLAYER_MANAGER\$getVastAdXmlPullParserResult\$2;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
)

internal object PreloadAdFingerprint : Fingerprint(
    definingClass = "$PLAYER_MANAGER\$playOrPreloadCurrentAdSpotAd\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads (experimental)",
    description = "Removes the video ads the app adds, the pause ads, and the banner ads over videos. " +
        "Ads that a live channel carries in its own stream still play. Not yet tested on a device.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        IsAllowPlayAdFingerprint.method.returnEarly("const/4 v0, 0x0\nreturn v0")
        RequestAdFingerprint.method.returnEarly(
            "sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\nreturn-object v0",
        )
        PreloadAdFingerprint.method.returnEarly(returnUnitSmali())

        forceStaticFlagOff(APP_FLAGS, "IS_PAUSE_AD_ENABLED")
        forceStaticFlagOff(APP_FLAGS, "IS_FW_AD_OVERLAY_ENABLED")
    }
}
