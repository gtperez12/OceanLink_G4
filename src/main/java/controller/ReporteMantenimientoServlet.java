
package controller;

import beans.Mantenimiento;
import beans.Usuario;
import dao.MantenimientoDAO;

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
import java.util.Map;

@WebServlet(name = "ReporteMantenimientoServlet",
        value = "/ReporteMantenimientoServlet")
public class ReporteMantenimientoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);

        Usuario usuario = sesion == null ? null
                : (Usuario) sesion.getAttribute("usuarioSesion");

        if (usuario == null || usuario.getRol() == null
                || (usuario.getRol().getIdRol() != 1
                && usuario.getRol().getIdRol() != 4)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Acceso no autorizado");
            return;
        }

        MantenimientoDAO dao = new MantenimientoDAO();

        List<Mantenimiento> mantenimientos =
                dao.listarMantenimientos(
                        null, null, null, null, null, null);

        Map<String, Integer> estados = dao.contarPorEstado();

        int programados = estados.getOrDefault("Programado", 0);
        int ejecucion = estados.getOrDefault("En ejecución", 0);
        int finalizados = estados.getOrDefault("Finalizado", 0);
        int cancelados = estados.getOrDefault("Cancelado", 0);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"Reporte_Mantenimientos_OCEANLINK.pdf\"");

        Document documento = new Document(
                PageSize.A4.rotate(), 25, 25, 35, 35);

        try {
            PdfWriter.getInstance(documento,
                    response.getOutputStream());

            documento.open();

            Color azul = new Color(12, 48, 95);
            Color celeste = new Color(225, 240, 250);

            Font fuenteTitulo = new Font(
                    Font.HELVETICA, 18, Font.BOLD, azul);

            Font fuenteNormal = new Font(
                    Font.HELVETICA, 8, Font.NORMAL, Color.BLACK);

            Font fuenteEncabezado = new Font(
                    Font.HELVETICA, 8, Font.BOLD, Color.WHITE);

            Paragraph titulo = new Paragraph(
                    "OCEANLINK - REPORTE DE MANTENIMIENTOS",
                    fuenteTitulo);

            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(15);
            documento.add(titulo);

            String fecha = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

            documento.add(new Paragraph(
                    "Fecha de generación: " + fecha,
                    fuenteNormal));

            documento.add(new Paragraph(
                    "Total de mantenimientos: "
                            + mantenimientos.size(),
                    fuenteNormal));

            Paragraph resumen = new Paragraph(
                    "Programados: " + programados
                            + " | En ejecución: " + ejecucion
                            + " | Finalizados: " + finalizados
                            + " | Cancelados: " + cancelados,
                    fuenteNormal);

            resumen.setSpacingAfter(20);
            documento.add(resumen);

            PdfPTable tabla = new PdfPTable(9);
            tabla.setWidthPercentage(100);

            tabla.setWidths(new float[]{
                    1.2f, 1.2f, 2.1f, 1.6f,
                    1.6f, 1.2f, 1.2f, 1.8f, 1.5f
            });

            String[] encabezados = {
                    "Código", "Tipo", "Actividad",
                    "Segmentos", "Landing Stations",
                    "Fecha", "Hora", "Duración", "Estado"
            };

            for (String encabezado : encabezados) {
                PdfPCell celda = new PdfPCell(
                        new Phrase(encabezado, fuenteEncabezado));

                celda.setBackgroundColor(azul);
                celda.setPadding(6);
                tabla.addCell(celda);
            }

            tabla.setHeaderRows(1);

            int fila = 0;

            for (Mantenimiento m : mantenimientos) {

                Color fondo = fila % 2 == 0
                        ? Color.WHITE : celeste;

                agregarCelda(tabla,
                        m.getCodigoMantenimiento(),
                        fuenteNormal, fondo);

                agregarCelda(tabla,
                        m.getTipo(),
                        fuenteNormal, fondo);

                agregarCelda(tabla,
                        m.getActividad(),
                        fuenteNormal, fondo);

                agregarCelda(tabla,
                        m.getSegmentos(),
                        fuenteNormal, fondo);

                agregarCelda(tabla,
                        m.getLandings(),
                        fuenteNormal, fondo);

                agregarCelda(tabla,
                        m.getFechaProgramada(),
                        fuenteNormal, fondo);

                agregarCelda(tabla,
                        m.getHoraInicio(),
                        fuenteNormal, fondo);

                agregarCelda(tabla,
                        m.getDuracionEstimada(),
                        fuenteNormal, fondo);

                agregarCelda(tabla,
                        m.getEstado(),
                        fuenteNormal, fondo);

                fila++;
            }

            documento.add(tabla);

            Paragraph pie = new Paragraph(
                    "Documento generado por el sistema OCEANLINK.",
                    fuenteNormal);

            pie.setSpacingBefore(18);
            pie.setAlignment(Element.ALIGN_CENTER);
            documento.add(pie);

        } catch (DocumentException e) {
            throw new ServletException(
                    "Error al generar el reporte de mantenimientos",
                    e);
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
                new Phrase(
                        valor == null || valor.trim().isEmpty()
                                ? "-" : valor,
                        fuente));

        celda.setBackgroundColor(fondo);
        celda.setPadding(5);
        tabla.addCell(celda);
    }

}
