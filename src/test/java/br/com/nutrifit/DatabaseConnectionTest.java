package br.com.nutrifit;

import br.com.nutrifit.repository.*;
import br.com.nutrifit.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
public class DatabaseConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PlanoAlimentarRepository planoAlimentarRepository;

    @Autowired
    private RefeicaoRepository refeicaoRepository;

    @Autowired
    private TreinoRepository treinoRepository;

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private MetaRepository metaRepository;

    // Injeção dos Serviços
    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PlanoAlimentarService planoAlimentarService;

    @Autowired
    private RefeicaoService refeicaoService;

    @Autowired
    private TreinoService treinoService;

    @Autowired
    private AgendamentoService agendamentoService;

    @Autowired
    private MetaService metaService;

    @Test
    void testConnection() {
        assertNotNull(dataSource, "O DataSource não foi inicializado!");
        assertNotNull(usuarioService, "O UsuarioService não foi inicializado!");
        assertNotNull(planoAlimentarService, "O PlanoAlimentarService não foi inicializado!");
        assertNotNull(refeicaoService, "O RefeicaoService não foi inicializado!");
        assertNotNull(treinoService, "O TreinoService não foi inicializado!");
        assertNotNull(agendamentoService, "O AgendamentoService não foi inicializado!");
        assertNotNull(metaService, "O MetaService não foi inicializado!");

        try (Connection connection = dataSource.getConnection()) {
            assertNotNull(connection, "Não foi possível obter uma conexão com o banco de dados!");
            assertFalse(connection.isClosed(), "A conexão com o banco de dados está fechada!");

            DatabaseMetaData metaData = connection.getMetaData();

            System.out.println("\n");
            System.out.println("======================================================================");
            System.out.println(" ✅ CONEXÃO COM O BANCO DE DADOS CONCLUÍDA COM SUCESSO!");
            System.out.println("======================================================================");
            System.out.println(" 🟢 Banco de Dados: " + metaData.getDatabaseProductName());
            System.out.println(" 🟢 Versão do Banco: " + metaData.getDatabaseProductVersion());
            System.out.println(" 🟢 Driver JDBC:     " + metaData.getDriverName());
            System.out.println(" 🟢 URL de Conexão:  " + metaData.getURL());
            System.out.println(" 🟢 Usuário Ativo:   " + metaData.getUserName());
            System.out.println("======================================================================");
            System.out.println(" 📊 VERIFICAÇÃO DOS REPOSITÓRIOS DO SISTEMA (CONTAGEM DE REGISTROS):");
            System.out.println("======================================================================");
            System.out.println(" 👥 Usuários Cadastrados:        " + usuarioRepository.count());
            System.out.println(" 🥗 Planos Alimentares:           " + planoAlimentarRepository.count());
            System.out.println(" 🍎 Refeições Cadastradas:       " + refeicaoRepository.count());
            System.out.println(" 🏋️ Treinos Cadastrados:          " + treinoRepository.count());
            System.out.println(" 📅 Agendamentos Realizados:     " + agendamentoRepository.count());
            System.out.println(" 🎯 Metas de Clientes:           " + metaRepository.count());
            System.out.println("======================================================================");
            System.out.println(" ⚙️  STATUS DA CAMADA DE SERVIÇOS (SERVICE LAYER):");
            System.out.println("======================================================================");
            System.out.println(" 🟢 UsuarioService:              OK");
            System.out.println(" 🟢 PlanoAlimentarService:       OK");
            System.out.println(" 🟢 RefeicaoService:             OK");
            System.out.println(" 🟢 TreinoService:               OK");
            System.out.println(" 🟢 AgendamentoService:          OK");
            System.out.println(" 🟢 MetaService:                 OK");
            System.out.println("======================================================================");
            System.out.println("\n");

        } catch (SQLException e) {
            System.err.println("\n❌ FALHA AO CONECTAR NO BANCO DE DADOS: " + e.getMessage());
            throw new RuntimeException("Erro ao conectar no banco de dados", e);
        }
    }
}
