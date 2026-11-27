<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%
    
    Integer codigo = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
    if (codigo == null) {
        codigo = 500;
    }

    String titulo;
    String descripcion;

    switch (codigo) {
        case 404:
            titulo = "Página no encontrada";
            descripcion = "La dirección que ingresaste no existe o fue movida. Revisa el enlace o vuelve al inicio.";
            break;
        case 403:
            titulo = "Acceso no autorizado";
            descripcion = "Tu rol no tiene permiso para ver esta página.";
            break;
        case 401:
            titulo = "Sesión requerida";
            descripcion = "Debes iniciar sesión para continuar.";
            break;
        case 405:
            titulo = "Acción no permitida";
            descripcion = "La página no acepta este tipo de solicitud.";
            break;
        default:
            titulo = "Ocurrió un error en el sistema";
            descripcion = "No pudimos completar la operación. Inténtalo nuevamente en unos minutos.";
    }

    
    
    String mensaje = (String) request.getAttribute("jakarta.servlet.error.message");
    
    if (mensaje != null && (mensaje.trim().isEmpty() || exception != null || codigo == 404)) {
        mensaje = null;
    }
    if (mensaje != null) {
        
        mensaje = mensaje.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    String ruta = (String) request.getAttribute("jakarta.servlet.error.request_uri");
    if (ruta != null) {
        ruta = ruta.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    String contexto = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>OceanLink - Error <%= codigo %></title>
    <style>
        * {
            box-sizing: border-box;
            font-family: Arial, Helvetica, sans-serif;
        }

        body {
            margin: 0;
        }

        .background {
            width: 100%;
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 20px;
            background: linear-gradient(rgba(0, 45, 100, .8), rgba(0, 100, 200, .5));
        }

        .card {
            width: 460px;
            max-width: 100%;
            background: white;
            padding: 36px 32px;
            border-radius: 8px;
            text-align: center;
            box-shadow: 0 5px 25px rgba(0, 0, 0, .3);
        }

        .logo {
            width: 150px;
        }

        .codigo {
            margin: 18px 0 4px;
            font-size: 64px;
            font-weight: bold;
            color: #087da9;
            letter-spacing: 2px;
        }

        h2 {
            margin: 0 0 12px;
            color: #123b70;
        }

        p {
            color: #555;
            font-size: 14px;
            line-height: 1.5;
        }

        .detalle {
            margin: 16px 0 0;
            padding: 10px 12px;
            background: #eef5fb;
            border-left: 4px solid #087da9;
            border-radius: 4px;
            text-align: left;
            font-size: 13px;
            color: #123b70;
            word-break: break-word;
        }

        .botones {
            display: flex;
            gap: 10px;
            justify-content: center;
            flex-wrap: wrap;
            margin-top: 26px;
        }

        .boton {
            display: inline-block;
            padding: 11px 18px;
            border-radius: 4px;
            font-size: 14px;
            font-weight: bold;
            text-decoration: none;
            cursor: pointer;
            border: 1px solid #0057d9;
        }

        .principal {
            background: #0057d9;
            color: white;
        }

        .principal:hover {
            background: #0045ad;
        }

        .secundario {
            background: white;
            color: #0057d9;
        }

        .secundario:hover {
            background: #eef5fb;
        }
    </style>
</head>
<body>

<div class="background">
    <div class="card">

        <img src="<%= contexto %>/OLlogo.png" class="logo" alt="OceanLink">

        <div class="codigo"><%= codigo %></div>

        <h2><%= titulo %></h2>

        <p><%= descripcion %></p>

        <% if (mensaje != null) { %>
        <div class="detalle"><strong>Detalle:</strong> <%= mensaje %></div>
        <% } else if (codigo == 404 && ruta != null) { %>
        <div class="detalle"><strong>Dirección solicitada:</strong> <%= ruta %></div>
        <% } %>

        <div class="botones">
            <a class="boton secundario" href="javascript:history.back()">Volver atrás</a>
            <a class="boton principal" href="<%= contexto %>/LoginServlet">Ir al inicio</a>
        </div>

    </div>
</div>

</body>
</html>
