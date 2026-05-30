package com.contaspagas.contaspagas.controller;

import com.contaspagas.contaspagas.model.*;
import com.contaspagas.contaspagas.view.PayrollViewJFrame;
import java.sql.SQLException;
import java.util.List;

/**
 * Classe controladora (Controller) do padrão de arquitetura MVC.
 * É responsável por responder às interações do usuário na interface gráfica (View),
 * realizar a conversão e orquestração de dados, invocar as regras de negócio do Model,
 * interagir com o DAO e atualizar a View com os resultados obtidos.
 */
public class PayrollController {
    private final PayrollViewJFrame view;
    private final FuncionarioDAO dao;

    public PayrollController(PayrollViewJFrame view) {
        this.view = view;
        this.dao = new FuncionarioDAO();
    }

    /**
     * Inicializa o controlador: preenche a tabela de funcionários
     * e limpa os campos da View.
     */
    public void inicializar() {
        carregarFuncionariosNaTabela();
        limparCampos();
    }

    /**
     * Carrega a lista polimórfica de funcionários do banco de dados e 
     * atualiza a tabela da View.
     */
    public void carregarFuncionariosNaTabela() {
        try {
            List<Funcionario> lista = dao.listarTodos();
            view.atualizarTabela(lista);
        } catch (SQLException e) {
            view.exibirMensagem("Erro de banco de dados ao listar funcionários:\n" + e.getMessage(), true);
        } catch (ValorInvalidoException e) {
            view.exibirMensagem("Erro de validação ao carregar dados do banco:\n" + e.getMessage(), true);
        }
    }

    /**
     * Salva ou atualiza um funcionário. Recupera os dados digitados na View,
     * realiza a validação de regras de negócios através do encapsulamento no Model,
     * e persiste via DAO.
     */
    public void salvarFuncionario() {
        try {
            // Captura os dados gerais da View
            String nome = view.getNomeInput();
            String cpfCnpj = view.getCpfCnpjInput();
            double salarioBase = view.getSalarioBaseInput();
            String tipo = view.getTipoFuncionarioSelecionado();

            // Captura os dados da Composição (Dados Bancários)
            String banco = view.getBancoInput();
            String agencia = view.getAgenciaInput();
            String conta = view.getContaInput();
            String tipoConta = view.getTipoContaSelecionado();

            // Instancia a Composição
            DadosBancarios db = new DadosBancarios(banco, agencia, conta, tipoConta);

            // Cria o objeto Funcionario correspondente (CLT ou PJ)
            Funcionario f;
            if ("CLT".equalsIgnoreCase(tipo)) {
                double horasExtras = view.getHorasExtrasInput();
                double planoSaude = view.getPlanoSaudeInput();
                f = new FuncionarioCLT(0, nome, cpfCnpj, salarioBase, db, horasExtras, planoSaude);
            } else {
                f = new FuncionarioPJ(0, nome, cpfCnpj, salarioBase, db);
            }

            // Se a View tiver um ID selecionado/carregado, trata-se de edição
            String idString = view.getIdSelecionado();
            if (idString != null && !idString.isEmpty()) {
                int id = Integer.parseInt(idString);
                f.setId(id);
                dao.atualizar(f);
                view.exibirMensagem("Funcionário atualizado com sucesso no banco MySQL!", false);
            } else {
                dao.salvar(f);
                view.exibirMensagem("Funcionário cadastrado e salvo com sucesso no banco MySQL!", false);
            }

            // Atualiza tela
            carregarFuncionariosNaTabela();
            limparCampos();

        } catch (NumberFormatException e) {
            view.exibirMensagem("Erro de Formato: Certifique-se de preencher valores numéricos válidos nos campos de salário, horas extras e plano de saúde.", true);
        } catch (ValorInvalidoException e) {
            // Trata as regras de negócio violadas (Exceção customizada)
            view.exibirMensagem("Regra de Negócio Violada:\n" + e.getMessage(), true);
        } catch (SQLException e) {
            view.exibirMensagem("Erro no Banco de Dados (MySQL):\n" + e.getMessage(), true);
        }
    }

    /**
     * Exclui o funcionário atualmente selecionado na tabela da View.
     */
    public void excluirFuncionario() {
        int id = view.getIdFuncionarioSelecionadoNaTabela();
        if (id == -1) {
            view.exibirMensagem("Por favor, selecione um funcionário na tabela para excluí-lo.", true);
            return;
        }

        try {
            dao.excluir(id);
            view.exibirMensagem("Funcionário excluído com sucesso!", false);
            carregarFuncionariosNaTabela();
            limparCampos();
        } catch (SQLException e) {
            view.exibirMensagem("Erro ao excluir do MySQL:\n" + e.getMessage(), true);
        }
    }

    /**
     * Gera o relatório da folha de pagamento.
     * Esta rotina demonstra de forma magistral o POLIMORFISMO:
     * O loop itera sobre objetos do tipo 'Funcionario' genéricos, mas invoca
     * o método 'calcularSalarioLiquido()' e 'calcularImposto()' adequados de cada
     * subclasse (CLT ou PJ), além de demonstrar o uso do Strategy para os descontos.
     */
    public void calcularFolhaPagamento() {
        try {
            List<Funcionario> funcionarios = dao.listarTodos();
            if (funcionarios.isEmpty()) {
                view.setRelatorioFolha("Nenhum funcionário cadastrado no banco de dados.");
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("=================================================================\n");
            sb.append("             DEMONSTRATIVO DE FOLHA DE PAGAMENTO (PAYROLL)        \n");
            sb.append("=================================================================\n\n");

            double totalBruto = 0.0;
            double totalImpostos = 0.0;
            double totalLiquido = 0.0;

            for (Funcionario f : funcionarios) {
                double bruto = f.calcularSalarioBruto();     // Polimorfismo
                double imposto = f.calcularImposto();        // Polimorfismo + Strategy
                double liquido = f.calcularSalarioLiquido(); // Polimorfismo
                
                totalBruto += bruto;
                totalImpostos += imposto;
                totalLiquido += liquido;

                sb.append(String.format("ID: %03d | Nome: %-25s | Tipo: %3s\n", f.getId(), f.getNome(), f.getTipo()));
                sb.append(String.format("   Regime Fiscal: %s\n", f.getTipo()));
                sb.append(String.format("   Dados Bancários: %s\n", f.getDadosBancarios().toString())); // Composição
                
                if (f instanceof FuncionarioCLT clt) {
                    sb.append(String.format("   Salário Base: R$ %,.2f | H.Extras: %.1f hs | Plano de Saúde: R$ %,.2f\n", 
                            clt.getSalarioBase(), clt.getHorasExtras(), clt.getPlanoSaudeDesconto()));
                } else if (f instanceof FuncionarioPJ pj) {
                    sb.append(String.format("   Valor do Contrato (Base): R$ %,.2f | CNPJ: %s\n", 
                            pj.getSalarioBase(), pj.getCnpj()));
                }

                sb.append(String.format("   -> Vencimento Bruto:   R$ %,.2f\n", bruto));
                sb.append(String.format("   -> Impostos Retidos:  R$ %,.2f\n", imposto));
                if (f instanceof FuncionarioCLT clt) {
                    sb.append(String.format("   -> Outros Descontos:  R$ %,.2f (Saúde)\n", clt.getPlanoSaudeDesconto()));
                }
                sb.append(String.format("   => SALÁRIO LÍQUIDO:    R$ %,.2f\n", liquido));
                sb.append("-----------------------------------------------------------------\n");
            }

            sb.append("\n=================================================================\n");
            sb.append("                         RESUMO DA FOLHA                         \n");
            sb.append("=================================================================\n");
            sb.append(String.format("Total Vencimentos Brutos: R$ %,.2f\n", totalBruto));
            sb.append(String.format("Total Impostos Retidos:   R$ %,.2f\n", totalImpostos));
            sb.append(String.format("Total Líquido a Pagar:    R$ %,.2f\n", totalLiquido));
            sb.append("=================================================================\n");

            view.setRelatorioFolha(sb.toString());

        } catch (SQLException | ValorInvalidoException e) {
            view.exibirMensagem("Erro ao processar folha de pagamento:\n" + e.getMessage(), true);
        }
    }

    /**
     * Carrega no formulário os dados do funcionário selecionado na tabela para possibilitar a edição.
     */
    public void carregarFuncionarioSelecionadoParaFormulario() {
        int id = view.getIdFuncionarioSelecionadoNaTabela();
        if (id == -1) return;

        try {
            List<Funcionario> lista = dao.listarTodos();
            for (Funcionario f : lista) {
                if (f.getId() == id) {
                    view.preencherCamposFormulario(f);
                    break;
                }
            }
        } catch (SQLException | ValorInvalidoException e) {
            view.exibirMensagem("Erro ao carregar dados do funcionário:\n" + e.getMessage(), true);
        }
    }

    /**
     * Limpa os campos da View para o estado padrão.
     */
    public void limparCampos() {
        view.limparCamposFormulario();
    }
}
