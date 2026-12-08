import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.ZoneId;
import java.util.*;

public class Main {
    private static ArrayList<Membro> membros = new ArrayList<>();
    private static Acervo acervo = new Acervo();
    private static ServicoEmprestimo servico = new ServicoEmprestimo();
    private static ArrayList<SalaEstudo> salas = new ArrayList<>();
    private static LocalDate hoje = LocalDate.now();
    // Data usada apenas para demonstrar atrasos e multas na interface.
    private static LocalDate dataReferencia = LocalDate.now();
    private static final DataRepository repositorio = new DataRepository("biblioteca.dat");
    private static JFrame janela;

    public static void main(String[] args) {
        carregar();
        SwingUtilities.invokeLater(() -> criarInterface());
    }
    private static void carregar() {
        DadosBiblioteca d = repositorio.carregar();
        if (d != null) { membros=d.membros; acervo=d.acervo; servico=d.servico; salas=d.salas; }
        // A data do sistema sempre acompanha o relogio do computador.
        hoje = LocalDate.now();
        dataReferencia = hoje;
        if (salas.isEmpty()) { salas.add(new SalaEstudo(1,4)); salas.add(new SalaEstudo(2,6)); salas.add(new SalaEstudo(3,8)); }
    }
    private static void salvar() {
        try { repositorio.salvar(new DadosBiblioteca(membros,acervo,servico,salas,hoje)); }
        catch(IOException e) { aviso("Falha ao salvar: " + e.getMessage()); }
    }
    private static void criarInterface() {
        janela = new JFrame("Biblioteca Comunitaria | Sistema de Gestao");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); janela.setSize(950,600); janela.setLocationRelativeTo(null);
        JPanel raiz = new JPanel(new BorderLayout(10,10)); raiz.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        JLabel titulo = new JLabel("Biblioteca Comunitaria", SwingConstants.LEFT); titulo.setFont(new Font("SansSerif",Font.BOLD,22));
        raiz.add(titulo,BorderLayout.NORTH);
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Resumo", painelResumo());
        abas.addTab("Membros", painelMembros());
        abas.addTab("Acervo", painelAcervo());
        abas.addTab("Emprestimos", painelEmprestimos());
        abas.addTab("Reservas", painelReservas());
        abas.addTab("Relatorios", painelRelatorios());
        raiz.add(abas,BorderLayout.CENTER);
        JButton salvar = new JButton("Salvar dados"); salvar.addActionListener(e -> {salvar(); aviso("Dados salvos.");});
        JLabel status = new JLabel("Data do sistema: " + hoje.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        JPanel rodape = new JPanel(new BorderLayout()); rodape.add(status,BorderLayout.WEST); rodape.add(salvar,BorderLayout.EAST);
        raiz.add(rodape,BorderLayout.SOUTH);
        janela.setContentPane(raiz); janela.setVisible(true);
    }
    private static JPanel painelResumo() {
        JPanel p = new JPanel(new GridLayout(0,1,8,8)); p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        p.add(new JLabel("Bem-vindo ao sistema de biblioteca."));
        p.add(new JLabel("Membros cadastrados: " + membros.size()));
        p.add(new JLabel("Itens no acervo: " + acervo.getItens().size()));
        long ativos = servico.getEmprestimos().stream().filter(Emprestimo::isAtivo).count();
        p.add(new JLabel("Emprestimos ativos: " + ativos));
        p.add(new JLabel("Salas de estudo: " + salas.size()));
        p.add(new JLabel("Use as abas para realizar operacoes. As alteracoes sao salvas automaticamente."));
        return p;
    }
    private static JPanel painelMembros() {
        JPanel p = new JPanel(new BorderLayout(8,8)); JTable tabela = new JTable(modelMembros()); p.add(new JScrollPane(tabela),BorderLayout.CENTER);
        JPanel b = new JPanel(); JButton novo=new JButton("Cadastrar"), editar=new JButton("Editar"), excluir=new JButton("Excluir"), atualizar=new JButton("Atualizar");
        novo.addActionListener(e -> { String id=campo("ID do membro:"); String nome=campo("Nome:"); String tel=campo("Telefone:"); if(id==null||nome==null||tel==null)return;
            try { int n=Integer.parseInt(id); if(buscarMembro(n)!=null) throw new Exception("ID ja existe."); membros.add(new Membro(n,nome,tel)); salvar(); tabela.setModel(modelMembros()); } catch(Exception ex){ aviso("Cadastro invalido: "+ex.getMessage()); }});
        editar.addActionListener(e -> {int row=tabela.getSelectedRow(); if(row<0){aviso("Selecione um membro.");return;} Membro m=membros.get(row); String nome=campo("Nome:",m.getNome()); String tel=campo("Telefone:",m.getTelefone()); if(nome!=null&&tel!=null){m.setNome(nome);m.setTelefone(tel);salvar();tabela.setModel(modelMembros());}});
        excluir.addActionListener(e -> {int row=tabela.getSelectedRow(); if(row<0){aviso("Selecione um membro.");return;} Membro m=membros.get(row); boolean emprestimoAtivo=servico.getEmprestimos().stream().anyMatch(x->x.isAtivo()&&x.getMembro().getId()==m.getId()); if(emprestimoAtivo){aviso("Nao pode excluir membro com emprestimo ativo.");return;} membros.remove(m);salvar();tabela.setModel(modelMembros());});
        atualizar.addActionListener(e->tabela.setModel(modelMembros())); b.add(novo);b.add(editar);b.add(excluir);b.add(atualizar);p.add(b,BorderLayout.SOUTH);return p;
    }
    private static DefaultTableModel modelMembros(){DefaultTableModel m=readonly("ID","Nome","Telefone");for(Membro x:membros)m.addRow(new Object[]{x.getId(),x.getNome(),x.getTelefone()});return m;}
    private static JPanel painelAcervo() {
        JPanel p=new JPanel(new BorderLayout(8,8)); JTable tabela=new JTable(modelItens());p.add(new JScrollPane(tabela),BorderLayout.CENTER); JPanel b=new JPanel();
        JButton cadastrar=new JButton("Cadastrar item"),buscar=new JButton("Buscar titulo"),excluir=new JButton("Excluir"),atualizar=new JButton("Atualizar");
        cadastrar.addActionListener(e->formItem(tabela));
        buscar.addActionListener(e->{String t=campo("Titulo para buscar:");if(t==null)return;ItemAcervo item=acervo.buscar(t);if(item==null)aviso("Nao encontrado.");else aviso(item.getCodigo()+" | "+item.tipo()+" | "+item.getTitulo()+" | "+(item.isDisponivel()?"Disponivel":"Emprestado"));});
        excluir.addActionListener(e->{int r=tabela.getSelectedRow();if(r<0){aviso("Selecione um item.");return;}int codigo=(int)tabela.getValueAt(r,0);if(acervo.remover(codigo)){salvar();tabela.setModel(modelItens());}else aviso("Item inexistente ou emprestado.");});
        atualizar.addActionListener(e->tabela.setModel(modelItens()));b.add(cadastrar);b.add(buscar);b.add(excluir);b.add(atualizar);p.add(b,BorderLayout.SOUTH);return p;
    }
    private static DefaultTableModel modelItens(){DefaultTableModel m=readonly("Codigo","Tipo","Titulo","Ano","Status","Reserva");for(ItemAcervo i:acervo.getItens())m.addRow(new Object[]{i.getCodigo(),i.tipo(),i.getTitulo(),i.anoPublicacao,i.isDisponivel()?"Disponivel":"Emprestado",i.getReservadoPor()==null?"-":i.getReservadoPor().getNome()});return m;}
    private static void formItem(JTable tabela){try{
        String[] tipos={"Livro","Revista","Midia"};String tipo=(String)JOptionPane.showInputDialog(janela,"Tipo:","Cadastro de item",JOptionPane.QUESTION_MESSAGE,null,tipos,tipos[0]);if(tipo==null)return;
        int cod=Integer.parseInt(campoObrigatorio("Codigo:"));String titulo=campoObrigatorio("Titulo:");int ano=Integer.parseInt(campoObrigatorio("Ano:"));ItemAcervo item;
        if(tipo.equals("Livro"))item=new Livro(cod,titulo,ano,campoObrigatorio("Autor:"),campoObrigatorio("ISBN:"));
        else if(tipo.equals("Revista"))item=new Revista(cod,titulo,ano,Integer.parseInt(campoObrigatorio("Edicao:")),campoObrigatorio("Editora:"));
        else item=new Midia(cod,titulo,ano,campoObrigatorio("Formato:"),Integer.parseInt(campoObrigatorio("Duracao (min):")));
        acervo.cadastrar(item);salvar();tabela.setModel(modelItens());
    }catch(Exception ex){aviso("Nao foi possivel cadastrar: "+ex.getMessage());}}
    private static JPanel painelEmprestimos(){
        JPanel p=new JPanel(new BorderLayout(8,8));
        JTable tabela=new JTable(modelEmprestimos());
        p.add(new JScrollPane(tabela),BorderLayout.CENTER);
        JPanel b=new JPanel();
        JButton emprestar=new JButton("Novo emprestimo"),devolver=new JButton("Devolver"),
                simular=new JButton("Escolher data para simular multa"),atual=new JButton("Voltar para data atual"),
                atualizar=new JButton("Atualizar");
        JLabel info=new JLabel(textoDataReferencia());

        emprestar.addActionListener(e->{
            try{
                Membro m=selecionarMembro(); if(m==null)return;
                ItemAcervo i=selecionarItem(); if(i==null)return;
                LocalDate prev=escolherData("Escolha a data prevista para devolucao", hoje.plusDays(7));
                if(prev==null)return;
                servico.emprestar(m,i,prev,hoje);
                salvar(); tabela.setModel(modelEmprestimos());
            }catch(Exception ex){aviso(ex.getMessage());}
        });
        devolver.addActionListener(e->{
            int r=tabela.getSelectedRow();
            if(r<0){aviso("Selecione emprestimo.");return;}
            try{
                servico.devolver(r+1,dataReferencia);
                salvar(); tabela.setModel(modelEmprestimos());
                aviso("Devolucao registrada usando a data de analise " + dataReferencia.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ".");
            }catch(Exception ex){aviso(ex.getMessage());}
        });
        simular.addActionListener(e->{
            LocalDate escolhida=escolherData("Escolha a data para calcular atrasos e multas", dataReferencia);
            if(escolhida!=null){dataReferencia=escolhida;info.setText(textoDataReferencia());tabela.setModel(modelEmprestimos());
                aviso("Calculo atualizado para " + dataReferencia.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ".");}
        });
        atual.addActionListener(e->{dataReferencia=LocalDate.now();info.setText(textoDataReferencia());tabela.setModel(modelEmprestimos());
            aviso("Data de analise restaurada para a data atual.");});
        atualizar.addActionListener(e->tabela.setModel(modelEmprestimos()));
        b.add(emprestar);b.add(devolver);b.add(simular);b.add(atual);b.add(atualizar);
        JPanel rodape=new JPanel(new BorderLayout());rodape.add(info,BorderLayout.NORTH);rodape.add(b,BorderLayout.SOUTH);
        p.add(rodape,BorderLayout.SOUTH);
        return p;
    }
    private static DefaultTableModel modelEmprestimos(){DefaultTableModel m=readonly("#","Membro","Item","Inicio","Prevista","Status","Atraso","Multa prevista");int n=0;for(Emprestimo e:servico.getEmprestimos()){n++;m.addRow(new Object[]{n,e.getMembro().getNome(),e.getItem().getTitulo(),e.getDataInicio(),e.getDataPrevista(),e.isAtivo()?"Ativo":"Devolvido",e.diasAtraso(dataReferencia),String.format("R$ %.2f",e.calcularMultaPrevista(dataReferencia))});}return m;}
    private static JPanel painelReservas(){
        JPanel p=new JPanel(new BorderLayout(8,8));
        JTable t=new JTable(modelSalas());
        p.add(new JScrollPane(t),BorderLayout.CENTER);
        JPanel b=new JPanel();
        JButton reservarSala=new JButton("Reservar sala"), cancelar=new JButton("Cancelar reserva"), refresh=new JButton("Atualizar");

        reservarSala.addActionListener(e->{
            try{
                Membro m=selecionarMembro();
                if(m==null)return;
                String[] op=salas.stream().map(x->"Sala "+x.getNumero()+" ("+x.getCapacidade()+")").toArray(String[]::new);
                if(op.length==0){aviso("Nenhuma sala cadastrada.");return;}
                String s=(String)JOptionPane.showInputDialog(janela,"Sala:","Reserva",JOptionPane.QUESTION_MESSAGE,null,op,op[0]);
                if(s==null)return;
                int idx=Integer.parseInt(s.split(" ")[1]);
                SalaEstudo sala=salas.stream().filter(x->x.getNumero()==idx).findFirst().orElse(null);
                if(sala==null)throw new RegraNegocioException("Sala nao encontrada.");
                sala.reservar(m);
                salvar();
                t.setModel(modelSalas());
                aviso("Sala reservada com sucesso.");
            }catch(Exception ex){aviso(ex.getMessage());}
        });

        cancelar.addActionListener(e->{
            String[] op=salas.stream().filter(x->x.getReservadoPor()!=null).map(x->"Sala "+x.getNumero()).toArray(String[]::new);
            if(op.length==0){aviso("Nao existem reservas de salas para cancelar.");return;}
            String s=(String)JOptionPane.showInputDialog(janela,"Sala:","Cancelar reserva",JOptionPane.QUESTION_MESSAGE,null,op,op[0]);
            if(s!=null){
                int num=Integer.parseInt(s.substring(5));
                salas.stream().filter(x->x.getNumero()==num).findFirst().ifPresent(SalaEstudo::cancelarReserva);
                salvar();
                t.setModel(modelSalas());
                aviso("Reserva de sala cancelada.");
            }
        });

        refresh.addActionListener(e->t.setModel(modelSalas()));
        b.add(reservarSala);
        b.add(cancelar);
        b.add(refresh);
        p.add(b,BorderLayout.SOUTH);
        return p;
    }
    private static DefaultTableModel modelSalas(){DefaultTableModel m=readonly("Sala","Capacidade","Status");for(SalaEstudo s:salas)m.addRow(new Object[]{s.getNumero(),s.getCapacidade(),s.getReservadoPor()==null?"Livre":"Reservada: "+s.getReservadoPor().getNome()});return m;}
    private static JPanel painelRelatorios(){JPanel p=new JPanel(new BorderLayout(8,8));JTable t=new JTable(modelRelatorio(false));p.add(new JScrollPane(t),BorderLayout.CENTER);JPanel b=new JPanel();JButton porData=new JButton("Ordenar por data"),porAtraso=new JButton("Ordenar por atraso");porData.addActionListener(e->t.setModel(modelRelatorio(false)));porAtraso.addActionListener(e->t.setModel(modelRelatorio(true)));b.add(porData);b.add(porAtraso);p.add(b,BorderLayout.SOUTH);return p;}
    private static DefaultTableModel modelRelatorio(boolean atraso){DefaultTableModel m=readonly("Membro","Item","Data","Prevista","Atraso (dias)");for(Emprestimo e:servico.relatorioOrdenado(atraso,dataReferencia))m.addRow(new Object[]{e.getMembro().getNome(),e.getItem().getTitulo(),e.getDataInicio(),e.getDataPrevista(),e.diasAtraso(dataReferencia)});return m;}
    private static Membro selecionarMembro(){if(membros.isEmpty()){aviso("Cadastre membros primeiro.");return null;}String[] op=membros.stream().map(x->x.getId()+" - "+x.getNome()).toArray(String[]::new);String s=(String)JOptionPane.showInputDialog(janela,"Membro:","Selecao",JOptionPane.QUESTION_MESSAGE,null,op,op[0]);if(s==null)return null;return membros.stream().filter(x->s.startsWith(x.getId()+" - ")).findFirst().orElse(null);}
    private static ItemAcervo selecionarItem(){if(acervo.getItens().isEmpty()){aviso("Cadastre itens primeiro.");return null;}String[] op=acervo.getItens().stream().map(x->x.getCodigo()+" - "+x.getTitulo()+" ("+x.tipo()+")").toArray(String[]::new);String s=(String)JOptionPane.showInputDialog(janela,"Item:","Selecao",JOptionPane.QUESTION_MESSAGE,null,op,op[0]);if(s==null)return null;int id=Integer.parseInt(s.split(" - ")[0]);return acervo.buscar(id);}
    private static String textoDataReferencia(){
        return "Data para calculo de atraso/multa: " + dataReferencia.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " (nao altera o relogio do computador)";
    }
    private static LocalDate escolherData(String mensagem, LocalDate inicial){
        Date dataInicial=Date.from(inicial.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner seletor=new JSpinner(new SpinnerDateModel(dataInicial,null,null,Calendar.DAY_OF_MONTH));
        seletor.setEditor(new JSpinner.DateEditor(seletor,"dd/MM/yyyy"));
        int opcao=JOptionPane.showConfirmDialog(janela,seletor,mensagem,JOptionPane.OK_CANCEL_OPTION,JOptionPane.QUESTION_MESSAGE);
        if(opcao!=JOptionPane.OK_OPTION)return null;
        Date selecionada=(Date)seletor.getValue();
        return selecionada.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
    private static DefaultTableModel readonly(String... col){return new DefaultTableModel(col,0){public boolean isCellEditable(int r,int c){return false;}};}
    private static String campo(String msg){return JOptionPane.showInputDialog(janela,msg);}
    private static String campo(String msg,String valor){return JOptionPane.showInputDialog(janela,msg,valor);}
    private static String campoObrigatorio(String msg){String x=campo(msg);if(x==null||x.trim().isEmpty())throw new IllegalArgumentException("Campo obrigatorio cancelado ou vazio.");return x.trim();}
    private static void aviso(String msg){JOptionPane.showMessageDialog(janela,msg,"Biblioteca",JOptionPane.INFORMATION_MESSAGE);}
    private static Membro buscarMembro(int id){for(Membro m:membros)if(m.getId()==id)return m;return null;}
}
