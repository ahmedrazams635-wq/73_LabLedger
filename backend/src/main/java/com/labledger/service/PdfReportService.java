package com.labledger.service;

import com.labledger.entity.TestResult;
import com.lowagie.text.*;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PdfReportService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    public byte[] generateResultReport(TestResult result) {
        try {
            Document document = new Document(PageSize.A4, 40, 40, 50, 40);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            Paragraph title = new Paragraph("LabLedger — Laboratory Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            var sample = result.getTestRequest().getSample();
            var patient = sample.getPatient();
            var testType = result.getTestRequest().getTestType();

            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            addRow(infoTable, "Patient Name", patient.getFirstName() + " " + patient.getLastName(), normalFont, headingFont);
            addRow(infoTable, "Patient Code", patient.getPatientCode(), normalFont, headingFont);
            addRow(infoTable, "Sample Code", sample.getSampleCode(), normalFont, headingFont);
            addRow(infoTable, "Sample Type", String.valueOf(sample.getSampleType()), normalFont, headingFont);
            addRow(infoTable, "Test", testType.getName() + " (" + testType.getCode() + ")", normalFont, headingFont);
            document.add(infoTable);
            document.add(new Paragraph(" "));

            PdfPTable resultTable = new PdfPTable(4);
            resultTable.setWidthPercentage(100);
            String[] headers = {"Result", "Unit", "Reference Range", "Flag"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headingFont));
                resultTable.addCell(cell);
            }
            resultTable.addCell(new Phrase(String.valueOf(result.getResultValue()), normalFont));
            resultTable.addCell(new Phrase(String.valueOf(result.getUnit()), normalFont));
            resultTable.addCell(new Phrase(String.valueOf(result.getReferenceRange()), normalFont));
            resultTable.addCell(new Phrase(String.valueOf(result.getFlag()), normalFont));
            document.add(resultTable);
            document.add(new Paragraph(" "));

            if (result.getPerformedBy() != null) {
                document.add(new Paragraph("Performed by: " + result.getPerformedBy().getFullName() +
                        (result.getPerformedAt() != null ? " on " + result.getPerformedAt().format(FMT) : ""), normalFont));
            }
            if (result.getReviewedBy() != null) {
                document.add(new Paragraph("Reviewed/Approved by: " + result.getReviewedBy().getFullName() +
                        (result.getReviewedAt() != null ? " on " + result.getReviewedAt().format(FMT) : ""), normalFont));
            }
            document.add(new Paragraph("Status: " + result.getStatus(), normalFont));

            document.add(new Paragraph(" "));
            Barcode128 barcode = new Barcode128();
            barcode.setCode(sample.getSampleCode());
            Image barcodeImage = barcode.createImageWithBarcode(writer.getDirectContent(), null, null);
            document.add(barcodeImage);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF report", e);
        }
    }

    private void addRow(PdfPTable table, String label, String value, Font valueFont, Font labelFont) {
        table.addCell(new PdfPCell(new Phrase(label, labelFont)));
        table.addCell(new PdfPCell(new Phrase(value, valueFont)));
    }
}
