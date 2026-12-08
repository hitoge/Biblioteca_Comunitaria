import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

class DadosBiblioteca implements Serializable {
    private static final long serialVersionUID = 1L;
    ArrayList<Membro> membros;
    Acervo acervo;
    ServicoEmprestimo servico;
    ArrayList<SalaEstudo> salas;
    LocalDate dataSistema;
    DadosBiblioteca(ArrayList<Membro> membros, Acervo acervo, ServicoEmprestimo servico, ArrayList<SalaEstudo> salas, LocalDate data) {
        this.membros = membros; this.acervo = acervo; this.servico = servico; this.salas = salas; this.dataSistema = data;
    }
}
