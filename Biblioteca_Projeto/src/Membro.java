import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

class Membro implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String nome, telefone;
    public Membro(int id, String nome, String telefone) { this.id = id; this.nome = nome; this.telefone = telefone; }
    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getTelefone() { return telefone; }
    public void setNome(String nome) { this.nome = nome; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public void exibir() { System.out.println("ID: " + id + " | Nome: " + nome + " | Telefone: " + telefone); }
}
