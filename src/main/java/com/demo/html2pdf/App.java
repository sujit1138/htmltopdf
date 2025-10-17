package com.demo.html2pdf;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.xhtmlrenderer.pdf.ITextRenderer;

public class App {
	public static void main(String[] args) {
		// Use current directory for input/output
		String currentDir = System.getProperty("user.dir");
		System.out.println("Current working directory: " + currentDir);

		String inputHtmlPath = currentDir + File.separator + "input.html";
		String outputPdfPath = currentDir + File.separator + "output.pdf";

		// Print paths for debugging
		System.out.println("Input HTML path: " + inputHtmlPath);
		System.out.println("Output PDF path: " + outputPdfPath);

		// Verify input file exists
		File inputFile = new File(inputHtmlPath);
		if (!inputFile.exists()) {
			System.err.println("Error: Input file not found: " + inputHtmlPath);
			return;
		}

		try {
			convertHtmlToPdf(inputHtmlPath, outputPdfPath);
			System.out.println("PDF created successfully: " + outputPdfPath);
		} catch (IOException e) {
			System.err.println("Error converting HTML to PDF: " + e.getMessage());
			e.printStackTrace();
		}
	}

	public static void convertHtmlToPdf(String inputHtmlPath, String outputPdfPath) throws IOException {
		File inputHtml = new File(inputHtmlPath);
		File outputPdf = new File(outputPdfPath);

		try {
			// Parse HTML with proper encoding and settings
			Document document = Jsoup.parse(inputHtml, "UTF-8");
			document.outputSettings()
					.syntax(Document.OutputSettings.Syntax.xml)
					.prettyPrint(false);

			// Convert HTML entities
			String xHtml = document.html()
					.replace("&nbsp;", "&#160;")
					.replace("&", "&amp;");

			// Generate PDF
			try (FileOutputStream os = new FileOutputStream(outputPdf)) {
				ITextRenderer renderer = new ITextRenderer();

				// Use the absolute path for base URL
				String baseUrl = inputHtml.getAbsoluteFile().getParentFile().toURI().toURL().toString();

				renderer.setDocumentFromString(xHtml, baseUrl);
				renderer.layout();
				renderer.createPDF(os, true);
			}
		} catch (Exception e) {
			throw new IOException("Failed to convert HTML to PDF: " + e.getMessage(), e);
		}
	}
}