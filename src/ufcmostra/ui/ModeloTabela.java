package ufcmostra.ui;

import javax.swing.table.DefaultTableModel;

/* Modelo de tabela somente leitura; os tipos opcionais definem a ordenação por coluna. */
final class ModeloTabela extends DefaultTableModel {

    private final Class<?>[] tipos;

    ModeloTabela(String[] colunas, Class<?>... tipos) {
        super(colunas, 0);
        this.tipos = tipos;
    }

    @Override
    public boolean isCellEditable(int linha, int coluna) {
        return false;
    }

    @Override
    public Class<?> getColumnClass(int coluna) {
        return coluna < tipos.length ? tipos[coluna] : Object.class;
    }
}
