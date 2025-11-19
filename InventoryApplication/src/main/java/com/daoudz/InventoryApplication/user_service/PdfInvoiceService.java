package com.daoudz.InventoryApplication.user_service;

import com.daoudz.InventoryApplication.entity.sale.Sale;
import com.daoudz.InventoryApplication.entity.sale.SaleItem;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;

@Service
public class PdfInvoiceService {

    Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, BaseColor.DARK_GRAY);
    Font labelFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
    Font normalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);
    Font tableHeaderFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE);

    public void generatePdfInvoice(Sale sale, OutputStream outputStream) throws DocumentException, IOException {
        Document document = new Document();
        String invoiceNumber = "INV" + System.currentTimeMillis();
        String fileName = invoiceNumber + ".pdf";
        File folder = new File("invoices/");
        if (!folder.exists()) {
            if (!folder.mkdirs()) System.out.println("Unable to create directory: " + folder);
        }

        PdfWriter.getInstance(document, outputStream);
        document.open();

//        Add title


        Paragraph title = new Paragraph(new Paragraph("SALE INVOICE", titleFont));
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);

//        invoice number and date
        Paragraph info = new Paragraph("Invoice #: INV" + System.currentTimeMillis() + "\nDate: " +
                sale.getSaleDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), normalFont);
        info.setSpacingAfter(15);
        document.add(info);


        // Customer Info
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidths(new float[]{2, 6});
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingAfter(20);
        infoTable.addCell(createLabelCell("Customer:", labelFont));
        infoTable.addCell(createValueCell(sale.getCustomerName(), normalFont));
        infoTable.addCell(createLabelCell("Handled By:", labelFont));
        infoTable.addCell(createValueCell(sale.getUser().getName(), normalFont));
        infoTable.addCell(createLabelCell("Status:", labelFont));
        infoTable.addCell(createValueCell(sale.getStatus().name(), normalFont));
        document.add(infoTable);


        PdfPTable table = getPdfPTable(sale);

        document.add(table);

        // Summary Section
        PdfPTable summary = new PdfPTable(2);
        summary.setWidths(new float[]{6, 2});
        summary.setWidthPercentage(100);

        summary.addCell(emptyCell());
        summary.addCell(createLabelCell("Global Discount: " + sale.getGlobalDiscount() + "%", normalFont));

        summary.addCell(emptyCell());
        PdfPCell totalCell = new PdfPCell(new Phrase("Total: €" + sale.getTotalAmount(), labelFont));
        totalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalCell.setBorder(Rectangle.NO_BORDER);
        totalCell.setPaddingTop(10);
        summary.addCell(totalCell);

        document.add(summary);
        document.close();

    }

    private  PdfPTable getPdfPTable(Sale sale) throws DocumentException {
        // Table: Items
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{4, 1, 2, 2, 2});

        // Header Row
        Stream.of("Product", "Qty", "Unit Price", "Discount (%)", "Final Price")
                .forEach(header -> {
                    PdfPCell headerCell = new PdfPCell(new Phrase(header, tableHeaderFont));
                    headerCell.setBackgroundColor(BaseColor.DARK_GRAY);
                    headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    headerCell.setPadding(8);
                    table.addCell(headerCell);
                });

        // Item Rows
        for (SaleItem item : sale.getSaleItems()) {
            table.addCell(createBodyCell(item.getProduct().getName(), normalFont));
            table.addCell(createBodyCell(String.valueOf(item.getQuantity()), normalFont));
            table.addCell(createBodyCell(item.getPrice().toPlainString(), normalFont));
            table.addCell(createBodyCell(item.getDiscount().toPlainString(), normalFont));
            table.addCell(createBodyCell(item.getFinalPrice().toPlainString(), normalFont));
        }

        table.setSpacingAfter(20);
        return table;
    }


    // Helper methods
    private PdfPCell createLabelCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPaddingBottom(5);
        return cell;
    }

    private PdfPCell createValueCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPaddingBottom(5);
        return cell;
    }

    private PdfPCell createBodyCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }

    private PdfPCell emptyCell() {
        PdfPCell cell = new PdfPCell(new Phrase(""));
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }
}
