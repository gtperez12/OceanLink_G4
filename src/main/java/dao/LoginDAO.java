package dao;

import beans.Usuario;
import beans.Rol;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginDAO extends BaseDao {

    public Usuario validarLogin(String correo, String password) {

        Usuario usuario = null;


        try {


            try (Connection conn =
                         this.getConnection()) {

                String sql =
                        "SELECT * FROM USUARIO " +
                                "WHERE correo = ? " +
                                "AND password = SHA2(?, 256) " +
                                "AND estado = 'Activo'";

                try (PreparedStatement pstmt =
                             conn.prepareStatement(sql)) {

                    pstmt.setString(1, correo);
                    pstmt.setString(2, password);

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

                            usuario.setTieneFoto(
                                    rs.getBytes("foto") != null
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

    public boolean existeCorreo(String correo) {


        try {


            try (Connection conn =
                         this.getConnection()) {

                String sql =
                        "SELECT * FROM USUARIO " +
                                "WHERE correo = ?";

                try (PreparedStatement pstmt =
                             conn.prepareStatement(sql)) {

                    pstmt.setString(1, correo);

                    try (ResultSet rs =
                                 pstmt.executeQuery()) {

                        return rs.next();
                    }
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    public boolean guardarToken(String correo, String token) {


        try {


            try (Connection conn =
                         this.getConnection()) {

                String sql =
                        "UPDATE USUARIO " +
                                "SET token_recuperacion = ? " +
                                "WHERE correo = ? " +
                                "AND estado = 'Activo'";

                try (PreparedStatement pstmt =
                             conn.prepareStatement(sql)) {

                    pstmt.setString(1, token);
                    pstmt.setString(2, correo);

                    return pstmt.executeUpdate() == 1;
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    public boolean validarToken(String token) {


        try {


            try (Connection conn =
                         this.getConnection()) {

                String sql =
                        "SELECT * FROM USUARIO " +
                                "WHERE token_recuperacion = ? " +
                                "AND estado = 'Activo'";

                try (PreparedStatement pstmt =
                             conn.prepareStatement(sql)) {

                    pstmt.setString(1, token);

                    try (ResultSet rs =
                                 pstmt.executeQuery()) {

                        return rs.next();
                    }
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    public boolean actualizarPassword(String token, String password) {


        try {


            try (Connection conn =
                         this.getConnection()) {

                String sql =
                        "UPDATE USUARIO " +
                                "SET password = SHA2(?, 256), " +
                                "token_recuperacion = NULL " +
                                "WHERE token_recuperacion = ? " +
                                "AND estado = 'Activo'";

                try (PreparedStatement pstmt =
                             conn.prepareStatement(sql)) {

                    pstmt.setString(1, password);
                    pstmt.setString(2, token);

                    return pstmt.executeUpdate() == 1;
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }
}