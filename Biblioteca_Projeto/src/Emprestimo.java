import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

class Emprestimo implements Serializable {
    private static final long serialVersionUID = 1L;
    private Membro membro;
    private ItemAcervo item;
    private LocalDate dataInicio, dataPrevista, dataDevolucao;
    private double valorMulta;
    private boolean ativo = true;

    public Emprestimo(Membro membro, ItemAcervo item, LocalDate inicio, LocalDate prevista) {
        this.membro = membro; this.item = item; this.dataInicio = inicio; this.dataPrevista = prevista;
    }
    public Membro getMembro() { return membro; }
    public ItemAcervo getItem() { return item; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataPrevista() { return dataPrevista; }
    public boolean isAtivo() { return ativo; }
    public long diasAtraso(LocalDate hoje) { return hoje.isAfter(dataPrevista) ? ChronoUnit.DAYS.between(dataPrevista, hoje) : 0; }
    public double calcularMultaTotal() { return valorMulta; }
    public double calcularMultaPrevista(LocalDate hoje) { return item.calcularMulta((int)diasAtraso(hoje)); }
    public void finalizar(LocalDate hoje) {
        dataDevolucao = hoje;
        valorMulta = item.calcularMulta((int)diasAtraso(hoje));
        ativo = false;
        item.devolver();
    }
    public void exibir(LocalDate hoje) {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        System.out.println("Membro: " + membro.getNome() + " | Item: " + item.getTitulo() + " (" + item.tipo() + ")");
        System.out.println("Inicio: " + dataInicio.format(f) + " | Prevista: " + dataPrevista.format(f));
        System.out.println("Status: " + (ativo ? "Ativo" : "Devolvido"));
        if (ativo) {
            long atraso = diasAtraso(hoje);
            System.out.println("Atraso: " + atraso + " dia(s) | Multa prevista: R$ " + String.format(Locale.US, "%.2f", calcularMultaPrevista(hoje)));
        } else {
            System.out.println("Devolucao: " + dataDevolucao.format(f) + " | Multa final: R$ " + String.format(Locale.US, "%.2f", valorMulta));
        }
        System.out.println("--------------------");
    }
}
