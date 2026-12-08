BIBLIOTECA COMUNITARIA - JAVA SWING

 membros do grupo: Marcio jose paixão filho,Rafael miranda
 
ESTRUTURA DO PROJETO
- Main.java: inicializacao e interface grafica do sistema.
- Membro.java: dados e operacoes do membro da biblioteca.
- ItemAcervo.java: classe base dos itens do acervo.
- Livro.java, Revista.java e Midia.java: tipos de itens.
- Acervo.java: cadastro, busca e remocao de itens.
- SalaEstudo.java: dados e reserva de salas.
- Emprestimo.java: dados e calculos de emprestimos e multas.
- ServicoEmprestimo.java: regras de emprestimo e devolucao.
- Reservavel.java: contrato para objetos que podem ser reservados.
- RegraNegocioException.java: excecao das regras de negocio.
- DadosBiblioteca.java: estrutura dos dados persistidos.
- DataRepository.java: leitura e gravacao do arquivo biblioteca.dat.

COMO IMPORTAR NO ECLIPSE
1. Extraia o ZIP.
2. No Eclipse, escolha File > Import > General > Existing Projects into Workspace se importar a pasta do projeto;
   ou crie um Java Project chamado BibliotecaSwing.
3. Copie todos os arquivos .java para a pasta src (sem criar package).
4. Se houver module-info.java, mantenha: requires java.desktop;
5. Execute Main.java com Run As > Java Application.

DATA E SALVAMENTO
A data usada pelo programa e obtida automaticamente com LocalDate.now(), usando o relogio do computador.
A data antiga eventualmente gravada nao e restaurada ao abrir o sistema.
Membros, acervo, emprestimos e reservas continuam sendo salvos em biblioteca.dat.

OBSERVACAO
O arquivo biblioteca.dat e criado automaticamente na pasta de execucao.


DEMONSTRAR MULTA POR ATRASO NA INTERFACE
1. Cadastre um membro na aba Membros.
2. Cadastre um item na aba Acervo.
3. Na aba Emprestimos, clique em Novo emprestimo e escolha o membro e o item.
4. Escolha a data prevista de devolucao no seletor de calendario. Ela deve ser futura em relacao ao dia real do computador.
5. Clique em Escolher data para simular multa e selecione uma data posterior a data prevista.
6. A tabela mostrara os dias de atraso e a multa prevista.
7. Para gravar a multa como valor final, selecione o emprestimo e clique em Devolver. A devolucao usara a data de simulacao selecionada.
8. Use Voltar para data atual para deixar a tela novamente com a data real do computador.

VALORES DE MULTA
- Livro: R$ 5,00 por dia de atraso.
- Revista: R$ 2,00 por dia de atraso.
- Midia: R$ 3,00 por dia de atraso.

A data de simulacao e apenas para demonstracao do calculo. Ela nao muda a data do Windows nem a data real de inicio do emprestimo.
