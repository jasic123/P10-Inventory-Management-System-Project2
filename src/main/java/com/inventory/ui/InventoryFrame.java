package com.inventory.ui;

import com.inventory.controller.InventoryController;
import com.inventory.model.Product;
import com.inventory.model.StockMovement;
import com.inventory.service.InventoryException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class InventoryFrame extends JFrame {
    private final InventoryController controller;
    private final ProductTableModel productModel = new ProductTableModel();
    private final MovementTableModel movementModel = new MovementTableModel();
    private final JTable productTable = new JTable(productModel);
    private final JTable movementTable = new JTable(movementModel);
    private final JTextField search = new JTextField(20);
    private final JCheckBox lowStockOnly = new JCheckBox("Low stock only");
    private final JButton editButton = new JButton("Edit product");
    private final JButton deleteButton = new JButton("Delete product");
    private final JButton stockInButton = new JButton("Stock in");
    private final JButton stockOutButton = new JButton("Stock out");

    public InventoryFrame(InventoryController controller) {
        super("Inventory Management System");
        this.controller = controller;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(920, 560));
        setSize(1080, 680);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", buildProductsPanel());
        tabs.addTab("Stock movement history", new JScrollPane(movementTable));
        setLayout(new BorderLayout(8, 8));
        add(new JLabel("  Inventory Management", JLabel.LEFT), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    private JPanel buildProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Search ID, name, or category:"));
        filters.add(search);
        filters.add(lowStockOnly);
        JButton refresh = new JButton("Refresh");
        filters.add(refresh);
        panel.add(filters, BorderLayout.NORTH);

        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setAutoCreateRowSorter(true);
        productTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) updateActionState();
        });
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add product");
        editButton.setToolTipText("Select a product in the table first");
        deleteButton.setToolTipText("Select a product in the table first");
        stockInButton.setToolTipText("Select a product in the table first");
        stockOutButton.setToolTipText("Select a product in the table first");
        actions.add(add);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(stockInButton);
        actions.add(stockOutButton);
        panel.add(actions, BorderLayout.SOUTH);

        refresh.addActionListener(event -> refreshProducts());
        add.addActionListener(event -> addProduct());
        editButton.addActionListener(event -> editProduct());
        deleteButton.addActionListener(event -> deleteProduct());
        stockInButton.addActionListener(event -> changeStock(true));
        stockOutButton.addActionListener(event -> changeStock(false));
        lowStockOnly.addActionListener(event -> refreshProducts());
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { refreshProducts(); }
            public void removeUpdate(DocumentEvent event) { refreshProducts(); }
            public void changedUpdate(DocumentEvent event) { refreshProducts(); }
        });
        updateActionState();
        return panel;
    }

    private void addProduct() {
        productForm(null, true);
    }

    private void editProduct() {
        Product selected = selectedProduct();
        if (selected == null) return;
        productForm(selected, false);
    }

    private void productForm(Product product, boolean adding) {
        JTextField name = new JTextField(product == null ? "" : product.getName());
        JTextField category = new JTextField(product == null ? "" : product.getCategory());
        JTextField price = new JTextField(product == null ? "" : product.getUnitPrice().toPlainString());
        JTextField quantity = new JTextField(product == null ? "0" : Integer.toString(product.getQuantity()));
        JTextField safety = new JTextField(product == null ? "0" : Integer.toString(product.getSafetyStock()));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Name")); form.add(name);
        form.add(new JLabel("Category")); form.add(category);
        form.add(new JLabel("Unit price")); form.add(price);
        if (adding) { form.add(new JLabel("Initial quantity")); form.add(quantity); }
        form.add(new JLabel("Safety stock")); form.add(safety);
        while (true) {
            int choice = JOptionPane.showConfirmDialog(this, form,
                    adding ? "Add product" : "Edit product", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) return;
            boolean succeeded = runAction(() -> {
                if (adding) controller.addProduct(name.getText(), category.getText(), price.getText(),
                        quantity.getText(), safety.getText());
                else controller.updateProduct(product.getId(), name.getText(), category.getText(),
                        price.getText(), safety.getText());
            }, adding ? "Product added." : "Product updated.");
            if (succeeded) return;
        }
    }

    private void deleteProduct() {
        Product selected = selectedProduct();
        if (selected == null) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete " + selected.getName() + "? Products with stock history cannot be deleted.",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            runAction(() -> controller.deleteProduct(selected.getId()), "Product deleted.");
        }
    }

    private void changeStock(boolean stockIn) {
        Product selected = selectedProduct();
        if (selected == null) return;
        JTextField quantity = new JTextField();
        JTextField note = new JTextField();
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Quantity")); form.add(quantity);
        form.add(new JLabel("Note (optional)")); form.add(note);
        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form,
                    stockIn ? "Stock in: " + selected.getName() : "Stock out: " + selected.getName(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) return;
            if (runAction(() -> {
                if (stockIn) controller.stockIn(selected.getId(), quantity.getText(), note.getText());
                else controller.stockOut(selected.getId(), quantity.getText(), note.getText());
            }, stockIn ? "Stock-in recorded." : "Stock-out recorded.")) return;
        }
    }

    private Product selectedProduct() {
        int viewRow = productTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a product first.", "No selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return productModel.get(productTable.convertRowIndexToModel(viewRow));
    }

    private boolean runAction(CheckedAction action, String successMessage) {
        try {
            action.run();
            refreshAll();
            JOptionPane.showMessageDialog(this, successMessage, "Completed",
                    JOptionPane.INFORMATION_MESSAGE);
            return true;
        } catch (InventoryException | RuntimeException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Operation failed",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void refreshAll() {
        refreshProducts();
        try { movementModel.setRows(controller.movements()); }
        catch (RuntimeException exception) { showError(exception); }
    }

    private void refreshProducts() {
        try {
            String keyword = search.getText().trim().toLowerCase(java.util.Locale.ROOT);
            List<Product> rows = lowStockOnly.isSelected()
                    ? controller.lowStock()
                    : keyword.isEmpty() ? controller.products() : controller.search(keyword);
            if (!keyword.isEmpty()) {
                rows = rows.stream().filter(product -> product.getId().toLowerCase(java.util.Locale.ROOT).contains(keyword)
                        || product.getName().toLowerCase(java.util.Locale.ROOT).contains(keyword)
                        || product.getCategory().toLowerCase(java.util.Locale.ROOT).contains(keyword)).toList();
            }
            productModel.setRows(rows);
            updateActionState();
        } catch (RuntimeException exception) { showError(exception); }
    }

    private void updateActionState() {
        boolean hasSelection = productTable.getSelectedRow() >= 0;
        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
        stockInButton.setEnabled(hasSelection);
        stockOutButton.setEnabled(hasSelection);
    }

    private void showError(Exception exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(), "Unable to load data",
                JOptionPane.ERROR_MESSAGE);
    }

    @FunctionalInterface
    private interface CheckedAction { void run() throws InventoryException; }

    private static final class ProductTableModel extends AbstractTableModel {
        private final String[] columns = {"ID", "Name", "Category", "Unit price", "Quantity", "Safety stock", "Status"};
        private List<Product> rows = new ArrayList<>();
        void setRows(List<Product> rows) { this.rows = new ArrayList<>(rows); fireTableDataChanged(); }
        Product get(int row) { return rows.get(row); }
        public int getRowCount() { return rows.size(); }
        public int getColumnCount() { return columns.length; }
        public String getColumnName(int column) { return columns[column]; }
        public Object getValueAt(int row, int column) {
            Product p = rows.get(row);
            return switch (column) {
                case 0 -> p.getId(); case 1 -> p.getName(); case 2 -> p.getCategory();
                case 3 -> p.getUnitPrice(); case 4 -> p.getQuantity(); case 5 -> p.getSafetyStock();
                default -> p.isLowStock() ? "LOW STOCK" : "OK";
            };
        }
    }

    private static final class MovementTableModel extends AbstractTableModel {
        private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        private final String[] columns = {"Time", "Product ID", "Type", "Quantity", "Note"};
        private List<StockMovement> rows = new ArrayList<>();
        void setRows(List<StockMovement> rows) { this.rows = new ArrayList<>(rows); fireTableDataChanged(); }
        public int getRowCount() { return rows.size(); }
        public int getColumnCount() { return columns.length; }
        public String getColumnName(int column) { return columns[column]; }
        public Object getValueAt(int row, int column) {
            StockMovement m = rows.get(row);
            return switch (column) {
                case 0 -> m.getTimestamp().format(FORMAT); case 1 -> m.getProductId();
                case 2 -> m.getType(); case 3 -> m.getQuantity(); default -> m.getNote();
            };
        }
    }
}
