package com.compdfkit.generation.samples.executor;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;

import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.generation.CPDFGeneration;
import com.compdfkit.generation.EmailAttachment;
import com.compdfkit.generation.EmailDiagnostic;
import com.compdfkit.generation.EmailFormat;
import com.compdfkit.generation.EmailOptions;
import com.compdfkit.generation.EmailParseResult;
import com.compdfkit.generation.GenerationOptions;
import com.compdfkit.generation.HtmlConversionOptions;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.AttachmentItem;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleRequest;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Sample runner for EML/MSG email conversion and two-phase parse inspection APIs.
 */
final class EmailSampleRunner {

    static final class Output {
        final CPDFDocument document;
        final String summary;
        final boolean hasDiagnostics;
        final int warningCount;
        final List<AttachmentItem> attachments;
        final List<String> diagnostics;

        Output(CPDFDocument document, String summary, boolean hasDiagnostics,
               int warningCount, List<AttachmentItem> attachments, List<String> diagnostics) {
            this.document = document;
            this.summary = summary;
            this.hasDiagnostics = hasDiagnostics;
            this.warningCount = warningCount;
            this.attachments = attachments;
            this.diagnostics = diagnostics;
        }
    }

    private EmailSampleRunner() {}

    static Output convert(Context context, SampleRequest request, EmailFormat format) throws IOException {
        File tempInput = prepareTempEmailFile(context, request, format);
        try {
            HtmlConversionOptions pdfOptions = buildEmailPdfOptions(request);
            EmailOptions.Builder builder = new EmailOptions.Builder()
                    .setIncludeHeaders(request.includeHeaders)
                    .setIncludeAttachmentList(request.includeAttachmentList)
                    .setIncludeBcc(request.includeBcc)
                    .setInlineResources(request.inlineResources)
                    .setPdfOptions(pdfOptions);
            if (format == EmailFormat.EML) {
                builder.setRecoverEml(request.recoverEml);
            }
            EmailOptions options = builder.build();

            if (!request.inspectEmailBeforeRender) {
                CPDFDocument doc = CPDFGeneration.convertEmail(
                        context.getApplicationContext(), tempInput, format, options);
                return new Output(doc, "", false, 0,
                        Collections.emptyList(), Collections.emptyList());
            }

            try (EmailParseResult parsed = CPDFGeneration.parseEmail(tempInput, format, options)) {
                List<AttachmentItem> attItems = extractAttachments(parsed);
                List<String> diagList = extractDiagnostics(parsed);
                String summary = buildSummary(parsed);
                CPDFDocument doc = parsed.toDocument(context.getApplicationContext(), pdfOptions);
                return new Output(doc, summary, true, diagList.size(), attItems, diagList);
            }
        } finally {
            //noinspection ResultOfMethodCallIgnored
            tempInput.delete();
        }
    }

    private static HtmlConversionOptions buildEmailPdfOptions(SampleRequest request) {
        int horizontalMargin = Math.max(0, request.marginCssPx);
        int verticalMargin = request.emailHeaderFooter
                ? Math.max(56, horizontalMargin)
                : horizontalMargin;
        HtmlConversionOptions.Builder pdfBuilder = new HtmlConversionOptions.Builder()
                .setPageSize(request.pageSize)
                .setMarginsCssPx(verticalMargin, horizontalMargin, verticalMargin, horizontalMargin)
                .setMediaType(GenerationOptions.MediaType.PRINT);
        if (request.emailHeaderFooter) {
            pdfBuilder.setHeaderFooterOptions(new HtmlConversionOptions.HeaderFooterOptions.Builder()
                    .setDisplayHeaderFooter(true)
                    .setTitle(TextUtils.isEmpty(request.headerTitle) ? "Email Export" : request.headerTitle)
                    .setDate(GenerationSampleExecutor.todayIsoDate())
                    .build());
        }
        return pdfBuilder.build();
    }

    private static List<AttachmentItem> extractAttachments(EmailParseResult parsed) {
        List<AttachmentItem> items = new ArrayList<>();
        if (parsed.getAttachments() == null) {
            return items;
        }
        for (EmailAttachment att : parsed.getAttachments()) {
            String name = TextUtils.isEmpty(att.getDisplayName()) ? att.getOriginalName() : att.getDisplayName();
            items.add(new AttachmentItem(TextUtils.isEmpty(name) ? "attachment" : name, att.getSize()));
        }
        return items;
    }

    private static List<String> extractDiagnostics(EmailParseResult parsed) {
        List<String> items = new ArrayList<>();
        if (parsed.getDiagnostics() == null) {
            return items;
        }
        for (EmailDiagnostic diag : parsed.getDiagnostics()) {
            items.add("[" + diag.getCode() + "] " + diag.getDetail());
        }
        return items;
    }

    private static String buildSummary(EmailParseResult parsed) {
        int attCount = parsed.getAttachments() == null ? 0 : parsed.getAttachments().size();
        int resCount = parsed.getResources() == null ? 0 : parsed.getResources().size();
        int diagCount = parsed.getDiagnostics() == null ? 0 : parsed.getDiagnostics().size();
        return "Attachments: " + attCount + "\nInline resources: " + resCount + "\nDiagnostics: " + diagCount;
    }

    private static File prepareTempEmailFile(Context context, SampleRequest request, EmailFormat format)
            throws IOException {
        if (request.externalEmailUri != null) {
            return copyUriToCache(context, request.externalEmailUri,
                    format == EmailFormat.EML ? ".eml" : ".msg");
        }
        String assetPath = request.emailAssetPath;
        String suffixName = assetPath.contains("/")
                ? assetPath.substring(assetPath.lastIndexOf('/') + 1)
                : assetPath;
        return copyAssetToCache(context, assetPath, suffixName);
    }

    private static File copyAssetToCache(Context context, String assetPath, String suffixName) throws IOException {
        File out = File.createTempFile("gen-sample-", "-" + suffixName, context.getCacheDir());
        try (InputStream input = context.getAssets().open(assetPath);
             OutputStream output = new FileOutputStream(out)) {
            GenerationSampleExecutor.copyStream(input, output);
        }
        return out;
    }

    private static File copyUriToCache(Context context, Uri uri, String extension) throws IOException {
        File out = File.createTempFile("gen-sample-picked-", extension, context.getCacheDir());
        try (InputStream input = context.getContentResolver().openInputStream(uri);
             OutputStream output = new FileOutputStream(out)) {
            if (input == null) {
                throw new IOException("Unable to read selected file");
            }
            GenerationSampleExecutor.copyStream(input, output);
        }
        return out;
    }
}
