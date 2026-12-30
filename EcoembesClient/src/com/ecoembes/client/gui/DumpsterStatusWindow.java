package com.ecoembes.client.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DumpsterStatusWindow extends JFrame {

	private JTextField txtPostalCode;
	private JTextField txtDate;
	private JButton btnSearch;
	private JTable table;
	private DefaultTableModel tableModel;

	public DumpsterStatusWindow() {

		setTitle("Dumpster Status");
		setSize(700, 400);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
		mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));

		txtPostalCode = new JTextField();
		txtDate = new JTextField();

		btnSearch = new JButton("Search");
		
		btnSearch.addActionListener(e->{
			searchStatus();
		});

		formPanel.add(new JLabel("Postal Code:"));
		formPanel.add(txtPostalCode);

		formPanel.add(new JLabel("Date (yyyy-MM-dd):"));
		formPanel.add(txtDate);

		formPanel.add(new JLabel(""));
		formPanel.add(btnSearch);

		String[] columns = { "Dumpster ID", "Address", "Estimated Containers", "Fill Level" };

		tableModel = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		table = new JTable(tableModel);
		table.setRowHeight(25);

		mainPanel.add(formPanel, BorderLayout.NORTH);
		mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

		add(mainPanel);
	}

	private void searchStatus() {

		String postalCode = txtPostalCode.getText().trim();
		String dateText = txtDate.getText().trim();

		if (postalCode.isEmpty() || dateText.isEmpty()) {
			JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

		if (!postalCode.matches("\\d{5}")) {
			JOptionPane.showMessageDialog(this, "Postal code must contain 5 digits.", "Error",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		try {
			LocalDate date = LocalDate.parse(dateText);

			JOptionPane.showMessageDialog(this, "Search parameters are valid.", "Success",
					JOptionPane.INFORMATION_MESSAGE);

		} catch (DateTimeParseException e) {
			JOptionPane.showMessageDialog(this, "Invalid date. Use yyyy-MM-dd format.", "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			DumpsterStatusWindow window = new DumpsterStatusWindow();
			window.setVisible(true);
		});
	}
}
