<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.List" %>
<%@ page import="beans.LandingStation" %>
<%@ page import="beans.Segmento" %>
<%@ page import="dao.MantenimientoDAO" %>
<%@ include file="badges.jspf" %>
<%
    String servlet = request.getContextPath() + "/MantenimientoServlet";
    int pasoActual = 2;

    String error = (String) request.getAttribute("error");

    List<LandingStation> landings = (List<LandingStation>) request.getAttribute("landingsDisponibles");
    if (landings == null) landings = new ArrayList<>();
    List<Segmento> segmentos = (List<Segmento>) request.getAttribute("segmentosDisponibles");
    if (segmentos == null) segmentos = new ArrayList<>();

    
    String[] estacionesElegidas = (String[]) session.getAttribute("mantEstaciones");
    String[] segmentosElegidos = (String[]) session.getAttribute("mantSegmentos");

    
    String tipo = (String) session.getAttribute("mantTipo");
    String tipoTexto = tipo == null ? "" : tipo.toLowerCase();

    
    int segmentosElegibles = 0;
    for (Segmento s : segmentos) {
        if (!MantenimientoDAO.pendiente(s.getEstadoMantenimiento()) && MantenimientoDAO.compatible(tipo, s.getEstado())) {
            segmentosElegibles++;
        }
    }
    int estacionesElegibles = 0;
    for (LandingStation ls : landings) {
        if (!MantenimientoDAO.pendiente(ls.getEstadoMantenimiento()) && MantenimientoDAO.compatible(tipo, ls.getEstado())) {
            estacionesElegibles++;
        }
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="utf-8"/>
    <meta content="width=device-width, initial-scale=1" name="viewport"/>
    <title>Nuevo mantenimiento | OceanLink</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/maintenanceCoordinator/mantenimiento.css"/>
</head>
<body>

<jsp:include page="menu.jsp">
    <jsp:param name="activo" value="nuevo"/>
</jsp:include>

    <main class="content">
        <a class="back-link" href="<%= servlet %>?action=paso1">
            <svg aria-hidden="true" fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2.2" viewBox="0 0 24 24"><path d="M15 18l-6-6 6-6"></path></svg>
            Volver a los datos generales
        </a>

        <div class="topbar">
            <div>
                <h1>Nuevo mantenimiento</h1>
                <p class="small">Elige las Landing Stations y los segmentos donde se realizará el mantenimiento.</p>
            </div>
        </div>

        <%@ include file="pasos.jspf" %>

        <% if (error != null) { %>
        <div class="alert error"><strong>Revisa la selección</strong> <%= texto(error) %></div>
        <% } %>

        <div class="alert info"><strong>Mantenimiento <%= tipoTexto %></strong> <%= MantenimientoDAO.estadosPermitidos(tipo) %>
            Los elementos con un mantenimiento programado o en ejecución tampoco se pueden elegir.</div>

        <% if (segmentosElegibles == 0 && estacionesElegibles == 0) { %>
        <div class="alert warn"><strong>No hay infraestructura disponible</strong> Ningún segmento ni Landing Station
            cumple las condiciones para un mantenimiento <%= tipoTexto %>. Vuelve al paso 1 si necesitas cambiar el tipo.</div>
        <% } %>

        <form action="<%= servlet %>" class="card" method="post">
            <input type="hidden" name="action" value="guardarPaso2">

            <fieldset>
                <legend>Segmentos de fibra submarina</legend>
                <span class="hint" style="margin: 0 0 8px">Marca uno o más segmentos. Solo se habilitan los segmentos
                    <%= "Correctivo".equals(tipo) ? "Degradados o Fuera de servicio" : "Operativos" %> sin otro mantenimiento pendiente.</span>
                <% if (segmentosElegibles == 0) { %>
                <div class="alert info" style="margin: 0 0 10px">No hay segmentos disponibles para un mantenimiento <%= tipoTexto %>.</div>
                <% } %>
                <div class="table-wrap">
                    <table class="table">
                        <thead>
                        <tr>
                            <th class="check"></th>
                            <th>Segmento</th>
                            <th>Tramo</th>
                            <th>Estado actual</th>
                            <th class="num">Servicios</th>
                            <th>Disponibilidad</th>
                        </tr>
                        </thead>
                        <tbody>
                        <% for (Segmento s : segmentos) {
                            boolean ocupado = MantenimientoDAO.pendiente(s.getEstadoMantenimiento());
                            boolean compatible = MantenimientoDAO.compatible(tipo, s.getEstado());
                            boolean bloqueado = ocupado || !compatible;
                            String id = "seg-" + s.getCodigoSegmento();
                        %>
                        <tr class="<%= bloqueado ? "ocupado" : "" %>">
                            <td class="check">
                                <input id="<%= id %>" name="segmentos" type="checkbox" value="<%= s.getCodigoSegmento() %>"
                                       <%= bloqueado ? "disabled" : (contiene(segmentosElegidos, s.getCodigoSegmento()) ? "checked" : "") %>/>
                            </td>
                            <td class="cell-main"><label for="<%= id %>" style="margin: 0"><%= s.getCodigoSegmento() %></label></td>
                            <td class="tramo"><%= s.getTramo() %></td>
                            <td><span class="badge <%= claseEstadoSegmento(s.getEstado()) %>"><%= s.getEstado() %></span></td>
                            <td class="num"><%= s.getCantidadServicios() %></td>
                            <td>
                                <% if (ocupado) { %>
                                <span class="badge <%= claseEstadoMnt(s.getEstadoMantenimiento()) %>"><%= s.getCodigoMantenimiento() %> · <%= s.getEstadoMantenimiento() %></span>
                                <span class="cell-sub">Ya tiene un mantenimiento asignado</span>
                                <% } else if (!compatible) { %>
                                <span class="badge grey">Estado no compatible</span>
                                <span class="cell-sub"><%= s.getEstado() %>: no admite mantenimiento <%= tipoTexto %></span>
                                <% } else { %>
                                <span class="small">Disponible</span>
                                <% } %>
                            </td>
                        </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            </fieldset>

            <fieldset>
                <legend>Landing Stations</legend>
                <span class="hint" style="margin: 0 0 8px">Al elegir una estación se consideran afectados los servicios de
                    los segmentos que salen o llegan a ella. Solo se habilitan las estaciones
                    <%= "Correctivo".equals(tipo) ? "Inactivas" : "Operativas" %> sin otro mantenimiento pendiente.</span>
                <% if (estacionesElegibles == 0) { %>
                <div class="alert info" style="margin: 0 0 10px">No hay Landing Stations disponibles para un mantenimiento <%= tipoTexto %>.</div>
                <% } %>
                <div class="table-wrap">
                    <table class="table">
                        <thead>
                        <tr>
                            <th class="check"></th>
                            <th>Estación</th>
                            <th>Ubicación</th>
                            <th>Estado actual</th>
                            <th>Disponibilidad</th>
                        </tr>
                        </thead>
                        <tbody>
                        <% for (LandingStation ls : landings) {
                            boolean ocupada = MantenimientoDAO.pendiente(ls.getEstadoMantenimiento());
                            boolean compatible = MantenimientoDAO.compatible(tipo, ls.getEstado());
                            boolean bloqueada = ocupada || !compatible;
                            String id = "ls-" + ls.getIdLanding();
                        %>
                        <tr class="<%= bloqueada ? "ocupado" : "" %>">
                            <td class="check">
                                <input id="<%= id %>" name="landingStations" type="checkbox" value="<%= ls.getIdLanding() %>"
                                       <%= bloqueada ? "disabled" : (contiene(estacionesElegidas, ls.getIdLanding()) ? "checked" : "") %>/>
                            </td>
                            <td class="cell-main">
                                <label for="<%= id %>" style="margin: 0"><%= ls.getIdLanding() %></label>
                                <span class="cell-sub"><%= texto(ls.getNombre()) %></span>
                            </td>
                            <td><%= texto(ls.getCiudad()) %>, <%= texto(ls.getPais()) %></td>
                            <td><span class="badge <%= claseEstadoSegmento(ls.getEstado()) %>"><%= ls.getEstado() %></span></td>
                            <td>
                                <% if (ocupada) { %>
                                <span class="badge <%= claseEstadoMnt(ls.getEstadoMantenimiento()) %>"><%= ls.getCodigoMantenimiento() %> · <%= ls.getEstadoMantenimiento() %></span>
                                <span class="cell-sub">Ya tiene un mantenimiento asignado</span>
                                <% } else if (!compatible) { %>
                                <span class="badge grey">Estado no compatible</span>
                                <span class="cell-sub"><%= ls.getEstado() %>: no admite mantenimiento <%= tipoTexto %></span>
                                <% } else { %>
                                <span class="small">Disponible</span>
                                <% } %>
                            </td>
                        </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            </fieldset>

            <div class="footer-action">
                <a class="ghost" href="<%= servlet %>?action=cancelarRegistro">Cancelar</a>
                <a class="secondary" href="<%= servlet %>?action=paso1">Atrás</a>
                <button class="primary" type="submit">Continuar</button>
            </div>
        </form>
    </main>
</div>

</body>
</html>
