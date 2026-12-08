import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

class DataRepository {
    private final String arquivo;
    DataRepository(String arquivo) { this.arquivo = arquivo; }
    DadosBiblioteca carregar() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(arquivo))) {
            return (DadosBiblioteca) in.readObject();
        } catch (Exception ex) { return null; }
    }
    void salvar(DadosBiblioteca dados) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(arquivo))) {
            out.writeObject(dados);
        }
    }
}
