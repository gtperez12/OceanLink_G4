
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="es">

<head>

    <meta charset="UTF-8">

    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Recuperar contraseña - Error</title>

    <link rel="stylesheet"
          type="text/css"
          href="<%= request.getContextPath() %>/login/estiloInicioSesion.css">

</head>

<body>

<div class="background">

    <div class="card">

        <img src="<%= request.getContextPath() %>/OLlogo.png"
             class="logo"
             alt="OceanLink Telecom">

        <h2>
            Recuperar contraseña
        </h2>

        <p>
            Ingresa el correo asociado a tu cuenta.
        </p>

        <form action="<%= request.getContextPath() %>/LoginServlet"
              method="POST">

            <input type="hidden" name="action" value="recuperar">

            <label for="correo">
                Correo electrónico
            </label>

            <input
                type="email"
                id="correo"
                name="correo"
                value="${param.correo}"
                placeholder="Ingrese su correo electrónico"
                required>

            <div class="error-message">

                <span class="error-icon">
                    !
                </span>

                <span>
                    El correo ingresado no se encuentra registrado.
                </span>

            </div>

            <button type="submit">

                Enviar enlace

            </button>

        </form>

        <a href="<%= request.getContextPath() %>/login/loginIndex.jsp">

            Volver al inicio de sesión

        </a>

    </div>

</div>

</body>
</html>
