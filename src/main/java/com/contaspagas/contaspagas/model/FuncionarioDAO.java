package com.contaspagas.contaspagas.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) que gerencia a persistência da classe Funcionario
 * no banco de dados MySQL. Implementa CRUD completo e utiliza polimorfismo
 * para carregar subclasses (FuncionarioCLT / FuncionarioPJ) dinamicamente.
 */
public class FuncionarioDAO {

    /**
     * Insere um novo funcionário no banco de dados.
     * Identifica dinamicamente a subclasse (CLT/PJ) para salvar dados específicos.
     */
    public void salvar(Funcionario f) throws SQLException, ValorInvalidoException {
        String sql = "INSERT INTO funcionarios (nome, cpf_cnpj, tipo, salario_base, banco, agencia, conta, tipo_conta, horas_extras, plano_saude_desconto, cnpj) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, f.getNome());
            stmt.setString(2, f.getCpfCnpj());
            stmt.setString(3, f.getTipo());
            stmt.setDouble(4, f.getSalarioBase());
            
            // Composição: Dados Bancários
            stmt.setString(5, f.getDadosBancarios().getBanco());
            stmt.setString(6, f.getDadosBancarios().getAgencia());
            stmt.setString(7, f.getDadosBancarios().getConta());
            stmt.setString(8, f.getDadosBancarios().getTipoConta());
            
            // Dados específicos por subclasse (Polimorfismo / InstanceOf)
            if (f instanceof FuncionarioCLT clt) {
                stmt.setDouble(9, clt.getHorasExtras());
                stmt.setDouble(10, clt.getPlanoSaudeDesconto());
                stmt.setNull(11, java.sql.Types.VARCHAR);
            } else if (f instanceof FuncionarioPJ pj) {
                stmt.setDouble(9, 0.0);
                stmt.setDouble(10, 0.0);
                stmt.setString(11, pj.getCnpj());
            } else {
                stmt.setDouble(9, 0.0);
                stmt.setDouble(10, 0.0);
                stmt.setNull(11, java.sql.Types.VARCHAR);
            }
            
            stmt.executeUpdate();
            
            // Recupera o ID gerado pelo auto_increment do MySQL
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    f.setId(rs.getInt(1));
                }
            }
        }
    }

    /**
     * Atualiza um funcionário existente no banco de dados.
     */
    public void atualizar(Funcionario f) throws SQLException, ValorInvalidoException {
        String sql = "UPDATE funcionarios SET nome = ?, cpf_cnpj = ?, tipo = ?, salario_base = ?, banco = ?, agencia = ?, conta = ?, tipo_conta = ?, horas_extras = ?, plano_saude_desconto = ?, cnpj = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, f.getNome());
            stmt.setString(2, f.getCpfCnpj());
            stmt.setString(3, f.getTipo());
            stmt.setDouble(4, f.getSalarioBase());
            
            // Composição
            stmt.setString(5, f.getDadosBancarios().getBanco());
            stmt.setString(6, f.getDadosBancarios().getAgencia());
            stmt.setString(7, f.getDadosBancarios().getConta());
            stmt.setString(8, f.getDadosBancarios().getTipoConta());
            
            // Especificidades
            if (f instanceof FuncionarioCLT clt) {
                stmt.setDouble(9, clt.getHorasExtras());
                stmt.setDouble(10, clt.getPlanoSaudeDesconto());
                stmt.setNull(11, java.sql.Types.VARCHAR);
            } else if (f instanceof FuncionarioPJ pj) {
                stmt.setDouble(9, 0.0);
                stmt.setDouble(10, 0.0);
                stmt.setString(11, pj.getCnpj());
            } else {
                stmt.setDouble(9, 0.0);
                stmt.setDouble(10, 0.0);
                stmt.setNull(11, java.sql.Types.VARCHAR);
            }
            
            stmt.setInt(12, f.getId());
            stmt.executeUpdate();
        }
    }

    /**
     * Remove um funcionário pelo ID.
     */
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM funcionarios WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    /**
     * Lista todos os funcionários gravados no banco de dados.
     * Retorna uma lista genérica de Funcionario, demonstrando o POLIMORFISMO:
     * objetos diferentes (FuncionarioCLT e FuncionarioPJ) armazenados e tratados
     * por uma referência comum (List<Funcionario>).
     */
    public List<Funcionario> listarTodos() throws SQLException, ValorInvalidoException {
        List<Funcionario> lista = new ArrayList<>();
        String sql = "SELECT * FROM funcionarios ORDER BY nome ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                String cpfCnpj = rs.getString("cpf_cnpj");
                String tipo = rs.getString("tipo");
                double salarioBase = rs.getDouble("salario_base");
                
                // Reconstrói a Composição de Dados Bancários
                String banco = rs.getString("banco");
                String agencia = rs.getString("agencia");
                String conta = rs.getString("conta");
                String tipoConta = rs.getString("tipo_conta");
                DadosBancarios db = new DadosBancarios(banco, agencia, conta, tipoConta);
                
                Funcionario f;
                if ("CLT".equalsIgnoreCase(tipo)) {
                    double horasExtras = rs.getDouble("horas_extras");
                    double planoSaude = rs.getDouble("plano_saude_desconto");
                    f = new FuncionarioCLT(id, nome, cpfCnpj, salarioBase, db, horasExtras, planoSaude);
                } else {
                    f = new FuncionarioPJ(id, nome, cpfCnpj, salarioBase, db);
                }
                
                lista.add(f);
            }
        }
        return lista;
    }
}
