![ComPDF Solutions](../Images/ComPDF-Comprehensive%20PDF%20Solutions.png)

[English](../README.md) | [繁體中文](README_TW.md) | [简体中文](README_CN.md)

# ComPDF Generation SDK for Android

[ComPDF Generation SDK for Android](https://www.compdf.com/zh-tw/android?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_tw) 是 KDAN 生態系的一部分，讓您可以直接在 Android 裝置上產生 PDF 文件，支援 HTML、帶 JSON 資料的 HTML 範本、郵件檔案（EML / MSG）以及程式化文件版面。

> - 如果您覺得 ComPDF Generation SDK for Android 有幫助，歡迎在 GitHub 上給我們一個 ⭐ **Star**，幫助我們持續成長與改進。
> - 有任何問題或想法？歡迎加入我們的 [Discussions](https://github.com/ComPDFKit/compdf-generation-sdk-android/discussions) 參與討論。

本儲存庫還包含一個可直接執行的 Android 範例專案（`app/`）。

<p align="center">
  <a href="#為什麼選擇-compdf-generation-sdk-for-android">為什麼選擇 ComPDF Generation SDK for Android</a> •
  <a href="#功能特性">功能特性</a> •
  <a href="#環境需求">環境需求</a> •
  <a href="#安裝maven">安裝</a> •
  <a href="#初始化">初始化</a> •
  <a href="#基本用法">基本用法</a> •
  <a href="#執行範例專案">執行範例專案</a> •
  <a href="#免費試用與授權">免費試用與授權</a> •
  <a href="#技術支援">技術支援</a> •
  <a href="#更新日誌">更新日誌</a> •
  <a href="#授權">授權</a>
</p>

## 為什麼選擇 ComPDF Generation SDK for Android

- **商業授權，無 AGPL 合規負擔**：建置閉源 Android 應用程式與企業解決方案，無需承擔 AGPL 原始碼揭露義務。
- **HTML 範本與 JSON 資料產生**：使用結構化 JSON 資料填入 HTML 範本，產生個人化發票、報告等業務文件，無需在應用程式中自行拼接 HTML。
- **一個 SDK 完成產生與處理**：將 PDF 產生與 ComPDFKit 的合併、頁面組織、浮水印、加密、壓縮及文件資訊管理等功能結合，產生後無需再引入其他供應商。
- **適用於不同工作流程的產生方式**：支援從 HTML、帶 JSON 資料的 HTML 範本、郵件檔案（EML / MSG）產生 PDF，也可透過程式化版面 API 建立文件，並彈性設定頁面尺寸、頁邊距、字型、頁首、頁尾及頁碼。
- **支援裝置端產生，提供 30 天免費試用**：在 Android 應用程式中評估真實的 PDF 產生效果後，再選擇合適的商業授權。

## 功能特性

### HTML 與範本產生

- 將 HTML 字串、檔案或資料流轉換為 PDF 文件。
- 使用 JSON 資料動態填入 HTML 範本，並轉譯為 PDF。
- 設定頁面尺寸、頁邊距、基礎 URI 及字型。
- 加入獨立的 HTML 頁首與頁尾，自動填入頁碼、總頁數、標題及日期，並可選擇略過封面頁。
- 使用自訂字型與系統字型。

### 郵件轉 PDF

- 將 EML 與 Outlook MSG 郵件檔案轉換為 PDF。
- 在產生的文件中包含郵件標頭、正文內容及附件清單。
- 為郵件輸出自訂頁面尺寸、頁邊距、頁首與頁尾。

### 版面產生

- 透過程式碼建置包含文字、段落、表格、清單、圖片、連結等元素的 PDF 文件。
- 控制區塊與行內版面、分頁與分節，以及絕對定位。
- 套用可重複使用的樣式、外邊距、內距、框線、圓角、背景及字型。
- 自動分頁並重新排版內容，包括跨頁重複的表頭與表尾。
- 將 HTML 片段與透過程式碼建立的元素一起排版。
- 直接儲存至檔案或資料流，或匯出為 `CPDFDocument` 以便進一步處理。

### 座標繪製

- 在 PDF 頁面的指定座標位置繪製文字、圖片、路徑、漸層及連結。

## 環境需求

- Android Studio（AGP `8.11.1`，JDK 17–21）
- `minSdk`：`23`+ / `compileSdk`：`36` / `targetSdk`：`36`
- Java 8+ 語言特性
- 支援的 ABI：`arm64-v8a`、`armeabi-v7a`、`x86`、`x86_64`

## 安裝（Maven）

1. 在專案根目錄的 `settings.gradle` 中加入 ComPDF Maven 儲存庫：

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

2. 在模組的 `build.gradle` 中加入相依套件：

```groovy
dependencies {
    implementation 'com.compdf:compdfkit-generation:2.0.0'
    implementation 'com.compdf:compdfkit:3.4.0'
    // Optional: required only if you want to preview generated PDFs with CPDFReaderView
    implementation 'com.compdf:compdfkit-ui:3.4.0'
}
```

> 若使用線上 License，請在 `AndroidManifest.xml` 中宣告 `<uses-permission android:name="android.permission.INTERNET" />`。

## 初始化

在呼叫任何產生 API 之前，請先完成一次 SDK 初始化（例如將 License XML 放置於 `app/src/main/assets/license_key_android.xml`）：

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

前往 [ComPDF Portal](https://www.compdf.com/zh-tw/compdf-portal/signin?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_tw) 註冊帳號並產生 30 天試用 License。

## 基本用法

> **注意：** PDF 產生屬於 CPU/IO 密集型操作，請在背景執行緒中呼叫，並在使用完畢後務必呼叫 `document.close()`。

### 1. HTML 轉 PDF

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

### 2. HTML 範本 + JSON 轉 PDF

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

### 3. 郵件檔案（EML / MSG）轉 PDF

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

### 4. 程式化文件版面轉 PDF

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

### 5. 座標定位產生 PDF

PDF 座標系以點（point，`1 pt = 1/72 英吋`）為單位，原點 `(0, 0)` 位於頁面左下角。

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

## 執行範例專案

1. 複製本儲存庫：
   ```bash
   git clone https://github.com/ComPDFKit/compdf-generation-sdk-android.git
   cd compdf-generation-sdk-android
   ```
2. 使用 **Android Studio** 開啟儲存庫根目錄。
3. 將 ComPDF License 檔案放置於 `app/src/main/assets/license_key_android.xml`，然後執行 `:app`。

## 免費試用與授權

ComPDF Generation SDK for Android 提供 **30 天免費試用**，方便您在自身的應用程式中評估其 PDF 產生能力。

開始使用：

1. [註冊帳號](https://www.compdf.com/zh-tw/compdf-portal/signin?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_tw)，取得免費 License 並完成設定。
   ![ComPDF 取得試用 License](../Images/ComPDF-Get-Trial-License.png)
2. 適合個人試用、功能驗證及工作流程測試。
3. 如需更多 API 呼叫額度、企業部署或商業合作，請聯絡[銷售團隊](https://www.compdf.com/zh-tw/contact-sales?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_tw)。

這降低了使用門檻，讓您更容易在決定是否深入業務使用之前，測試真實的 PDF 產生效果。

## 技術支援

ComPDF 擁有專業的研發團隊，提供完善的技術文件與開發指南，並在您回報問題時快速回應。

- 詳細資訊請造訪 [開發文件](https://www.compdf.com/guides/pdf-sdk/android/overview?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_tw) 頁面。
- 如需技術協助，請聯絡[技術支援](https://www.compdf.com/zh-tw/support?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_tw)。
- 如需客製化部署或取得準確報價，請聯絡我們的[銷售團隊](https://www.compdf.com/zh-tw/contact-sales?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_tw)。

## 更新日誌

透過[更新日誌](../release_notes.txt)掌握最新改進。

## 授權

- 商業 SDK 授權：[`LICENSE`](../LICENSE)
- 第三方聲明：[`legal.txt`](../legal.txt)
