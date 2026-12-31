package semicoloncolonel.mobilestream.patches.xumo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    // The Android TV app is a different app from the phone build
    // (com.xumo.xumo). Its player class, BaseExoPlayerManager, keeps its names.
    val COMPATIBILITY = Compatibility(
        name = "Xumo Play",
        packageName = "com.xumo.xumo.tv",
        description = "The Android TV app from Google Play, not the phone app or the Fire TV app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x6C2BD9,
        targets = listOf(devTarget("4.9.147", versionCode = 147)),
        formFactor = FormFactor.TV,
    )
}
