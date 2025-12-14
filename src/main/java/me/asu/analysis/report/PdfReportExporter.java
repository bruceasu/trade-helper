//package me.asu.analysis.report;
//
//import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
//
//import java.io.File;
//import java.io.FileOutputStream;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//
///**
// * 把 HTML 报告转成 PDF
// */
//public class PdfReportExporter {
//
//    public static void export(String htmlPath, String pdfPath) throws Exception {
//
//        String html = new String(Files.readAllBytes(Paths.get(htmlPath)), "UTF-8");
//
//        try (FileOutputStream os = new FileOutputStream(new File(pdfPath))) {
//            PdfRendererBuilder builder = new PdfRendererBuilder();
//            builder.useFastMode();
//            builder.withHtmlContent(html, new File(".").toURI().toString());
//            builder.toStream(os);
//            builder.run();
//        }
//    }
//}