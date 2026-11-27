
package controller;

import beans.Segmento;
import beans.Usuario;
import dao.InfraestructuraDAO;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.awt.Color;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@WebServlet(name = "ReporteSegmentoServlet",
        value = "/ReporteSegmentoServlet")
public class ReporteSegmentoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);

        Usuario usuario = sesion == null ? null
                : (Usuario) sesion.getAttribute("usuarioSesion");

        if (usuario == null || usuario.getRol() == null
                || usuario.getRol().getIdRol() != 1) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Acceso no autorizado");
            return;
        }

        InfraestructuraDAO dao = new InfraestructuraDAO();

        List<Segmento> segmentos =
                dao.listarSegmentos(null, null, null, null);

        double totalCapacidad = 0;
        double totalUtilizada = 0;
        double totalReservada = 0;
        double totalDisponible = 0;

        int operativos = 0;
        int degradados = 0;
        int mantenimiento = 0;
        int fueraServicio = 0;

        for (Segmento s : segmentos) {
            totalCapacidad += s.getCapacidadTotal();
            totalUtilizada += s.getCapacidadUtilizada();
            totalReservada += s.getCapacidadReservada();
            totalDisponible += s.getCapacidadDisponible();

            switch (s.getEstado() == null
                    ? "" : s.getEstado().toLowerCase(Locale.ROOT)) {
                case "operativo":
                    operativos++;
                    break;
                case "degradado":
                    degradados++;
                    break;
                case "en mantenimiento":
                    mantenimiento++;
                    break;
                case "fuera de servicio":
                    fueraServicio++;
                    break;
            }
        }

        double ocupacionRed = totalCapacidad > 0
                ? (totalUtilizada + totalReservada)
                * 100.0 / totalCapacidad
                : 0;

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"Reporte_Segmentos_OCEANLINK.pdf\"");

        Document documento = new Document(
                PageSize.A4.rotate(), 25, 25, 30, 30);

        try {
            PdfWriter.getInstance(documento,
                    response.getOutputStream());

            documento.open();

            Color azul = new Color(12, 48, 95);
            Color celeste = new Color(225, 240, 250);

            Font tituloFont = new Font(
                    Font.HELVETICA, 18, Font.BOLD, azul);

            Font normalFont = new Font(
                    Font.HELVETICA, 8, Font.NORMAL, Color.BLACK);

            Font encabezadoFont = new Font(
                    Font.HELVETICA, 8, Font.BOLD, Color.WHITE);

            Paragraph titulo = new Paragraph(
                    "OCEANLINK - REPORTE DE SEGMENTOS DE FIBRA",
                    tituloFont);

            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(15);
            documento.add(titulo);

            String fecha = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

            documento.add(new Paragraph(
                    "Fecha de generación: " + fecha, normalFont));

            documento.add(new Paragraph(
                    "Total de segmentos: " + segmentos.size(),
                    normalFont));

            documento.add(new Paragraph(
                    "Operativos: " + operativos
                            + " | Degradados: " + degradados
                            + " | En mantenimiento: " + mantenimiento
                            + " | Fuera de servicio: " + fueraServicio,
                    normalFont));

            documento.add(new Paragraph(
                    "Capacidad total: " + numero(totalCapacidad)
                            + " Gbps | Utilizada: " + numero(totalUtilizada)
                            + " Gbps | Reservada: " + numero(totalReservada)
                            + " Gbps", normalFont));

            documento.add(new Paragraph(
                    "Capacidad disponible: " + numero(totalDisponible)
                            + " Gbps", normalFont));

            Paragraph ocupacion = new Paragraph(
                    "Ocupación de red: " + numero(ocupacionRed) + "%",
                    normalFont);

            ocupacion.setSpacingAfter(18);
            documento.add(ocupacion);

            PdfPTable tabla = new PdfPTable(9);
            tabla.setWidthPercentage(100);

            tabla.setWidths(new float[]{
                    1.5f, 2.1f, 1.2f, 1.2f, 1.2f,
                    1.2f, 1.1f, 0.9f, 1.5f
            });

            String[] encabezados = {
                    "Código", "Tramo", "Total",
                    "Utilizada", "Reservada", "Disponible",
                    "Ocupación", "Servicios", "Estado"
            };

            for (String encabezado : encabezados) {
                PdfPCell celda = new PdfPCell(
                        new Phrase(encabezado, encabezadoFont));

                celda.setBackgroundColor(azul);
                celda.setPadding(6);
                tabla.addCell(celda);
            }

            tabla.setHeaderRows(1);

            int fila = 0;

            for (Segmento s : segmentos) {

                Color fondo = fila % 2 == 0
                        ? Color.WHITE : celeste;

                agregarCelda(tabla, s.getCodigoSegmento(),
                        normalFont, fondo);

                agregarCelda(tabla,
                        s.getNombreOrigen() + " - "
                                + s.getNombreDestino(),
                        normalFont, fondo);

                agregarCelda(tabla,
                        numero(s.getCapacidadTotal()),
                        normalFont, fondo);

                agregarCelda(tabla,
                        numero(s.getCapacidadUtilizada()),
                        normalFont, fondo);

                agregarCelda(tabla,
                        numero(s.getCapacidadReservada()),
                        normalFont, fondo);

                agregarCelda(tabla,
                        numero(s.getCapacidadDisponible()),
                        normalFont, fondo);

                agregarCelda(tabla,
                        numero(s.getPorcentajeOcupacion()) + "%",
                        normalFont, fondo);

                agregarCelda(tabla,
                        String.valueOf(s.getCantidadServicios()),
                        normalFont, fondo);

                agregarCelda(tabla, s.getEstado(),
                        normalFont, fondo);

                fila++;
            }

            documento.add(tabla);

            Paragraph pie = new Paragraph(
                    "Capacidades expresadas en Gbps. "
                            + "Ocupación = (utilizada + reservada) / total. "
                            + "Documento generado por OCEANLINK.",
                    normalFont);

            pie.setSpacingBefore(18);
            pie.setAlignment(Element.ALIGN_CENTER);
            documento.add(pie);

        } catch (DocumentException e) {
            throw new ServletException(
                    "Error al generar el reporte de segmentos", e);
        } finally {
            if (documento.isOpen()) {
                documento.close();
            }
        }
    }

    private String numero(double valor) {
        return String.format(Locale.US, "%.2f", valor);
    }

    private void agregarCelda(PdfPTable tabla,
                              String valor,
                              Font fuente,
                              Color fondo) {

        PdfPCell celda = new PdfPCell(
                new Phrase(valor == null ? "-" : valor, fuente));

        celda.setBackgroundColor(fondo);
        celda.setPadding(5);
        tabla.addCell(celda);
    }
}
