package org.BdTurmaATrab;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class App {

    public static void main(String[] args) {

        // Cadastro dos telefones
        Telefone telefone = new Telefone();
        telefone.setDDD(42);
        telefone.setNumero(12345678);
        telefone.setTipo("Aparelho móvel");

        Telefone telefone2 = new Telefone();
        telefone2.setDDD(42);
        telefone2.setNumero(87654321);
        telefone2.setTipo("Telefone fixo");

        // Cadastro do endereço
        Endereco endereco = new Endereco(
            "Rua Exemplo",
            100,
            "Centro",
            "Guarapuava"
        );

        // Cadastro do cliente
        Cliente c1 = new Cliente();
        c1.setNome("Cliente Exemplo");
        c1.setData_nascimento("01/01/2000");
        c1.setSexo("Masculino");
        c1.setCpf("00000000000");
        c1.setEndereco(endereco);

        // Associação dos telefones ao cliente
        telefone.setCliente(c1);
        telefone2.setCliente(c1);

        List<Telefone> telefones = new ArrayList<>();
        telefones.add(telefone);
        telefones.add(telefone2);

        c1.setTelefones(telefones);

        // Cadastro da venda
        Venda venda = new Venda();
        venda.setCliente(c1);
        venda.setCodigo("ZC25792");

        // Cadastro do primeiro produto
        Produto produto = new Produto();
        produto.setCodigo("SBA62NZ2Y6I7O");
        produto.setDescricao("Cadeira");
        produto.setValor(78.00);
        produto.setVenda(venda);

        // Cadastro do segundo produto
        Produto produto2 = new Produto();
        produto2.setCodigo("VN56L2TY42H1X");
        produto2.setDescricao("Headset");
        produto2.setValor(92.00);
        produto2.setVenda(venda);

        // Associação dos produtos à venda
        List<Produto> produtos = new ArrayList<>();
        produtos.add(produto);
        produtos.add(produto2);

        venda.setProdutos(produtos);

        // Cálculo do valor total
        double valorTotal = 0.0;

        for (Produto p : produtos) {
            valorTotal += p.getValor();
        }

        venda.setValorTotal(valorTotal);

        // Configuração da senha do banco de dados
        String senha = System.getenv("DB_PASSWORD");

        if (senha == null || senha.trim().isEmpty()) {
            throw new IllegalStateException(
                "A variável DB_PASSWORD não foi configurada."
            );
        }

        // Configuração do Hibernate
        @SuppressWarnings("deprecation")
        SessionFactory sessionFactory = new Configuration()
                .configure()
                .setProperty("hibernate.connection.password", senha)
                .buildSessionFactory();

        try {
            Session session = sessionFactory.openSession();
            Transaction tx = null;

            try {
                tx = session.beginTransaction();

                session.save(endereco);
                session.save(c1);
                session.save(venda);

                tx.commit();

                System.out.printf(
                    "Venda cadastrada com sucesso! Total: R$ %.2f%n",
                    venda.getValorTotal()
                );

            } catch (RuntimeException e) {
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }

                throw e;

            } finally {
                session.close();
            }

        } finally {
            sessionFactory.close();
        }
    }
}
