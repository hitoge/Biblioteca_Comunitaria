import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

class Acervo implements Serializable {
    private static final long serialVersionUID = 1L;
    private ArrayList<ItemAcervo> itens = new ArrayList<>();
    public void cadastrar(ItemAcervo item) throws RegraNegocioException {
        if (buscar(item.getCodigo()) != null) throw new RegraNegocioException("Codigo ja cadastrado.");
        itens.add(item);
    }
    public ItemAcervo buscar(int codigo) {
        for (ItemAcervo i : itens) if (i.getCodigo() == codigo) return i;
        return null;
    }
    public ItemAcervo buscar(String titulo) {
        for (ItemAcervo i : itens) if (i.getTitulo().equalsIgnoreCase(titulo.trim())) return i;
        return null;
    }
    public ArrayList<ItemAcervo> getItens() { return itens; }
    public boolean remover(int codigo) {
        ItemAcervo item = buscar(codigo);
        if (item == null || !item.isDisponivel()) return false;
        return itens.remove(item);
    }
    public void listar() {
        if (itens.isEmpty()) { System.out.println("Acervo vazio."); return; }
        for (ItemAcervo i : itens) i.exibir();
    }
}
