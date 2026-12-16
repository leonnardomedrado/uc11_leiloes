import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Tela de consulta das vendas realizadas no sistema de leiloes.
 * Exibe exclusivamente os produtos que possuem status "Vendido" no MySQL.
 *
 * @author Equipe LeiloesTDSat
 */
public class vendasVIEW extends JFrame {

    private final JTable tabelaVendas;
    private final DefaultTableModel modelo;
    private final JLabel resumo;
    private final JButton btnAtualizar;
    private final JButton btnVoltar;
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    /** Cria a janela de vendas e carrega os produtos vendidos. */
    public vendasVIEW() {
        setTitle("Sistema de Leiloes - Vendas realizadas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 480);
        setMinimumSize(new java.awt.Dimension(620, 380));
        setLocationRelativeTo(null);

        JLabel titulo = new JLabel("Vendas realizadas", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setBorder(BorderFactory.createEmptyBorder(18, 12, 8, 12));

        JLabel subtitulo = new JLabel("Consulta de produtos com status Vendido", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.add(titulo, BorderLayout.CENTER);
        cabecalho.add(subtitulo, BorderLayout.SOUTH);

        modelo = new DefaultTableModel(new Object[][]{},
                new String[]{"ID", "Produto", "Valor (R$)", "Status"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaVendas = new JTable(modelo);
        tabelaVendas.setRowHeight(26);
        tabelaVendas.setFont(new Font("Arial", Font.PLAIN, 13));
        tabelaVendas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabelaVendas.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(tabelaVendas);
        scroll.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        resumo = new JLabel("Carregando vendas...");
        resumo.setFont(new Font("Arial", Font.BOLD, 13));
        resumo.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 8));

        btnAtualizar = new JButton("Atualizar vendas");
        btnAtualizar.setToolTipText("Consultar novamente os produtos vendidos no banco");
        btnAtualizar.addActionListener(e -> carregarVendas());

        btnVoltar = new JButton("Voltar para produtos");
        btnVoltar.addActionListener(e -> dispose());

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        acoes.add(btnAtualizar);
        acoes.add(btnVoltar);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(resumo, BorderLayout.CENTER);
        rodape.add(acoes, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(cabecalho, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnAtualizar);
        carregarVendas();
    }

    /**
     * Busca no banco apenas os produtos vendidos e atualiza a tabela e o resumo.
     */
    private void carregarVendas() {
        modelo.setRowCount(0);
        try {
            ArrayList<ProdutosDTO> produtos = new ProdutosDAO().listarProdutosVendidos();
            int total = 0;
            for (ProdutosDTO produto : produtos) {
                int valor = produto.getValor() == null ? 0 : produto.getValor();
                total += valor;
                modelo.addRow(new Object[]{
                    produto.getId(), produto.getNome(), moeda.format(valor), produto.getStatus()
                });
            }
            resumo.setText("Produtos vendidos: " + produtos.size()
                    + "     |     Total registrado: " + moeda.format(total));
            if (produtos.isEmpty()) {
                resumo.setText("Nenhum produto com status Vendido foi encontrado.");
            }
        } catch (SQLException ex) {
            resumo.setText("Falha ao consultar as vendas.");
            JOptionPane.showMessageDialog(this,
                    "Nao foi possivel carregar as vendas. Verifique o MySQL e o arquivo db.properties.\n"
                    + "Detalhe: " + ex.getMessage(),
                    "Erro na consulta de vendas", JOptionPane.ERROR_MESSAGE);
        }
    }
}
