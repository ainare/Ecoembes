package com.ecoembes.client.gui;

import java.awt.GridLayout;

import javax.swing.*;

public class CreateDumpsterWindow extends JFrame {

	private JTextField txtId;
	private JTextField txtAddress;
	private JTextField txtPostalCode;
	private JTextField txtInitialCapacity;
	private JButton btnCreate;

	public CreateDumpsterWindow() {
		setTitle("Create Dumpster");
		setSize(450, 350);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel mainPanel = new JPanel(new GridLayout(5, 2, 10, 15));
		mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		txtId = new JTextField();
		txtAddress = new JTextField();
		txtPostalCode = new JTextField();
		txtInitialCapacity = new JTextField();

		btnCreate = new JButton("Create Dumpster");

		btnCreate.addActionListener(e -> {
			createDumpster();
		});

		mainPanel.add(new JLabel("Dumpster ID: "));
		mainPanel.add(txtId);

		mainPanel.add(new JLabel("Adress: "));
		mainPanel.add(txtAddress);

		mainPanel.add(new JLabel("Postal Code: "));
		mainPanel.add(txtPostalCode);

		mainPanel.add(new JLabel("Initial Capacity: "));
		mainPanel.add(txtInitialCapacity);

		mainPanel.add(new JLabel(" "));
		mainPanel.add(btnCreate);

		this.add(mainPanel);
	}

	private void createDumpster() {

		String id = txtId.getText().trim();
		String address = txtAddress.getText().trim();
		String postalCode = txtPostalCode.getText().trim();
		String capacityText = txtInitialCapacity.getText().trim();

		if (id.isEmpty() || address.isEmpty() || postalCode.isEmpty() || capacityText.isEmpty()) {

			JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

		try {
			int capacity = Integer.parseInt(capacityText);

			if (capacity <= 0) {
				JOptionPane.showMessageDialog(this, "Capacity must be greater than zero.", "Error",
						JOptionPane.ERROR_MESSAGE);
				return;
			}

			JOptionPane.showMessageDialog(this,"Form validated successfully!", "Success",
					JOptionPane.INFORMATION_MESSAGE);

		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(this, "Capacity must be a valid number.", "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			CreateDumpsterWindow window = new CreateDumpsterWindow();
			window.setVisible(true);
		});
	}
}
