package app.custom.patches.youtube.shortsseekbar

import app.custom.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS =
    "Lapp/custom/shortsseekbar/extension/ShortsSeekbarPositionPatch;"
private const val SETTINGS_EXTENSION_CLASS =
    "Lapp/custom/shortsseekbar/extension/ShortsSeekbarSettings;"

internal object InlineTimeBarWrapperOnLayoutFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/player/overlay/InlineTimeBarWrapper;",
    name = "onLayout",
    returnType = "V",
    parameters = listOf("Z", "I", "I", "I", "I")
)

private val yOffsetDpOption = intOption(
    key = "yOffsetDp",
    default = 24,
    title = "Shorts seekbar default offset (dp)",
    description = "Default starting offset from the bottom for the Shorts seekbar (draggable anywhere on Y-axis in Settings)."
)

@Suppress("unused")
val shortsSeekbarPositionPatch = patch(
    name = "Shorts seekbar position",
    description = "Lets you drag the default YouTube Shorts seekbar anywhere along the Y-axis with side margins and full-screen Shorts.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    extendWith("extensions/shorts-seekbar-position.mpe")

    yOffsetDpOption()

    execute {
        val offsetDp by yOffsetDpOption
        val clampedOffset = (offsetDp ?: 24).coerceIn(0, 100)

        // Hook at index 0 before onLayout reassigns p0 to another object.
        InlineTimeBarWrapperOnLayoutFingerprint.method.addInstructions(
            0,
            """
                const/16 t0, $clampedOffset
                invoke-static { t0 }, $EXTENSION_CLASS->setDefaultYOffsetDp(I)V
                invoke-static { p0 }, $EXTENSION_CLASS->onInlineTimeBarWrapperLayout(Landroid/view/ViewGroup;)V
            """
        )
    }

    finalize {
        // Inject a single clean Settings row opening the interactive Shorts seekbar positioner.
        val toolbarClass = classDefByOrNull("Lapp/morphe/extension/shared/settings/preference/ToolbarPreferenceFragment;")
            ?: classDefByOrNull("Lapp/morphe/extension/shared/settings/preference/AbstractPreferenceFragment;")
        toolbarClass?.let { cls ->
            mutableClassDefBy(cls).methods.firstOrNull {
                it.name == "setPreferenceScreenToolbar" &&
                    (it.parameterTypes == listOf("Landroid/preference/PreferenceGroup;") ||
                        it.parameterTypes == listOf("Landroid/preference/PreferenceScreen;"))
            }?.addInstructions(
                0,
                "invoke-static { p0, p1 }, $SETTINGS_EXTENSION_CLASS->injectPreferences(Landroid/preference/PreferenceFragment;Landroid/preference/PreferenceGroup;)V"
            )
        }

        // Prevent Morphe's NavigationBarPatch from adding black bottom padding/cropping under Shorts when Edge-to-edge is on.
        classDefByOrNull("Lapp/morphe/extension/youtube/patches/NavigationBarPatch;")?.let { cls ->
            val mutable = mutableClassDefBy(cls)
            mutable.methods.firstOrNull {
                it.name == "setShortsPlayerBottomInset" &&
                    it.parameterTypes == listOf("Landroid/view/View;")
            }?.addInstructions(
                0,
                """
                    invoke-static { p0 }, $EXTENSION_CLASS->shouldSkipShortsBottomInset(Landroid/view/View;)Z
                    move-result t0
                    if-eqz t0, :proceed
                    return-void
                    :proceed
                    nop
                """
            )
            mutable.methods.firstOrNull {
                it.name == "getShortsPlayerBottomRoom" &&
                    it.parameterTypes == listOf("I")
            }?.addInstructions(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->shouldZeroShortsBottomRoom()Z
                    move-result t0
                    if-eqz t0, :proceed
                    const/4 t0, 0x0
                    return t0
                    :proceed
                    nop
                """
            )
        }

        // Prevent ShortsFilter from reserving 100px empty height below Shorts when Edge-to-edge is on.
        classDefByOrNull("Lapp/morphe/extension/youtube/patches/components/ShortsFilter;")?.let { cls ->
            mutableClassDefBy(cls).methods.firstOrNull {
                it.name == "getNavigationBarHeight" &&
                    it.parameterTypes == listOf("I")
            }?.addInstructions(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->shouldZeroShortsBottomRoom()Z
                    move-result t0
                    if-eqz t0, :proceed
                    const/4 t0, 0x0
                    return t0
                    :proceed
                    nop
                """
            )
        }
    }
}
