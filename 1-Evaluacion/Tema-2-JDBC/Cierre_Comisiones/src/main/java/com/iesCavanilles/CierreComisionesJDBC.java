package com.iesCavanilles;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;

public class CierreComisionesJDBC {

    private static final String PERIODO = "2025-05";
    private static final int TOTAL_COMISIONES = 50;
    private static final BigDecimal FACTOR = new BigDecimal("1.05");

    private static final String SQL_LOG_INICIO = "INSERT INTO proceso_log (mensaje) VALUES ('INICIO_CIERRE')";
    private static final String SQL_LOG_FIN = "INSERT INTO proceso_log (mensaje) VALUES ('FIN_CIERRE_OK')";
    private static final String SQL_LEER = "SELECT id, comision_base FROM vendedores WHERE activo = TRUE ORDER BY id";
    private static final String SQL_INSERTAR = "INSERT INTO comisiones (vendedor_id, periodo, importe) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR = "UPDATE comisiones SET estado = ? WHERE periodo = ? AND estado = ?";
    private static final String SQL_ERROR = "INSERT INTO errores_proceso (mensaje) VALUES (?)";

    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        PreparedStatement insertar = null;
        PreparedStatement actualizar = null;
        Savepoint svptLote = null;
        Savepoint svptActualizar = null;

        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            stmt = conn.createStatement(
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_UPDATABLE
            );

            int filasLog = stmt.executeUpdate(SQL_LOG_INICIO);
            System.out.println("Filas insertadas en el log: " + filasLog);

            rs = stmt.executeQuery(SQL_LEER);

            int totalVendedores = 0;
            if (rs.last()) {
                totalVendedores = rs.getRow();
            }
            System.out.println("Vendedores activos: " + totalVendedores);

            if (totalVendedores < TOTAL_COMISIONES) {
                throw new SQLException("Solo hay " + totalVendedores
                        + " vendedores activos y se necesitan " + TOTAL_COMISIONES);
            }

            rs.beforeFirst();

            svptLote = conn.setSavepoint("antes_lote");

            insertar = conn.prepareStatement(
                    SQL_INSERTAR,
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_UPDATABLE
            );

            int contador = 0;
            while (contador < TOTAL_COMISIONES && rs.next()) {
                int idVendedor = rs.getInt("id");
                BigDecimal base = rs.getBigDecimal("comision_base");
                BigDecimal importe = base.multiply(FACTOR).setScale(2, RoundingMode.HALF_UP);

                insertar.setInt(1, idVendedor);
                insertar.setString(2, PERIODO);
                insertar.setBigDecimal(3, importe);
                insertar.addBatch();

                contador++;
            }

            int[] resultados = insertar.executeBatch();
            System.out.println("Comisiones insertadas en el lote: " + resultados.length);

            if (resultados.length != TOTAL_COMISIONES) {
                throw new SQLException("El lote devolvio " + resultados.length
                        + " resultados en lugar de " + TOTAL_COMISIONES);
            }

            svptActualizar = conn.setSavepoint("antes_actualizar");

            actualizar = conn.prepareStatement(
                    SQL_ACTUALIZAR,
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_UPDATABLE
            );
            actualizar.setString(1, "CERRADA");
            actualizar.setString(2, PERIODO);
            actualizar.setString(3, "PENDIENTE");

            int filasActualizadas = actualizar.executeUpdate();
            System.out.println("Comisiones cerradas: " + filasActualizadas);

            if (filasActualizadas != TOTAL_COMISIONES) {
                conn.rollback(svptActualizar);
                throw new SQLException("Se cerraron " + filasActualizadas
                        + " comisiones en lugar de " + TOTAL_COMISIONES);
            }

            stmt.executeUpdate(SQL_LOG_FIN);

            conn.commit();
            System.out.println("Cierre de comisiones completado correctamente.");

        } catch (SQLException e) {
            System.err.println("Error en el cierre: " + e.getMessage());
            gestionarError(conn, svptLote, e);
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                System.err.println("Error al restaurar el autoCommit: " + e.getMessage());
            }
            cerrar(rs);
            cerrar(stmt);
            cerrar(insertar);
            cerrar(actualizar);
            ConexionBD.cerrarConexion();
        }
    }

    private static void gestionarError(Connection conn, Savepoint svptLote, SQLException error) {
        if (conn == null) {
            return;
        }
        try {
            if (svptLote != null) {
                conn.rollback(svptLote);
                System.err.println("Rollback al savepoint del lote realizado.");
            } else {
                conn.rollback();
                System.err.println("Rollback completo realizado.");
            }

            try (PreparedStatement psError = conn.prepareStatement(SQL_ERROR)) {
                psError.setString(1, recortar(error.getMessage(), 500));
                psError.executeUpdate();
            }

            conn.commit();
            System.err.println("Error registrado en errores_proceso.");

        } catch (SQLException ex) {
            System.err.println("Error al gestionar el fallo: " + ex.getMessage());
            try {
                conn.rollback();
            } catch (SQLException ex2) {
                System.err.println("Error en el rollback final: " + ex2.getMessage());
            }
        }
    }

    private static String recortar(String texto, int maximo) {
        if (texto == null) {
            return "Error desconocido";
        }
        if (texto.length() > maximo) {
            return texto.substring(0, maximo);
        }
        return texto;
    }

    private static void cerrar(AutoCloseable recurso) {
        if (recurso == null) {
            return;
        }
        try {
            recurso.close();
        } catch (Exception e) {
            System.err.println("Error al cerrar un recurso: " + e.getMessage());
        }
    }

    public static class ConexionBD {
        private static final String URL = "jdbc:postgresql://localhost:5432/cierre_comisiones";
        private static final String USER = "postgres";
        private static final String PASS = "1234";

        private static Connection instancia = null;

        private ConexionBD() {
        }

        public static Connection getConnection() throws SQLException {
            if (instancia == null || instancia.isClosed()) {
                instancia = DriverManager.getConnection(URL, USER, PASS);
                System.out.println("-> Conexión abierta con el servidor.");
            }
            return instancia;
        }

        public static void cerrarConexion() {
            try {
                if (instancia != null && !instancia.isClosed()) {
                    instancia.close();
                    System.out.println("-> Conexión física cerrada correctamente.");
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
            instancia = null;
        }
    }
}
