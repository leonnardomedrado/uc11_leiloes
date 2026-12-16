import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centraliza a abertura de conexoes JDBC com o banco uc11.
 * As credenciais sao carregadas de db.properties, que deve permanecer local.
 */
public class conectaDAO {

    /**
     * Abre uma conexao com o MySQL usando as propriedades locais do projeto.
     *
     * @return conexao JDBC aberta
     * @throws SQLException quando o arquivo de configuracao estiver ausente,
     *                      incompleto ou o MySQL nao aceitar a conexao
     */
    public Connection connectDB() throws SQLException {
        Properties properties = new Properties();
        try (InputStream input = conectaDAO.class.getResourceAsStream("/db.properties")) {
            if (input == null) {
                throw new SQLException("Arquivo db.properties nao encontrado. Copie db.properties.example para db.properties.");
            }
            properties.load(input);
        } catch (IOException ex) {
            throw new SQLException("Nao foi possivel ler db.properties.", ex);
        }

        String url = properties.getProperty("db.url", "").trim();
        String user = properties.getProperty("db.user", "root").trim();
        String password = properties.getProperty("db.password", "587916");

        if (url.isEmpty() || user.isEmpty()) {
            throw new SQLException("Configure db.url e db.user no arquivo db.properties.");
        }

        return DriverManager.getConnection(url, user, password);
    }
}
