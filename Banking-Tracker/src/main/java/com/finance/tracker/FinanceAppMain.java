package com.finance.tracker;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class FinanceAppMain
	{

		// GUI components stored as fields so the whole class can access them
		private JTextArea statusArea;
		private JFrame frame;
		private JTextField startDateField;
		private JTextField endDateField;

		public static void main(String[] args)
			{
				// Run GUI thread safely
				javax.swing.SwingUtilities.invokeLater(() ->
					{
						new FinanceAppMain().createAndShowGUI();
					});
			}

		private void createAndShowGUI()
			{
				// Window Setup
				frame = new JFrame("PNC Bank Parser");
				frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
				frame.setSize(500, 450);
				frame.setLocationRelativeTo(null); // Centers window on monitor
				frame.setLayout(new BorderLayout(10, 10));

				// 1. Top Title
				JLabel headerLabel = new JLabel("PNC Bank Statement Parser for Custom Spreadsheet", SwingConstants.CENTER);
				headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
				headerLabel.setBorder(new EmptyBorder(10, 10, 10, 10));
				frame.add(headerLabel, BorderLayout.NORTH);

				// 2. Center Log Monitor
				statusArea = new JTextArea();
				statusArea.setEditable(false);
				statusArea.setText(
						"Welcome! Enter your date range below and select your file.\n*DO NOT MAKE ANY EDITS TO THE .CSV FILE*");
				statusArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
				JScrollPane scrollPane = new JScrollPane(statusArea);
				scrollPane.setBorder(new EmptyBorder(0, 15, 0, 15));
				frame.add(scrollPane, BorderLayout.CENTER);

				// 3. Bottom Controls (Date Inputs + Processing Button)
				JPanel controlPanel = new JPanel(new GridLayout(3, 1, 5, 5));
				controlPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

				// Row 1: Start Date UI Input
				JPanel startPanel = new JPanel(new BorderLayout(5, 5));
				startPanel.add(new JLabel("Start Date (MM/dd/yyyy): "), BorderLayout.WEST);
				startDateField = new JTextField("07/01/2026"); // Default visual placeholder
				startPanel.add(startDateField, BorderLayout.CENTER);

				// Row 2: End Date UI Input
				JPanel endPanel = new JPanel(new BorderLayout(5, 5));
				endPanel.add(new JLabel("End Date (MM/dd/yyyy):   "), BorderLayout.WEST);
				endDateField = new JTextField("07/15/2026"); // Default visual placeholder
				endPanel.add(endDateField, BorderLayout.CENTER);

				// Row 3: Action Button
				JButton selectFileButton = new JButton("Select & Process CSV");
				selectFileButton.setFont(new Font("Arial", Font.BOLD, 14));
				selectFileButton.addActionListener(e -> handleFileSelection());

				// Assembly
				controlPanel.add(startPanel);
				controlPanel.add(endPanel);
				controlPanel.add(selectFileButton);

				frame.add(controlPanel, BorderLayout.SOUTH);
				frame.setVisible(true);
			}

		private void handleFileSelection()
			{
				DateTimeFormatter uiFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

				// HERE ARE THE OBJECTS CREATED FROM THE USER SELECTION IN THE WINDOW
				LocalDate startDate;
				LocalDate endDate;

				// Extracting user text and transforming it into functional date objects
				try
					{
						startDate = LocalDate.parse(startDateField.getText().trim(), uiFormatter);
						endDate = LocalDate.parse(endDateField.getText().trim(), uiFormatter);
					} catch (DateTimeParseException ex)
					{
						JOptionPane.showMessageDialog(frame,
								"Invalid date format! Please use MM/dd/yyyy (e.g., 07/01/2026)", "Date Error",
								JOptionPane.ERROR_MESSAGE);
						return; // Stop processing immediately if input is broken
					}
				
				// Open the native windows/mac file selector explorer panel
				JFileChooser fileChooser = new JFileChooser();
				int userSelection = fileChooser.showOpenDialog(frame);

				if (userSelection == JFileChooser.APPROVE_OPTION) {
				    File selectedFile = fileChooser.getSelectedFile();
				    statusArea.append("\nFiltering between " + startDateField.getText() + " and " + endDateField.getText() + "...\n");
				    
				    // CHANGE THIS LINE RIGHT HERE:
				    // Pass 'selectedFile' directly, NOT selectedFile.getParent() or selectedFile.getAbsolutePath()
				    ReadBankCSV bankReader = new ReadBankCSV(selectedFile);

						try
							{
								// Sending the user's parsed LocalDate parameters to backend logic loop
								ArrayList<Transaction> masterList = bankReader.collectTransactions(startDate, endDate);
								StringBuilder clipboardString = new StringBuilder();

								for (Transaction t : masterList)
									{
										clipboardString.append(t.getDate()).append("\t").append(t.getInfo())
												.append("\t").append(t.getAccountType()).append("\t")
												.append(t.getAmount()).append("\n");
									}

								// Copy formatting strings to OS Clipboard system
								StringSelection selection = new StringSelection(clipboardString.toString());
								Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
								clipboard.setContents(selection, selection);

								statusArea.append("[SUCCESS] " + masterList.size() + " rows copied to clipboard!\n");

								JOptionPane.showMessageDialog(frame,
										masterList.size() + " rows successfully copied to clipboard!", "Success",
										JOptionPane.INFORMATION_MESSAGE);

							} catch (IOException ex)
							{
								statusArea.append("[ERROR] Failed to read or parse file.\n");
								ex.printStackTrace();
							}
					}
			}
	}