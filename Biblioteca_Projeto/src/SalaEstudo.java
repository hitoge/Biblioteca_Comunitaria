import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

class SalaEstudo implements Reservavel, Serializable {
    private static final long serialVersionUID = 1L;
    private int numero, capacidade;
    private Membro reservadoPor;
    public SalaEstudo(int numero, int capacidade) { this.numero = numero; this.capacidade = capacidade; }
    public int getNumero() { return numero; }
    public int getCapacidade() { return capacidade; }
    public Membro getReservadoPor() { return reservadoPor; }
    public void reservar(Membro m) throws RegraNegocioException {
        if (m == null) throw new RegraNegocioException("Membro inexistente.");
        if (reservadoPor != null) throw new RegraNegocioException("Sala ja reservada.");
        reservadoPor = m;
        System.out.println("Sala " + numero + " reservada para " + m.getNome() + ".");
    }
    public void cancelarReserva() { reservadoPor = null; }
    public void exibir() {
        System.out.println("Sala " + numero + " | Capacidade: " + capacidade +
            " | Status: " + (reservadoPor == null ? "Livre" : "Reservada para " + reservadoPor.getNome()));
    }
}
