import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

class ServicoEmprestimo implements Serializable {
    private static final long serialVersionUID = 1L;
    private ArrayList<Emprestimo> emprestimos = new ArrayList<>();
    public ArrayList<Emprestimo> getEmprestimos() { return emprestimos; }

    public void emprestar(Membro m, ItemAcervo item, LocalDate dataPrevista, LocalDate hoje) throws RegraNegocioException {
        int ativos = 0;
        for (Emprestimo e : emprestimos) if (e.isAtivo() && e.getMembro().getId() == m.getId()) ativos++;
        if (ativos >= 3) throw new RegraNegocioException("Limite de 3 emprestimos ativos por membro.");
        if (!dataPrevista.isAfter(hoje)) throw new RegraNegocioException("Data prevista precisa ser futura.");
        item.emprestar(m);
        emprestimos.add(new Emprestimo(m, item, hoje, dataPrevista));
        System.out.println("Emprestimo registrado!");
    }
    public void devolver(int numero, LocalDate hoje) throws RegraNegocioException {
        if (numero < 1 || numero > emprestimos.size()) throw new RegraNegocioException("Numero de emprestimo invalido.");
        Emprestimo e = emprestimos.get(numero - 1);
        if (!e.isAtivo()) throw new RegraNegocioException("Este emprestimo ja foi devolvido.");
        e.finalizar(hoje);
        System.out.println("Devolucao registrada. Multa: R$ " + String.format(Locale.US, "%.2f", e.calcularMultaTotal()));
    }
    public void listar(LocalDate hoje) {
        if (emprestimos.isEmpty()) { System.out.println("Nenhum emprestimo."); return; }
        for (int i = 0; i < emprestimos.size(); i++) {
            System.out.println("\nEmprestimo #" + (i + 1));
            emprestimos.get(i).exibir(hoje);
        }
    }
    public java.util.List<Emprestimo> relatorioOrdenado(boolean porAtraso, LocalDate hoje) {
        ArrayList<Emprestimo> copia = new ArrayList<>(emprestimos);
        if (porAtraso) copia.sort(Comparator.comparingLong((Emprestimo e) -> e.diasAtraso(hoje)).reversed());
        else copia.sort(Comparator.comparing(Emprestimo::getDataInicio));
        return copia;
    }
}
