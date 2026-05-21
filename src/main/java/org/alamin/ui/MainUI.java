package org.alamin.ui;

import org.alamin.dao.ProductDAO;
import org.alamin.model.Product;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.List;

public class MainUI extends JFrame {

    // ── Light theme palette ──────────────────────────────────────────────────
    private static final Color BG_MAIN     = new Color(242, 245, 252);
    private static final Color BG_PANEL    = new Color(255, 255, 255);
    private static final Color BG_FORM     = new Color(250, 252, 255);
    private static final Color FG_TEXT     = new Color(22, 22, 32);
    private static final Color FG_LIGHT    = new Color(85, 92, 110);
    private static final Color ACCENT      = new Color(32, 90, 195);
    private static final Color FIELD_BG    = new Color(255, 255, 255);
    private static final Color FIELD_RO    = new Color(237, 240, 248);
    private static final Color FIELD_BORD  = new Color(182, 188, 210);
    private static final Color TABLE_BG    = new Color(255, 255, 255);
    private static final Color TABLE_ALT   = new Color(244, 247, 255);
    private static final Color TABLE_GRID  = new Color(212, 216, 232);
    private static final Color TABLE_SEL   = new Color(185, 215, 255);
    private static final Color TABLE_SEL_F = new Color(15, 20, 50);
    private static final Color HEADER_BG   = new Color(42, 82, 160);
    private static final Color TOPBAR_BG   = new Color(32, 76, 155);
    private static final Color BOTBAR_BG   = new Color(238, 241, 250);
    private static final Color BTN_SELL    = new Color(28, 142, 50);
    private static final Color BTN_CLEAR   = new Color(172, 92, 14);
    private static final Color BTN_CAT     = new Color(72, 42, 162);
    private static final Color BTN_EXPORT  = new Color(14, 122, 122);
    private static final Color BTN_EDIT    = new Color(32, 108, 192);
    private static final Color BTN_DELETE  = new Color(192, 32, 32);
    private static final Color BTN_LOGOUT  = new Color(105, 110, 128);
    private static final Color CLR_TOTAL   = new Color(22, 138, 48);
    private static final Color CLR_ERR     = new Color(195, 35, 35);

    private JTextField     productIdField, productNameField, unitField, priceField;
    private JLabel         totalLabel, grandTotalLabel;
    private JTable         table;
    private DefaultTableModel tableModel;
    private JButton        sellBtn, clearBtn, catalogBtn, exportBtn,
                           editSaleBtn, deleteSaleBtn, logoutBtn;

    private final String  role;
    private final String  username;
    private final boolean isAdmin;
    private final ProductDAO dao = new ProductDAO();

    private String  resolvedName  = "";
    private double  resolvedPrice = 0.0;
    private boolean productResolved = false;
    private boolean isLooking = false;

    public MainUI(String role, String username) {
        this.role    = role;
        this.username = username;
        this.isAdmin  = "ADMIN".equals(role);

        setTitle("Product Sales System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 740);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(920, 620));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_MAIN);
        root.add(buildTopBar(),    BorderLayout.NORTH);
        root.add(buildCenter(),    BorderLayout.CENTER);
        root.add(buildBottomBar(), BorderLayout.SOUTH);

        setContentPane(root);
        wireListeners();
        loadSales();
        setVisible(true);
    }

    // ── TOP BAR ──────────────────────────────────────────────────────────────

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(TOPBAR_BG);
        bar.setBorder(new EmptyBorder(13, 22, 13, 22));

        JLabel title = new JLabel("  Product Sales System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);

        JLabel user = new JLabel(username + "  (" + role + ")");
        user.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        user.setForeground(new Color(205, 222, 255));

        logoutBtn = btn("Logout", BTN_LOGOUT, 95, 33);
        right.add(user);
        right.add(logoutBtn);

        bar.add(title, BorderLayout.WEST);
        bar.add(right,  BorderLayout.EAST);
        return bar;
    }

    // ── CENTER ───────────────────────────────────────────────────────────────

    private JPanel buildCenter() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(BG_MAIN);
        p.setBorder(new EmptyBorder(12, 16, 6, 16));
        p.add(buildForm(),       BorderLayout.NORTH);
        p.add(buildSalesPanel(), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BG_FORM);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(FIELD_BORD, 1, true),
                "  Sale Entry",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), ACCENT),
            new EmptyBorder(10, 18, 12, 18)));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 9, 6, 9);
        g.fill   = GridBagConstraints.HORIZONTAL;

        // ── Label row ──
        g.gridy = 0;
        fmtLabel(form, g, 0, 0.65, "Product ID");
        fmtLabel(form, g, 1, 1.80, "Product Name");
        fmtLabel(form, g, 2, 0.52, "Quantity");
        fmtLabel(form, g, 3, 0.75, "Unit Price");
        fmtLabel(form, g, 4, 0.75, "Total");

        // ── Field row ──
        g.gridy = 1;

        g.gridx = 0; g.weightx = 0.65;
        productIdField = inputField(100);
        productIdField.setToolTipText("Type Product ID (e.g. P001) then press Enter or Tab");
        form.add(productIdField, g);

        g.gridx = 1; g.weightx = 1.80;
        productNameField = roField(170);
        form.add(productNameField, g);

        g.gridx = 2; g.weightx = 0.52;
        unitField = inputField(80);
        form.add(unitField, g);

        g.gridx = 3; g.weightx = 0.75;
        priceField = roField(100);
        form.add(priceField, g);

        g.gridx = 4; g.weightx = 0.75;
        totalLabel = new JLabel("0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        totalLabel.setForeground(CLR_TOTAL);
        form.add(totalLabel, g);

        // ── Button row ──
        g.gridy = 2; g.gridx = 0; g.gridwidth = 5;
        g.fill = GridBagConstraints.NONE; g.anchor = GridBagConstraints.CENTER;
        g.insets = new Insets(11, 9, 4, 9);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btns.setOpaque(false);

        sellBtn    = btn("Sell",                              BTN_SELL,   115, 38);
        clearBtn   = btn("Clear",                             BTN_CLEAR,  105, 38);
        catalogBtn = btn(isAdmin ? "Manage Catalog" : "View Catalog", BTN_CAT, 155, 38);

        btns.add(sellBtn);
        btns.add(clearBtn);
        btns.add(catalogBtn);

        if (isAdmin) {
            exportBtn = btn("Export CSV", BTN_EXPORT, 130, 38);
            btns.add(exportBtn);
        }

        form.add(btns, g);
        return form;
    }

    private JPanel buildSalesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setBackground(BG_MAIN);

        // Header: "Sales History" + admin action buttons
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_MAIN);

        JLabel lbl = new JLabel("  Sales History");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(FG_TEXT);
        header.add(lbl, BorderLayout.WEST);

        if (isAdmin) {
            JPanel adminBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            adminBtns.setOpaque(false);
            editSaleBtn   = btn("Edit Sale",   BTN_EDIT,   115, 32);
            deleteSaleBtn = btn("Delete Sale", BTN_DELETE, 125, 32);
            editSaleBtn  .setEnabled(false);
            deleteSaleBtn.setEnabled(false);
            adminBtns.add(editSaleBtn);
            adminBtns.add(deleteSaleBtn);
            header.add(adminBtns, BorderLayout.EAST);
        }

        panel.add(header, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(
            new String[]{"#", "Product ID", "Product Name", "Qty", "Unit Price", "Total", "Sold By", "Date & Time"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? TABLE_BG : TABLE_ALT);
                    c.setForeground(FG_TEXT);
                }
                return c;
            }
        };

        table.setBackground(TABLE_BG);
        table.setForeground(FG_TEXT);
        table.setGridColor(TABLE_GRID);
        table.setSelectionBackground(TABLE_SEL);
        table.setSelectionForeground(TABLE_SEL_F);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader hdr = table.getTableHeader();
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 14));
        hdr.setBackground(HEADER_BG);
        hdr.setForeground(Color.WHITE);
        hdr.setReorderingAllowed(false);
        hdr.setPreferredSize(new Dimension(0, 35));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);

        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(3).setCellRenderer(center);
        table.getColumnModel().getColumn(4).setCellRenderer(right);
        table.getColumnModel().getColumn(5).setCellRenderer(right);

        table.getColumnModel().getColumn(0).setPreferredWidth(42);
        table.getColumnModel().getColumn(1).setPreferredWidth(85);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(62);
        table.getColumnModel().getColumn(4).setPreferredWidth(88);
        table.getColumnModel().getColumn(5).setPreferredWidth(95);
        table.getColumnModel().getColumn(6).setPreferredWidth(108);
        table.getColumnModel().getColumn(7).setPreferredWidth(152);

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(TABLE_BG);
        sp.setBorder(BorderFactory.createLineBorder(FIELD_BORD));
        panel.add(sp, BorderLayout.CENTER);

        return panel;
    }

    // ── BOTTOM BAR ───────────────────────────────────────────────────────────

    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BOTBAR_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, FIELD_BORD),
            new EmptyBorder(10, 22, 10, 22)));

        grandTotalLabel = new JLabel("Grand Total:   $0.00");
        grandTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        grandTotalLabel.setForeground(CLR_TOTAL);

        JLabel status = new JLabel("•Sales Records-Made by Al-Amin");
        status.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        status.setForeground(FG_LIGHT);

        bar.add(grandTotalLabel, BorderLayout.WEST);
        bar.add(status,          BorderLayout.EAST);
        return bar;
    }

    // ── LISTENERS ────────────────────────────────────────────────────────────

    private void wireListeners() {
        sellBtn   .addActionListener(e -> sellProduct());
        clearBtn  .addActionListener(e -> clearFields());
        catalogBtn.addActionListener(e -> { if (isAdmin) showManageCatalog(); else showViewCatalog(); });
        logoutBtn .addActionListener(e -> logout());

        if (isAdmin) {
            exportBtn    .addActionListener(e -> exportCSV());
            editSaleBtn  .addActionListener(e -> editSale());
            deleteSaleBtn.addActionListener(e -> deleteSaleRecord());

            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    boolean sel = table.getSelectedRow() >= 0;
                    editSaleBtn  .setEnabled(sel);
                    deleteSaleBtn.setEnabled(sel);
                }
            });
        }

        // Reset when product ID is edited
        productIdField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { onIdChange(); }
            public void removeUpdate(DocumentEvent e) { onIdChange(); }
            public void changedUpdate(DocumentEvent e) { onIdChange(); }
        });

        productIdField.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { lookupProduct(); }
        });

        productIdField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    lookupProduct();
                    if (productResolved) unitField.requestFocus();
                }
            }
        });

        unitField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { calcTotal(); }
            public void removeUpdate(DocumentEvent e) { calcTotal(); }
            public void changedUpdate(DocumentEvent e) { calcTotal(); }
        });

        unitField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) sellProduct();
            }
        });
    }

    private void onIdChange() {
        if (isLooking) return;
        productResolved = false;
        resolvedName    = "";
        resolvedPrice   = 0.0;
        productNameField.setText("");
        productNameField.setForeground(FG_TEXT);
        priceField.setText("");
        totalLabel.setText("0.00");
    }

    // ── PRODUCT LOOKUP ───────────────────────────────────────────────────────

    private void lookupProduct() {
        String id = productIdField.getText().trim().toUpperCase();
        if (id.isEmpty()) return;

        isLooking = true;
        productIdField.setText(id);
        isLooking = false;

        String[] found = dao.getCatalogProduct(id);
        if (found != null) {
            resolvedName  = found[0];
            resolvedPrice = Double.parseDouble(found[1]);
            productResolved = true;
            productNameField.setForeground(FG_TEXT);
            productNameField.setText(resolvedName);
            priceField.setText(String.format("%.2f", resolvedPrice));
            calcTotal();
        } else {
            productResolved = false;
            resolvedName    = "";
            resolvedPrice   = 0.0;
            productNameField.setForeground(CLR_ERR);
            productNameField.setText("Not found");
            priceField.setText("");
            totalLabel.setText("0.00");
        }
    }

    private void calcTotal() {
        if (!productResolved) { totalLabel.setText("0.00"); return; }
        try {
            int unit = Integer.parseInt(unitField.getText().trim());
            totalLabel.setText(String.format("%.2f", unit * resolvedPrice));
        } catch (NumberFormatException e) {
            totalLabel.setText("0.00");
        }
    }

    // ── SELL ─────────────────────────────────────────────────────────────────

    private void sellProduct() {
        if (!productResolved) {
            lookupProduct();
            if (!productResolved) {
                err("Invalid Product ID. Enter a valid ID (e.g. P001) or use the Catalog button.");
                productIdField.requestFocus();
                return;
            }
        }

        String unitText = unitField.getText().trim();
        if (unitText.isEmpty()) { err("Please enter the quantity."); unitField.requestFocus(); return; }

        int unit;
        try {
            unit = Integer.parseInt(unitText);
            if (unit <= 0) { err("Quantity must be a positive number."); unitField.requestFocus(); return; }
        } catch (NumberFormatException ex) {
            err("Quantity must be a whole number."); unitField.requestFocus(); return;
        }

        double total = unit * resolvedPrice;
        String pid   = productIdField.getText().trim().toUpperCase();

        if (!showPreview(pid, resolvedName, unit, resolvedPrice, total)) return;

        Product p = new Product();
        p.setProductId  (pid);
        p.setProductName(resolvedName);
        p.setUnit       (unit);
        p.setPrice      (resolvedPrice);
        p.setSoldBy     (username);

        if (dao.addSale(p)) { clearFields(); loadSales(); }
        else err("Failed to record sale. Please try again.");
    }

    // ── PREVIEW DIALOG ───────────────────────────────────────────────────────

    private boolean showPreview(String pid, String name, int unit, double price, double total) {
        JDialog dlg = new JDialog(this, "Sale Preview", true);
        dlg.setSize(420, 360);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_PANEL);
        panel.setBorder(new EmptyBorder(22, 40, 22, 40));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);

        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.anchor = GridBagConstraints.CENTER;
        JLabel tit = new JLabel("Confirm Sale");
        tit.setFont(new Font("Segoe UI", Font.BOLD, 17));
        tit.setForeground(ACCENT);
        panel.add(tit, g);

        g.gridy = 1;
        JSeparator sep = new JSeparator();
        sep.setForeground(FIELD_BORD);
        sep.setPreferredSize(new Dimension(310, 1));
        panel.add(sep, g);

        g.gridwidth = 1; g.anchor = GridBagConstraints.WEST;
        String[][] rows = {
            {"Product ID",   pid},
            {"Product Name", name},
            {"Quantity",     String.valueOf(unit)},
            {"Unit Price",   String.format(" %.2f TK.", price)},
            {"Total",        String.format(" %.2f TK.", total)}
        };
        for (int i = 0; i < rows.length; i++) {
            g.gridy = i + 2; g.gridx = 0;
            JLabel key = new JLabel(rows[i][0] + " :");
            key.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            key.setForeground(FG_LIGHT);
            panel.add(key, g);

            g.gridx = 1;
            boolean last = i == rows.length - 1;
            JLabel val = new JLabel(rows[i][1]);
            val.setFont(new Font("Segoe UI", last ? Font.BOLD : Font.PLAIN, last ? 17 : 14));
            val.setForeground(last ? CLR_TOTAL : FG_TEXT);
            panel.add(val, g);
        }

        g.gridy = rows.length + 2; g.gridx = 0; g.gridwidth = 2;
        g.anchor = GridBagConstraints.CENTER;
        g.insets = new Insets(20, 8, 6, 8);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btns.setOpaque(false);

        boolean[] ok = {false};
        JButton confirm = btn("Confirm", BTN_SELL,   125, 38);
        JButton cancel  = btn("Cancel",  BTN_LOGOUT, 110, 38);
        confirm.addActionListener(e -> { ok[0] = true; dlg.dispose(); });
        cancel .addActionListener(e -> dlg.dispose());
        btns.add(confirm); btns.add(cancel);
        panel.add(btns, g);

        dlg.setContentPane(panel);
        dlg.setVisible(true);
        return ok[0];
    }

    // ── VIEW CATALOG (user) ───────────────────────────────────────────────────

    private void showViewCatalog() {
        JDialog dlg = new JDialog(this, "Product Catalog", false);
        dlg.setSize(460, 530);
        dlg.setLocationRelativeTo(this);

        DefaultTableModel m = catModel();
        refreshCatModel(m);

        JTable ct = catTable(m);
        ct.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && ct.getSelectedRow() >= 0) {
                int row = ct.getSelectedRow();
                isLooking = true;
                productIdField.setText((String) m.getValueAt(row, 0));
                isLooking = false;
                lookupProduct();
                unitField.requestFocus();
                dlg.dispose();
            }
        });

        JLabel hint = hint("Click a row to select that product");
        JPanel wrap = wrapPanel(hint, scrollPane(ct));
        dlg.setContentPane(wrap);
        dlg.setVisible(true);
    }

    // ── MANAGE CATALOG (admin) ────────────────────────────────────────────────

    private void showManageCatalog() {
        JDialog dlg = new JDialog(this, "Manage Product Catalog", true);
        dlg.setSize(540, 580);
        dlg.setLocationRelativeTo(this);

        DefaultTableModel m = catModel();
        refreshCatModel(m);
        JTable ct = catTable(m);
        ct.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton addBtn  = btn("Add",    BTN_SELL,   95, 33);
        JButton editBtn = btn("Edit",   BTN_EDIT,   95, 33);
        JButton delBtn  = btn("Delete", BTN_DELETE, 95, 33);
        editBtn.setEnabled(false);
        delBtn .setEnabled(false);

        ct.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean sel = ct.getSelectedRow() >= 0;
                editBtn.setEnabled(sel);
                delBtn .setEnabled(sel);
            }
        });

        Runnable reload = () -> refreshCatModel(m);

        addBtn.addActionListener(e -> {
            if (showCatForm(dlg, "", "", 0.0, false)) reload.run();
        });
        editBtn.addActionListener(e -> {
            int row = ct.getSelectedRow();
            if (row < 0) return;
            String pid  = (String) m.getValueAt(row, 0);
            String name = (String) m.getValueAt(row, 1);
            double p    = Double.parseDouble((String) m.getValueAt(row, 2));
            if (showCatForm(dlg, pid, name, p, true)) reload.run();
        });
        delBtn.addActionListener(e -> {
            int row = ct.getSelectedRow();
            if (row < 0) return;
            String pid  = (String) m.getValueAt(row, 0);
            String name = (String) m.getValueAt(row, 1);
            int c = JOptionPane.showConfirmDialog(dlg,
                "Delete \"" + name + "\" (" + pid + ") from catalog?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (c == JOptionPane.YES_OPTION) {
                if (dao.deleteCatalogProduct(pid)) reload.run();
                else err("Failed to delete catalog product.");
            }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(BG_MAIN);
        btnRow.add(addBtn); btnRow.add(editBtn); btnRow.add(delBtn);

        JPanel wrap = new JPanel(new BorderLayout(0, 8));
        wrap.setBackground(BG_MAIN);
        wrap.setBorder(new EmptyBorder(10, 10, 10, 10));
        wrap.add(btnRow,        BorderLayout.NORTH);
        wrap.add(scrollPane(ct), BorderLayout.CENTER);

        dlg.setContentPane(wrap);
        dlg.setVisible(true);
    }

    /** Returns true if a save occurred. */
    private boolean showCatForm(JDialog parent, String pid, String name, double price, boolean isEdit) {
        JDialog form = new JDialog(parent, isEdit ? "Edit Product" : "Add Product", true);
        form.setSize(360, 260);
        form.setLocationRelativeTo(parent);
        form.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_PANEL);
        panel.setBorder(new EmptyBorder(20, 28, 20, 28));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 7, 7, 7);
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        JTextField fId    = inputField(90);  fId   .setText(pid);
        JTextField fName  = inputField(170); fName .setText(name);
        JTextField fPrice = inputField(90);  fPrice.setText(price > 0 ? String.format("%.2f", price) : "");
        if (isEdit) fId.setEditable(false);

        Object[][] rows = {{"Product ID", fId}, {"Name", fName}, {"Price", fPrice}};
        for (int i = 0; i < rows.length; i++) {
            g.gridy = i; g.gridx = 0; g.weightx = 0;
            JLabel l = new JLabel((String) rows[i][0]);
            l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            l.setForeground(FG_TEXT);
            panel.add(l, g);
            g.gridx = 1; g.weightx = 1;
            panel.add((JTextField) rows[i][1], g);
        }

        boolean[] saved = {false};
        JButton save   = btn("Save",   BTN_SELL,   100, 36);
        JButton cancel = btn("Cancel", BTN_LOGOUT, 95,  36);

        save.addActionListener(e -> {
            String nId    = fId   .getText().trim().toUpperCase();
            String nName  = fName .getText().trim();
            String nPrice = fPrice.getText().trim();
            if (nId.isEmpty() || nName.isEmpty() || nPrice.isEmpty()) { err("All fields are required."); return; }
            double p;
            try { p = Double.parseDouble(nPrice); if (p < 0) { err("Price cannot be negative."); return; } }
            catch (NumberFormatException ex) { err("Invalid price."); return; }
            boolean ok = isEdit ? dao.updateCatalogProduct(nId, nName, p) : dao.addCatalogProduct(nId, nName, p);
            if (ok) { saved[0] = true; form.dispose(); }
            else err("Failed to save. Product ID may already exist.");
        });
        cancel.addActionListener(e -> form.dispose());

        g.gridy = 3; g.gridx = 0; g.gridwidth = 2;
        g.anchor = GridBagConstraints.CENTER; g.fill = GridBagConstraints.NONE;
        g.insets = new Insets(16, 7, 7, 7);
        JPanel brow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        brow.setOpaque(false);
        brow.add(save); brow.add(cancel);
        panel.add(brow, g);

        form.setContentPane(panel);
        form.setVisible(true);
        return saved[0];
    }

    // ── EDIT / DELETE SALE ────────────────────────────────────────────────────

    private void editSale() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        int    id      = (int)    tableModel.getValueAt(row, 0);
        String pname   = (String) tableModel.getValueAt(row, 2);
        int    curUnit = (int)    tableModel.getValueAt(row, 3);

        JDialog dlg = new JDialog(this, "Edit Sale", true);
        dlg.setSize(320, 220);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_PANEL);
        panel.setBorder(new EmptyBorder(20, 28, 20, 28));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 7, 7, 7);
        g.anchor = GridBagConstraints.WEST;
        g.fill   = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        JLabel pnLbl = new JLabel("Product: " + pname);
        pnLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pnLbl.setForeground(FG_TEXT);
        panel.add(pnLbl, g);

        g.gridy = 1; g.gridwidth = 1; g.gridx = 0; g.weightx = 0;
        JLabel ql = new JLabel("New Quantity:");
        ql.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        ql.setForeground(FG_TEXT);
        panel.add(ql, g);

        g.gridx = 1; g.weightx = 1;
        JTextField qf = inputField(90);
        qf.setText(String.valueOf(curUnit));
        panel.add(qf, g);

        boolean[] saved = {false};
        JButton save   = btn("Save",   BTN_SELL,   95, 36);
        JButton cancel = btn("Cancel", BTN_LOGOUT, 90, 36);

        save.addActionListener(e -> {
            try {
                int nUnit = Integer.parseInt(qf.getText().trim());
                if (nUnit <= 0) { err("Quantity must be positive."); return; }
                if (dao.updateSale(id, nUnit)) { saved[0] = true; dlg.dispose(); }
                else err("Failed to update sale.");
            } catch (NumberFormatException ex) { err("Invalid quantity."); }
        });
        cancel.addActionListener(e -> dlg.dispose());

        g.gridy = 2; g.gridx = 0; g.gridwidth = 2;
        g.anchor = GridBagConstraints.CENTER; g.fill = GridBagConstraints.NONE;
        g.insets = new Insets(16, 7, 7, 7);
        JPanel brow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        brow.setOpaque(false);
        brow.add(save); brow.add(cancel);
        panel.add(brow, g);

        dlg.setContentPane(panel);
        dlg.setVisible(true);
        if (saved[0]) loadSales();
    }

    private void deleteSaleRecord() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int    id    = (int)    tableModel.getValueAt(row, 0);
        String pname = (String) tableModel.getValueAt(row, 2);
        String date  = (String) tableModel.getValueAt(row, 7);
        int c = JOptionPane.showConfirmDialog(this,
            "Delete this sale record?\n\nProduct: " + pname + "\nDate: " + date,
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION) {
            if (dao.deleteSale(id)) loadSales();
            else err("Failed to delete sale record.");
        }
    }

    // ── EXPORT CSV ───────────────────────────────────────────────────────────

    private void exportCSV() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Export Sales to CSV");
        fc.setSelectedFile(new File("sales_export.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv"))
            file = new File(file.getAbsolutePath() + ".csv");

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("#,Product ID,Product Name,Qty,Unit Price,Total,Sold By,Date & Time");
            List<Product> sales = dao.getAllSales();
            for (Product p : sales) {
                pw.printf("%d,\"%s\",\"%s\",%d,%.2f,%.2f,\"%s\",\"%s\"%n",
                    p.getId(), csv(p.getProductId()), csv(p.getProductName()),
                    p.getUnit(), p.getPrice(), p.getTotal(),
                    csv(p.getSoldBy()), csv(p.getSoldAt()));
            }
            JOptionPane.showMessageDialog(this,
                "Exported " + sales.size() + " records to:\n" + file.getAbsolutePath(),
                "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            err("Export failed: " + e.getMessage());
        }
    }

    private String csv(String s) { return s == null ? "" : s.replace("\"", "\"\""); }

    // ── DATA LOADING ─────────────────────────────────────────────────────────

    private void loadSales() {
        tableModel.setRowCount(0);
        double grand = 0;
        for (Product p : dao.getAllSales()) {
            tableModel.addRow(new Object[]{
                p.getId(), p.getProductId(), p.getProductName(),
                p.getUnit(),
                String.format("%.2f", p.getPrice()),
                String.format("%.2f", p.getTotal()),
                p.getSoldBy(), p.getSoldAt()
            });
            grand += p.getTotal();
        }
        grandTotalLabel.setText("Grand Total:   " + String.format("%,.2f TK.", grand));
        if (isAdmin) { editSaleBtn.setEnabled(false); deleteSaleBtn.setEnabled(false); }
    }

    // ── UTILITIES ────────────────────────────────────────────────────────────

    private void clearFields() {
        isLooking = true; productIdField.setText(""); isLooking = false;
        productNameField.setText(""); productNameField.setForeground(FG_TEXT);
        unitField.setText(""); priceField.setText(""); totalLabel.setText("0.00");
        productResolved = false; resolvedName = ""; resolvedPrice = 0.0;
        table.clearSelection();
        productIdField.requestFocus();
    }

    private void logout() {
        int c = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) { new LoginUI(); dispose(); }
    }

    private void err(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ── CATALOG HELPER METHODS ────────────────────────────────────────────────

    private DefaultTableModel catModel() {
        return new DefaultTableModel(new String[]{"Product ID", "Name", "Price"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private void refreshCatModel(DefaultTableModel m) {
        m.setRowCount(0);
        for (String[] row : dao.getAllCatalogProducts())
            m.addRow(new Object[]{row[0], row[1], String.format("%.2f", Double.parseDouble(row[2]))});
    }

    private JTable catTable(DefaultTableModel m) {
        JTable t = new JTable(m) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) { c.setBackground(row % 2 == 0 ? TABLE_BG : TABLE_ALT); c.setForeground(FG_TEXT); }
                return c;
            }
        };
        t.setBackground(TABLE_BG); t.setForeground(FG_TEXT);
        t.setGridColor(TABLE_GRID);
        t.setSelectionBackground(TABLE_SEL); t.setSelectionForeground(TABLE_SEL_F);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        t.setRowHeight(28); t.setShowGrid(true);
        t.setIntercellSpacing(new Dimension(1, 1));

        JTableHeader hdr = t.getTableHeader();
        hdr.setBackground(HEADER_BG); hdr.setForeground(Color.WHITE);
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 14));
        hdr.setReorderingAllowed(false);
        hdr.setPreferredSize(new Dimension(0, 33));

        t.getColumnModel().getColumn(0).setPreferredWidth(85);
        t.getColumnModel().getColumn(1).setPreferredWidth(235);
        t.getColumnModel().getColumn(2).setPreferredWidth(85);
        return t;
    }

    private JScrollPane scrollPane(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.getViewport().setBackground(TABLE_BG);
        sp.setBorder(BorderFactory.createLineBorder(FIELD_BORD));
        return sp;
    }

    private JLabel hint(String text) {
        JLabel l = new JLabel("  " + text);
        l.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        l.setForeground(FG_LIGHT);
        l.setBorder(new EmptyBorder(5, 4, 5, 4));
        return l;
    }

    private JPanel wrapPanel(JLabel hint, JScrollPane sp) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(BG_MAIN);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(hint, BorderLayout.NORTH);
        p.add(sp,   BorderLayout.CENTER);
        return p;
    }

    // ── COMPONENT FACTORIES ──────────────────────────────────────────────────

    private void fmtLabel(JPanel p, GridBagConstraints g, int col, double weight, String text) {
        g.gridx = col; g.weightx = weight;
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(FG_LIGHT);
        p.add(l, g);
    }

    private JTextField inputField(int width) {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setBackground(FIELD_BG);
        f.setForeground(FG_TEXT);
        f.setCaretColor(FG_TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORD),
            BorderFactory.createEmptyBorder(5, 9, 5, 9)));
        f.setPreferredSize(new Dimension(width, 34));
        return f;
    }

    private JTextField roField(int width) {
        JTextField f = inputField(width);
        f.setEditable(false);
        f.setBackground(FIELD_RO);
        return f;
    }

    private JButton btn(String text, Color bg, int w, int h) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(w, h));
        return b;
    }
}
