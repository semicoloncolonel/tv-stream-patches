package semicoloncolonel.mobilestream.patches.pluto.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Pluto TV",
        packageName = "tv.pluto.android",
        description = "The Pluto TV app. Its version codes start with 5, and the phone app's start with 4.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xB8B004,
        targets = listOf(
            devTarget(
                "17.6.0",
                versionCode = 520001075,
                description = "Amazon Appstore build, for Fire TV",
            ),
            AppTarget("17.4.0"),
            AppTarget("17.3.0"),
        ),
        formFactor = FormFactor.TV,
    )
}
