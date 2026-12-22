# ComPDF Generation SDK for Android

[ComPDF Generation SDK for Android](https://www.compdf.com/android) lets you generate PDF documents directly on Android devices from HTML, HTML templates with JSON data, email files (EML / MSG), and programmatic document layouts.

This repository also includes a runnable Android sample project (`app/`).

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

Apply for a **30-day free trial** at [ComPDF Pricing / Free Trial](https://www.compdf.com/pricing).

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

## Run the Sample App

1. Clone this repository:
   ```bash
   git clone https://github.com/ComPDFKit/compdf-generation-sdk-android.git
   cd compdf-generation-sdk-android
   ```
2. Open the root folder in **Android Studio**.
3. Replace `app/src/main/assets/license_key_android.xml` with your ComPDF license file if needed, then run `:app`.

## License & Support

- Commercial SDK License: [`LICENSE`](./LICENSE)
- Third-Party Notices: [`legal.txt`](./legal.txt)
- Changelog: [`release_notes.txt`](./release_notes.txt)
- Documentation & Support: [ComPDF Guides](https://www.compdf.com/guides/pdf-sdk/android/overview) | [Technical Support](https://www.compdf.com/support) | `support@compdf.com`
