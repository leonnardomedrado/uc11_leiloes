import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Data Access Object responsavel pelas operacoes SQL da tabela produtos.
 */
public class ProdutosDAO {

    /**
     * Insere um produto com status inicial "A Venda" no banco de dados.
     *
     * @param produto dados do produto que sera cadastrado
     * @return true quando exatamente um registro for inserido
     * @throws SQLException quando a conexao ou a insercao falhar
     */
    public boolean cadastrarProduto(ProdutosDTO produto) throws SQLException {
        String sql = "INSERT INTO produtos (nome, valor, status) VALUES (?, ?, ?)";

        try (Connection conn = new conectaDAO().connectDB();
             PreparedStatement prep = conn.prepareStatement(sql)) {
            prep.setString(1, produto.getNome());
            prep.setInt(2, produto.getValor());
            prep.setString(3, produto.getStatus());
            return prep.executeUpdate() == 1;
        }
    }

    /**
     * Consulta todos os produtos cadastrados, incluindo os respectivos status.
     *
     * @return lista de produtos ordenada pelo identificador
     * @throws SQLException quando a consulta falhar
     */
    public ArrayList<ProdutosDTO> listarProdutos() throws SQLException {
        String sql = "SELECT id, nome, valor, status FROM produtos ORDER BY id";
        ArrayList<ProdutosDTO> listagem = new ArrayList<>();

        try (Connection conn = new conectaDAO().connectDB();
             PreparedStatement prep = conn.prepareStatement(sql);
             ResultSet resultset = prep.executeQuery()) {
            while (resultset.next()) {
                ProdutosDTO produto = new ProdutosDTO();
                produto.setId(resultset.getInt("id"));
                produto.setNome(resultset.getString("nome"));
                produto.setValor(resultset.getInt("valor"));
                produto.setStatus(resultset.getString("status"));
                listagem.add(produto);
            }
        }
        return listagem;
    }

    /**
     * Consulta somente os produtos cujo status atual e "Vendido".
     *
     * @return lista de produtos vendidos, ordenada pelo identificador
     * @throws SQLException quando a consulta ao banco falhar
     */
    public ArrayList<ProdutosDTO> listarProdutosVendidos() throws SQLException {
        String sql = "SELECT id, nome, valor, status FROM produtos WHERE status = ? ORDER BY id";
        ArrayList<ProdutosDTO> vendidos = new ArrayList<>();

        try (Connection conn = new conectaDAO().connectDB();
             PreparedStatement prep = conn.prepareStatement(sql)) {
            prep.setString(1, "Vendido");
            try (ResultSet resultset = prep.executeQuery()) {
                while (resultset.next()) {
                    ProdutosDTO produto = new ProdutosDTO();
                    produto.setId(resultset.getInt("id"));
                    produto.setNome(resultset.getString("nome"));
                    produto.setValor(resultset.getInt("valor"));
                    produto.setStatus(resultset.getString("status"));
                    vendidos.add(produto);
                }
            }
        }
        return vendidos;
    }

    /**
     * Marca como vendido um produto que ainda esteja disponivel.
     * Esta operacao atende ao botao Vender da tela de listagem.
     *
     * @param id identificador do produto
     * @return true quando o status foi atualizado
     * @throws SQLException quando a atualizacao falhar
     */
    public boolean venderProduto(int id) throws SQLException {
        String sql = "UPDATE produtos SET status = ? WHERE id = ? AND status = ?";
        try (Connection conn = new conectaDAO().connectDB();
             PreparedStatement prep = conn.prepareStatement(sql)) {
            prep.setString(1, "Vendido");
            prep.setInt(2, id);
            prep.setString(3, "A Venda");
            return prep.executeUpdate() == 1;
        }
    }
}
