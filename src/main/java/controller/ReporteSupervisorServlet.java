package controller;

import beans.ClienteAfectado;
import beans.Incidencia;
import beans.Mantenimiento;
import beans.Segmento;
import beans.ServicioAfectado;
import beans.Usuario;
import beans.UtilizacionHist;
import beans.UtilizacionSegmento;
import dao.SupervisorDAO;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.awt.Color;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@WebServlet(name = "ReporteSupervisorServlet",
        value = "/ReporteSupervisorServlet")
public class ReporteSupervisorServlet extends HttpServlet {

    private static final int ROL_SUPERVISOR = 5;
    private static final ZoneId ZONA = ZoneId.of("America/Lima");

    private final Color azul = new Color(12, 48, 95);
    private final Color celeste = new Color(225, 240, 250);
    private final Font fuenteTitulo = new Font(Font.HELVETICA, 18, Font.BOLD, azul);
    private final Font fuenteSubtitulo = new Font(Font.HELVETICA, 11, Font.BOLD, azul);
    private final Font fuenteNormal = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);
    private final Font fuenteEncabezado = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);

        Usuario usuario = sesion == null ? null
                : (Usuario) sesion.getAttribute("usuarioSesion");

        if (usuario == null || usuario.getRol() == null
                || usuario.getRol().getIdRol() != ROL_SUPERVISOR) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Solo el Supervisor puede descargar los reportes.");
            return;
        }

        String tipo = valor(request.getParameter("tipo"));
        if (tipo == null) {
            tipo = "incidencias";
        }
        String desde = request.getParameter("desde");
        String hasta = request.getParameter("hasta");
        String segmento = valor(request.getParameter("segmento"));
        String landing = valor(request.getParameter("landing"));
        String severidad = valor(request.getParameter("severidad"));
        String estado = valor(request.getParameter("estado"));

        if (!esFecha(desde)) {
            desde = LocalDate.now(ZONA).minusMonths(2).withDayOfMonth(1).toString();
        }
        if (!esFecha(hasta)) {
            hasta = LocalDate.now(ZONA).toString();
        }
        if (desde.compareTo(hasta) > 0) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "La fecha \"Desde\" no puede ser posterior a la fecha \"Hasta\".");
            return;
        }

        SupervisorDAO dao = new SupervisorDAO();

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"Reporte_" + tipo + "_OCEANLINK.pdf\"");

        Document documento = new Document(PageSize.A4.rotate(), 25, 25, 35, 35);

        try {
            PdfWriter.getInstance(documento, response.getOutputStream());
            documento.open();

            String elemento = segmento != null ? "Segmento " + segmento
                    : (landing != null ? "Landing Station " + landing : "Toda la red");

            Paragraph titulo = new Paragraph("OCEANLINK - " + nombreReporte(tipo).toUpperCase(), fuenteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(12);
            documento.add(titulo);

            documento.add(new Paragraph("Fecha de generación: " + LocalDateTime.now(ZONA)
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), fuenteNormal));
            if (!"red".equals(tipo) && !"afectados".equals(tipo)) {
                documento.add(new Paragraph("Periodo: del " + fecha(desde) + " al " + fecha(hasta), fuenteNormal));
            } else {
                documento.add(new Paragraph("Situación actual de la red (no depende de las fechas)", fuenteNormal));
            }
            documento.add(new Paragraph("Elemento: " + elemento
                    + (severidad != null ? " | Severidad: " + severidad : "")
                    + (estado != null ? " | Estado: " + ("abiertas".equals(estado) ? "Abiertos o pendientes" : "Cerrados o finalizados") : ""),
                    fuenteNormal));
            documento.add(new Paragraph("Generado por: " + usuario.getNombre() + " " + usuario.getApellido1(), fuenteNormal));
            documento.add(new Paragraph(" "));

            int filas;

            switch (tipo) {

                case "red": {
                    List<Segmento> lista = dao.listarSegmentos(null, null, null, landing, segmento, false, null);
                    PdfPTable tabla = tabla(new String[]{"Segmento", "Tramo", "Estado", "Utilización", "Incidencias activas"},
                            new float[]{1.5f, 3f, 1.6f, 1.2f, 1.3f});
                    int fila = 0;
                    for (Segmento s : lista) {
                        Color fondo = fondo(fila++);
                        celda(tabla, s.getCodigoSegmento(), fondo);
                        celda(tabla, s.getTramo(), fondo);
                        celda(tabla, s.getEstado(), fondo);
                        celda(tabla, decimal(s.getPorcentajeOcupacion()) + " %", fondo);
                        celda(tabla, String.valueOf(s.getIncidenciasAbiertas()), fondo);
                    }
                    filas = lista.size();
                    agregar(documento, "Detalle por segmento", tabla, filas);
                    break;
                }

                case "utilizacion": {
                    List<UtilizacionHist> registros = dao.listarHistorialUtilizacion(segmento, landing, desde, hasta);
                    Map<String, UtilizacionSegmento> porSegmento = new LinkedHashMap<>();
                    for (UtilizacionHist u : registros) {
                        UtilizacionSegmento us = porSegmento.get(u.getCodigoSegmento());
                        if (us == null) {
                            us = new UtilizacionSegmento();
                            us.setCodigoSegmento(u.getCodigoSegmento());
                            porSegmento.put(u.getCodigoSegmento(), us);
                        }
                        us.agregar(u);
                    }
                    List<UtilizacionSegmento> lista = new ArrayList<>(porSegmento.values());
                    lista.sort((a, b) -> Double.compare(b.getPorcentajeFinal(), a.getPorcentajeFinal()));

                    PdfPTable tabla = tabla(new String[]{"Segmento", "Capacidad (Gbps)", "Utilización inicial",
                                    "Utilización final", "Variación (pts)", "Máximo"},
                            new float[]{1.6f, 1.3f, 1.3f, 1.3f, 1.2f, 1.1f});
                    int fila = 0;
                    for (UtilizacionSegmento us : lista) {
                        Color fondo = fondo(fila++);
                        celda(tabla, us.getCodigoSegmento(), fondo);
                        celda(tabla, numero(us.getCapacidadTotal()), fondo);
                        celda(tabla, decimal(us.getPorcentajeInicial()) + " %", fondo);
                        celda(tabla, decimal(us.getPorcentajeFinal()) + " %", fondo);
                        celda(tabla, decimal(us.getVariacion()), fondo);
                        celda(tabla, decimal(us.getPorcentajeMaximo()) + " %", fondo);
                    }
                    filas = lista.size();
                    agregar(documento, "Detalle por segmento", tabla, filas);
                    break;
                }

                case "afectados": {
                    List<ServicioAfectado> servicios = dao.listarServiciosAfectados(null, null, severidad, segmento,
                            landing, null, 0, null);
                    List<ClienteAfectado> clientes = dao.listarClientesAfectados(null, null, severidad, segmento,
                            landing, null, null);

                    for (ClienteAfectado ca : clientes) {
                        List<String> codServicios = new ArrayList<>();
                        List<String> codIncidencias = new ArrayList<>();
                        for (ServicioAfectado sa : servicios) {
                            if (sa.getIdCliente() == ca.getIdCliente()) {
                                codServicios.add(String.format("SRV-%03d", sa.getIdServicio()));
                                for (String inc : sa.getIncidencias().split(", ")) {
                                    if (!inc.isEmpty() && !codIncidencias.contains(inc)) {
                                        codIncidencias.add(inc);
                                    }
                                }
                            }
                        }
                        Collections.sort(codIncidencias);
                        ca.setServicios(String.join(", ", codServicios));
                        ca.setIncidencias(String.join(", ", codIncidencias));
                    }

                    PdfPTable tabla = tabla(new String[]{"Cliente", "Servicios", "Gbps afectados", "Incidencias", "Peor situación"},
                            new float[]{2.4f, 2f, 1.1f, 2f, 1.5f});
                    int fila = 0;
                    for (ClienteAfectado ca : clientes) {
                        Color fondo = fondo(fila++);
                        celda(tabla, ca.getRazonSocial(), fondo);
                        celda(tabla, ca.getServicios(), fondo);
                        celda(tabla, numero(ca.getCapacidadAfectada()), fondo);
                        celda(tabla, ca.getIncidencias(), fondo);
                        celda(tabla, ca.getSituacion(), fondo);
                    }
                    filas = clientes.size();
                    agregar(documento, "Detalle por cliente (" + servicios.size() + " servicios afectados)", tabla, filas);
                    break;
                }

                case "mantenimientos": {
                    List<Mantenimiento> lista = dao.listarMantenimientos(estado, null, desde, hasta, segmento, landing, null);
                    PdfPTable tabla = tabla(new String[]{"Código", "Actividad", "Tipo", "Elemento", "Fecha programada", "Duración", "Estado"},
                            new float[]{1.1f, 2.6f, 1.1f, 2.2f, 1.5f, 0.9f, 1.2f});
                    int fila = 0;
                    for (Mantenimiento m : lista) {
                        Color fondo = fondo(fila++);
                        celda(tabla, m.getCodigoMantenimiento(), fondo);
                        celda(tabla, m.getActividad(), fondo);
                        celda(tabla, m.getTipo(), fondo);
                        celda(tabla, m.getCodigoSegmento() == null ? null
                                : m.getCodigoSegmento() + (m.getTramo() == null ? "" : " (" + m.getTramo() + ")"), fondo);
                        celda(tabla, fecha(m.getFechaProgramada())
                                + (m.getHoraInicio() == null ? "" : " " + hora(m.getHoraInicio())), fondo);
                        celda(tabla, horas(m.getDuracionEstimada()), fondo);
                        celda(tabla, m.getEstado(), fondo);
                    }
                    filas = lista.size();
                    agregar(documento, "Detalle de mantenimientos", tabla, filas);
                    break;
                }

                default: {
                    tipo = "incidencias";
                    List<Incidencia> lista = dao.listarIncidencias(estado, null, severidad, segmento, landing,
                            desde, hasta, "fecha", null);
                    PdfPTable tabla = tabla(new String[]{"Código", "Incidencia", "Segmento", "Severidad", "Estado", "Detección", "Landing Station"},
                            new float[]{1.1f, 2.6f, 1.5f, 1f, 1.5f, 1.4f, 1.8f});
                    int fila = 0;
                    for (Incidencia inc : lista) {
                        Color fondo = fondo(fila++);
                        celda(tabla, inc.getCodigoIncidencia(), fondo);
                        celda(tabla, inc.getTitulo(), fondo);
                        celda(tabla, inc.getCodigoSegmento(), fondo);
                        celda(tabla, inc.getSeveridad(), fondo);
                        celda(tabla, inc.getEstado(), fondo);
                        celda(tabla, fechaHora(inc.getFechaDeteccion()), fondo);
                        celda(tabla, inc.getIdLanding() == null ? null
                                : inc.getIdLanding() + " - " + inc.getNombreLanding(), fondo);
                    }
                    filas = lista.size();
                    agregar(documento, "Detalle de incidencias", tabla, filas);
                }
            }

            Paragraph pie = new Paragraph("Total de registros: " + filas
                    + "   |   Documento generado por el sistema OCEANLINK.", fuenteNormal);
            pie.setSpacingBefore(18);
            pie.setAlignment(Element.ALIGN_CENTER);
            documento.add(pie);

        } catch (DocumentException e) {
            throw new ServletException("Error al generar el reporte en PDF", e);
        } finally {
            if (documento.isOpen()) {
                documento.close();
            }
        }
    }



    private PdfPTable tabla(String[] encabezados, float[] anchos) throws DocumentException {
        PdfPTable tabla = new PdfPTable(encabezados.length);
        tabla.setWidthPercentage(100);
        tabla.setWidths(anchos);
        for (String encabezado : encabezados) {
            PdfPCell celda = new PdfPCell(new Phrase(encabezado, fuenteEncabezado));
            celda.setBackgroundColor(azul);
            celda.setPadding(6);
            tabla.addCell(celda);
        }
        tabla.setHeaderRows(1);
        return tabla;
    }

    private void agregar(Document documento, String subtitulo, PdfPTable tabla, int filas) throws DocumentException {
        Paragraph p = new Paragraph(subtitulo, fuenteSubtitulo);
        p.setSpacingAfter(8);
        documento.add(p);
        if (filas == 0) {
            documento.add(new Paragraph("No hay registros para los criterios elegidos.", fuenteNormal));
        } else {
            documento.add(tabla);
        }
    }

    private void celda(PdfPTable tabla, String valor, Color fondo) {
        PdfPCell celda = new PdfPCell(new Phrase(
                valor == null || valor.trim().isEmpty() ? "-" : valor, fuenteNormal));
        celda.setBackgroundColor(fondo);
        celda.setPadding(5);
        tabla.addCell(celda);
    }

    private Color fondo(int fila) {
        return fila % 2 == 0 ? Color.WHITE : celeste;
    }

    private String nombreReporte(String tipo) {
        switch (tipo) {
            case "red": return "Reporte de estado general de la red";
            case "utilizacion": return "Reporte de utilización de capacidad";
            case "afectados": return "Reporte de servicios y clientes afectados";
            case "mantenimientos": return "Reporte de mantenimientos";
            default: return "Reporte de incidencias";
        }
    }

    private String valor(String v) {
        return v == null || v.trim().isEmpty() ? null : v.trim();
    }

    private boolean esFecha(String valor) {
        return valor != null && valor.matches("\\d{4}-\\d{2}-\\d{2}");
    }

    private String fecha(String valor) {
        if (valor == null || valor.length() < 10) return "-";
        return valor.substring(8, 10) + "/" + valor.substring(5, 7) + "/" + valor.substring(0, 4);
    }

    private String fechaHora(String valor) {
        if (valor == null || valor.length() < 16) return fecha(valor);
        return fecha(valor) + " " + valor.substring(11, 16);
    }

    private String hora(String valor) {
        return valor.length() >= 5 ? valor.substring(0, 5) : valor;
    }

    private String horas(String duracion) {
        if (duracion == null || !duracion.contains(":")) return "-";
        return Integer.parseInt(duracion.substring(0, duracion.indexOf(":"))) + " h";
    }

    private String numero(double valor) {
        return String.format(new Locale("es", "ES"), "%,.0f", valor);
    }

    private String decimal(double valor) {
        return String.format(new Locale("es", "ES"), "%.1f", valor);
    }
}
