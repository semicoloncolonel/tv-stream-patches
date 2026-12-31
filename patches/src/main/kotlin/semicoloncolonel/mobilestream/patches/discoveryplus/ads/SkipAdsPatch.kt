package semicoloncolonel.mobilestream.patches.discoveryplus.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.discoveryplus.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// discovery+ for Android TV 22.2.0.69. The server joins the ads into the video
// stream, and lists the ad breaks in the playback response's ssaiInfo. The
// same response carries a second, complete response in its fallback field,
// which the player loads when the first stream does not start. HBO Max's Skip
// ads patch relies on that same fallback, and blocks the ad servers to reach
// it.
//
//   1. getPlayable turns the response into the streams to play. When the
//      response lists ad breaks and has a fallback, the fallback now takes its
//      place, with its own license, tracks, and markers. Responses for live
//      channels are left as they are.
//   2. Pause ads can be requested apart from the stream, so the check that the
//      pause ad code makes before it shows one now says no.

private const val RESPONSE = "Lcom/wbd/player/bolt/pir/model/response/PlaybackInfoResponse;"
private const val MANIFESTS = "Lcom/wbd/player/bolt/pir/model/response/Manifests;"

internal object GetPlayableFingerprint : Fingerprint(
    returnType = "Lcom/discovery/player/common/models/Playable;",
    custom = { method, _ ->
        method.definingClass == "Lcom/wbd/player/bolt/pir/mapper/PlaybackInfoResponseMapper;" &&
            method.name == "getPlayable" &&
            method.parameterTypes.firstOrNull()?.toString() == RESPONSE
    },
)

internal object PauseAdsEnabledFingerprint : Fingerprint(
    returnType = "Z",
    custom = { method, _ ->
        method.definingClass == "Lcom/discovery/adtech/sdk/pauseads/domain/interactor/Stream;" &&
            method.name == "getPauseAdsEnabledForStream"
    },
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads (experimental)",
    description = "Plays the version of a video that has no ad breaks, and removes the pause ads. " +
        "Ads on live channels still play. Not yet tested on a device.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        GetPlayableFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-virtual { p1 }, $RESPONSE->getManifest()$MANIFESTS
                move-result-object v0
                invoke-virtual { v0 }, $MANIFESTS->getStreamMode()Ljava/lang/String;
                move-result-object v0
                const-string v1, "live"
                invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :keep
                invoke-virtual { p1 }, $RESPONSE->getSsaiInfo()Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :keep
                invoke-virtual { p1 }, $RESPONSE->getFallback()$RESPONSE
                move-result-object v0
                if-eqz v0, :keep
                move-object p1, v0
                :keep
                nop
            """,
        )

        PauseAdsEnabledFingerprint.method.returnEarly(
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
