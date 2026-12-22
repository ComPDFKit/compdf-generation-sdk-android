package com.compdfkit.generation.samples.executor;

import android.content.Context;
import android.text.TextUtils;

import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.generation.CPDFGeneration;
import com.compdfkit.generation.HtmlConversionOptions;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleRequest;

/**
 * Sample runner for HTML-to-PDF and HTML template + JSON rendering APIs.
 */
final class HtmlSampleRunner {

    private HtmlSampleRunner() {}

    static String renderTemplate(SampleRequest request) {
        if (TextUtils.isEmpty(request.templateHtml) || request.templateHtml.trim().isEmpty()) {
            throw new IllegalArgumentException("HTML template cannot be empty");
        }
        if (TextUtils.isEmpty(request.templateJson) || request.templateJson.trim().isEmpty()) {
            throw new IllegalArgumentException("Template JSON data cannot be empty");
        }
        return CPDFGeneration.renderHtmlTemplate(request.templateHtml, request.templateJson);
    }

    static CPDFDocument convertHtml(Context context, SampleRequest request, String html) {
        if (TextUtils.isEmpty(html) || html.trim().isEmpty()) {
            throw new IllegalArgumentException("HTML source cannot be empty");
        }
        int horizontalMargin = Math.max(0, request.marginCssPx);
        // Reserve sufficient top/bottom space when running headers/footers are enabled.
        int verticalMargin = request.enableHeaderFooter
                ? Math.max(56, horizontalMargin)
                : horizontalMargin;
        HtmlConversionOptions.Builder builder = new HtmlConversionOptions.Builder()
                .setPageSize(request.pageSize)
                .setMarginsCssPx(verticalMargin, horizontalMargin, verticalMargin, horizontalMargin)
                .setMediaType(request.mediaType);

        if (request.enableHeaderFooter) {
            String titleText = TextUtils.isEmpty(request.headerTitle)
                    ? "ComPDF Generation SDK"
                    : request.headerTitle.trim();
            HtmlConversionOptions.HeaderFooterOptions hf = new HtmlConversionOptions.HeaderFooterOptions.Builder()
                    .setDisplayHeaderFooter(true)
                    .setTitle(titleText)
                    .setDate(GenerationSampleExecutor.todayIsoDate())
                    .setUrl("https://www.compdf.com")
                    .build();
            builder.setHeaderFooterOptions(hf);
        }
        return CPDFGeneration.convertHtml(context.getApplicationContext(), html, builder.build());
    }
}
