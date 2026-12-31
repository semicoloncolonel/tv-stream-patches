package semicoloncolonel.mobilestream.patches.discoveryplus.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    // The Android TV build carries the package name of the phone app. It is
    // built from the same code as HBO Max, so HBO Max's Video quality patch
    // also lists this app.
    val COMPATIBILITY = Compatibility(
        name = "discovery+",
        packageName = "com.discovery.discoveryplus.mobile",
        description = "The Android TV app from Google Play, not the phone app or the Fire TV app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0A1EFF,
        targets = listOf(devTarget("22.2.0.69", versionCode = 1842020069)),
        formFactor = FormFactor.TV,
    )
}
