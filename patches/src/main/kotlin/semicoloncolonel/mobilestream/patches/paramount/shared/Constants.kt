package semicoloncolonel.mobilestream.patches.paramount.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    // The Android TV app is its own package (com.cbs.ott), not a build of the
    // phone app (com.cbs.app). Both use the Avia player library, which keeps
    // its class names. The Fire TV app is a separate listing and is untested.
    val COMPATIBILITY = Compatibility(
        name = "Paramount+",
        packageName = "com.cbs.ott",
        description = "The Android TV app from Google Play, not the phone app or the Fire TV app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0064FF,
        targets = listOf(devTarget("17.6.0", versionCode = 520001075)),
        formFactor = FormFactor.TV,
    )
}
