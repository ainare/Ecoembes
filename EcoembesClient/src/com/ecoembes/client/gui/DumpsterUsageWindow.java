package com.ecoembes.client.gui;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DumpsterUsageWindow extends JFrame {
	private JTextField txtDumpsterId;
	private JTextField txtStartDate;
	private JTextField txtEndDate;
	private JButton btnSearch;
	private JTable table;
	private DefaultTableModel tableModel;

	public DumpsterUsageWindow() {

		setTitle("Dumpster Usage");
		setSize(650, 400);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
		mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));

		txtDumpsterId = new JTextField();
		txtStartDate = new JTextField();
		txtEndDate = new JTextField();

		btnSearch = new JButton("Search");
		
		btnSearch.addActionListener(e->{
			searchUsage();
		});

		formPanel.add(new JLabel("Dumpster ID:"));
		formPanel.add(txtDumpsterId);

		formPanel.add(new JLabel("Start Date (yyyy-mm-dd):"));
		formPanel.add(txtStartDate);

		formPanel.add(new JLabel("End Date (yyyy-mm-dd):"));
		formPanel.add(txtEndDate);

		formPanel.add(new JLabel(""));
		formPanel.add(btnSearch);

		String[] columns = { "Date", "Estimated Containers", "Fill Level" };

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

	private void searchUsage() {

		String dumpsterId = txtDumpsterId.getText().trim();
		String startText = txtStartDate.getText().trim();
		String endText = txtEndDate.getText().trim();

		if (dumpsterId.isEmpty() || startText.isEmpty() || endText.isEmpty()) {
			JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

		try {
			LocalDate startDate = LocalDate.parse(startText);
			LocalDate endDate = LocalDate.parse(endText);

			if (startDate.isAfter(endDate)) {
				
				JOptionPane.showMessageDialog(this, "Start date cannot be after end date.", "Error",
						JOptionPane.ERROR_MESSAGE);
				return;
			}

			JOptionPane.showMessageDialog(this, "Search parameters are valid.", "Success",
					JOptionPane.INFORMATION_MESSAGE);

		} catch (DateTimeParseException e) {
			
			JOptionPane.showMessageDialog(this, "Invalid date. Use yyyy-MM-dd format.", "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			DumpsterUsageWindow window = new DumpsterUsageWindow();
			window.setVisible(true);
		});
	}

}
