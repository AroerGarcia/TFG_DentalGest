package util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import modelo.Factura;
import modelo.Presupuesto;
import modelo.PresupuestoTratamiento;

import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;

public class GeneradorPDF {

    private static final Font FUENTE_TITULO    = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, new BaseColor(44, 62, 80));
    private static final Font FUENTE_SUBTITULO = new Font(Font.FontFamily.HELVETICA, 13, Font.BOLD, new BaseColor(77, 111, 133));
    private static final Font FUENTE_CLAVE     = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);
    private static final Font FUENTE_VALOR     = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL);
    private static final Font FUENTE_TABLA_CAB = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);
    private static final Font FUENTE_TABLA     = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);
    private static final Font FUENTE_TOTAL     = new Font(Font.FontFamily.HELVETICA, 13, Font.BOLD, new BaseColor(44, 62, 80));

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    //PRESUPUESTO

    public static void generarPresupuesto(Presupuesto presupuesto, String nombrePaciente, String ruta) throws Exception {

        Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
        PdfWriter.getInstance(doc, new FileOutputStream(ruta));
        doc.open();

        // Cabecera
        doc.add(new Paragraph("CLÍNICA DENTAL", FUENTE_TITULO));
        doc.add(new Paragraph("PRESUPUESTO #" + presupuesto.getId(), FUENTE_SUBTITULO));
        doc.add(new LineSeparator());
        doc.add(Chunk.NEWLINE);

        // Datos
        doc.add(parClave("Paciente:", nombrePaciente));
        doc.add(parClave("Fecha:", presupuesto.getFecha() != null ? presupuesto.getFecha().format(FMT) : "-"));
        if (presupuesto.getObservaciones() != null && !presupuesto.getObservaciones().isBlank()) {
            doc.add(parClave("Observaciones:", presupuesto.getObservaciones()));
        }
        doc.add(Chunk.NEWLINE);

        // Tabla tratamientos
        doc.add(new Paragraph("Tratamientos:", FUENTE_CLAVE));
        doc.add(Chunk.NEWLINE);
        doc.add(crearTablaTratamientos(presupuesto.getTratamientos()));
        doc.add(Chunk.NEWLINE);

        // Total
        Paragraph total = new Paragraph(String.format("TOTAL:  %.2f €", presupuesto.getTotal()), FUENTE_TOTAL);
        total.setAlignment(Element.ALIGN_RIGHT);
        doc.add(total);

        doc.close();
        //return ruta;
    }

    //FACTURA

    public static void generarFactura(Factura factura, Presupuesto presupuesto, String nombrePaciente, String ruta) throws Exception {

        Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
        PdfWriter.getInstance(doc, new FileOutputStream(ruta));
        doc.open();

        // Cabecera
        doc.add(new Paragraph("CLÍNICA DENTAL", FUENTE_TITULO));
        doc.add(new Paragraph("FACTURA #" + factura.getId(), FUENTE_SUBTITULO));
        doc.add(new LineSeparator());
        doc.add(Chunk.NEWLINE);

        // Datos
        doc.add(parClave("Paciente:", nombrePaciente));
        doc.add(parClave("Fecha factura:", factura.getFecha() != null ? factura.getFecha().format(FMT) : "-"));
        doc.add(parClave("Presupuesto #:", String.valueOf(factura.getIdPresupuesto())));
        doc.add(parClave("Estado pago:", factura.getEstadoPago() != null ? factura.getEstadoPago().name() : "-"));
        doc.add(parClave("Método pago:", factura.getMetodoPago() != null ? factura.getMetodoPago().name() : "-"));
        if (factura.getObservaciones() != null && !factura.getObservaciones().isBlank()) {
            doc.add(parClave("Observaciones:", factura.getObservaciones()));
        }
        doc.add(Chunk.NEWLINE);

        // Tabla tratamientos
        doc.add(new Paragraph("Tratamientos facturados:", FUENTE_CLAVE));
        doc.add(Chunk.NEWLINE);
        doc.add(crearTablaTratamientos(presupuesto.getTratamientos()));
        doc.add(Chunk.NEWLINE);

        // Total
        Paragraph total = new Paragraph(String.format("TOTAL:  %.2f €", factura.getTotal()), FUENTE_TOTAL);
        total.setAlignment(Element.ALIGN_RIGHT);
        doc.add(total);

        doc.close();
        //return ruta;
    }

    //Aux
    private static Paragraph parClave(String clave, String valor) {
        Paragraph p = new Paragraph();
        p.add(new Chunk(clave + " ", FUENTE_CLAVE));
        p.add(new Chunk(valor, FUENTE_VALOR));
        return p;
    }

    private static PdfPTable crearTablaTratamientos(java.util.List<PresupuestoTratamiento> tratamientos) throws Exception {

        PdfPTable tabla = new PdfPTable(4);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{4f, 3f, 5f, 2f});

        // Cabecera
        for (String cab : new String[]{"Tratamiento", "Pieza", "Observaciones", "Precio €"}) {
            PdfPCell cell = new PdfPCell(new Phrase(cab, FUENTE_TABLA_CAB));
            cell.setBackgroundColor(new BaseColor(77, 111, 133));
            cell.setPadding(6);
            tabla.addCell(cell);
        }

        // Filas
        for (PresupuestoTratamiento pt : tratamientos) {
            tabla.addCell(celda(pt.getNombreTratamiento() != null ? pt.getNombreTratamiento() : "-"));
            tabla.addCell(celda(pt.getPiezaDental() != null ? pt.getPiezaDental().name() : "-"));
            tabla.addCell(celda(pt.getObservaciones() != null ? pt.getObservaciones() : "-"));
            tabla.addCell(celda(String.format("%.2f", pt.getPrecioAplicado())));
        }

        return tabla;
    }

    private static PdfPCell celda(String texto) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, FUENTE_TABLA));
        cell.setPadding(5);
        return cell;
    }
}