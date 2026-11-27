
package controller;

import beans.LandingStation;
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

@WebServlet(name = "ReporteLandingStationServlet",
        value = "/ReporteLandingStationServlet")
public class ReporteLandingStationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);

        Usuario usuario = sesion == null ? null
                : (Usuario) sesion.getAttribute("usuarioSesion");

        if (usuario == null || usuario.getRol() == null
                || usuario.getRol().getIdRol() != 1) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Acceso no autorizado");
            return;
        }

        InfraestructuraDAO dao = new InfraestructuraDAO();
        List<LandingStation> estaciones =
                dao.listarLandingStations();

        int operativas = 0;
        int mantenimiento = 0;
        int inactivas = 0;

        for (LandingStation ls : estaciones) {
            if ("Operativa".equalsIgnoreCase(ls.getEstado())) {
                operativas++;
            } else if ("En mantenimiento".equalsIgnoreCase(
                    ls.getEstado())) {
                mantenimiento++;
            } else if ("Inactiva".equalsIgnoreCase(
                    ls.getEstado())) {
                inactivas++;
            }
        }

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"Reporte_LandingStations_OCEANLINK.pdf\"");

        Document documento = new Document(
                PageSize.A4.rotate(), 30, 30, 35, 35);

        try {
            PdfWriter.getInstance(documento,
                    response.getOutputStream());

            documento.open();

            Color azul = new Color(12, 48, 95);
            Color celeste = new Color(225, 240, 250);

            Font fuenteTitulo = new Font(
                    Font.HELVETICA, 19, Font.BOLD, azul);

            Font fuenteNormal = new Font(
                    Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);

            Font fuenteEncabezado = new Font(
                    Font.HELVETICA, 9, Font.BOLD, Color.WHITE);

            Paragraph titulo = new Paragraph(
                    "OCEANLINK - REPORTE DE LANDING STATIONS",
                    fuenteTitulo);

            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(15);
            documento.add(titulo);

            String fecha = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

            documento.add(new Paragraph(
                    "Fecha de generación: " + fecha, fuenteNormal));

            documento.add(new Paragraph(
                    "Total de estaciones: " + estaciones.size(),
                    fuenteNormal));

            documento.add(new Paragraph(
                    "Estaciones operativas: " + operativas,
                    fuenteNormal));

            documento.add(new Paragraph(
                    "En mantenimiento: " + mantenimiento,
                    fuenteNormal));

            Paragraph resumen = new Paragraph(
                    "Estaciones inactivas: " + inactivas,
                    fuenteNormal);

            resumen.setSpacingAfter(20);
            documento.add(resumen);

            PdfPTable tabla = new PdfPTable(7);
            tabla.setWidthPercentage(100);

            tabla.setWidths(new float[]{
                    1.2f, 2.2f, 1.5f, 1.5f,
                    1.8f, 1.2f, 1.4f
            });

            String[] encabezados = {
                    "Código", "Nombre", "Ciudad", "País",
                    "Estado", "Segmentos", "Incidencias activas"
            };

            for (String encabezado : encabezados) {
                PdfPCell celda = new PdfPCell(
                        new Phrase(encabezado, fuenteEncabezado));

                celda.setBackgroundColor(azul);
                celda.setPadding(7);
                tabla.addCell(celda);
            }

            tabla.setHeaderRows(1);

            int fila = 0;

            for (LandingStation ls : estaciones) {

                Color fondo = fila % 2 == 0
                        ? Color.WHITE : celeste;

                agregarCelda(tabla, ls.getIdLanding(),
                        fuenteNormal, fondo);

                agregarCelda(tabla, ls.getNombre(),
                        fuenteNormal, fondo);

                agregarCelda(tabla, ls.getCiudad(),
                        fuenteNormal, fondo);

                agregarCelda(tabla, ls.getPais(),
                        fuenteNormal, fondo);

                agregarCelda(tabla, ls.getEstado(),
                        fuenteNormal, fondo);

                agregarCelda(tabla,
                        String.valueOf(ls.getCantidadSegmentos()),
                        fuenteNormal, fondo);

                agregarCelda(tabla,
                        String.valueOf(ls.getIncidenciasActivas()),
                        fuenteNormal, fondo);

                fila++;
            }

            documento.add(tabla);

            Paragraph pie = new Paragraph(
                    "Documento generado por el sistema OCEANLINK.",
                    fuenteNormal);

            pie.setSpacingBefore(20);
            pie.setAlignment(Element.ALIGN_CENTER);
            documento.add(pie);

        } catch (DocumentException e) {
            throw new ServletException(
                    "Error al generar el reporte PDF", e);
        } finally {
            if (documento.isOpen()) {
                documento.close();
            }
        }
    }

    private void agregarCelda(PdfPTable tabla,
                              String valor,
                              Font fuente,
                              Color fondo) {

        PdfPCell celda = new PdfPCell(
                new Phrase(valor == null ? "-" : valor, fuente));

        celda.setBackgroundColor(fondo);
        celda.setPadding(6);
        tabla.addCell(celda);
    }
}
