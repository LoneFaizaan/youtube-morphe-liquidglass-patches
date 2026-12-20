package app.custom.patches.youtube.shortslike

import app.custom.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val LIKE_EXT =
    "Lapp/custom/shortsseekbar/extension/ShortsCustomLikePatch;"
private const val LIKE_SETTINGS_EXT =
    "Lapp/custom/shortsseekbar/extension/ShortsLikePhotoSettings;"

@Suppress("unused")
val shortsLikePhotoPatch = patch(
    name = "Shorts custom liked heart",
    description = "Lets you pick any PNG or photo to fill the red liked heart only on YouTube Shorts.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    extendWith("extensions/shorts-seekbar-position.mpe")

    finalize {
        // Hook ShortsActionButtonsPatch.onShortsViewCreated so our tracker only attaches to Shorts overlays.
        classDefByOrNull("Lapp/morphe/extension/youtube/patches/ShortsActionButtonsPatch;")?.let { cls ->
            mutableClassDefBy(cls).methods.firstOrNull {
                it.name == "onShortsViewCreated" && it.parameterTypes == listOf("Landroid/view/View;")
            }?.addInstructions(
                0,
                "invoke-static { p0 }, $LIKE_EXT->onShortsViewCreated(Landroid/view/View;)V"
            )
        }

        // Inject a clean Settings row right below Liquid glass.
        val toolbarClass = classDefByOrNull("Lapp/morphe/extension/shared/settings/preference/ToolbarPreferenceFragment;")
            ?: classDefByOrNull("Lapp/morphe/extension/shared/settings/preference/AbstractPreferenceFragment;")
        toolbarClass?.let { cls ->
            mutableClassDefBy(cls).methods.firstOrNull {
                it.name == "setPreferenceScreenToolbar" &&
                    (it.parameterTypes == listOf("Landroid/preference/PreferenceGroup;") ||
                        it.parameterTypes == listOf("Landroid/preference/PreferenceScreen;"))
            }?.addInstructions(
                0,
                "invoke-static { p0, p1 }, $LIKE_SETTINGS_EXT->injectPreferences(Landroid/preference/PreferenceFragment;Landroid/preference/PreferenceGroup;)V"
            )
        }
    }
}
