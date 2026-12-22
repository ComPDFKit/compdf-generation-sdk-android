package com.compdfkit.generation.samples.executor;

import android.content.Context;
import android.net.Uri;
import android.os.SystemClock;
import android.text.TextUtils;

import com.compdfkit.core.common.CPDFDocumentException;
import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.core.page.CPDFTextPage;
import com.compdfkit.core.page.CPDFTextRange;
import com.compdfkit.generation.CPDFGenerationException;
import com.compdfkit.generation.EmailFormat;
import com.compdfkit.generation.GenerationOptions;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Facade and shared models for ComPDF Generation Samples.
 * Delegates scenario-specific execution to {@link HtmlSampleRunner},
 * {@link EmailSampleRunner}, and {@link LayoutSampleRunner}.
 */
public final class GenerationSampleExecutor {

    public static final String LICENSE_ASSET_PATH = "assets://license_key_android.xml";

    public enum SampleType {
        HTML("HTML to PDF", "convertHtml"),
        HTML_TEMPLATE("Template + JSON", "renderHtmlTemplate"),
        EML("Email to PDF", "convertEmail"),
        MSG("Email to PDF", "convertEmail"),
        LAYOUT_MODEL("Programmatic Layout", "PdfLayoutDocument");

        public final String displayName;
        public final String apiTag;

        SampleType(String displayName, String apiTag) {
            this.displayName = displayName;
            this.apiTag = apiTag;
        }
    }

    public static final class SampleRequest {
        public SampleType type = SampleType.HTML;
        public String documentTitle = "Tech Article.pdf";

        // HTML options
        public String htmlContent = "";
        public GenerationOptions.PageSize pageSize = GenerationOptions.PageSize.A4;
        public GenerationOptions.MediaType mediaType = GenerationOptions.MediaType.PRINT;
        public int marginCssPx = 32;
        public boolean enableHeaderFooter = true;
        public String headerTitle = "ComPDF Generation SDK";

        // HTML template + JSON options
        public String templateHtml = "";
        public String templateJson = "";

        // Email (EML / MSG) options
        public String emailAssetPath = "generation_samples/business.eml";
        public Uri externalEmailUri;
        public boolean includeHeaders = true;
        public boolean includeAttachmentList = true;
        public boolean includeBcc = false;
        public boolean inlineResources = false;
        public boolean recoverEml = false;
        public boolean inspectEmailBeforeRender = true;
        public boolean emailHeaderFooter = false;

        // Programmatic layout options
        public String layoutPage1Title = "Quarterly Engineering Summary (A4)";
        public String layoutPage1Body = "This sample PDF is built programmatically with PdfLayoutDocument, illustrating structured cards, tables, ordered lists, and multi-size pagination.";
        public boolean layoutIncludeSecondPage = true;
        public String layoutPage2Body = "Appendix (US Letter): Page 2 demonstrates switching page dimensions mid-document via PdfAreaBreak and embedding an HTML fragment via importHtmlAsElement().";
        public boolean layoutIncludeHtmlSnippet = true;
        public String layoutHtmlSnippet = "<div style='padding:10px;border:1px solid #cbd5e1;background:#eff6ff;'><strong>Embedded HTML Fragment:</strong> Inserted directly into PdfLayoutDocument via <code>importHtmlAsElement()</code>.</div>";
    }

    public static final class AttachmentItem {
        public final String displayName;
        public final long sizeBytes;

        public AttachmentItem(String displayName, long sizeBytes) {
            this.displayName = displayName;
            this.sizeBytes = sizeBytes;
        }
    }

    public static final class SampleResult {
        public final SampleType type;
        public final String documentTitle;
        public final String paperSizeLabel;
        public final CPDFDocument document;
        public final int pageCount;
        public final long elapsedMs;
        public final String firstPageText;
        public final String extraSummary;
        public final boolean hasEmailDiagnostics;
        public final int warningCount;
        public final List<AttachmentItem> attachments;
        public final List<String> diagnostics;

        public SampleResult(SampleType type, String documentTitle, String paperSizeLabel,
                            CPDFDocument document, int pageCount, long elapsedMs,
                            String firstPageText, String extraSummary,
                            boolean hasEmailDiagnostics, int warningCount,
                            List<AttachmentItem> attachments, List<String> diagnostics) {
            this.type = type;
            this.documentTitle = documentTitle;
            this.paperSizeLabel = paperSizeLabel;
            this.document = document;
            this.pageCount = pageCount;
            this.elapsedMs = elapsedMs;
            this.firstPageText = firstPageText;
            this.extraSummary = extraSummary;
            this.hasEmailDiagnostics = hasEmailDiagnostics;
            this.warningCount = warningCount;
            this.attachments = attachments == null ? Collections.emptyList() : attachments;
            this.diagnostics = diagnostics == null ? Collections.emptyList() : diagnostics;
        }
    }

    private GenerationSampleExecutor() {}

    public static SampleResult execute(Context context, SampleRequest request) throws Exception {
        long startMs = SystemClock.elapsedRealtime();
        CPDFDocument document;
        String extraSummary = "";
        boolean hasEmailDiagnostics = false;
        int warningCount = 0;
        List<AttachmentItem> attachments = Collections.emptyList();
        List<String> diagnostics = Collections.emptyList();

        switch (request.type) {
            case HTML:
                document = HtmlSampleRunner.convertHtml(context, request, request.htmlContent);
                break;
            case HTML_TEMPLATE:
                String renderedHtml = HtmlSampleRunner.renderTemplate(request);
                document = HtmlSampleRunner.convertHtml(context, request, renderedHtml);
                extraSummary = "Rendered HTML length: " + renderedHtml.length() + " chars";
                break;
            case EML: {
                EmailSampleRunner.Output out = EmailSampleRunner.convert(context, request, EmailFormat.EML);
                document = out.document;
                extraSummary = out.summary;
                hasEmailDiagnostics = out.hasDiagnostics;
                warningCount = out.warningCount;
                attachments = out.attachments;
                diagnostics = out.diagnostics;
                break;
            }
            case MSG: {
                EmailSampleRunner.Output out = EmailSampleRunner.convert(context, request, EmailFormat.MSG);
                document = out.document;
                extraSummary = out.summary;
                hasEmailDiagnostics = out.hasDiagnostics;
                warningCount = out.warningCount;
                attachments = out.attachments;
                diagnostics = out.diagnostics;
                break;
            }
            case LAYOUT_MODEL:
                document = LayoutSampleRunner.build(context, request);
                break;
            default:
                throw new IllegalArgumentException("Unsupported generation type: " + request.type);
        }

        long elapsedMs = Math.max(1L, SystemClock.elapsedRealtime() - startMs);
        if (document == null || !document.isValid()) {
            throw new IllegalStateException("Generated CPDFDocument is invalid");
        }
        int pageCount = document.getPageCount();
        if (pageCount < 1) {
            document.close();
            throw new IllegalStateException("Generated document has zero pages");
        }
        String firstPageText = extractFirstPageText(document);
        String paperSizeLabel = request.type == SampleType.LAYOUT_MODEL
                ? (request.layoutIncludeSecondPage ? "A4 / Letter" : "A4")
                : formatPageSizeLabel(request.pageSize);
        String docTitle = TextUtils.isEmpty(request.documentTitle)
                ? (request.type.displayName + ".pdf")
                : request.documentTitle;
        return new SampleResult(request.type, docTitle, paperSizeLabel, document, pageCount,
                elapsedMs, firstPageText, extraSummary, hasEmailDiagnostics, warningCount,
                attachments, diagnostics);
    }

    public static File exportDocumentForShare(Context context, CPDFDocument document, String fileName)
            throws IOException, CPDFDocumentException {
        if (document == null || !document.isValid()) {
            throw new IllegalStateException("No valid document available to share");
        }
        File shareDir = new File(context.getCacheDir(), "shared_pdfs");
        if (!shareDir.exists() && !shareDir.mkdirs()) {
            throw new IOException("Unable to create share cache directory");
        }
        // Clean previous shared PDFs so the cache directory stays bounded.
        File[] existing = shareDir.listFiles();
        if (existing != null) {
            for (File oldFile : existing) {
                //noinspection ResultOfMethodCallIgnored
                oldFile.delete();
            }
        }
        String safeName = TextUtils.isEmpty(fileName)
                ? "generated.pdf"
                : fileName.replaceAll("[\\\\/:*?\"<>|]", "_");
        if (!safeName.toLowerCase(Locale.US).endsWith(".pdf")) {
            safeName = safeName + ".pdf";
        }
        File target = new File(shareDir, safeName);
        // In-memory generated documents have no backing file and require a full (non-incremental) saveAs.
        if (!document.saveAs(target.getAbsolutePath(), false, true)) {
            throw new IOException("CPDFDocument.saveAs returned false");
        }
        return target;
    }

    public static void exportDocumentToUri(Context context, CPDFDocument document, Uri destination)
            throws IOException, CPDFDocumentException {
        if (document == null || !document.isValid()) {
            throw new IllegalStateException("No valid document available to export");
        }
        File temp = File.createTempFile("compdf-gen-export-", ".pdf", context.getCacheDir());
        try {
            // In-memory generated documents have no backing file and require a full (non-incremental) saveAs.
            if (!document.saveAs(temp.getAbsolutePath(), false, true)) {
                throw new IOException("CPDFDocument.saveAs returned false");
            }
            try (InputStream input = new FileInputStream(temp);
                 OutputStream output = context.getContentResolver().openOutputStream(destination, "wt")) {
                if (output == null) {
                    throw new IOException("Unable to open destination stream");
                }
                copyStream(input, output);
            }
        } finally {
            //noinspection ResultOfMethodCallIgnored
            temp.delete();
        }
    }

    public static String readAssetText(Context context, String assetPath) throws IOException {
        try (InputStream input = context.getAssets().open(assetPath);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            copyStream(input, output);
            return output.toString(StandardCharsets.UTF_8.name());
        }
    }

    public static String extractFirstPageText(CPDFDocument document) {
        CPDFTextPage textPage = document.pageAtIndex(0).getTextPage();
        try {
            int count = textPage.getCountChars();
            if (count <= 0) {
                return "";
            }
            String raw = textPage.getText(new CPDFTextRange(0, count));
            return raw == null ? "" : raw.replace("\0", "").trim();
        } finally {
            textPage.close();
        }
    }

    public static String formatErrorMessage(Throwable error) {
        if (error instanceof CPDFGenerationException) {
            CPDFGenerationException gen = (CPDFGenerationException) error;
            StringBuilder sb = new StringBuilder();
            sb.append(describeErrorCode(gen.getCode())).append(" (").append(gen.getCode()).append(")");
            if (!TextUtils.isEmpty(gen.getMessage())) {
                sb.append("\nDetails: ").append(gen.getMessage());
            }
            if (!TextUtils.isEmpty(gen.getNativeDiagnostic())) {
                sb.append("\nNative diagnostic: ").append(gen.getNativeDiagnostic());
            }
            return sb.toString();
        }
        String msg = error.getMessage();
        return TextUtils.isEmpty(msg) ? error.getClass().getSimpleName() : msg;
    }

    private static String describeErrorCode(CPDFGenerationException.Code code) {
        if (code == null) {
            return "Generation failed";
        }
        switch (code) {
            case NOT_INITIALIZED: return "SDK is not initialized";
            case PLUGIN_NOT_FOUND: return "Generation native plugin not found";
            case PLUGIN_INCOMPATIBLE: return "Generation plugin is incompatible with Core version";
            case LICENSE: return "License does not authorize this capability";
            case INVALID_ARGUMENT: return "Invalid input content, parameter, or file format";
            case UNSUPPORTED_OPTION: return "Unsupported generation option";
            case GENERATION_FAILED: return "Document generation or layout conversion failed";
            case UNKNOWN:
            default: return "Unexpected generation error";
        }
    }

    private static String formatPageSizeLabel(GenerationOptions.PageSize size) {
        if (size == null) {
            return "A4";
        }
        switch (size) {
            case A3: return "A3";
            case A5: return "A5";
            case LETTER: return "Letter";
            case LEGAL: return "Legal";
            case A4:
            default: return "A4";
        }
    }

    public static void copyStream(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[8192];
        int read;
        while ((read = input.read(buffer)) != -1) {
            output.write(buffer, 0, read);
        }
    }

    static String todayIsoDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
}
