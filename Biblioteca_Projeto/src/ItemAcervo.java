import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

abstract class ItemAcervo implements Reservavel, Serializable {
    private static final long serialVersionUID = 1L;
    protected int codigo;
    protected String titulo;
    protected int anoPublicacao;
    protected boolean disponivel = true;
    protected Membro reservadoPor;

    public ItemAcervo(int codigo, String titulo, int anoPublicacao) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.anoPublicacao = anoPublicacao;
    }

    public int getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public boolean isDisponivel() { return disponivel; }
    public Membro getReservadoPor() { return reservadoPor; }

    public abstract double calcularMulta(int dias);
    public abstract String tipo();

    @Override
    public void reservar(Membro m) throws RegraNegocioException {
        if (m == null) throw new RegraNegocioException("Membro inexistente.");
        if (!disponivel) throw new RegraNegocioException("Item indisponivel para reserva.");
        if (reservadoPor != null) throw new RegraNegocioException("Item ja reservado.");
        reservadoPor = m;
        System.out.println("Reserva registrada para " + m.getNome() + ".");
    }

    public void emprestar(Membro m) throws RegraNegocioException {
        if (!disponivel) throw new RegraNegocioException("Item indisponivel.");
        if (reservadoPor != null && reservadoPor.getId() != m.getId())
            throw new RegraNegocioException("Item reservado para outro membro.");
        disponivel = false;
        reservadoPor = null;
    }

    public void devolver() { disponivel = true; }

    public void cancelarReserva() { reservadoPor = null; }

    public void exibir() {
        System.out.println("Tipo: " + tipo());
        System.out.println("Codigo: " + codigo + " | Titulo: " + titulo);
        System.out.println("Ano de publicacao: " + anoPublicacao);
        System.out.println("Disponivel: " + (disponivel ? "Sim" : "Nao"));
        System.out.println("Reservado por: " + (reservadoPor == null ? "Ninguem" : reservadoPor.getNome()));
    }
}
