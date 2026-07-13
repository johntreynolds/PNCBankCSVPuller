package com.finance.tracker;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.Collections;
import java.time.format.DateTimeFormatter;

public class ReadBankCSV
	{

		private File selectedFile;

	    // CONSTRUCTOR: Accept the exact file chosen by the user
	    public ReadBankCSV(File selectedFile)
	    {
	        this.selectedFile = selectedFile;
	    }

		public String findAccountType() throws IOException
			{

				String accountType = selectedFile.getName().toLowerCase();
				if (accountType.contains("pncsavings"))
					{
						return "PNC Savings";
					}
				else if (accountType.contains("pncchecking"))
					{
						return "PNC Checking";
					}
				else if (accountType.contains("credit"))
					{
						return "Credit";
					}
				return "Null";
			}

		public ArrayList<Transaction> collectTransactions(LocalDate startDate, LocalDate endDate) throws IOException
			{

				ArrayList<Transaction> transactionData = new ArrayList<Transaction>();
				Scanner fileReader = new Scanner(selectedFile);
				DateTimeFormatter csvFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
				String accountType = findAccountType();
				fileReader.nextLine();
				while (fileReader.hasNextLine())
					{
						// Create Data Line
						String data = fileReader.nextLine();
						
						if (data.trim().isEmpty())
					        {
					            continue;
					        }
						
						String[] dataSplit = data.split(",");

						if (dataSplit[0].toLowerCase().contains("pending"))
							{
								continue;
							}


						// Append Date
						// "2026-07-10"
						// 012345678901
						String date = dataSplit[0].substring(6, 8) + "/" + dataSplit[0].substring(9,11) + "/"
								+ dataSplit[0].substring(1, 5);
						LocalDate transactionDate = LocalDate.parse(date, csvFormatter);
						boolean isInRange = transactionDate.isAfter(startDate) && transactionDate.isBefore(endDate);
						
						// Append Info (Location / company etc)
						String info = "";
						if (dataSplit[1].length() < 15)
							{
								info = dataSplit[1].substring(1);
							}
						else
							{
								info = dataSplit[1].substring(1, 16);
							}
						
						// Append Amount
						String removeAmountStuff = dataSplit[2].substring(1, 2)
								+ dataSplit[2].substring(4, dataSplit[2].lastIndexOf("\""));
						double amount = Double.parseDouble(removeAmountStuff);
						
						// Fill transactionData ArrayList
						if (isInRange)
							{
								if (accountType.equals("PNC Checking"))
									{
										if (dataSplit[2].contains("-"))
											{
												transactionData.add(new Transaction(date, info, Math.abs(amount), accountType));
											}
									}
								else if (accountType.equals("Credit"))
									{
										if (dataSplit[2].contains("-"))
											{
												transactionData.add(new Transaction(date, info, Math.abs(amount), accountType));
											}
									}
								else
									{
										transactionData.add(new Transaction(date, info, amount, accountType));
									}
							}
						

					}

				// Reverse List b/c PNC reverses list (last to first --> first to last)
				Collections.reverse(transactionData);

				// Close scanner
				fileReader.close();

				return transactionData;
			}

	}
