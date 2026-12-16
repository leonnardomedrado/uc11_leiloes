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
    
    public ArrayList<ProdutosDTO> listarProdutos(){
        
        return listagem;
    }
    
    
    
        
}

