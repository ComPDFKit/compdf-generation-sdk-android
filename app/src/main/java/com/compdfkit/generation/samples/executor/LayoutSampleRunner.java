package com.compdfkit.generation.samples.executor;

import android.content.Context;
import android.text.TextUtils;

import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.generation.CPDFGeneration;
import com.compdfkit.generation.layout.LayoutBorder;
import com.compdfkit.generation.layout.LayoutColor;
import com.compdfkit.generation.layout.LayoutLineDrawer;
import com.compdfkit.generation.layout.LayoutListNumberingType;
import com.compdfkit.generation.layout.LayoutPageSize;
import com.compdfkit.generation.layout.LayoutStyle;
import com.compdfkit.generation.layout.LayoutTextAlignment;
import com.compdfkit.generation.layout.LayoutUnitValue;
import com.compdfkit.generation.layout.LayoutVerticalAlignment;
import com.compdfkit.generation.layout.PdfAreaBreak;
import com.compdfkit.generation.layout.PdfCell;
import com.compdfkit.generation.layout.PdfDiv;
import com.compdfkit.generation.layout.PdfImportedElement;
import com.compdfkit.generation.layout.PdfLayoutDocument;
import com.compdfkit.generation.layout.PdfLineSeparator;
import com.compdfkit.generation.layout.PdfList;
import com.compdfkit.generation.layout.PdfParagraph;
import com.compdfkit.generation.layout.PdfTable;
import com.compdfkit.generation.layout.PdfText;
import com.compdfkit.generation.samples.executor.GenerationSampleExecutor.SampleRequest;

/**
 * Sample runner demonstrating programmatic PDF layout with PdfLayoutDocument
 * and mixed HTML fragment embedding via CPDFGeneration.importHtmlAsElement().
 */
final class LayoutSampleRunner {

    private LayoutSampleRunner() {}

    static CPDFDocument build(Context context, SampleRequest request) {
        String title = TextUtils.isEmpty(request.layoutPage1Title)
                ? "Page 1: Programmatic Layout Model"
                : request.layoutPage1Title;
        String body = TextUtils.isEmpty(request.layoutPage1Body)
                ? "Generated programmatically with ComPDF PdfLayoutDocument."
                : request.layoutPage1Body;

        try (PdfLayoutDocument model = CPDFGeneration.createPdfLayoutDocument(LayoutPageSize.A4)) {
            LayoutColor brandBlue = LayoutColor.rgb(26, 86, 219);
            LayoutColor slateDark = LayoutColor.rgb(30, 41, 59);
            LayoutColor slateMuted = LayoutColor.rgb(100, 116, 139);
            LayoutColor cardBg = LayoutColor.rgb(248, 250, 252);
            LayoutColor headerBg = LayoutColor.rgb(239, 246, 255);
            LayoutColor borderGray = LayoutColor.rgb(203, 213, 225);

            LayoutStyle sectionTitleStyle = new LayoutStyle()
                    .setFontSize(13f)
                    .setFontColor(brandBlue)
                    .simulateBold()
                    .setMarginTop(12f)
                    .setMarginBottom(6f);

            LayoutStyle tableHeaderStyle = new LayoutStyle()
                    .setFontSize(10.5f)
                    .setFontColor(slateDark)
                    .simulateBold()
                    .setBackgroundColor(headerBg)
                    .setPaddings(6f, 8f, 6f, 8f)
                    .setBorder(LayoutBorder.solid(borderGray, 0.8f, 1f));

            LayoutStyle tableCellStyle = new LayoutStyle()
                    .setFontSize(10f)
                    .setFontColor(slateDark)
                    .setPaddings(6f, 8f, 6f, 8f)
                    .setBorder(LayoutBorder.solid(borderGray, 0.6f, 1f));

            model.setMargins(36f, 36f, 44f, 36f)
                    .setFontSize(10.5f)
                    .setFontColor(slateDark);

            PdfDiv headerCard = new PdfDiv()
                    .setBackgroundColor(cardBg)
                    .setBorder(LayoutBorder.solid(borderGray, 0.8f, 1f))
                    .setBorderLeft(LayoutBorder.solid(brandBlue, 3.5f, 1f))
                    .setBorderTopLeftRadius(4f)
                    .setBorderTopRightRadius(10f)
                    .setBorderBottomRightRadius(10f)
                    .setBorderBottomLeftRadius(4f)
                    .setPaddings(12f, 14f, 12f, 14f)
                    .setMarginBottom(12f)
                    .add(new PdfParagraph(title)
                            .setFontSize(15f)
                            .setFontColor(brandBlue)
                            .simulateBold()
                            .setMarginBottom(4f))
                    .add(new PdfParagraph("Sample Document    |    Generated: "
                            + GenerationSampleExecutor.todayIsoDate())
                            .setFontSize(9.5f)
                            .setFontColor(slateMuted));

            model.add(headerCard)
                    .add(new PdfParagraph(body).setMarginBottom(10f))
                    .add(new PdfLineSeparator(LayoutLineDrawer.solid(0.8f, borderGray))
                            .setMarginBottom(6f));

            model.add(new PdfParagraph("1. Capability Matrix").addStyle(sectionTitleStyle));
            PdfTable specTable = new PdfTable(LayoutUnitValue.percentArray(24f, 32f, 44f))
                    .useAllAvailableWidth()
                    .setMarginBottom(10f)
                    .addHeaderCell(new PdfCell().addStyle(tableHeaderStyle).add(new PdfParagraph("Capability")))
                    .addHeaderCell(new PdfCell().addStyle(tableHeaderStyle).add(new PdfParagraph("Primary API")))
                    .addHeaderCell(new PdfCell().addStyle(tableHeaderStyle).add(new PdfParagraph("Description")))
                    .addCell(new PdfCell().addStyle(tableCellStyle).add(new PdfParagraph("Fluent Styling").simulateBold()))
                    .addCell(new PdfCell().addStyle(tableCellStyle).add(new PdfParagraph("LayoutStyle / CRTP")))
                    .addCell(new PdfCell().addStyle(tableCellStyle).add(new PdfParagraph(
                            "Reusable style objects with fluent chaining and automatic native resource cleanup.")))
                    .addCell(new PdfCell().addStyle(tableCellStyle).add(new PdfParagraph("Box Model & Radii").simulateBold()))
                    .addCell(new PdfCell().addStyle(tableCellStyle).add(new PdfParagraph("PdfDiv / setBorder*Radius")))
                    .addCell(new PdfCell().addStyle(tableCellStyle).add(new PdfParagraph(
                            "Per-side borders, independent corner radii, and background fills.")))
                    .addCell(new PdfCell().addStyle(tableCellStyle).add(new PdfParagraph("In-Memory Output").simulateBold()))
                    .addCell(new PdfCell().addStyle(tableCellStyle).add(new PdfParagraph("toDocument(Context)")))
                    .addCell(new PdfCell().addStyle(tableCellStyle).add(new PdfParagraph(
                            "Returns a live CPDFDocument ready for CPDFReaderView preview and export.")));
            model.add(specTable);

            model.add(new PdfParagraph("2. Sample Highlights").addStyle(sectionTitleStyle));
            PdfList checklist = new PdfList(LayoutListNumberingType.DECIMAL)
                    .setMarginBottom(10f)
                    .add("Page 1 (A4) combines rounded containers, percentage-width tables, and styled typography.")
                    .add("Generated in-memory CPDFDocument instances bind directly to CPDFReaderView and export via saveAs().");
            model.add(checklist);

            if (request.layoutIncludeSecondPage) {
                model.add(new PdfAreaBreak(LayoutPageSize.LETTER));
                String body2 = TextUtils.isEmpty(request.layoutPage2Body)
                        ? "Page 2 demonstrates mixed paper sizes (US Letter 612 x 792 pt)."
                        : request.layoutPage2Body;

                model.add(new PdfParagraph("Appendix: Mixed Paper Sizes (US Letter 612 x 792 pt)")
                                .addStyle(sectionTitleStyle))
                        .add(new PdfParagraph(body2).setMarginBottom(12f));

                if (request.layoutIncludeHtmlSnippet && !TextUtils.isEmpty(request.layoutHtmlSnippet)) {
                    PdfImportedElement htmlBlock = CPDFGeneration.importHtmlAsElement(request.layoutHtmlSnippet);
                    model.add(htmlBlock);
                }

                model.add(new PdfDiv()
                        .setBackgroundColor(cardBg)
                        .setBorder(LayoutBorder.dashed(brandBlue, 1f, 0.85f))
                        .setBorderRadius(8f)
                        .setPaddings(12f, 14f, 12f, 14f)
                        .setMarginTop(12f)
                        .add(new PdfParagraph()
                                .add(new PdfText("Prepared by: ").simulateBold())
                                .add(new PdfText("____________________    "))
                                .add(new PdfText("Date: ").simulateBold())
                                .add(new PdfText(GenerationSampleExecutor.todayIsoDate()))));
            }

            model.showTextAligned("Generated by ComPDF PdfLayoutDocument", 300f, 22f,
                    LayoutTextAlignment.CENTER, LayoutVerticalAlignment.BOTTOM, 0f);

            return model.toDocument(context.getApplicationContext());
        }
    }
}
