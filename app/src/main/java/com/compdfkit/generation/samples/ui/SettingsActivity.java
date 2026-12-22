package com.compdfkit.generation.samples.ui;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.WindowCompat;

import com.compdfkit.generation.CPDFGeneration;
import com.compdfkit.generation.samples.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;

import java.util.Locale;

/**
 * Settings screen providing in-app language selection, SDK version copy, company info, and legal links.
 */
public class SettingsActivity extends AppCompatActivity {

    private static final String URL_WEBSITE = "https://www.compdf.com/";
    private static final String URL_ABOUT = "https://www.compdf.com/company/about";
    private static final String URL_SUPPORT = "https://www.compdf.com/support";
    private static final String URL_CONTACT_SALES = "https://www.compdf.com/contact-sales";
    private static final String URL_PRIVACY_POLICY = "https://www.compdf.com/privacy-policy";
    private static final String URL_TERMS_OF_SERVICE = "https://www.compdf.com/terms-of-service";
    private static final String SUPPORT_EMAIL = "support@compdf.com";

    private TextView tvCurrentLanguage;
    private TextView tvVersionValue;

    public static void open(Context context) {
        Intent intent = new Intent(context, SettingsActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_settings);
        UiHelper.applySystemBarsAppearance(this);
        UiHelper.applyStandardInsets(findViewById(R.id.settings_root));

        tvCurrentLanguage = findViewById(R.id.tv_current_language);
        tvVersionValue = findViewById(R.id.tv_settings_version_value);

        findViewById(R.id.btn_settings_back).setOnClickListener(v -> finish());
        bindLanguageRow();
        bindVersionRow();
        bindCompanyRows();
        bindLegalLinks();
    }

    private void bindLanguageRow() {
        updateCurrentLanguageLabel();
        findViewById(R.id.card_setting_language).setOnClickListener(v -> showLanguagePickerSheet());
    }

    private void bindVersionRow() {
        String versionLabel = resolveVersionLabel();
        tvVersionValue.setText(versionLabel);
        findViewById(R.id.card_setting_version).setOnClickListener(v -> {
            copyToClipboard("SDK Version", versionLabel);
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            Toast.makeText(this, R.string.settings_version_copied, Toast.LENGTH_SHORT).show();
        });
    }

    private void bindCompanyRows() {
        findViewById(R.id.row_company_website).setOnClickListener(v -> openUrl(URL_WEBSITE));
        findViewById(R.id.row_company_about).setOnClickListener(v -> openUrl(URL_ABOUT));
        findViewById(R.id.row_company_support).setOnClickListener(v -> openUrl(URL_SUPPORT));
        findViewById(R.id.row_company_sales).setOnClickListener(v -> openUrl(URL_CONTACT_SALES));
        findViewById(R.id.row_company_email).setOnClickListener(v -> openSupportEmail());
    }

    private void bindLegalLinks() {
        findViewById(R.id.tv_privacy_policy).setOnClickListener(v -> openUrl(URL_PRIVACY_POLICY));
        findViewById(R.id.tv_terms_of_service).setOnClickListener(v -> openUrl(URL_TERMS_OF_SERVICE));
    }

    private void showLanguagePickerSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_language_picker, null, false);
        dialog.setContentView(sheetView);

        sheetView.findViewById(R.id.btn_language_sheet_close).setOnClickListener(v -> dialog.dismiss());
        LinearLayout container = sheetView.findViewById(R.id.container_language_options);

        String activeTag = resolveCurrentLanguageTag();
        LanguageOption[] options = buildLanguageOptions();
        LayoutInflater inflater = LayoutInflater.from(this);

        int selectedBg = ContextCompat.getColor(this, R.color.gen_primary_container);
        int defaultBg = ContextCompat.getColor(this, R.color.gen_surface_container_low);
        int selectedText = ContextCompat.getColor(this, R.color.gen_on_primary_container);
        int defaultTitle = ContextCompat.getColor(this, R.color.gen_on_surface);
        int defaultSubtitle = ContextCompat.getColor(this, R.color.gen_on_surface_variant);

        final String[] pendingTag = new String[1];
        for (LanguageOption option : options) {
            View itemView = inflater.inflate(R.layout.item_language_option, container, false);
            MaterialCardView card = itemView.findViewById(R.id.card_language_option);
            TextView tvTitle = itemView.findViewById(R.id.tv_language_title);
            TextView tvSubtitle = itemView.findViewById(R.id.tv_language_subtitle);
            ImageView ivSelected = itemView.findViewById(R.id.iv_language_selected);

            tvTitle.setText(option.title);
            tvSubtitle.setText(option.subtitle);

            boolean isSelected = option.tag.equals(activeTag);
            card.setCardBackgroundColor(isSelected ? selectedBg : defaultBg);
            tvTitle.setTextColor(isSelected ? selectedText : defaultTitle);
            tvSubtitle.setTextColor(isSelected ? selectedText : defaultSubtitle);
            ivSelected.setVisibility(isSelected ? View.VISIBLE : View.GONE);

            card.setOnClickListener(v -> {
                if (!isSelected) {
                    pendingTag[0] = option.tag;
                }
                dialog.dismiss();
            });
            container.addView(itemView);
        }

        // Wait until the BottomSheet scrim fully dismisses before recreating to avoid a dark flash.
        dialog.setOnDismissListener(d -> {
            if (pendingTag[0] != null) {
                final String chosenTag = pendingTag[0];
                getWindow().getDecorView().post(() -> applyLanguageSelection(chosenTag));
            }
        });

        dialog.show();
    }

    private void applyLanguageSelection(String languageTag) {
        LocaleListCompat locales = languageTag.isEmpty()
                ? LocaleListCompat.getEmptyLocaleList()
                : LocaleListCompat.forLanguageTags(languageTag);
        AppCompatDelegate.setApplicationLocales(locales);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void updateCurrentLanguageLabel() {
        String activeTag = resolveCurrentLanguageTag();
        for (LanguageOption option : buildLanguageOptions()) {
            if (option.tag.equals(activeTag)) {
                tvCurrentLanguage.setText(option.title);
                return;
            }
        }
        tvCurrentLanguage.setText(R.string.settings_language_system);
    }

    private String resolveCurrentLanguageTag() {
        LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
        if (locales.isEmpty()) {
            return "";
        }
        Locale locale = locales.get(0);
        if (locale == null) {
            return "";
        }
        String language = locale.getLanguage().toLowerCase(Locale.US);
        String country = locale.getCountry().toUpperCase(Locale.US);
        if ("zh".equals(language)) {
            if ("HK".equals(country)) {
                return "zh-HK";
            }
            if ("TW".equals(country)) {
                return "zh-TW";
            }
            return "zh-CN";
        }
        if ("ja".equals(language)) {
            return "ja";
        }
        if ("es".equals(language)) {
            return "es";
        }
        if ("en".equals(language)) {
            return "en";
        }
        return "";
    }

    private LanguageOption[] buildLanguageOptions() {
        return new LanguageOption[]{
                new LanguageOption("", getString(R.string.settings_language_system),
                        getString(R.string.settings_language_system_desc)),
                new LanguageOption("en", "English", "English"),
                new LanguageOption("zh-CN", "简体中文", "Chinese (Simplified)"),
                new LanguageOption("zh-HK", "繁體中文（香港）", "Chinese (Hong Kong)"),
                new LanguageOption("zh-TW", "繁體中文（台灣）", "Chinese (Taiwan)"),
                new LanguageOption("ja", "日本語", "Japanese"),
                new LanguageOption("es", "Español", "Spanish")
        };
    }

    private String resolveVersionLabel() {
        String sdkVersion = CPDFGeneration.getSDKVersion();
        if (sdkVersion != null && !sdkVersion.trim().isEmpty()) {
            String raw = sdkVersion.trim();
            return (raw.startsWith("v") || raw.startsWith("V")) ? raw : "v" + raw;
        }
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            if (info != null && info.versionName != null && !info.versionName.trim().isEmpty()) {
                String raw = info.versionName.trim();
                return (raw.startsWith("v") || raw.startsWith("V")) ? raw : "v" + raw;
            }
        } catch (Exception ignored) {
            // Fall back to default version badge string resource.
        }
        return getString(R.string.hub_version_badge);
    }

    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            copyToClipboard("URL", url);
            Toast.makeText(this, R.string.settings_link_open_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void openSupportEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + SUPPORT_EMAIL));
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.settings_support_email_subject));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            copyToClipboard("Support Email", SUPPORT_EMAIL);
            Toast.makeText(this, R.string.settings_email_copied, Toast.LENGTH_SHORT).show();
        }
    }

    private void copyToClipboard(String label, String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText(label, text));
        }
    }

    private static final class LanguageOption {
        final String tag;
        final String title;
        final String subtitle;

        LanguageOption(String tag, String title, String subtitle) {
            this.tag = tag;
            this.title = title;
            this.subtitle = subtitle;
        }
    }
}
