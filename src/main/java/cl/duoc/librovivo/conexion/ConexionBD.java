package cl.duoc.librovivo.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String WALLET_DIR =
            "D:/Descargas/LibroVivo_EP3_Base_Forma_C/LibroVivo_EP3/WalletDB";

    private static final String URL =
            "jdbc:oracle:thin:@yxoko06flix6q0h8_high?TNS_ADMIN=" + WALLET_DIR;

    private static final String USUARIO = "ADMIN";
    private static final String CLAVE = "Nicolas.4189";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        System.setProperty("oracle.net.tns_admin", WALLET_DIR);
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}