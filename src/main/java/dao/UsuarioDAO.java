package dao;

import beans.Usuario;
import beans.Rol;
import beans.Paginacion;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.util.ArrayList;

public class UsuarioDAO extends BaseDao {

    private String ultimoError;

    public String getUltimoError() {
        return ultimoError;
    }


    public boolean existeDni(int dni) {
        return obtenerUsuarioPorDni(dni) != null;
    }

    public boolean existeCorreo(String correo, int dniExcluido) {
        try (Connection conn = this.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT COUNT(*) FROM USUARIO WHERE correo = ? AND dni_usuario <> ?")) {
            pstmt.setString(1, correo.trim());
            pstmt.setInt(2, dniExcluido);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int contarRegistros(int dni) {
        String[] consultas = {
                "SELECT COUNT(*) FROM SOLICITUD_CAPACIDAD WHERE USUARIO_id_usuario = ?",
                "SELECT COUNT(*) FROM HIST_SOLICITUD WHERE USUARIO_dni_usuario = ?",
                "SELECT COUNT(*) FROM HIST_INCIDENCIA WHERE USUARIO_dni_usuario = ?",
                "SELECT COUNT(*) FROM HIST_MANTENIMIENTO WHERE USUARIO_dni_usuario = ?"
        };
        int total = 0;
        try (Connection conn = this.getConnection()) {
            for (String sql : consultas) {
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, dni);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {
                            total += rs.getInt(1);
                        }
                    }
                } catch (SQLException e) {
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return total;
    }

    public int contarUsuarios(String estado) {
        String sql = "SELECT COUNT(*) FROM USUARIO" + (estado == null ? "" : " WHERE estado = ?");
        try (Connection conn = this.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (estado != null) {
                pstmt.setString(1, estado);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public ArrayList<Usuario> obtenerListaUsuarios() {
        return obtenerListaUsuarios(null, null, null, null);
    }


    public ArrayList<Usuario> obtenerListaUsuarios(String buscar, String rol, String estado, Paginacion pag) {

        ArrayList<Usuario> listaUsuarios = new ArrayList<>();


        String sql = "SELECT * FROM USUARIO WHERE 1 = 1 ";
        ArrayList<String> params = new ArrayList<>();

        if (buscar != null && !buscar.trim().isEmpty()) {
            sql += "AND (nombre LIKE ? OR apellido_1 LIKE ? OR apellido_2 LIKE ? " +
                    "OR CAST(dni_usuario AS CHAR) LIKE ? OR correo LIKE ?) ";
            for (int k = 0; k < 5; k++) {
                params.add("%" + buscar.trim() + "%");
            }
        }
        if (rol != null && !rol.isEmpty()) {
            sql += "AND ROL_id_rol = ? ";
            params.add(rol);
        }
        if (estado != null && !estado.isEmpty()) {
            sql += "AND estado = ? ";
            params.add(estado);
        }
        sql += "ORDER BY nombre, apellido_1";

        try {


            try (Connection conn = this.getConnection()) {

                if (pag != null) {
                    try (PreparedStatement pstmt =
                                 conn.prepareStatement("SELECT COUNT(*) FROM (" + sql + ") AS t")) {
                        for (int i = 0; i < params.size(); i++) {
                            pstmt.setString(i + 1, params.get(i));
                        }
                        try (ResultSet rs = pstmt.executeQuery()) {
                            if (rs.next()) {
                                pag.setTotalRegistros(rs.getInt(1));
                            }
                        }
                    }
                    sql += " LIMIT ?, ?";
                }

                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                    int i = 1;
                    for (String p : params) {
                        pstmt.setString(i++, p);
                    }
                    if (pag != null) {
                        pstmt.setInt(i++, pag.getInicio());
                        pstmt.setInt(i, pag.getTamanio());
                    }

                    try (ResultSet rs = pstmt.executeQuery()) {

                        while (rs.next()) {

                            Usuario usuario = new Usuario();
                            Rol rolUsuario = new Rol();

                            usuario.setDniUsuario(
                                    rs.getInt("dni_usuario")
                            );

                            usuario.setNombre(
                                    rs.getString("nombre")
                            );

                            usuario.setApellido1(
                                    rs.getString("apellido_1")
                            );

                            usuario.setApellido2(
                                    rs.getString("apellido_2")
                            );

                            usuario.setCorreo(
                                    rs.getString("correo")
                            );

                            rolUsuario.setIdRol(
                                    rs.getInt("ROL_id_rol")
                            );

                            usuario.setRol(rolUsuario);

                            usuario.setEstado(
                                    rs.getString("estado")
                            );

                            listaUsuarios.add(usuario);
                        }
                    }
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return listaUsuarios;
    }


    public Usuario obtenerUsuarioPorDni(int dni) {

        Usuario usuario = null;

        try {



            try (Connection conn =
                         this.getConnection()) {

                String sql =
                        "SELECT * FROM USUARIO WHERE dni_usuario = ?";

                try (PreparedStatement pstmt =
                             conn.prepareStatement(sql)) {

                    pstmt.setInt(1, dni);

                    try (ResultSet rs =
                                 pstmt.executeQuery()) {

                        if (rs.next()) {

                            usuario = new Usuario();

                            usuario.setDniUsuario(
                                    rs.getInt("dni_usuario")
                            );

                            usuario.setNombre(
                                    rs.getString("nombre")
                            );

                            usuario.setApellido1(
                                    rs.getString("apellido_1")
                            );

                            usuario.setApellido2(
                                    rs.getString("apellido_2")
                            );

                            usuario.setCorreo(
                                    rs.getString("correo")
                            );

                            Rol rol = new Rol();

                            rol.setIdRol(
                                    rs.getInt("ROL_id_rol")
                            );

                            usuario.setRol(rol);

                            usuario.setEstado(
                                    rs.getString("estado")
                            );
                        }
                    }
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return usuario;
    }


    public boolean actualizarUsuario(
            String dni,
            String nombre,
            String apellido1,
            String apellido2,
            String correo,
            int rolId) {

        try {



            try (Connection conn =
                         this.getConnection()) {

                String sql =
                        "UPDATE USUARIO SET " +
                                "nombre = ?, " +
                                "apellido_1 = ?, " +
                                "apellido_2 = ?, " +
                                "correo = ?, " +
                                "ROL_id_rol = ? " +
                                "WHERE dni_usuario = ?";

                try (PreparedStatement pstmt =
                             conn.prepareStatement(sql)) {

                    pstmt.setString(1, nombre);
                    pstmt.setString(2, apellido1);
                    pstmt.setString(3, apellido2);
                    pstmt.setString(4, correo);

                    pstmt.setInt(5, rolId);

                    pstmt.setInt(
                            6,
                            Integer.parseInt(dni)
                    );

                    return pstmt.executeUpdate() > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            ultimoError = e.getMessage();
            return false;
        }
    }


    public boolean crearUsuario(
            int dni,
            String nombre,
            String apellido1,
            String apellido2,
            String correo,
            String password,
            int rolId) {

        try {



            try (Connection conn =
                         this.getConnection()) {

                String sql =
                        "INSERT INTO USUARIO " +
                                "(dni_usuario, nombre, apellido_1, apellido_2, " +
                                "correo, password, estado, ROL_id_rol) " +
                                "VALUES (?, ?, ?, ?, ?, SHA2(?, 256), ?, ?)";

                try (PreparedStatement pstmt =
                             conn.prepareStatement(sql)) {

                    pstmt.setInt(1, dni);

                    pstmt.setString(2, nombre);

                    pstmt.setString(3, apellido1);

                    pstmt.setString(4, apellido2);

                    pstmt.setString(5, correo);

                    pstmt.setString(6, password);

                    pstmt.setString(7, "Activo");

                    pstmt.setInt(8, rolId);

                    return pstmt.executeUpdate() > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            ultimoError = e.getMessage();
            return false;
        }
    }


    public boolean borrarUsuario(int dni) {

        try {



            try (Connection conn =
                         this.getConnection()) {

                String sql =
                        "DELETE FROM USUARIO WHERE dni_usuario = ?";

                try (PreparedStatement pstmt =
                             conn.prepareStatement(sql)) {

                    pstmt.setInt(1, dni);

                    return pstmt.executeUpdate() > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            ultimoError = e.getMessage();
            return false;
        }
    }


    public boolean cambiarEstadoUsuario(int dni) {

        try {



            try (Connection conn =
                         this.getConnection()) {

                String sql =
                        "UPDATE USUARIO " +
                                "SET estado = CASE " +
                                "WHEN estado = 'Activo' THEN 'Inactivo' " +
                                "ELSE 'Activo' " +
                                "END " +
                                "WHERE dni_usuario = ?";

                try (PreparedStatement pstmt =
                             conn.prepareStatement(sql)) {

                    pstmt.setInt(1, dni);

                    return pstmt.executeUpdate() > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            ultimoError = e.getMessage();
            return false;
        }
    }



    public void prepararTablas() {

        String sql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS " +
                "WHERE TABLE_SCHEMA = DATABASE() AND UPPER(TABLE_NAME) = 'USUARIO' " +
                "AND UPPER(COLUMN_NAME) = 'FOTO'";

        try (Connection conn = this.getConnection();
             Statement stmt = conn.createStatement()) {

            try (ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }
            stmt.executeUpdate("ALTER TABLE USUARIO " +
                    "ADD COLUMN foto MEDIUMBLOB NULL, " +
                    "ADD COLUMN foto_tipo VARCHAR(50) NULL");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public boolean tieneFoto(int dni) {

        try (Connection conn = this.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT COUNT(*) FROM USUARIO WHERE dni_usuario = ? AND foto IS NOT NULL")) {

            pstmt.setInt(1, dni);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public byte[] obtenerFoto(int dni) {

        try (Connection conn = this.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT foto FROM USUARIO WHERE dni_usuario = ?")) {

            pstmt.setInt(1, dni);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBytes("foto");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


    public String obtenerTipoFoto(int dni) {

        try (Connection conn = this.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT foto_tipo FROM USUARIO WHERE dni_usuario = ?")) {

            pstmt.setInt(1, dni);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("foto_tipo");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


    public boolean actualizarPerfil(int dni, String nombre, String apellido1, String apellido2, String correo) {

        String sql = "UPDATE USUARIO SET nombre = ?, apellido_1 = ?, apellido_2 = ?, correo = ? " +
                "WHERE dni_usuario = ?";

        try (Connection conn = this.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nombre);
            pstmt.setString(2, apellido1);
            pstmt.setString(3, apellido2);
            pstmt.setString(4, correo);
            pstmt.setInt(5, dni);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            ultimoError = e.getMessage();
            return false;
        }
    }


    public boolean guardarFoto(int dni, byte[] foto, String tipo) {

        try (Connection conn = this.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "UPDATE USUARIO SET foto = ?, foto_tipo = ? WHERE dni_usuario = ?")) {

            pstmt.setBytes(1, foto);
            pstmt.setString(2, tipo);
            pstmt.setInt(3, dni);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            ultimoError = e.getMessage();
            return false;
        }
    }
}
