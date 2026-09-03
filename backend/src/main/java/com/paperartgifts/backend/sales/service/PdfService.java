package com.paperartgifts.backend.sales.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.UnitValue;
import com.paperartgifts.backend.sales.model.DetalleVenta;
import com.paperartgifts.backend.sales.model.Venta;
import com.paperartgifts.backend.sales.repository.VentaRepository;
import com.paperartgifts.backend.shared.logging.AppLogger;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PdfService {

    private static final Logger log = LoggerFactory.getLogger(PdfService.class);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final VentaRepository ventaRepository;

    public PdfService(VentaRepository ventaRepository) {
        this.ventaRepository = ventaRepository;
    }

    // Genera el recibo de una venta como array de bytes listos para enviar como respuesta HTTP
    public byte[] generarRecibo(Long ventaId) {
        Venta venta = ventaRepository.findById(ventaId)
                .orElseThrow(() -> new EntityNotFoundException("Venta no encontrada"));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        PdfWriter writer   = new PdfWriter(baos);
        PdfDocument pdf    = new PdfDocument(writer);
        Document documento = new Document(pdf);

        // Encabezado
        documento.add(new Paragraph("PaperArtGifts")
                .setBold().setFontSize(18));
        documento.add(new Paragraph("Recibo de Venta #" + venta.getId())
                .setFontSize(14));
        documento.add(new Paragraph("Fecha: " + venta.getFecha().format(FMT)));
        documento.add(new Paragraph("Vendedor: " + venta.getUsuario().getNombre()));

        if (venta.getCliente() != null) {
            documento.add(new Paragraph("Cliente: " + venta.getCliente().getNombre()));
        }

        documento.add(new Paragraph(" "));

        // Tabla de productos
        Table tabla = new Table(UnitValue.createPercentArray(new float[]{4, 1, 2, 2}))
                .useAllAvailableWidth();

        // Cabeceras de columna
        tabla.addHeaderCell(new Cell().add(new Paragraph("Producto").setBold()));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Cant.").setBold()));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Precio unit.").setBold()));
        tabla.addHeaderCell(new Cell().add(new Paragraph("Subtotal").setBold()));

        for (DetalleVenta d : venta.getDetalles()) {
            tabla.addCell(d.getProducto().getNombre());
            tabla.addCell(String.valueOf(d.getCantidad()));
            tabla.addCell("$" + d.getPrecioUnitario());
            tabla.addCell("$" + d.getSubtotal());
        }

        documento.add(tabla);
        documento.add(new Paragraph(" "));
        documento.add(new Paragraph("Total: $" + venta.getTotal()).setBold().setFontSize(14));

        if (venta.getNotas() != null && !venta.getNotas().isBlank()) {
            documento.add(new Paragraph("Notas: " + venta.getNotas()));
        }

        documento.close();

        AppLogger.ok(log, AppLogger.VENTAS, "PDF",
                "recibo generado | ventaId={}", ventaId);

        return baos.toByteArray();
    }
}
