package com.contaspagas.contaspagas.view;

import com.contaspagas.contaspagas.controller.PayrollController;
import com.contaspagas.contaspagas.model.Funcionario;
import com.contaspagas.contaspagas.model.FuncionarioCLT;
import com.contaspagas.contaspagas.model.FuncionarioPJ;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Interface Gráfica da aplicação (View) que estende JFrame.
 * Representa a interface visual para o usuário.
 * 
 * DIRETRIZ ESTRITA DE ARQUITETURA:
 * Esta classe NÃO contém lógica de negócios nos eventos de clique. Todos os eventos
 * apenas delegam a ação para o Controller. Fornece métodos de acesso (getters/setters)
 * para que o controlador leia as entradas e atualize os componentes visuais.
 */
public class PayrollViewJFrame extends JFrame {
    
    private PayrollController controller;

    // Componentes do Formulário
    private JTextField txtId;
    private JTextField txtNome;
    private JTextField txtCpfCnpj;
    private JTextField txtSalarioBase;
    private JComboBox<String> cbTipo;
    
    // Componentes de Dados Bancários (Composição)
    private JTextField txtBanco;
    private JTextField txtAgencia;
    private JTextField txtConta;
    private JComboBox<String> cbTipoConta;

    // Componentes CLT Específicos
    private JTextField txtHorasExtras;
    private JTextField txtPlanoSaude;

    // Tabela e Área de Relatório
    private JTable tblFuncionarios;
    private DefaultTableModel tableModel;
    private JTextArea txtRelatorio;

    // Botões
    private JButton btnSalvar;
    private JButton btnExcluir;
    private JButton btnLimpar;
    private JButton btnCalcular;

    public PayrollViewJFrame() {
        super("Payroll System - Folha de Pagamento MVC");
        initComponents();
        toggleSpecificFields();
    }

    /**
     * Define a instância do controlador associado a esta View.
     */
    public void setController(PayrollController controller) {
        this.controller = controller;
    }

    /**
     * Inicializa todos os componentes gráficos da interface Swing,
     * organizando-os em layouts elegantes.
     */
    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- PAINEL CABEÇALHO (Top Panel) ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(41, 57, 85)); // Azul escuro premium
        pnlHeader.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel lblTitle = new JLabel("SISTEMA DE FOLHA DE PAGAMENTO");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        
        JLabel lblSubtitle = new JLabel("Arquitetura MVC - Programação Orientada a Objetos Avançada (Java SE)");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(180, 195, 220));
        
        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSubtitle, BorderLayout.SOUTH);
        add(pnlHeader, BorderLayout.NORTH);

        // --- PAINEL ESQUERDO: FORMULÁRIO (Form Panel) ---
        JPanel pnlFormScrollContainer = new JPanel(new BorderLayout());
        pnlFormScrollContainer.setPreferredSize(new Dimension(380, 0));
        pnlFormScrollContainer.setBorder(new EmptyBorder(0, 10, 10, 0));

        JPanel pnlForm = new JPanel();
        pnlForm.setLayout(new BoxLayout(pnlForm, BoxLayout.Y_AXIS));

        // Seção 1: Dados Gerais
        JPanel pnlDadosGerais = new JPanel(new GridBagLayout());
        pnlDadosGerais.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Dados Gerais do Funcionário", 
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), new Color(41, 57, 85)));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);
        
        // Campo ID (Apenas Leitura)
        gbc.gridx = 0; gbc.gridy = 0;
        pnlDadosGerais.add(new JLabel("ID (Banco):"), gbc);
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        pnlDadosGerais.add(txtId, gbc);

        // Nome
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        pnlDadosGerais.add(new JLabel("Nome Completo:"), gbc);
        txtNome = new JTextField();
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        pnlDadosGerais.add(txtNome, gbc);

        // CPF / CNPJ
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        pnlDadosGerais.add(new JLabel("CPF / CNPJ:"), gbc);
        txtCpfCnpj = new JTextField();
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0;
        pnlDadosGerais.add(txtCpfCnpj, gbc);

        // Regime de Contratação
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        pnlDadosGerais.add(new JLabel("Regime/Tipo:"), gbc);
        cbTipo = new JComboBox<>(new String[]{"CLT", "PJ"});
        cbTipo.addActionListener(e -> toggleSpecificFields());
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1.0;
        pnlDadosGerais.add(cbTipo, gbc);

        // Salário Base / Contrato
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        pnlDadosGerais.add(new JLabel("Salário Base (R$):"), gbc);
        txtSalarioBase = new JTextField();
        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 1.0;
        pnlDadosGerais.add(txtSalarioBase, gbc);

        pnlForm.add(pnlDadosGerais);
        pnlForm.add(Box.createVerticalStrut(10));

        // Seção 2: Dados Bancários (Composição)
        JPanel pnlBancario = new JPanel(new GridBagLayout());
        pnlBancario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Dados Bancários (Composição)", 
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), new Color(41, 57, 85)));

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        pnlBancario.add(new JLabel("Banco:"), gbc);
        txtBanco = new JTextField();
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        pnlBancario.add(txtBanco, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        pnlBancario.add(new JLabel("Agência:"), gbc);
        txtAgencia = new JTextField();
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        pnlBancario.add(txtAgencia, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        pnlBancario.add(new JLabel("Conta:"), gbc);
        txtConta = new JTextField();
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0;
        pnlBancario.add(txtConta, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        pnlBancario.add(new JLabel("Tipo Conta:"), gbc);
        cbTipoConta = new JComboBox<>(new String[]{"Corrente", "Poupança", "Salário"});
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1.0;
        pnlBancario.add(cbTipoConta, gbc);

        pnlForm.add(pnlBancario);
        pnlForm.add(Box.createVerticalStrut(10));

        // Seção 3: Variáveis Específicas por Regime (CLT)
        JPanel pnlEspecifico = new JPanel(new GridBagLayout());
        pnlEspecifico.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Dados Específicos Regime CLT", 
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), new Color(41, 57, 85)));

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        pnlEspecifico.add(new JLabel("Horas Extras (h):"), gbc);
        txtHorasExtras = new JTextField();
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        pnlEspecifico.add(txtHorasExtras, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        pnlEspecifico.add(new JLabel("Plano de Saúde (R$):"), gbc);
        txtPlanoSaude = new JTextField();
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        pnlEspecifico.add(txtPlanoSaude, gbc);

        pnlForm.add(pnlEspecifico);
        pnlForm.add(Box.createVerticalGlue());

        JScrollPane scrollForm = new JScrollPane(pnlForm);
        scrollForm.setBorder(null);
        pnlFormScrollContainer.add(scrollForm, BorderLayout.CENTER);
        add(pnlFormScrollContainer, BorderLayout.WEST);

        // --- PAINEL DIREITO: TABELA E RELATÓRIO (Table and Output Panels) ---
        JPanel pnlRight = new JPanel(new GridLayout(2, 1, 10, 10));
        pnlRight.setBorder(new EmptyBorder(0, 0, 10, 10));

        // Painel Superior Direito: Tabela
        JPanel pnlTabelaContainer = new JPanel(new BorderLayout());
        pnlTabelaContainer.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Funcionários Cadastrados no Banco MySQL", 
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), new Color(41, 57, 85)));

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nome", "CPF/CNPJ", "Regime", "Salário Base"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Células não editáveis diretamente na tabela
            }
        };
        
        tblFuncionarios = new JTable(tableModel);
        tblFuncionarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // Evento de seleção da tabela: carrega o funcionário nos campos
        tblFuncionarios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblFuncionarios.getSelectedRow() != -1) {
                if (controller != null) {
                    controller.carregarFuncionarioSelecionadoParaFormulario();
                }
            }
        });

        JScrollPane scrollTabela = new JScrollPane(tblFuncionarios);
        pnlTabelaContainer.add(scrollTabela, BorderLayout.CENTER);
        pnlRight.add(pnlTabelaContainer);

        // Painel Inferior Direito: Relatório (Holerites)
        JPanel pnlRelatorioContainer = new JPanel(new BorderLayout());
        pnlRelatorioContainer.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Demonstrativos de Pagamento Calculados (Polimorfismo)", 
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), new Color(41, 57, 85)));

        txtRelatorio = new JTextArea();
        txtRelatorio.setEditable(false);
        txtRelatorio.setFont(new Font("Consolas", Font.PLAIN, 12)); // Fonte monoespaçada para relatórios alinhados
        txtRelatorio.setBackground(new Color(248, 249, 250));
        
        JScrollPane scrollRelatorio = new JScrollPane(txtRelatorio);
        pnlRelatorioContainer.add(scrollRelatorio, BorderLayout.CENTER);
        pnlRight.add(pnlRelatorioContainer);

        add(pnlRight, BorderLayout.CENTER);

        // --- PAINEL INFERIOR: BOTÕES DE AÇÃO (Control/Button Panel) ---
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        pnlButtons.setBackground(new Color(235, 240, 248));
        pnlButtons.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        btnLimpar = new JButton("Limpar Campos");
        btnLimpar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnLimpar.addActionListener(e -> {
            if (controller != null) {
                controller.limparCampos();
            }
        });

        btnExcluir = new JButton("Excluir Selecionado");
        btnExcluir.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnExcluir.setForeground(new Color(160, 40, 40));
        btnExcluir.addActionListener(e -> {
            if (controller != null) {
                controller.excluirFuncionario();
            }
        });

        btnSalvar = new JButton("Salvar Funcionário");
        btnSalvar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSalvar.addActionListener(e -> {
            if (controller != null) {
                controller.salvarFuncionario();
            }
        });

        btnCalcular = new JButton("Processar Folha de Pagamento");
        btnCalcular.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCalcular.setBackground(new Color(41, 85, 57));
        btnCalcular.setForeground(Color.WHITE);
        btnCalcular.addActionListener(e -> {
            if (controller != null) {
                controller.calcularFolhaPagamento();
            }
        });

        pnlButtons.add(btnLimpar);
        pnlButtons.add(btnExcluir);
        pnlButtons.add(btnSalvar);
        pnlButtons.add(btnCalcular);
        add(pnlButtons, BorderLayout.SOUTH);
    }

    /**
     * Habilita ou desabilita campos com base no tipo de funcionário selecionado.
     * PJ não possui Horas Extras nem Plano de Saúde.
     */
    private void toggleSpecificFields() {
        boolean isCLT = "CLT".equals(cbTipo.getSelectedItem());
        txtHorasExtras.setEnabled(isCLT);
        txtPlanoSaude.setEnabled(isCLT);
        
        if (!isCLT) {
            txtHorasExtras.setText("0.0");
            txtPlanoSaude.setText("0.0");
            txtHorasExtras.setBackground(new Color(230, 230, 230));
            txtPlanoSaude.setBackground(new Color(230, 230, 230));
        } else {
            txtHorasExtras.setBackground(Color.WHITE);
            txtPlanoSaude.setBackground(Color.WHITE);
        }
    }

    // --- MÉTODOS DE ACESSO AOS DADOS DO FORMULÁRIO (GETTERS) ---

    public String getIdSelecionado() {
        return txtId.getText();
    }

    public String getNomeInput() {
        return txtNome.getText();
    }

    public String getCpfCnpjInput() {
        return txtCpfCnpj.getText();
    }

    public String getTipoFuncionarioSelecionado() {
        return (String) cbTipo.getSelectedItem();
    }

    public double getSalarioBaseInput() {
        String valorStr = txtSalarioBase.getText().trim();
        return valorStr.isEmpty() ? 0.0 : Double.parseDouble(valorStr.replace(",", "."));
    }

    public String getBancoInput() {
        return txtBanco.getText();
    }

    public String getAgenciaInput() {
        return txtAgencia.getText();
    }

    public String getContaInput() {
        return txtConta.getText();
    }

    public String getTipoContaSelecionado() {
        return (String) cbTipoConta.getSelectedItem();
    }

    public double getHorasExtrasInput() {
        String valorStr = txtHorasExtras.getText().trim();
        return valorStr.isEmpty() ? 0.0 : Double.parseDouble(valorStr.replace(",", "."));
    }

    public double getPlanoSaudeInput() {
        String valorStr = txtPlanoSaude.getText().trim();
        return valorStr.isEmpty() ? 0.0 : Double.parseDouble(valorStr.replace(",", "."));
    }

    /**
     * Retorna o ID do funcionário atualmente selecionado na tabela.
     * Retorna -1 se nenhuma linha estiver selecionada.
     */
    public int getIdFuncionarioSelecionadoNaTabela() {
        int row = tblFuncionarios.getSelectedRow();
        if (row == -1) {
            return -1;
        }
        return (int) tblFuncionarios.getValueAt(row, 0);
    }

    // --- MÉTODOS DE ESCRITA / MUDANÇA DE ESTADO VISUAL (SETTERS) ---

    /**
     * Preenche os campos do formulário com os dados de um objeto Funcionário carregado.
     */
    public void preencherCamposFormulario(Funcionario f) {
        txtId.setText(String.valueOf(f.getId()));
        txtNome.setText(f.getNome());
        txtCpfCnpj.setText(f.getCpfCnpj());
        txtSalarioBase.setText(String.valueOf(f.getSalarioBase()));
        
        txtBanco.setText(f.getDadosBancarios().getBanco());
        txtAgencia.setText(f.getDadosBancarios().getAgencia());
        txtConta.setText(f.getDadosBancarios().getConta());
        cbTipoConta.setSelectedItem(f.getDadosBancarios().getTipoConta());
        
        if (f instanceof FuncionarioCLT clt) {
            cbTipo.setSelectedItem("CLT");
            txtHorasExtras.setText(String.valueOf(clt.getHorasExtras()));
            txtPlanoSaude.setText(String.valueOf(clt.getPlanoSaudeDesconto()));
        } else if (f instanceof FuncionarioPJ pj) {
            cbTipo.setSelectedItem("PJ");
            txtHorasExtras.setText("0.0");
            txtPlanoSaude.setText("0.0");
        }
        toggleSpecificFields();
    }

    /**
     * Limpa o formulário de cadastro.
     */
    public void limparCamposFormulario() {
        txtId.setText("");
        txtNome.setText("");
        txtCpfCnpj.setText("");
        txtSalarioBase.setText("");
        cbTipo.setSelectedIndex(0);
        
        txtBanco.setText("");
        txtAgencia.setText("");
        txtConta.setText("");
        cbTipoConta.setSelectedIndex(0);
        
        txtHorasExtras.setText("");
        txtPlanoSaude.setText("");
        
        tblFuncionarios.clearSelection();
        toggleSpecificFields();
    }

    /**
     * Atualiza a tabela JTable com a lista de funcionários cadastrados.
     */
    public void atualizarTabela(List<Funcionario> lista) {
        tableModel.setRowCount(0); // Limpa linhas atuais
        for (Funcionario f : lista) {
            tableModel.addRow(new Object[]{
                f.getId(),
                f.getNome(),
                f.getCpfCnpj(),
                f.getTipo(),
                String.format("R$ %,.2f", f.getSalarioBase())
            });
        }
    }

    /**
     * Escreve o relatório gerado na área de texto.
     */
    public void setRelatorioFolha(String relatorio) {
        txtRelatorio.setText(relatorio);
    }

    /**
     * Exibe um popup modal contendo uma mensagem de sucesso ou erro.
     */
    public void exibirMensagem(String mensagem, boolean isErro) {
        JOptionPane.showMessageDialog(this, mensagem, 
                isErro ? "Erro no Sistema" : "Sucesso", 
                isErro ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }
}
