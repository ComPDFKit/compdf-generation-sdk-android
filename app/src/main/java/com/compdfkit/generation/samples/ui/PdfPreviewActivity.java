package com.compdfkit.generation.samples.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;

import com.compdfkit.generation.samples.R;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.AttachmentItem;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleResult;
import com.compdfkit.generation.samples.executor.GenerationSessionHolder;
import com.compdfkit.ui.reader.CPDFReaderView;
import com.compdfkit.ui.reader.IDocumentStatusCallback;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Locale;

/**
 * PDF preview and document inspector screen (Material Design 3).
 * Binds the in-memory CPDFDocument directly to CPDFReaderView and provides
 * an inspector modal bottom sheet and non-incremental PDF export.
 */
public class PdfPreviewActivity extends AppCompatActivity {

    private FrameLayout readerContainer;
    private TextView tvTitle;
    private TextView tvMetricsPill;
    private View loadingOverlay;
    private TextView tvLoadingMessage;

    private SampleResult activeResult;
    private CPDFReaderView readerView;
    private BottomSheetDialog inspectorDialog;
    private boolean busy;

    public static void open(Context context) {
        Intent intent = new Intent(context, PdfPreviewActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_pdf_preview);
        UiHelper.applySystemBarsAppearance(this);
        applyEdgeToEdgeInsets();

        readerContainer = findViewById(R.id.preview_reader_container);
        tvTitle = findViewById(R.id.tv_preview_title);
        tvMetricsPill = findViewById(R.id.tv_metrics_pill);
        loadingOverlay = findViewById(R.id.preview_loading_overlay);
        tvLoadingMessage = findViewById(R.id.tv_preview_loading_message);

        findViewById(R.id.btn_preview_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_preview_inspect).setOnClickListener(v -> showInspectorSheet());
        findViewById(R.id.btn_preview_export).setOnClickListener(v -> shareActiveDocument());

        activeResult = GenerationSessionHolder.getActiveResult();
        if (activeResult == null || activeResult.document == null || !activeResult.document.isValid()) {
            Toast.makeText(this, "No generated document available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvTitle.setText(activeResult.documentTitle);
        String pageLabel = activeResult.pageCount == 1 ? "1 page" : activeResult.pageCount + " pages";
        tvMetricsPill.setText(String.format(Locale.US, "%s · %s · %d ms",
                activeResult.type.apiTag, pageLabel, activeResult.elapsedMs));

        bindReaderView(activeResult);
    }

    private void applyEdgeToEdgeInsets() {
        View topBar = findViewById(R.id.preview_top_bar);
        View canvasWrapper = findViewById(R.id.preview_canvas_wrapper);
        View root = findViewById(R.id.preview_root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            topBar.setPadding(bars.left, bars.top, bars.right, 0);
            canvasWrapper.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    private void bindReaderView(SampleResult result) {
        detachReaderView();
        readerView = new CPDFReaderView(this);
        readerView.setBackgroundColor(getColor(R.color.gen_surface_container));
        readerView.setVerticalMode(true);
        readerView.setContinueMode(true);
        readerView.setDoublePageMode(false);
        readerView.setCanScale(true);
        readerView.setEnableDoubleClickScale(true);
        readerView.setViewMode(CPDFReaderView.ViewMode.VIEW);
        readerView.setTouchMode(CPDFReaderView.TouchMode.BROWSE);
        readerView.setDocumentStatusCallback(new IDocumentStatusCallback() {
            @Override
            public void onLoading() {
                setBusy(true, getString(R.string.status_rendering_pdf));
            }

            @Override
            public void onLoadFailed() {
                runOnUiThread(() -> {
                    if (isDestroyed() || isFinishing()) {
                        return;
                    }
                    setBusy(false, null);
                    Toast.makeText(PdfPreviewActivity.this, R.string.status_render_failed, Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onLoadComplete() {
                runOnUiThread(() -> {
                    if (isDestroyed() || isFinishing()) {
                        return;
                    }
                    setBusy(false, null);
                });
            }
        });

        readerContainer.addView(readerView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        readerView.setPDFDocument(result.document);
    }

    private void showInspectorSheet() {
        if (activeResult == null) {
            return;
        }
        if (inspectorDialog != null && inspectorDialog.isShowing()) {
            return;
        }
        View sheetView = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_pdf_inspector, null);
        TextView tvPages = sheetView.findViewById(R.id.tv_meta_pages);
        TextView tvPaperSize = sheetView.findViewById(R.id.tv_meta_paper_size);
        TextView tvElapsed = sheetView.findViewById(R.id.tv_meta_elapsed);
        TextView tvExtracted = sheetView.findViewById(R.id.tv_extracted_text);
        View sectionEmailDiag = sheetView.findViewById(R.id.section_email_diagnostics);
        TextView tvDiagBadge = sheetView.findViewById(R.id.tv_diagnostics_badge);
        TextView tvDiagDetail = sheetView.findViewById(R.id.tv_diagnostics_detail);
        TextView tvAttachHeader = sheetView.findViewById(R.id.tv_attachments_header);
        LinearLayout containerAttachments = sheetView.findViewById(R.id.container_attachments);

        tvPages.setText(String.valueOf(activeResult.pageCount));
        tvPaperSize.setText(activeResult.paperSizeLabel);
        tvElapsed.setText(activeResult.elapsedMs + " ms");

        final String extracted = TextUtils.isEmpty(activeResult.firstPageText)
                ? getString(R.string.inspector_no_text)
                : activeResult.firstPageText;
        tvExtracted.setText(extracted);

        sheetView.findViewById(R.id.btn_copy_extracted_text).setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Extracted PDF Text", extracted));
                Toast.makeText(this, R.string.inspector_copied, Toast.LENGTH_SHORT).show();
            }
        });

        if (activeResult.hasEmailDiagnostics) {
            sectionEmailDiag.setVisibility(View.VISIBLE);
            if (activeResult.warningCount == 0) {
                tvDiagBadge.setText(R.string.inspector_no_warnings);
                tvDiagBadge.setBackgroundResource(R.drawable.bg_pill_mint);
                tvDiagBadge.setTextColor(getColor(R.color.gen_teal));
                tvDiagDetail.setVisibility(View.GONE);
            } else {
                tvDiagBadge.setText(getString(R.string.inspector_warnings_count, activeResult.warningCount));
                tvDiagBadge.setBackgroundResource(R.drawable.bg_pill_primary);
                tvDiagBadge.setTextColor(getColor(R.color.gen_on_primary_container));
                tvDiagDetail.setVisibility(View.VISIBLE);
                tvDiagDetail.setText(TextUtils.join("\n", activeResult.diagnostics));
            }

            int attCount = activeResult.attachments.size();
            tvAttachHeader.setText(getString(R.string.inspector_attachments_header, attCount));
            containerAttachments.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(this);
            for (AttachmentItem att : activeResult.attachments) {
                View row = inflater.inflate(R.layout.item_email_attachment, containerAttachments, false);
                ((TextView) row.findViewById(R.id.tv_attachment_name)).setText(att.displayName);
                ((TextView) row.findViewById(R.id.tv_attachment_size)).setText(formatByteSize(att.sizeBytes));
                containerAttachments.addView(row);
            }
        } else {
            sectionEmailDiag.setVisibility(View.GONE);
        }

        inspectorDialog = new BottomSheetDialog(this);
        inspectorDialog.setContentView(sheetView);
        sheetView.findViewById(R.id.btn_inspector_close).setOnClickListener(v -> inspectorDialog.dismiss());
        inspectorDialog.setOnShowListener(d -> {
            View sheet = inspectorDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (sheet != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(sheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        });
        inspectorDialog.show();
    }

    private void shareActiveDocument() {
        if (busy || activeResult == null) {
            return;
        }
        setBusy(true, getString(R.string.status_preparing_share));
        GenerationSessionHolder.worker().execute(() -> {
            try {
                File sharedFile = GenerationSampleExecutor.exportDocumentForShare(
                        getApplicationContext(), activeResult.document, activeResult.documentTitle);
                Uri contentUri = FileProvider.getUriForFile(
                        getApplicationContext(), getPackageName() + ".fileprovider", sharedFile);
                runOnUiThread(() -> {
                    if (isDestroyed() || isFinishing()) {
                        return;
                    }
                    setBusy(false, null);
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("application/pdf");
                    shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, activeResult.documentTitle);
                    shareIntent.setClipData(ClipData.newRawUri(activeResult.documentTitle, contentUri));
                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(shareIntent, getString(R.string.action_share_pdf)));
                });
            } catch (Throwable error) {
                runOnUiThread(() -> {
                    if (isDestroyed() || isFinishing()) {
                        return;
                    }
                    setBusy(false, null);
                    new MaterialAlertDialogBuilder(this)
                            .setTitle("Share Failed")
                            .setMessage(GenerationSampleExecutor.formatErrorMessage(error))
                            .setPositiveButton(R.string.action_ok, null)
                            .show();
                });
            }
        });
    }

    private static String formatByteSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024) {
            return String.format(Locale.US, "%d KB", Math.max(1, bytes / 1024));
        }
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private void setBusy(boolean isBusy, @Nullable String message) {
        busy = isBusy;
        loadingOverlay.setVisibility(isBusy ? View.VISIBLE : View.GONE);
        if (message != null) {
            tvLoadingMessage.setText(message);
        }
    }

    private void detachReaderView() {
        if (readerView != null) {
            readerView.setDocumentStatusCallback(null);
            readerView.setPDFDocument(null);
            readerContainer.removeView(readerView);
            readerView = null;
        }
    }

    @Override
    protected void onDestroy() {
        if (inspectorDialog != null) {
            inspectorDialog.dismiss();
            inspectorDialog = null;
        }
        detachReaderView();
        // Keep the active document alive across configuration changes (e.g., rotation or theme switch).
        if (!isChangingConfigurations()) {
            GenerationSessionHolder.clearIfMatches(activeResult);
        }
        activeResult = null;
        super.onDestroy();
    }
}
