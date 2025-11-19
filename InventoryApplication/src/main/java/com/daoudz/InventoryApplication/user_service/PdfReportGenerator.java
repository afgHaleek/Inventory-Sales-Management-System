package com.daoudz.InventoryApplication.user_service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Service
public class PdfReportGenerator {

    public void generateReport(
            String reportTitle,
            String[] headers,
            List<List<String>> rowData,
            OutputStream outputStream,
            String extraField,
            String extraFooter,
            String logoPath
    ) throws Exception {

        Document document = new Document(PageSize.A4);
        PdfWriter writer = PdfWriter.getInstance(document, outputStream);
        document.open();

//        Add header with background and logo
        PdfPTable header = new PdfPTable(2);
        header.setWidthPercentage(100);
        header.setWidths(new float[]{80, 20});
        header.getDefaultCell().setBorder(Rectangle.NO_BORDER);


//        header left: company name and title
        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setBackgroundColor(new BaseColor(0, 64, 133));
        Paragraph headerText = new Paragraph( reportTitle, new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.WHITE));
        headerText.setSpacingAfter(5);
        headerText.setIndentationLeft(5);
        titleCell.addElement(headerText);
        header.addCell(titleCell);

//        header Right: logo
        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setBackgroundColor(new BaseColor(0, 64, 133));
        Image logo = Image.getInstance(logoPath);
        logo.scaleToFit(80, 80);
        logoCell.addElement(logo);
        logoCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        header.addCell(logoCell);

        document.add(header);

        // add spacing
        document.add(new Paragraph("\n\n"));

        //report metadata
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.BLACK);
        Paragraph title = new Paragraph(reportTitle, titleFont);

        if (extraField != null && !extraField.isEmpty()) {
            title.add(new Paragraph( "\n" + extraField, new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.DARK_GRAY)));
        }
        title.setSpacingAfter(5);
        document.add(title);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String reportDateString = "Generated on: " + LocalDateTime.now().format(formatter);
        Paragraph reportDate = new Paragraph(
                reportDateString, new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.DARK_GRAY));

        reportDate.setSpacingAfter(10);
        document.add(reportDate);



        //table header
        PdfPTable table = new PdfPTable(headers.length);
        table.setWidthPercentage(100);
        table.setWidths(generateWidths(headers.length));

        Font headerFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.WHITE);
        BaseColor headerColor = new BaseColor(0, 64, 133);

        for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(headerColor);
                cell.setPadding(8);
                table.addCell(cell);
        }

        Font rawFont = new Font(Font.FontFamily.HELVETICA, 10);
        BaseColor rowBg1 = BaseColor.WHITE;
        BaseColor rowBg2 = new BaseColor(245, 245, 245);
        boolean toggle = true;

        for (List<String> row : rowData) {
            BaseColor rowBg = toggle ? rowBg1 : rowBg2;
            for (String value : row) {
                PdfPCell cell = new PdfPCell(new Phrase(value, rawFont));
                cell.setBackgroundColor(rowBg);
                cell.setPadding(8);
                table.addCell(cell);
            }

            toggle = !toggle;
        }

        document.add(table);

        //footer

        if (extraFooter != null && !extraFooter.isEmpty()) {
            Paragraph extraFooterText = new Paragraph(extraFooter, titleFont);
            extraFooterText.setSpacingAfter(5);
            document.add(extraFooterText);
        }

        DateTimeFormatter footerFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String commonFooterText = reportTitle + "\nGenerated on: " + LocalDateTime.now().format(footerFormatter) + "\nPowered By DaoudZ";

        Paragraph footer = new Paragraph(commonFooterText,
                new Font(Font.FontFamily.HELVETICA, 10, Font.ITALIC, BaseColor.GRAY));
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(40);
        document.add(footer);

        document.close();
        writer.close();
    }

    private float[] generateWidths(int numColumns) {
        float[] widths = new float[numColumns];
        Arrays.fill(widths, 2.0f);
        return widths;
    }
}
