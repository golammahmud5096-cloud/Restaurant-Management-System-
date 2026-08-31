

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.imageio.ImageIO;

public class Main extends JFrame {
    private Order order;
    private JComboBox<String> foodBox;
    private JTextField quantityField;
    private JPanel orderPanel;
    private Image background;

    public Main() {
        order = new Order();
        loadBackground();
        createGUI();
    }

    private void loadBackground() {
        try {
            File file = new File("images/menu_background.png");
            if (file.exists()) background = ImageIO.read(file);
        } catch (IOException e) {
            background = null;
        }
    }

    class BackgroundPanel extends JPanel {
        BackgroundPanel() {
            super(new BorderLayout(10, 10));
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (background != null) {
                g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
            } else {
                g.setColor(new Color(30, 30, 30));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }

    private void createGUI() {
        setTitle("Shakib Hotel & Restaurant");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel main = new BackgroundPanel();
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setContentPane(main);

        JLabel title = new JLabel("SHAKIB HOTEL & RESTAURANT", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        main.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);

        JPanel categories = new JPanel(new GridLayout(1, 3, 20, 10));
        categories.setOpaque(false);

        JPanel regular = category("images/regular_food.png", "Regular Food");
        JPanel beverage = category("images/beverages.png", "Beverages");
        JPanel fast = category("images/fast_food.png", "Fast Food");

        categories.add(regular);
        categories.add(beverage);
        categories.add(fast);
        center.add(categories, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        controls.setOpaque(false);

        JLabel foodLabel = new JLabel("Food:");
        foodLabel.setForeground(Color.WHITE);

        foodBox = new JComboBox<>();
        foodBox.setPreferredSize(new Dimension(220, 32));

        foodBox.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);

                if (value != null) {
                    FoodItem food = order.findFood(value.toString());
                    if (food != null) {
                        setText(food.getName() + " " +
                                String.format("%.0f Tk", food.getPrice()));
                    }
                }
                return this;
            }
        });

        JLabel qtyLabel = new JLabel("Quantity:");
        qtyLabel.setForeground(Color.WHITE);

        quantityField = new JTextField();
        quantityField.setPreferredSize(new Dimension(60, 32));

        JButton add = new JButton("Add Order");
        JButton remove = new JButton("Remove");

        controls.add(foodLabel);
        controls.add(foodBox);
        controls.add(qtyLabel);
        controls.add(quantityField);
        controls.add(add);
        controls.add(remove);

        center.add(controls, BorderLayout.CENTER);
        main.add(center, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);

        orderPanel = new JPanel();
        orderPanel.setLayout(new BoxLayout(orderPanel, BoxLayout.Y_AXIS));
        orderPanel.setBackground(new Color(15, 15, 15));

        JLabel orderTitle = new JLabel("YOUR ORDER", SwingConstants.CENTER);
        orderTitle.setForeground(Color.WHITE);
        orderTitle.setFont(new Font("Serif", Font.BOLD, 20));

        JPanel receipt = new JPanel(new BorderLayout(5, 5));
        receipt.setPreferredSize(new Dimension(350, 210));
        receipt.setBackground(new Color(15, 15, 15));
        receipt.add(orderTitle, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(orderPanel);
        scroll.setBorder(null);
        receipt.add(scroll, BorderLayout.CENTER);

        right.add(receipt, BorderLayout.EAST);
        main.add(right, BorderLayout.SOUTH);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);

        JButton receiptButton = new JButton("Receipt");
        JButton readButton = new JButton("Read Receipt");
        JButton reset = new JButton("Reset");
        JButton exit = new JButton("Exit");

        buttons.add(receiptButton);
        buttons.add(readButton);
        buttons.add(reset);
        buttons.add(exit);
        right.add(buttons, BorderLayout.SOUTH);

        regular.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showCategory("Regular Food");
            }
        });

        beverage.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showCategory("Beverages");
            }
        });

        fast.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showCategory("Fast Food");
            }
        });

        add.addActionListener(e -> addOrder());
        remove.addActionListener(e -> removeOrder());
        receiptButton.addActionListener(e -> saveReceipt());
        readButton.addActionListener(e -> readReceipt());

        reset.addActionListener(e -> {
            order.reset();
            updateOrder();
        });

        exit.addActionListener(e -> System.exit(0));

        updateOrder();
        setVisible(true);
    }

    private JPanel category(String imagePath, String name) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel image = new JLabel();
        image.setHorizontalAlignment(SwingConstants.CENTER);

        try {
            File file = new File(imagePath);
            if (file.exists()) {
                Image img = ImageIO.read(file);
                img = img.getScaledInstance(230, 145, Image.SCALE_SMOOTH);
                image.setIcon(new ImageIcon(img));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        JLabel label = new JLabel(name, SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Serif", Font.BOLD, 19));

        panel.add(image, BorderLayout.CENTER);
        panel.add(label, BorderLayout.SOUTH);
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return panel;
    }

    private void showCategory(String category) {
        foodBox.removeAllItems();

        for (FoodItem food : order.getFoods()) {
            if (food.getCategory().equals(category)) {
                foodBox.addItem(food.getName());
            }
        }

        if (foodBox.getItemCount() > 0) {
            foodBox.setSelectedIndex(0);
        }
    }

    private void addOrder() {
        String name = (String) foodBox.getSelectedItem();

        if (name == null) {
            JOptionPane.showMessageDialog(this, "Please select a category!");
            return;
        }

        try {
            int qty = Integer.parseInt(quantityField.getText());

            if (qty <= 0) throw new NumberFormatException();

            order.add(name, qty);
            quantityField.setText("");
            updateOrder();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid quantity!");
        }
    }

    private void removeOrder() {
        String name = (String) foodBox.getSelectedItem();

        if (name == null) return;

        try {
            int qty = Integer.parseInt(quantityField.getText());

            order.remove(name, qty);
            quantityField.setText("");
            updateOrder();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter quantity to remove!");
        }
    }

    private void updateOrder() {
        orderPanel.removeAll();

        if (order.getCart().isEmpty()) {
            JLabel empty = new JLabel("No items added.");
            empty.setForeground(Color.LIGHT_GRAY);
            orderPanel.add(empty);

        } else {
            for (String name : order.getCart().keySet()) {
                FoodItem food = order.findFood(name);
                int qty = order.getCart().get(name);
                double amount = food.getAmount(qty);

                JPanel row = new JPanel(new BorderLayout());
                row.setBackground(new Color(15, 15, 15));

                JLabel text = new JLabel(
                        String.format("%s x %d Tk %.0f", name, qty, amount));
                text.setForeground(Color.WHITE);

                JButton x = new JButton("X");
                x.setPreferredSize(new Dimension(35, 25));
                x.setFont(new Font("Arial", Font.BOLD, 12));
                x.setForeground(Color.WHITE);
                x.setBackground(new Color(140, 35, 35));
                x.setFocusPainted(false);

                x.addActionListener(e -> {
                    order.removeAll(name);
                    updateOrder();
                });

                row.add(text, BorderLayout.CENTER);
                row.add(x, BorderLayout.EAST);
                orderPanel.add(row);
            }

            JLabel subtotal = new JLabel(
                    String.format("Subtotal: Tk %.2f", order.getSubtotal()));
            subtotal.setForeground(Color.WHITE);
            subtotal.setFont(new Font("Arial", Font.BOLD, 14));

            orderPanel.add(Box.createVerticalStrut(8));
            orderPanel.add(subtotal);
        }

        orderPanel.revalidate();
        orderPanel.repaint();
    }

    private void saveReceipt() {
        if (order.getCart().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add an order first!");
            return;
        }

        try {
            order.saveReceipt();
            JOptionPane.showMessageDialog(this, "Receipt saved successfully!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving receipt!");
        }
    }

    private void readReceipt() {
        try {
            String text = order.readReceipt();

            if (text == null) {
                JOptionPane.showMessageDialog(this, "No receipt found!");
                return;
            }

            JTextArea area = new JTextArea(text);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 14));

            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "Receipt",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading receipt!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main());
    }
}