package semicoloncolonel.mobilestream.patches.fawesome.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    // The phone and Android TV apps share a package name. Google Play serves
    // each device its own build, with its own version line.
    val COMPATIBILITY = Compatibility(
        name = "Fawesome",
        packageName = "com.future.moviesByFawesomeAndroidTV",
        description = "The Android TV build of Fawesome, not the phone build.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            devTarget("19.7", versionCode = 189),
            devTarget("21.7", versionCode = 213),
        ),
        formFactor = FormFactor.TV,
    )
}
