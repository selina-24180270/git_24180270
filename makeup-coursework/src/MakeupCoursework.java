import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;


public class MakeupCoursework {
    JScrollPane scrollPane;
    JTable table;

   
    String connectionUrl = System.getenv("DB_URL") != null
            ? System.getenv("DB_URL")
            : "jdbc:sqlserver://localhost;"
            + "DatabaseName=makeupdb;encrypt=true;"
            + "trustServerCertificate=true;user=sa;password=somepassword";

    private static final String[] CATEGORIES = {
        "Червило", "Спирала", "Фон дьо тен", "Сенки", "Руж",
        "Молив за очи", "Озаряваща пудра", "Лак за нокти"
    };

    
    public JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menu = new JMenu("Файл");
        menu.setMnemonic(KeyEvent.VK_F);

        JMenuItem menuItem = new JMenuItem("Изход", KeyEvent.VK_X);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        
        menu = new JMenu("Данни");
        menu.setMnemonic(KeyEvent.VK_D);

        menuItem = new JMenuItem("Добавяне на продукт (INSERT)", KeyEvent.VK_N);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createNew();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Редактиране на ред (UPDATE)", KeyEvent.VK_E);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editRow();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Изтриване на ред (DELETE)", KeyEvent.VK_D);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRow();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Обнови таблицата (SELECT)", KeyEvent.VK_R);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        return menuBar;
    }

    
    public Container createContentPane() {
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(true);

        table = new JTable(selectData());
        table.setPreferredScrollableViewportSize(new Dimension(800, 300));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        scrollPane = new JScrollPane(table);

        contentPane.add(scrollPane, BorderLayout.CENTER);
        return contentPane;
    }

    
    private TableModel selectData() {
        try (
            Connection conn = DriverManager.getConnection(connectionUrl);
            Statement stmt = conn.createStatement();
        ) {
            String strSelect = "select * from makeup order by id";
            ResultSet rset = stmt.executeQuery(strSelect);

            Vector<String> columnNames = new Vector<>();
            columnNames.add("ID");
            columnNames.add("Марка");
            columnNames.add("Продукт");
            columnNames.add("Категория");
            columnNames.add("Нюанс");
            columnNames.add("Цена (€)");
            columnNames.add("Оценка (1-5)");
            columnNames.add("Срок на годност");

            Vector<Vector<String>> data = new Vector<>();

            while (rset.next()) {
                Vector<String> currentRow = new Vector<>();
                currentRow.add(rset.getInt("id") + "");
                currentRow.add(rset.getString("brand"));
                currentRow.add(rset.getString("productname"));
                currentRow.add(rset.getString("category"));
                String shade = rset.getString("shade");
                currentRow.add(shade == null ? "" : shade);
                currentRow.add(rset.getBigDecimal("price") + "");
                currentRow.add(rset.getInt("rating") + "");
                currentRow.add(rset.getDate("expirydate").toString());
                data.add(currentRow);
            }

            return new DefaultTableModel(data, columnNames) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return null;
    }

    private void refreshTable() {
        table.setModel(selectData());
    }

    private void createNew() {
        showForm(false);
    }

    private void editRow() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(scrollPane, "Изберете ред от таблицата.");
            return;
        }
        showForm(true);
    }

    private void showForm(final boolean edit) {
        final JFrame frame = new JFrame(edit ? "Редактиране на продукт" : "Нов продукт");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        final JTextField tfBrand = new JTextField(15);
        final JTextField tfName = new JTextField(20);
        final JComboBox<String> cbCategory = new JComboBox<>(CATEGORIES);
        final JTextField tfShade = new JTextField(15);
        final JTextField tfPrice = new JTextField(6);
        final JTextField tfRating = new JTextField(2);
        final JTextField tfExpiry = new JTextField("2027-12-31", 8);

        int id = -1;
        if (edit) {
            int row = table.convertRowIndexToModel(table.getSelectedRow());
            TableModel m = table.getModel();
            id = Integer.parseInt(m.getValueAt(row, 0).toString());
            tfBrand.setText(m.getValueAt(row, 1).toString());
            tfName.setText(m.getValueAt(row, 2).toString());
            cbCategory.setSelectedItem(m.getValueAt(row, 3).toString());
            tfShade.setText(m.getValueAt(row, 4).toString());
            tfPrice.setText(m.getValueAt(row, 5).toString());
            tfRating.setText(m.getValueAt(row, 6).toString());
            tfExpiry.setText(m.getValueAt(row, 7).toString());
        }
        final int editId = id;

        JPanel contentPane = new JPanel(new FlowLayout());
        contentPane.add(new JLabel("Марка"));
        contentPane.add(tfBrand);
        contentPane.add(new JLabel("Продукт"));
        contentPane.add(tfName);
        contentPane.add(new JLabel("Категория"));
        contentPane.add(cbCategory);
        contentPane.add(new JLabel("Нюанс"));
        contentPane.add(tfShade);
        contentPane.add(new JLabel("Цена"));
        contentPane.add(tfPrice);
        contentPane.add(new JLabel("Оценка (1-5)"));
        contentPane.add(tfRating);
        contentPane.add(new JLabel("Годен до (гггг-мм-дд)"));
        contentPane.add(tfExpiry);

        JButton bSave = new JButton(edit ? "Запази промените" : "Добави");
        bSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    boolean ok;
                    if (edit) {
                        ok = updateData(editId, tfBrand.getText(), tfName.getText(),
                                cbCategory.getSelectedItem().toString(), tfShade.getText(),
                                new BigDecimal(tfPrice.getText().trim()),
                                Integer.parseInt(tfRating.getText().trim()),
                                java.sql.Date.valueOf(tfExpiry.getText().trim()));
                    } else {
                        ok = insertData(tfBrand.getText(), tfName.getText(),
                                cbCategory.getSelectedItem().toString(), tfShade.getText(),
                                new BigDecimal(tfPrice.getText().trim()),
                                Integer.parseInt(tfRating.getText().trim()),
                                java.sql.Date.valueOf(tfExpiry.getText().trim()));
                    }
                    if (ok) {
                        frame.dispose();
                        refreshTable();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame,
                            "Невалидни данни: " + ex.getMessage());
                }
            }
        });
        contentPane.add(bSave);

        frame.add(contentPane);
        frame.setSize(new Dimension(320, 330));
        frame.setLocationRelativeTo(scrollPane);
        frame.setVisible(true);
    }

    private boolean insertData(String brand, String name, String category, String shade,
                               BigDecimal price, int rating, java.sql.Date expiry) {
        try (Connection conn = DriverManager.getConnection(connectionUrl)) {
            String sqlInsert = "insert into makeup "
                    + "(brand, productname, category, shade, price, rating, expirydate) "
                    + "values (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sqlInsert);
            pstmt.setString(1, brand);
            pstmt.setString(2, name);
            pstmt.setString(3, category);
            if (shade == null || shade.trim().isEmpty()) {
                pstmt.setNull(4, java.sql.Types.NVARCHAR);
            } else {
                pstmt.setString(4, shade);
            }
            pstmt.setBigDecimal(5, price);
            pstmt.setInt(6, rating);
            pstmt.setDate(7, expiry);

            pstmt.execute();
            pstmt.close();
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return false;
    }

    private boolean updateData(int id, String brand, String name, String category, String shade,
                               BigDecimal price, int rating, java.sql.Date expiry) {
        try (Connection conn = DriverManager.getConnection(connectionUrl)) {
            String sqlUpdate = "update makeup set brand=?, productname=?, category=?, "
                    + "shade=?, price=?, rating=?, expirydate=? where id=?";
            PreparedStatement pstmt = conn.prepareStatement(sqlUpdate);
            pstmt.setString(1, brand);
            pstmt.setString(2, name);
            pstmt.setString(3, category);
            if (shade == null || shade.trim().isEmpty()) {
                pstmt.setNull(4, java.sql.Types.NVARCHAR);
            } else {
                pstmt.setString(4, shade);
            }
            pstmt.setBigDecimal(5, price);
            pstmt.setInt(6, rating);
            pstmt.setDate(7, expiry);
            pstmt.setInt(8, id);

            pstmt.execute();
            pstmt.close();
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return false;
    }

    private void deleteRow() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(scrollPane, "Изберете ред от таблицата.");
            return;
        }
        if (JOptionPane.showConfirmDialog(scrollPane, "Сигурни ли сте, че искате да изтриете записа?",
                "Потвърждение", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection conn = DriverManager.getConnection(connectionUrl)) {
            String sqlDelete = "delete from makeup where id=?";

            int row = table.convertRowIndexToModel(selected);
            int id = Integer.parseInt(table.getModel().getValueAt(row, 0).toString());

            PreparedStatement pstmt = conn.prepareStatement(sqlDelete);
            pstmt.setInt(1, id);
            pstmt.execute();
            pstmt.close();

            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
    }

    private static void createAndShowGUI() {
       JFrame frame = new JFrame("Моята козметична колекция — [Селина Славова], ФН [24180270], Тема: Козметична колекция (makeupdb)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        MakeupCoursework demo = new MakeupCoursework();
        frame.setJMenuBar(demo.createMenuBar());
        frame.setContentPane(demo.createContentPane());

        frame.pack();
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                createAndShowGUI();
            }
        });
    }
}
