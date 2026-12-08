import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

class Livro extends ItemAcervo {
    private static final long serialVersionUID = 1L;
    private String autor, isbn;
    public Livro(int codigo, String titulo, int ano, String autor, String isbn) {
        super(codigo, titulo, ano); this.autor = autor; this.isbn = isbn;
    }
    public String tipo() { return "Livro"; }
    public double calcularMulta(int dias) { return Math.max(0, dias) * 5.00; }
    public void exibir() { super.exibir(); System.out.println("Autor: " + autor + " | ISBN: " + isbn); System.out.println("--------------------"); }
}
