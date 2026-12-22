package com.compdfkit.generation.samples.ui;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.compdfkit.generation.GenerationOptions;
import com.compdfkit.generation.samples.R;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleRequest;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleResult;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleType;
import com.compdfkit.generation.samples.executor.GenerationTaskRunner;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.IOException;
import java.util.Locale;

/**
 * Scenario configuration screen (Material Design 3).
 * Supports HTML to PDF, Template + JSON, Email to PDF (EML/MSG), and Programmatic Layout.
 */
public class ScenarioConfigActivity extends AppCompatActivity {

    private static final String EXTRA_SAMPLE_TYPE = "extra_sample_type";

    private final ActivityResultLauncher<String[]> pickEmailLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::onExternalEmailPicked);

    private static final String[] PAPER_SIZES = {"A4", "A3", "A5", "Letter", "Legal"};
    private static final GenerationOptions.PageSize[] PAPER_SIZE_VALUES = {
            GenerationOptions.PageSize.A4,
            GenerationOptions.PageSize.A3,
            GenerationOptions.PageSize.A5,
            GenerationOptions.PageSize.LETTER,
            GenerationOptions.PageSize.LEGAL
    };

    private static final String[] HTML_FIXTURES = {
            "tech-article.html",
            "product-page.html",
            "media-toggle.html",
            "english.html"
    };

    private static final String[] EML_FIXTURES = {
            "business.eml",
            "inline-images.eml",
            "long-paginated.eml"
    };

    private static final String[] MSG_FIXTURES = {
            "synthetic_ansi.msg"
    };

    private SampleType currentType = SampleType.HTML;
    private boolean emailFormatIsMsg = false;
    private Uri pickedEmailUri;
    private String selectedFixture = HTML_FIXTURES[0];
    private boolean busy;

    private TextView tvTitle;
    private TextView tvApiBadge;
    private View sectionPresets;
    private ChipGroup chipGroupPresets;
    private View sectionSegmented;
    private TextView tvSegmentedLabel;
    private MaterialButtonToggleGroup toggleSegmented;
    private MaterialButton btnSegmentFirst;
    private MaterialButton btnSegmentSecond;
    private View sectionDropdownRow;
    private TextInputLayout tilFixture;
    private MaterialAutoCompleteTextView dropdownPaperSize;
    private MaterialAutoCompleteTextView dropdownFixture;
    private View containerHtmlSource;
    private TextInputEditText etHtmlSource;
    private View sectionTemplateInputs;
    private TextInputEditText etTemplateHtml;
    private TextInputEditText etTemplateJson;
    private View sectionLayoutInputs;
    private TextInputEditText etLayoutTitle;
    private TextInputEditText etLayoutBody;
    private View tilLayoutPage2;
    private TextInputEditText etLayoutPage2Body;
    private View sectionPickEmail;
    private TextView tvPickedFileLabel;
    private View sectionMargins;
    private TextView tvMarginPill;
    private Slider sliderMargins;

    private View switchesHtmlGroup;
    private MaterialSwitch switchHeaderFooter;
    private View tilHeaderTitle;
    private TextInputEditText etHeaderTitle;

    private View switchesEmailGroup;
    private MaterialSwitch switchEmailHeaders;
    private MaterialSwitch switchEmailAttachments;
    private MaterialSwitch switchEmailRecover;
    private MaterialSwitch switchEmailDiagnostics;
    private MaterialSwitch switchEmailHeaderFooter;

    private View switchesLayoutGroup;
    private MaterialSwitch switchLayoutSecondPage;
    private MaterialSwitch switchLayoutHtmlSnippet;

    private View loadingOverlay;
    private TextView tvLoadingMessage;

    public static void open(Context context, SampleType type) {
        Intent intent = new Intent(context, ScenarioConfigActivity.class);
        intent.putExtra(EXTRA_SAMPLE_TYPE, type.name());
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_scenario_config);
        UiHelper.applySystemBarsAppearance(this);
        applyEdgeToEdgeInsets();

        String rawType = getIntent().getStringExtra(EXTRA_SAMPLE_TYPE);
        if (!TextUtils.isEmpty(rawType)) {
            try {
                currentType = SampleType.valueOf(rawType);
            } catch (IllegalArgumentException ignored) {
                currentType = SampleType.HTML;
            }
        }
        emailFormatIsMsg = currentType == SampleType.MSG;

        bindViews();
        setupPaperSizeDropdown();
        setupCommonListeners();
        configureForCurrentScenario();
    }

    private void applyEdgeToEdgeInsets() {
        View root = findViewById(R.id.config_root);
        View bottomBar = findViewById(R.id.config_bottom_bar);
        final int baseBottomPad = bottomBar.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, 0);
            bottomBar.setPadding(
                    bottomBar.getPaddingLeft(),
                    bottomBar.getPaddingTop(),
                    bottomBar.getPaddingRight(),
                    baseBottomPad + bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    private void bindViews() {
        tvTitle = findViewById(R.id.tv_config_title);
        tvApiBadge = findViewById(R.id.tv_config_api_badge);
        sectionPresets = findViewById(R.id.section_presets);
        chipGroupPresets = findViewById(R.id.chip_group_presets);
        sectionSegmented = findViewById(R.id.section_segmented);
        tvSegmentedLabel = findViewById(R.id.tv_segmented_label);
        toggleSegmented = findViewById(R.id.toggle_segmented);
        btnSegmentFirst = findViewById(R.id.btn_segment_first);
        btnSegmentSecond = findViewById(R.id.btn_segment_second);
        sectionDropdownRow = findViewById(R.id.section_dropdown_row);
        tilFixture = findViewById(R.id.til_fixture);
        dropdownPaperSize = findViewById(R.id.dropdown_paper_size);
        dropdownFixture = findViewById(R.id.dropdown_fixture);
        containerHtmlSource = findViewById(R.id.container_html_source);
        etHtmlSource = findViewById(R.id.et_html_source);
        sectionTemplateInputs = findViewById(R.id.section_template_inputs);
        etTemplateHtml = findViewById(R.id.et_template_html);
        etTemplateJson = findViewById(R.id.et_template_json);
        sectionLayoutInputs = findViewById(R.id.section_layout_inputs);
        etLayoutTitle = findViewById(R.id.et_layout_title);
        etLayoutBody = findViewById(R.id.et_layout_body);
        tilLayoutPage2 = findViewById(R.id.til_layout_page2);
        etLayoutPage2Body = findViewById(R.id.et_layout_page2_body);
        sectionPickEmail = findViewById(R.id.section_pick_email);
        tvPickedFileLabel = findViewById(R.id.tv_picked_file_label);
        sectionMargins = findViewById(R.id.section_margins);
        tvMarginPill = findViewById(R.id.tv_margin_pill);
        sliderMargins = findViewById(R.id.slider_margins);

        switchesHtmlGroup = findViewById(R.id.switches_html_group);
        switchHeaderFooter = findViewById(R.id.switch_header_footer);
        tilHeaderTitle = findViewById(R.id.til_header_title);
        etHeaderTitle = findViewById(R.id.et_header_title);

        switchesEmailGroup = findViewById(R.id.switches_email_group);
        switchEmailHeaders = findViewById(R.id.switch_email_headers);
        switchEmailAttachments = findViewById(R.id.switch_email_attachments);
        switchEmailRecover = findViewById(R.id.switch_email_recover);
        switchEmailDiagnostics = findViewById(R.id.switch_email_diagnostics);
        switchEmailHeaderFooter = findViewById(R.id.switch_email_header_footer);

        switchesLayoutGroup = findViewById(R.id.switches_layout_group);
        switchLayoutSecondPage = findViewById(R.id.switch_layout_second_page);
        switchLayoutHtmlSnippet = findViewById(R.id.switch_layout_html_snippet);

        loadingOverlay = findViewById(R.id.config_loading_overlay);
        tvLoadingMessage = findViewById(R.id.tv_config_loading_message);
    }

    private void setupPaperSizeDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, PAPER_SIZES);
        dropdownPaperSize.setAdapter(adapter);
        dropdownPaperSize.setText(PAPER_SIZES[0], false);
    }

    private void setupCommonListeners() {
        findViewById(R.id.btn_config_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_reset_defaults).setOnClickListener(v -> configureForCurrentScenario());
        findViewById(R.id.btn_generate_pdf).setOnClickListener(v -> submitGeneration());
        findViewById(R.id.btn_expand_html_source).setOnClickListener(v -> showExpandedHtmlDialog());

        sliderMargins.addOnChangeListener((slider, value, fromUser) ->
                tvMarginPill.setText(String.format(Locale.US, "%d CSS px", Math.round(value))));

        switchHeaderFooter.setOnCheckedChangeListener((buttonView, isChecked) ->
                tilHeaderTitle.setVisibility(isChecked ? View.VISIBLE : View.GONE));

        switchLayoutSecondPage.setOnCheckedChangeListener((buttonView, isChecked) ->
                tilLayoutPage2.setVisibility(isChecked ? View.VISIBLE : View.GONE));

        findViewById(R.id.btn_pick_local_email).setOnClickListener(
                v -> pickEmailLauncher.launch(new String[]{"*/*"}));
    }

    private void showExpandedHtmlDialog() {
        EditText editor = new EditText(this);
        editor.setTypeface(Typeface.MONOSPACE);
        editor.setTextSize(12.5f);
        editor.setText(etHtmlSource.getText());
        editor.setMinLines(12);
        editor.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        int pad = Math.round(16f * getResources().getDisplayMetrics().density);
        FrameLayout container = new FrameLayout(this);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(editor);

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.config_html_source)
                .setView(container)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_apply, (d, w) -> etHtmlSource.setText(editor.getText()))
                .show();
    }

    private void updateSegmentedIcons(int checkedId) {
        btnSegmentFirst.setIconResource(checkedId == R.id.btn_segment_first ? R.drawable.ic_check : 0);
        btnSegmentSecond.setIconResource(checkedId == R.id.btn_segment_second ? R.drawable.ic_check : 0);
    }

    private void configureForCurrentScenario() {
        tvTitle.setText(resolveScenarioTitleRes(currentType));
        tvApiBadge.setText(currentType.apiTag);
        dropdownPaperSize.setText("A4", false);
        pickedEmailUri = null;
        tvPickedFileLabel.setText(R.string.config_using_bundled_fixture);

        boolean isHtml = currentType == SampleType.HTML;
        boolean isTemplate = currentType == SampleType.HTML_TEMPLATE;
        boolean isEmail = currentType == SampleType.EML || currentType == SampleType.MSG;
        boolean isLayout = currentType == SampleType.LAYOUT_MODEL;

        sectionPresets.setVisibility(isLayout ? View.GONE : View.VISIBLE);
        sectionSegmented.setVisibility((isHtml || isEmail) ? View.VISIBLE : View.GONE);
        sectionDropdownRow.setVisibility(isLayout ? View.GONE : View.VISIBLE);
        tilFixture.setVisibility((isHtml || isEmail) ? View.VISIBLE : View.GONE);
        containerHtmlSource.setVisibility(isHtml ? View.VISIBLE : View.GONE);
        sectionTemplateInputs.setVisibility(isTemplate ? View.VISIBLE : View.GONE);
        sectionLayoutInputs.setVisibility(isLayout ? View.VISIBLE : View.GONE);
        sectionPickEmail.setVisibility(isEmail ? View.VISIBLE : View.GONE);
        sectionMargins.setVisibility(isLayout ? View.GONE : View.VISIBLE);

        switchesHtmlGroup.setVisibility((isHtml || isTemplate) ? View.VISIBLE : View.GONE);
        switchesEmailGroup.setVisibility(isEmail ? View.VISIBLE : View.GONE);
        switchesLayoutGroup.setVisibility(isLayout ? View.VISIBLE : View.GONE);

        if (isHtml) {
            setupHtmlDefaults();
        } else if (isTemplate) {
            setupTemplateDefaults();
        } else if (isEmail) {
            setupEmailDefaults();
        } else if (isLayout) {
            setupLayoutDefaults();
        }
    }

    private void setupHtmlDefaults() {
        tvSegmentedLabel.setText(R.string.config_css_media);
        btnSegmentFirst.setText("PRINT");
        btnSegmentSecond.setText("SCREEN");
        toggleSegmented.clearOnButtonCheckedListeners();
        toggleSegmented.check(R.id.btn_segment_first);
        updateSegmentedIcons(R.id.btn_segment_first);
        toggleSegmented.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                updateSegmentedIcons(checkedId);
            }
        });

        bindFixtureDropdown(HTML_FIXTURES, 0, this::loadHtmlFixture);
        populatePresets(new String[]{"Tech Article", "Product page", "Media toggle", "Custom"}, index -> {
            if (index >= 0 && index < 3) {
                dropdownFixture.setText(HTML_FIXTURES[index], false);
                loadHtmlFixture(HTML_FIXTURES[index]);
            }
        });
        loadHtmlFixture(HTML_FIXTURES[0]);

        sliderMargins.setValue(32f);
        tvMarginPill.setText("32 CSS px");
        switchHeaderFooter.setChecked(true);
        etHeaderTitle.setText("ComPDF Generation SDK");
    }

    private void setupTemplateDefaults() {
        populatePresets(new String[]{"Commercial Invoice", "Custom JSON"}, index -> {
            if (index == 0) {
                loadTemplateDefaults();
            }
        });
        loadTemplateDefaults();
        sliderMargins.setValue(28f);
        tvMarginPill.setText("28 CSS px");
        switchHeaderFooter.setChecked(true);
        etHeaderTitle.setText("Commercial Invoice");
    }

    private void loadTemplateDefaults() {
        etTemplateHtml.setText(readAssetOrFallback("generation_samples/invoice_template.html",
                "<html><body><h1>{{ company_name }}</h1></body></html>"));
        etTemplateJson.setText(readAssetOrFallback("generation_samples/invoice_data.json",
                "{\"company_name\":\"ComPDF\"}"));
    }

    private void setupEmailDefaults() {
        tvSegmentedLabel.setText(R.string.config_email_format);
        btnSegmentFirst.setText("EML");
        btnSegmentSecond.setText("MSG");
        toggleSegmented.clearOnButtonCheckedListeners();
        int initialId = emailFormatIsMsg ? R.id.btn_segment_second : R.id.btn_segment_first;
        toggleSegmented.check(initialId);
        updateSegmentedIcons(initialId);
        toggleSegmented.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            updateSegmentedIcons(checkedId);
            emailFormatIsMsg = checkedId == R.id.btn_segment_second;
            currentType = emailFormatIsMsg ? SampleType.MSG : SampleType.EML;
            pickedEmailUri = null;
            tvPickedFileLabel.setText(R.string.config_using_bundled_fixture);
            refreshEmailFixturesAndSwitches();
        });

        refreshEmailFixturesAndSwitches();
        sliderMargins.setValue(24f);
        tvMarginPill.setText("24 CSS px");
        switchEmailHeaders.setChecked(true);
        switchEmailAttachments.setChecked(true);
        switchEmailRecover.setChecked(false);
        switchEmailDiagnostics.setChecked(true);
        switchEmailHeaderFooter.setChecked(false);
    }

    private void refreshEmailFixturesAndSwitches() {
        switchEmailRecover.setVisibility(emailFormatIsMsg ? View.GONE : View.VISIBLE);
        String[] fixtures = emailFormatIsMsg ? MSG_FIXTURES : EML_FIXTURES;
        bindFixtureDropdown(fixtures, 0, fixture -> {
            selectedFixture = fixture;
            pickedEmailUri = null;
            tvPickedFileLabel.setText(R.string.config_using_bundled_fixture);
        });
        String[] presetLabels = emailFormatIsMsg
                ? new String[]{"Outlook MSG"}
                : new String[]{"Business EML", "Inline Images", "Long Email"};
        populatePresets(presetLabels, index -> {
            int safeIdx = Math.min(index, fixtures.length - 1);
            selectedFixture = fixtures[safeIdx];
            dropdownFixture.setText(selectedFixture, false);
            pickedEmailUri = null;
            tvPickedFileLabel.setText(R.string.config_using_bundled_fixture);
        });
    }

    private void setupLayoutDefaults() {
        SampleRequest defaults = new SampleRequest();
        etLayoutTitle.setText(defaults.layoutPage1Title);
        etLayoutBody.setText(defaults.layoutPage1Body);
        etLayoutPage2Body.setText(defaults.layoutPage2Body);
        switchLayoutSecondPage.setChecked(true);
        switchLayoutHtmlSnippet.setChecked(true);
        tilLayoutPage2.setVisibility(View.VISIBLE);
    }

    private interface OnItemPicked {
        void onPicked(String value);
    }

    private interface OnPresetSelected {
        void onSelected(int index);
    }

    private void bindFixtureDropdown(String[] fixtures, int defaultIndex, OnItemPicked callback) {
        selectedFixture = fixtures[defaultIndex];
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, fixtures);
        dropdownFixture.setAdapter(adapter);
        dropdownFixture.setText(selectedFixture, false);
        dropdownFixture.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < fixtures.length) {
                selectedFixture = fixtures[position];
                callback.onPicked(selectedFixture);
            }
        });
    }

    private void populatePresets(String[] labels, OnPresetSelected callback) {
        chipGroupPresets.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            Chip chip = new Chip(this, null, com.google.android.material.R.attr.chipStyle);
            chip.setId(View.generateViewId());
            chip.setText(labels[i]);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(true);
            chip.setEnsureMinTouchTargetSize(false);
            chip.setChipMinHeight(36f * density);
            chip.setChipBackgroundColorResource(R.color.selector_chip_bg);
            chip.setChipStrokeColorResource(R.color.selector_chip_stroke);
            chip.setChipStrokeWidth(density);
            chip.setTextColor(getColorStateList(R.color.selector_chip_text));
            chip.setChipCornerRadius(18f * density);
            chip.setOnClickListener(v -> callback.onSelected(index));
            chipGroupPresets.addView(chip);
            if (i == 0) {
                chip.setChecked(true);
            }
        }
    }

    private void loadHtmlFixture(String fixtureName) {
        selectedFixture = fixtureName;
        etHtmlSource.setText(readAssetOrFallback("generation_samples/" + fixtureName,
                "<html><body><h1>ComPDF Generation</h1></body></html>"));
    }

    private void submitGeneration() {
        if (busy) {
            return;
        }
        SampleRequest req = buildRequest();
        if (req == null) {
            return;
        }

        GenerationTaskRunner.run(this, req, new GenerationTaskRunner.Callback() {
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
                PdfPreviewActivity.open(ScenarioConfigActivity.this);
            }

            @Override
            public void onError(String title, String message) {
                setBusy(false, null);
                showError(title, message);
            }
        });
    }

    @Nullable
    private SampleRequest buildRequest() {
        SampleRequest req = new SampleRequest();
        req.type = currentType;
        req.pageSize = resolvePaperSize(dropdownPaperSize.getText() == null ? "A4" : dropdownPaperSize.getText().toString());
        req.marginCssPx = Math.round(sliderMargins.getValue());

        if (currentType == SampleType.HTML) {
            String html = etHtmlSource.getText() == null ? "" : etHtmlSource.getText().toString();
            if (html.trim().isEmpty()) {
                Toast.makeText(this, "HTML source cannot be empty", Toast.LENGTH_SHORT).show();
                return null;
            }
            req.documentTitle = toPdfName(selectedFixture, "Tech Article.pdf");
            req.htmlContent = html;
            req.mediaType = toggleSegmented.getCheckedButtonId() == R.id.btn_segment_second
                    ? GenerationOptions.MediaType.SCREEN
                    : GenerationOptions.MediaType.PRINT;
            req.enableHeaderFooter = switchHeaderFooter.isChecked();
            req.headerTitle = etHeaderTitle.getText() == null ? "" : etHeaderTitle.getText().toString();
        } else if (currentType == SampleType.HTML_TEMPLATE) {
            String tpl = etTemplateHtml.getText() == null ? "" : etTemplateHtml.getText().toString();
            String json = etTemplateJson.getText() == null ? "" : etTemplateJson.getText().toString();
            if (tpl.trim().isEmpty() || json.trim().isEmpty()) {
                Toast.makeText(this, "Template HTML and JSON cannot be empty", Toast.LENGTH_SHORT).show();
                return null;
            }
            req.documentTitle = "Commercial Invoice.pdf";
            req.templateHtml = tpl;
            req.templateJson = json;
            req.enableHeaderFooter = switchHeaderFooter.isChecked();
            req.headerTitle = etHeaderTitle.getText() == null ? "" : etHeaderTitle.getText().toString();
        } else if (currentType == SampleType.EML || currentType == SampleType.MSG) {
            req.type = emailFormatIsMsg ? SampleType.MSG : SampleType.EML;
            req.emailAssetPath = "generation_samples/" + selectedFixture;
            req.externalEmailUri = pickedEmailUri;
            req.documentTitle = pickedEmailUri != null
                    ? toPdfName(tvPickedFileLabel.getText().toString(), "Email.pdf")
                    : toPdfName(selectedFixture, "Business.pdf");
            req.includeHeaders = switchEmailHeaders.isChecked();
            req.includeAttachmentList = switchEmailAttachments.isChecked();
            req.recoverEml = !emailFormatIsMsg && switchEmailRecover.isChecked();
            req.inspectEmailBeforeRender = switchEmailDiagnostics.isChecked();
            req.emailHeaderFooter = switchEmailHeaderFooter.isChecked();
        } else if (currentType == SampleType.LAYOUT_MODEL) {
            req.documentTitle = "Delivery Report.pdf";
            req.layoutPage1Title = etLayoutTitle.getText() == null ? "" : etLayoutTitle.getText().toString();
            req.layoutPage1Body = etLayoutBody.getText() == null ? "" : etLayoutBody.getText().toString();
            req.layoutIncludeSecondPage = switchLayoutSecondPage.isChecked();
            req.layoutPage2Body = etLayoutPage2Body.getText() == null ? "" : etLayoutPage2Body.getText().toString();
            req.layoutIncludeHtmlSnippet = switchLayoutHtmlSnippet.isChecked();
        }
        return req;
    }

    private static int resolveScenarioTitleRes(SampleType type) {
        switch (type) {
            case HTML_TEMPLATE: return R.string.scenario_template_title;
            case EML:
            case MSG: return R.string.scenario_email_title;
            case LAYOUT_MODEL: return R.string.scenario_layout_title;
            case HTML:
            default: return R.string.scenario_html_title;
        }
    }

    private static GenerationOptions.PageSize resolvePaperSize(String label) {
        for (int i = 0; i < PAPER_SIZES.length; i++) {
            if (PAPER_SIZES[i].equalsIgnoreCase(label.trim())) {
                return PAPER_SIZE_VALUES[i];
            }
        }
        return GenerationOptions.PageSize.A4;
    }

    private static String toPdfName(String rawName, String fallback) {
        if (TextUtils.isEmpty(rawName)) {
            return fallback;
        }
        int dot = rawName.lastIndexOf('.');
        String base = dot > 0 ? rawName.substring(0, dot) : rawName;
        return base + ".pdf";
    }

    private void onExternalEmailPicked(@Nullable Uri uri) {
        if (uri != null) {
            pickedEmailUri = uri;
            tvPickedFileLabel.setText(queryDisplayName(pickedEmailUri));
        }
    }

    private String queryDisplayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    return cursor.getString(idx);
                }
            }
        } catch (Exception ignored) {
        }
        String segment = uri.getLastPathSegment();
        return TextUtils.isEmpty(segment) ? "Selected file" : segment;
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
