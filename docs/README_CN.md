![ComPDF Solutions](../Images/ComPDF-Comprehensive%20PDF%20Solutions.png)

[English](../README.md) | [繁體中文](README_TW.md) | [简体中文](README_CN.md)

# ComPDF Generation SDK for Android

作为 KDAN 生态的一部分，[ComPDF Generation SDK for Android](https://www.compdf.com/zh-cn/android?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_cn) 让你可以直接在 Android 设备上生成 PDF 文档，支持 HTML、带 JSON 数据的 HTML 模板、邮件文件（EML / MSG）以及程序化文档布局。

> - 如果你觉得 ComPDF Generation SDK for Android 有帮助，欢迎在 GitHub 上给我们一个 ⭐ **Star**——这能帮助我们成长和改进！
> - 有问题或想法？欢迎加入我们的 [Discussions](https://github.com/ComPDFKit/compdf-generation-sdk-android/discussions) 参与讨论。

本仓库还包含一个可直接运行的 Android 示例项目（`app/`）。

<p align="center">
  <a href="#为什么选择-compdf-generation-sdk-for-android">为什么选择 ComPDF Generation SDK for Android</a> •
  <a href="#功能特性">功能特性</a> •
  <a href="#环境要求">环境要求</a> •
  <a href="#安装maven">安装</a> •
  <a href="#初始化">初始化</a> •
  <a href="#基本用法">基本用法</a> •
  <a href="#运行示例项目">运行示例项目</a> •
  <a href="#免费试用与授权">免费试用与授权</a> •
  <a href="#支持">支持</a> •
  <a href="#更新日志">更新日志</a> •
  <a href="#授权">授权</a>
</p>

## 为什么选择 ComPDF Generation SDK for Android

- **商业授权，无 AGPL 合规负担**：构建闭源 Android 应用和企业解决方案，无需承担 AGPL 源码披露义务。
- **HTML 模板与 JSON 数据生成**：使用结构化 JSON 数据填充 HTML 模板，生成个性化发票、报告等业务文档，无需在应用中自行拼接 HTML。
- **一个 SDK 完成生成与处理**：将 PDF 生成与 ComPDFKit 的合并、页面组织、水印、加密、压缩和文档信息管理等功能结合，生成后无需再引入其他供应商。
- **适用于不同工作流的生成方式**：支持从 HTML、带 JSON 数据的 HTML 模板、邮件文件（EML / MSG）生成 PDF，也可通过程序化布局 API 创建文档，并灵活设置页面尺寸、页边距、字体、页眉、页脚和页码。
- **支持设备端生成，提供 30 天免费试用**：在 Android 应用中评估真实的 PDF 生成效果后，再选择合适的商业授权。

## 功能特性

### HTML 与模板生成

- 将 HTML 字符串、文件或流转换为 PDF 文档。
- 使用 JSON 数据动态填充 HTML 模板，并渲染为 PDF。
- 配置页面尺寸、页边距、基础 URI 和字体。
- 添加独立的 HTML 页眉和页脚，自动填充页码、总页数、标题和日期，并可选择跳过封面页。
- 使用自定义字体和系统字体。

### 邮件转 PDF

- 将 EML 和 Outlook MSG 邮件文件转换为 PDF。
- 在生成的文档中包含邮件页眉、正文内容和附件列表。
- 为邮件输出自定义页面尺寸、页边距、页眉和页脚。

### 布局生成

- 通过代码构建包含文本、段落、表格、列表、图片、链接等元素的 PDF 文档。
- 控制块级和行内布局、分页与分节，以及绝对定位。
- 应用可复用样式、外边距、内边距、边框、圆角、背景和字体。
- 自动分页并重新排版内容，包括跨页重复的表头和表脚。
- 将 HTML 片段与通过代码创建的元素一起排版。
- 直接保存到文件或流，或导出为 `CPDFDocument` 以便进一步处理。

### 坐标绘制

- 在 PDF 页面的指定坐标位置绘制文本、图片、路径、渐变和链接。

## 环境要求

- Android Studio（AGP `8.11.1`，JDK 17–21）
- `minSdk`：`23`+ / `compileSdk`：`36` / `targetSdk`：`36`
- Java 8+ 语言特性
- 支持的 ABI：`arm64-v8a`、`armeabi-v7a`、`x86`、`x86_64`

## 安装（Maven）

1. 在项目根目录的 `settings.gradle` 中添加 ComPDF Maven 仓库：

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

2. 在模块级 `build.gradle` 中添加依赖：

```groovy
dependencies {
    implementation 'com.compdf:compdfkit-generation:2.0.0'
    implementation 'com.compdf:compdfkit:3.4.0'
    // Optional: required only if you want to preview generated PDFs with CPDFReaderView
    implementation 'com.compdf:compdfkit-ui:3.4.0'
}
```

> 如果使用在线 License，请在 `AndroidManifest.xml` 中声明 `<uses-permission android:name="android.permission.INTERNET" />`。

## 初始化

在调用任何生成接口前，先完成一次 SDK 初始化（例如将 License XML 文件放置在 `app/src/main/assets/license_key_android.xml`）：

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

前往 [ComPDF Portal](https://www.compdf.com/zh-cn/compdf-portal/signin?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_cn) 注册账号并生成 30 天试用 License。

## 基本用法

> **注意：** PDF 生成属于 CPU/IO 密集型操作，请在后台线程中调用，并在使用完成后务必调用 `document.close()`。

### 1. HTML 转 PDF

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

### 2. HTML 模板 + JSON 转 PDF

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

### 3. 邮件文件（EML / MSG）转 PDF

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

### 4. 程序化文档布局转 PDF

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

### 5. 坐标定位生成 PDF

PDF 坐标系以点（point，`1 pt = 1/72 英寸`）为单位，原点 `(0, 0)` 位于页面左下角。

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

## 运行示例项目

1. 克隆本仓库：
   ```bash
   git clone https://github.com/ComPDFKit/compdf-generation-sdk-android.git
   cd compdf-generation-sdk-android
   ```
2. 使用 **Android Studio** 打开仓库根目录。
3. 将 ComPDF License 文件放置到 `app/src/main/assets/license_key_android.xml`，然后运行 `:app`。

## 免费试用与授权

ComPDF Generation SDK for Android 提供 **30 天免费试用**，方便你在自己的应用中评估其 PDF 生成能力。

开始使用：

1. [注册账号](https://www.compdf.com/zh-cn/compdf-portal/signin?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_cn)，获取免费 License 并完成配置。
   ![ComPDF 获取试用 License](../Images/ComPDF-Get-Trial-License.png)
2. 适合个人试用、功能验证和工作流测试。
3. 如需更多 API 调用额度、企业部署或商业合作，请联系[销售团队](https://www.compdf.com/zh-cn/contact-sales?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_cn)。

这降低了使用门槛，让你更容易在决定是否深入业务使用之前，测试真实的 PDF 生成效果。

## 支持

ComPDF 拥有专业的研发团队，提供完善的技术文档和开发指南，并在你反馈问题时快速响应。

- 详细文档请访问 [开发文档](https://www.compdf.com/zh-cn/guides/pdf-sdk/android/overview?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_cn) 页面。
- 如需技术支持，请联系[技术支持](https://www.compdf.com/zh-cn/support?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_cn)。
- 如需定制部署或获取准确报价，请联系我们的[销售团队](https://www.compdf.com/zh-cn/contact-sales?utm_source=github_generation-sdk-android&utm_medium=referral&utm_campaign=github_generation-sdk-android&ref_platform_id=github_compdf_cn)。

## 更新日志

通过[更新日志](../release_notes.txt)了解最新改进。

## 授权

- 商业 SDK 授权：[`LICENSE`](../LICENSE)
- 第三方声明：[`legal.txt`](../legal.txt)
