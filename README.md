![ComPDF Solutions](Images/ComPDF-Comprehensive%20PDF%20Solutions.png)

[English](README.md) | [繁體中文](docs/README_TW.md) | [简体中文](docs/README_CN.md)

# ComPDF Generation SDK for Android

Part of the KDAN ecosystem, [ComPDF Generation SDK for Android](https://www.compdf.com/android?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_en) lets you generate PDF documents directly on Android devices from HTML, HTML templates with JSON data, email files (EML / MSG), and programmatic document layouts.

> - If you find ComPDF Generation SDK for Android useful, please consider giving us a ⭐ **Star** on GitHub. It helps us grow and improve.
> - Got questions or ideas? Join the conversation in our [Discussions](https://github.com/ComPDFKit/compdf-generation-sdk-android/discussions).

This repository also includes a runnable Android sample project (`app/`).

<p align="center">
  <a href="#why-choose-compdf-generation-sdk-for-android">Why Choose ComPDF Generation SDK for Android</a> •
  <a href="#capabilities">Capabilities</a> •
  <a href="#requirements">Requirements</a> •
  <a href="#installation-maven">Installation</a> •
  <a href="#initialization">Initialization</a> •
  <a href="#basic-usage">Basic Usage</a> •
  <a href="#run-the-sample-app">Run the Sample App</a> •
  <a href="#free-trial-and-license">Free Trial and License</a> •
  <a href="#support">Support</a> •
  <a href="#changelog">Changelog</a> •
  <a href="#license-and-third-party">License</a>
</p>

## Why Choose ComPDF Generation SDK for Android

- **Commercially licensed, without AGPL obligations**: Build closed-source Android apps and enterprise solutions without AGPL source-disclosure requirements.
- **HTML template and JSON data generation**: Fill HTML templates with structured JSON data to produce personalized invoices, reports, and other business documents without assembling HTML in your application.
- **One SDK for generation and processing**: Combine PDF generation with ComPDFKit capabilities such as merging, page organization, watermarks, encryption, compression, and document information management, without introducing a separate vendor after generation.
- **Generation options for different workflows**: Create PDFs from HTML, HTML templates with JSON, email files (EML / MSG), or a programmatic layout API, with flexible control over page size, margins, fonts, headers, footers, and page numbers.
- **On-device generation and a 30-day free trial**: Evaluate real PDF generation inside your own Android application before choosing a commercial license.

## Capabilities

### HTML and Template-Based Generation

- Convert HTML strings, files, or streams into PDF documents.
- Dynamically fill HTML templates with JSON data and render them into PDFs.
- Configure page size, page margins, base URI, and fonts.
- Add independent HTML headers and footers with automatic page numbers, total pages, titles, and dates, including the option to skip the cover page.
- Use custom fonts and system fonts.

### Email to PDF

- Convert EML and Outlook MSG email files to PDF.
- Include email headers, body content, and attachment lists in the generated document.
- Customize page size, page margins, headers, and footers for email output.

### Layout-Based Generation

- Construct PDF documents programmatically with text, paragraphs, tables, lists, images, links, and other elements.
- Control block and inline layout, page and section breaks, and absolute positioning.
- Apply reusable styles, margins, padding, borders, rounded corners, backgrounds, and fonts.
- Automatically paginate and reflow content, including repeating table headers and footers across pages.
- Lay out HTML fragments together with programmatically created elements.
- Save output directly to a file or stream, or export it as a `CPDFDocument` for further processing.

### Coordinate-Based Generation

- Draw text, images, paths, gradients, and links at specified coordinates on PDF pages.

## Requirements

- Android Studio (AGP `8.11.1`, JDK 17–21)
- `minSdk`: `23`+ / `compileSdk`: `36` / `targetSdk`: `36`
- Java 8+ language features
- Supported ABIs: `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`

## Installation (Maven)

1. Add the ComPDF Maven repository in your root `settings.gradle`:

```groovy
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url 'https://maven.compdf.com/repository/maven-releases/' }
    }
}
```

2. Add the dependencies in your module's `build.gradle`:

```groovy
dependencies {
    implementation 'com.compdf:compdfkit-generation:2.0.0'
    implementation 'com.compdf:compdfkit:3.4.0'
    // Optional: required only if you want to preview generated PDFs with CPDFReaderView
    implementation 'com.compdf:compdfkit-ui:3.4.0'
}
```

> If you use an online license, declare `<uses-permission android:name="android.permission.INTERNET" />` in `AndroidManifest.xml`.

## Initialization

Initialize the SDK once before calling any generation API (e.g. placing your license XML in `app/src/main/assets/license_key_android.xml`):

```java
import com.compdfkit.core.document.CPDFSdk;

if (!CPDFSdk.isInitialized()) {
    CPDFSdk.initWithPath(
            context.getApplicationContext(),
            "assets://license_key_android.xml",
            (verifyCode, verifyMsg) -> {
                if (verifyCode == CPDFSdk.VERIFY_SUCCESS) {
                    // SDK is ready to use
                } else {
                    Log.e("ComPDF", "Init failed: " + verifyCode + ", " + verifyMsg);
                }
            }
    );
}
```

Sign up and generate a 30-day trial license at [ComPDF Portal](https://www.compdf.com/compdf-portal/signin?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_en).

## Basic Usage

> **Note:** PDF generation is CPU/IO intensive—run these calls on a background thread and always call `document.close()` when finished.

### 1. HTML to PDF

```java
import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.generation.CPDFGeneration;
import com.compdfkit.generation.GenerationOptions;
import com.compdfkit.generation.HtmlConversionOptions;

String html = "<html><body><h1>Hello ComPDF</h1><p>Generated from HTML.</p></body></html>";

HtmlConversionOptions options = new HtmlConversionOptions.Builder()
        .setPageSize(GenerationOptions.PageSize.A4)
        .setMarginsCssPx(32, 32, 32, 32)
        .setMediaType(GenerationOptions.MediaType.PRINT)
        .build();

CPDFDocument document = CPDFGeneration.convertHtml(context.getApplicationContext(), html, options);
try {
    // Save in-memory generated PDF to a local file (non-incremental full save)
    document.saveAs(outputFile.getAbsolutePath(), false, true);
} finally {
    document.close();
}
```

### 2. HTML Template + JSON to PDF

```java
String templateHtml = "<html><body><h1>Invoice #{{ invoice_no }}</h1><p>Customer: {{ customer }}</p></body></html>";
String jsonData = "{\"invoice_no\": \"INV-2026-001\", \"customer\": \"ComPDF Inc.\"}";

String renderedHtml = CPDFGeneration.renderHtmlTemplate(templateHtml, jsonData);
CPDFDocument document = CPDFGeneration.convertHtml(
        context.getApplicationContext(),
        renderedHtml,
        new HtmlConversionOptions.Builder().setPageSize(GenerationOptions.PageSize.A4).build()
);
try {
    document.saveAs(outputFile.getAbsolutePath(), false, true);
} finally {
    document.close();
}
```

### 3. Email (EML / MSG) to PDF

```java
import com.compdfkit.generation.EmailFormat;
import com.compdfkit.generation.EmailOptions;

HtmlConversionOptions pdfOptions = new HtmlConversionOptions.Builder()
        .setPageSize(GenerationOptions.PageSize.A4)
        .setMarginsCssPx(24, 24, 24, 24)
        .build();

EmailOptions emailOptions = new EmailOptions.Builder()
        .setIncludeHeaders(true)
        .setIncludeAttachmentList(true)
        .setPdfOptions(pdfOptions)
        .build();

// Use EmailFormat.EML for .eml files or EmailFormat.MSG for .msg files
CPDFDocument document = CPDFGeneration.convertEmail(
        context.getApplicationContext(),
        emailFile,
        EmailFormat.EML,
        emailOptions
);
try {
    document.saveAs(outputFile.getAbsolutePath(), false, true);
} finally {
    document.close();
}
```

### 4. Programmatic Layout to PDF

```java
import com.compdfkit.generation.layout.LayoutBorder;
import com.compdfkit.generation.layout.LayoutColor;
import com.compdfkit.generation.layout.LayoutPageSize;
import com.compdfkit.generation.layout.LayoutUnitValue;
import com.compdfkit.generation.layout.PdfCell;
import com.compdfkit.generation.layout.PdfDiv;
import com.compdfkit.generation.layout.PdfLayoutDocument;
import com.compdfkit.generation.layout.PdfParagraph;
import com.compdfkit.generation.layout.PdfTable;

try (PdfLayoutDocument layout = CPDFGeneration.createPdfLayoutDocument(LayoutPageSize.A4)) {
    layout.setMargins(36f, 36f, 36f, 36f)
            .setFontSize(11f)
            .setFontColor(LayoutColor.rgb(30, 41, 59));

    layout.add(new PdfParagraph("Quarterly Report")
            .setFontSize(18f)
            .setFontColor(LayoutColor.rgb(26, 86, 219))
            .simulateBold()
            .setMarginBottom(12f));

    layout.add(new PdfDiv()
            .setBackgroundColor(LayoutColor.rgb(248, 250, 252))
            .setBorder(LayoutBorder.solid(LayoutColor.rgb(203, 213, 225), 0.8f, 1f))
            .setBorderRadius(6f)
            .setPaddings(10f, 12f, 10f, 12f)
            .setMarginBottom(12f)
            .add(new PdfParagraph("Built programmatically with ComPDF PdfLayoutDocument.")));

    PdfTable table = new PdfTable(LayoutUnitValue.percentArray(40f, 60f))
            .useAllAvailableWidth()
            .addHeaderCell(new PdfCell().add(new PdfParagraph("Item").simulateBold()))
            .addHeaderCell(new PdfCell().add(new PdfParagraph("Status").simulateBold()))
            .addCell(new PdfCell().add(new PdfParagraph("HTML / Email / Layout")))
            .addCell(new PdfCell().add(new PdfParagraph("Ready")));
    layout.add(table);

    CPDFDocument document = layout.toDocument(context.getApplicationContext());
    try {
        document.saveAs(outputFile.getAbsolutePath(), false, true);
    } finally {
        document.close();
    }
}
```

### 5. Coordinate-Based Positioning

PDF coordinates use points (`1 pt = 1/72 inch`) with the origin `(0, 0)` at the bottom-left corner of the page.

```java
import com.compdfkit.core.document.CPDFDocument;
import com.compdfkit.generation.CPDFGeneration;
import com.compdfkit.generation.layout.LayoutBorder;
import com.compdfkit.generation.layout.LayoutColor;
import com.compdfkit.generation.layout.LayoutPageSize;
import com.compdfkit.generation.layout.LayoutTextAlignment;
import com.compdfkit.generation.layout.LayoutVerticalAlignment;
import com.compdfkit.generation.layout.PdfDiv;
import com.compdfkit.generation.layout.PdfLayoutDocument;
import com.compdfkit.generation.layout.PdfParagraph;

try (PdfLayoutDocument layout = CPDFGeneration.createPdfLayoutDocument(LayoutPageSize.A4)) {
    // Place a block at fixed coordinates (page 1, left = 72pt, bottom = 700pt, width = 220pt)
    layout.add(new PdfDiv()
            .setFixedPosition(1, 72f, 700f, 220f)
            .setBorder(LayoutBorder.solid(LayoutColor.rgb(203, 213, 225), 0.8f, 1f))
            .setPaddings(8f, 10f, 8f, 10f)
            .add(new PdfParagraph("Invoice #INV-2026-001").simulateBold())
            .add(new PdfParagraph("Date: 2026-12-22")));

    // Draw aligned text at exact coordinates (e.g. centered diagonal watermark)
    PdfParagraph watermark = new PdfParagraph("CONFIDENTIAL")
            .setFontSize(36f)
            .setFontColor(LayoutColor.rgb(203, 213, 225))
            .simulateBold();
    layout.showTextAligned(
            watermark,
            297.5f,
            421f,
            1,
            LayoutTextAlignment.CENTER,
            LayoutVerticalAlignment.MIDDLE,
            (float) Math.toRadians(35)
    );

    CPDFDocument document = layout.toDocument(context.getApplicationContext());
    try {
        document.saveAs(outputFile.getAbsolutePath(), false, true);
    } finally {
        document.close();
    }
}
```

## Run the Sample App

1. Clone this repository:
   
   ```bash
   git clone https://github.com/ComPDFKit/compdf-generation-sdk-android.git
   cd compdf-generation-sdk-android
   ```

2. Open the root folder in **Android Studio**.

3. Place your ComPDF license at `app/src/main/assets/license_key_android.xml`, then run `:app`.

## Free Trial and License

ComPDF Generation SDK for Android offers a **30-day free trial** so you can evaluate its PDF generation capabilities in your own application.

To get started:

1. [Sign up](https://www.compdf.com/compdf-portal/signin?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_en) to get your free License and configure it.
   ![ComPDF Get Trial License](Images/ComPDF-Get-Trial-License.png)
2. Suitable for individual trials, feature validation, and workflow testing.
3. If you need higher API assets, enterprise deployment, or commercial cooperation, please [contact the sales](https://www.compdf.com/contact-sales?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_en).

This lowers the barrier to adoption and makes it easier to test real PDF generation before deciding whether to move into deeper business use.

## Support

ComPDF has a professional R&D team that provides comprehensive technical documentation and guides to help developers. You can also get a quick response from our support team when reporting issues.

- For detailed information, please visit our [Guides](https://www.compdf.com/guides/pdf-sdk/android/overview?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_en) page.
- For technical assistance, please reach out to [Technical Support](https://www.compdf.com/support?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_en).
- For custom deployments or an accurate quote, please contact our [Sales Team](https://www.compdf.com/contact-sales?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_en).

## Changelog

Stay updated with the latest improvements through our [release notes](./release_notes.txt).

## License and Third-Party

- Commercial SDK License: [`LICENSE`](./LICENSE)
- Third-Party Notices: [`legal.txt`](./legal.txt)
