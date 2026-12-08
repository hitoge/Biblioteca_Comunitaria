import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

class Revista extends ItemAcervo {
    private static final long serialVersionUID = 1L;
    private int edicao;
    private String editora;
    public Revista(int codigo, String titulo, int ano, int edicao, String editora) {
        super(codigo, titulo, ano); this.edicao = edicao; this.editora = editora;
    }
    public String tipo() { return "Revista"; }
    public double calcularMulta(int dias) { return Math.max(0, dias) * 2.00; }
    public void exibir() { super.exibir(); System.out.println("Edicao: " + edicao + " | Editora: " + editora); System.out.println("--------------------"); }
}
