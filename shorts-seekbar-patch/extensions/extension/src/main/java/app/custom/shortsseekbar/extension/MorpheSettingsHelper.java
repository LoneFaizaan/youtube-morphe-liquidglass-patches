package app.custom.shortsseekbar.extension;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.util.Log;
import android.widget.Switch;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared helpers that place custom patch preferences inside Morphe's existing
 * settings screens and resolve Morphe's exact in-app light/dark/AMOLED dialog theme.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class MorpheSettingsHelper {

    private static final String TAG = "MorpheSettingsHelper";

    // Matches Morphe's CustomDialog metrics (extensions/shared/.../ui/CustomDialog.java).
    public static final float DIALOG_WIDTH_FRACTION = 0.90f;
    public static final float DIALOG_CORNER_DP = 28f;
    public static final float CARD_CORNER_DP = 16f;
    public static final float PREVIEW_CORNER_DP = 20f;
    public static final float PILL_CORNER_DP = 999f;

    public static final class ThemeColors {
        public final boolean isDark;
        public final int dialogBg;
        public final int cardBg;
        public final int titleColor;
        public final int subColor;
        public final int faintColor;
        public final int strokeColor;
        public final int accent;
        public final int onAccent;
        public final int secondaryBg;
        public final int secondaryText;

        ThemeColors(
                boolean isDark,
                int dialogBg,
                int cardBg,
                int titleColor,
                int subColor,
                int faintColor,
                int strokeColor,
                int accent,
                int onAccent,
                int secondaryBg,
                int secondaryText
        ) {
            this.isDark = isDark;
            this.dialogBg = dialogBg;
            this.cardBg = cardBg;
            this.titleColor = titleColor;
            this.subColor = subColor;
            this.faintColor = faintColor;
            this.strokeColor = strokeColor;
            this.accent = accent;
            this.onAccent = onAccent;
            this.secondaryBg = secondaryBg;
            this.secondaryText = secondaryText;
        }
    }

    private MorpheSettingsHelper() {
    }

    public static PreferenceScreen findPreferenceScreen(PreferenceGroup root, String key) {
        if (root == null || key == null) {
            return null;
        }
        Preference found = root.findPreference(key);
        return found instanceof PreferenceScreen ps ? ps : null;
    }

    /**
     * Inserts {@code pref} inside {@code target} right after the first matching key in
     * {@code afterKeys}, or at the end when no anchor key is found. Preserves existing order.
     */
    public static void insertAfter(PreferenceScreen target, Preference pref, String... afterKeys) {
        insertRelative(target, pref, true, afterKeys);
    }

    /**
     * Inserts {@code pref} inside {@code target} right after the first matching key in
     * {@code afterKeys}, or at index 0 when no anchor key is found. Preserves existing order.
     */
    public static void insertAfterOrFirst(PreferenceScreen target, Preference pref, String... afterKeys) {
        insertRelative(target, pref, false, afterKeys);
    }

    private static void insertRelative(
            PreferenceScreen target,
            Preference pref,
            boolean fallbackToEnd,
            String... afterKeys
    ) {
        if (target == null || pref == null) {
            return;
        }
        int count = target.getPreferenceCount();
        List<Preference> ordered = new ArrayList<>(count + 1);
        for (int i = 0; i < count; i++) {
            ordered.add(target.getPreference(i));
        }

        int insertAt = fallbackToEnd ? ordered.size() : 0;
        if (afterKeys != null) {
            outer:
            for (String anchor : afterKeys) {
                for (int i = 0; i < ordered.size(); i++) {
                    if (anchor.equals(ordered.get(i).getKey())) {
                        insertAt = i + 1;
                        break outer;
                    }
                }
            }
        }

        ordered.add(insertAt, pref);
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setOrder(i);
        }
        target.addPreference(pref);
    }

    /**
     * Resolves Morphe's live in-app dialog theme colors via {@code ThemeUtils} so dialogs match
     * YouTube's selected light, dark, or AMOLED black theme. Falls back to system night mode.
     */
    public static ThemeColors resolveTheme(Context context) {
        boolean sysDark = context != null && (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        int dialogBg = sysDark ? 0xFF0F0F0F : 0xFFFFFFFF;
        int titleColor = sysDark ? Color.WHITE : Color.BLACK;
        int subColor = withAlpha(titleColor, 0xB3);
        int faintColor = withAlpha(titleColor, 0x1F);
        int accent = sysDark ? Color.WHITE : Color.BLACK;
        int onAccent = sysDark ? Color.BLACK : Color.WHITE;
        int secondaryBg = sysDark ? 0xFF212121 : 0xFFF2F2F2;
        int secondaryText = titleColor;

        try {
            Class<?> tu = Class.forName("app.morphe.extension.shared.theme.ThemeUtils");
            dialogBg = callColor(tu, "getDialogBackgroundColor", dialogBg);
            titleColor = callColor(tu, "getDialogTitleColor", titleColor);
            subColor = callColor(tu, "getDialogSecondaryTextColor", withAlpha(titleColor, 0xB3));
            faintColor = callColor(tu, "getDialogFaintColor", withAlpha(titleColor, 0x1F));
            accent = callColor(tu, "getOkButtonBackgroundColor", accent);
            onAccent = callColor(tu, "getOkButtonTextColor", onAccent);
            secondaryBg = callColor(tu, "getCancelOrNeutralButtonBackgroundColor", secondaryBg);
            secondaryText = callColor(tu, "getCancelOrNeutralButtonTextColor", secondaryText);
        } catch (Throwable t) {
            Log.w(TAG, "ThemeUtils unavailable, using fallback theme colors", t);
        }

        int luma = (299 * Color.red(dialogBg) + 587 * Color.green(dialogBg) + 114 * Color.blue(dialogBg)) / 1000;
        boolean isDark = luma < 128;
        int cardBg = blendOver(dialogBg, isDark ? 0x12FFFFFF : 0x0A000000);
        int strokeColor = withAlpha(titleColor, isDark ? 0x1E : 0x14);

        return new ThemeColors(
                isDark, dialogBg, cardBg, titleColor, subColor, faintColor,
                strokeColor, accent, onAccent, secondaryBg, secondaryText
        );
    }

    public static void applySwitchTheme(Switch sw, ThemeColors theme) {
        // Match YouTube / Morphe's native SwitchPreference toggle appearance clearly in dark & light themes.
        int onColor = theme.isDark ? 0xFF3EA6FF : 0xFF065FD4;
        int offThumb = theme.isDark ? 0xFFCFCFCF : 0xFFFAFAFA;
        int offTrack = theme.isDark ? 0xFF666666 : 0xFFB0B0B0;
        sw.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{onColor, offThumb}
        ));
        sw.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{onColor, offTrack}
        ));
    }

    public static GradientDrawable makeRoundedRect(int fillColor, float radiusPx, int strokeWidthPx, int strokeColor) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fillColor);
        bg.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0 && Color.alpha(strokeColor) > 0) {
            bg.setStroke(strokeWidthPx, strokeColor);
        }
        return bg;
    }

    public static int withAlpha(int color, int alphaByte) {
        int a = Math.max(0, Math.min(255, alphaByte));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    private static int blendOver(int base, int overlay) {
        float a = Color.alpha(overlay) / 255f;
        int r = Math.round(Color.red(overlay) * a + Color.red(base) * (1f - a));
        int g = Math.round(Color.green(overlay) * a + Color.green(base) * (1f - a));
        int b = Math.round(Color.blue(overlay) * a + Color.blue(base) * (1f - a));
        return Color.rgb(r, g, b);
    }

    private static int callColor(Class<?> cls, String name, int fallback) {
        try {
            Method m = cls.getMethod(name);
            Object res = m.invoke(null);
            if (res instanceof Integer val) {
                return val;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }
}
