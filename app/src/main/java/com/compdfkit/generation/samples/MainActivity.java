package com.compdfkit.generation.samples;

import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.WindowCompat;

import com.compdfkit.generation.samples.executor.GenerationSampleExecutor;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleRequest;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleResult;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleType;
import com.compdfkit.generation.samples.executor.GenerationTaskRunner;
import com.compdfkit.generation.samples.ui.PdfPreviewActivity;
import com.compdfkit.generation.samples.ui.ScenarioConfigActivity;
import com.compdfkit.generation.samples.ui.SettingsActivity;
import com.compdfkit.generation.samples.ui.UiHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.IOException;

/**
 * ComPDF Generation Hub home screen (Material Design 3).
 * Provides scenario cards, Light/Dark theme switching, and one-tap quick presets.
 */
public class MainActivity extends AppCompatActivity {

    private View loadingOverlay;
    private TextView tvLoadingMessage;
    private ImageButton btnToggleTheme;
    private boolean busy;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);
        UiHelper.applySystemBarsAppearance(this);
        UiHelper.applyStandardInsets(findViewById(R.id.hub_root));

        loadingOverlay = findViewById(R.id.hub_loading_overlay);
        tvLoadingMessage = findViewById(R.id.tv_hub_loading_message);
        btnToggleTheme = findViewById(R.id.btn_toggle_theme);

        setupThemeToggle();
        findViewById(R.id.btn_open_settings).setOnClickListener(v -> SettingsActivity.open(this));
        setupScenarioCards();
        setupQuickPresets();
    }

    private void setupThemeToggle() {
        boolean isNight = isNightModeActive();
        btnToggleTheme.setImageResource(isNight ? R.drawable.ic_theme_sun : R.drawable.ic_theme_moon);
        btnToggleTheme.setOnClickListener(v -> {
            int nextMode = isNightModeActive()
                    ? AppCompatDelegate.MODE_NIGHT_NO
                    : AppCompatDelegate.MODE_NIGHT_YES;
            AppCompatDelegate.setDefaultNightMode(nextMode);
        });
    }

    private boolean isNightModeActive() {
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return currentNightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private void setupScenarioCards() {
        findViewById(R.id.card_scenario_html).setOnClickListener(
                v -> ScenarioConfigActivity.open(this, SampleType.HTML));
        findViewById(R.id.card_scenario_template).setOnClickListener(
                v -> ScenarioConfigActivity.open(this, SampleType.HTML_TEMPLATE));
        findViewById(R.id.card_scenario_email).setOnClickListener(
                v -> ScenarioConfigActivity.open(this, SampleType.EML));
        findViewById(R.id.card_scenario_layout).setOnClickListener(
                v -> ScenarioConfigActivity.open(this, SampleType.LAYOUT_MODEL));
    }

    private void setupQuickPresets() {
        findViewById(R.id.chip_quick_tech_article).setOnClickListener(v -> {
            SampleRequest req = new SampleRequest();
            req.type = SampleType.HTML;
            req.documentTitle = "Tech Article.pdf";
            req.htmlContent = readAssetOrFallback("generation_samples/tech-article.html",
                    "<html><body><h1>CSS for print</h1></body></html>");
            req.marginCssPx = 32;
            req.enableHeaderFooter = true;
            req.headerTitle = "ComPDF Generation SDK";
            runQuickGeneration(req);
        });

        findViewById(R.id.chip_quick_invoice_json).setOnClickListener(v -> {
            SampleRequest req = new SampleRequest();
            req.type = SampleType.HTML_TEMPLATE;
            req.documentTitle = "Commercial Invoice.pdf";
            req.templateHtml = readAssetOrFallback("generation_samples/invoice_template.html",
                    "<html><body><h1>{{ company_name }}</h1></body></html>");
            req.templateJson = readAssetOrFallback("generation_samples/invoice_data.json",
                    "{\"company_name\":\"ComPDF\"}");
            req.marginCssPx = 28;
            req.enableHeaderFooter = true;
            req.headerTitle = "Commercial Invoice";
            runQuickGeneration(req);
        });

        findViewById(R.id.chip_quick_business_eml).setOnClickListener(v -> {
            SampleRequest req = new SampleRequest();
            req.type = SampleType.EML;
            req.documentTitle = "Business.pdf";
            req.emailAssetPath = "generation_samples/business.eml";
            req.marginCssPx = 24;
            req.inspectEmailBeforeRender = true;
            runQuickGeneration(req);
        });

        findViewById(R.id.chip_quick_delivery_report).setOnClickListener(v -> {
            SampleRequest req = new SampleRequest();
            req.type = SampleType.LAYOUT_MODEL;
            req.documentTitle = "Delivery Report.pdf";
            runQuickGeneration(req);
        });
    }

    private void runQuickGeneration(SampleRequest request) {
        if (busy) {
            return;
        }
        GenerationTaskRunner.run(this, request, new GenerationTaskRunner.Callback() {
            @Override
            public void onInitializingSdk() {
                setBusy(true, getString(R.string.status_initializing_sdk));
            }

            @Override
            public void onGenerating() {
                setBusy(true, getString(R.string.status_generating_pdf));
            }

            @Override
            public void onSuccess(SampleResult result) {
                setBusy(false, null);
                PdfPreviewActivity.open(MainActivity.this);
            }

            @Override
            public void onError(String title, String message) {
                setBusy(false, null);
                showError(title, message);
            }
        });
    }

    private void setBusy(boolean isBusy, @Nullable String message) {
        busy = isBusy;
        loadingOverlay.setVisibility(isBusy ? View.VISIBLE : View.GONE);
        if (message != null) {
            tvLoadingMessage.setText(message);
        }
    }

    private void showError(String title, String message) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private String readAssetOrFallback(String assetPath, String fallback) {
        try {
            return GenerationSampleExecutor.readAssetText(this, assetPath);
        } catch (IOException ignored) {
            return fallback;
        }
    }
}
