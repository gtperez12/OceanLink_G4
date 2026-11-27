package dao;

import util.Conexion;
import java.sql.Connection;
import java.sql.SQLException;

public abstract class BaseDao {

    public Connection getConnection() throws SQLException {
        return Conexion.getConnection();
    }
}