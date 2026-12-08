import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

class Midia extends ItemAcervo {
    private static final long serialVersionUID = 1L;
    private String formato;
    private int duracaoMin;
    public Midia(int codigo, String titulo, int ano, String formato, int duracaoMin) {
        super(codigo, titulo, ano); this.formato = formato; this.duracaoMin = duracaoMin;
    }
    public String tipo() { return "Midia"; }
    public double calcularMulta(int dias) { return Math.max(0, dias) * 3.00; }
    public void exibir() { super.exibir(); System.out.println("Formato: " + formato + " | Duracao: " + duracaoMin + " min"); System.out.println("--------------------"); }
}
