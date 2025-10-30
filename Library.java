package libraryManagementSystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class Library extends JFrame implements ActionListener 
{
	Connection connection;
	Statement state;
	PreparedStatement pre;
	JPanel mainP;
	JButton addBookB, removeBookB, displayBookB, displayUserB, displayRecordB, switchUserB,
			rentB, returnB, switchAdminB;
	
	Library() 
	{
		setTitle("Library Management System");
		setLocationRelativeTo(null);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		Container container = getContentPane();
		container.setLayout(new FlowLayout());
		mainP = new JPanel(new GridLayout(3,2,5,5));
		container.add(mainP);
		
		addBookB = new JButton("Add Book");
		mainP.add(addBookB);
		addBookB.addActionListener(this);
		
		removeBookB = new JButton("Remove Book");
		mainP.add(removeBookB);
		removeBookB.addActionListener(this);
		
		displayBookB = new JButton("Display All Books");
		mainP.add(displayBookB);
		displayBookB.addActionListener(this);
		
		displayUserB = new JButton("Display All Users");
		mainP.add(displayUserB);
		displayUserB.addActionListener(this);
		
		displayRecordB = new JButton("Display All Records");
		mainP.add(displayRecordB);
		displayRecordB.addActionListener(this);
		
		switchUserB = new JButton("Switch To User");
		mainP.add(switchUserB);
		switchUserB.addActionListener(this);
		
		pack();
	}

	public static void main(String[] args) 
	{
		Library library = new Library();
		library.setVisible(true);

	}

	@Override
	public void actionPerformed(ActionEvent e) 
	{
		if (e.getSource().equals(addBookB)) 
		{
			addBook();
		}
		if (e.getSource().equals(removeBookB)) 
		{
			removeBook();
		}
		if (e.getSource().equals(displayBookB)) 
		{
			displayBook();
		}
		if (e.getSource().equals(displayUserB)) 
		{
			displayUser();
		}
		if (e.getSource().equals(displayRecordB)) 
		{
			displayRecord();
		}
		if (e.getSource().equals(switchUserB)) 
		{
			switchUser();
		}
		if (e.getSource().equals(rentB)) 
		{
			rent();
		}
		if (e.getSource().equals(returnB)) 
		{
			returnBook();
		}
		if (e.getSource().equals(switchAdminB)) 
		{
			switchAdmin();
		}
	}

	private void switchAdmin() 
	{
		mainP.removeAll();
		addBookB = new JButton("Add Book");
		mainP.add(addBookB);
		addBookB.addActionListener(this);
		
		removeBookB = new JButton("Remove Book");
		mainP.add(removeBookB);
		removeBookB.addActionListener(this);
		
		displayBookB = new JButton("Display All Books");
		mainP.add(displayBookB);
		displayBookB.addActionListener(this);
		
		displayUserB = new JButton("Display All Users");
		mainP.add(displayUserB);
		displayUserB.addActionListener(this);
		
		displayRecordB = new JButton("Display All Records");
		mainP.add(displayRecordB);
		displayRecordB.addActionListener(this);
		
		switchUserB = new JButton("Switch To User");
		mainP.add(switchUserB);
		switchUserB.addActionListener(this);
		
		mainP.revalidate();
		mainP.repaint();
		pack();
	}

	private void returnBook() 
	{
		Connection connection = null;
	    PreparedStatement pre = null;
	    ResultSet checkBook = null;
	    ResultSet checkUser = null;
	    ResultSet searchRecord = null;
	    
		int bookID = Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID"));
		try 
		{
			connection = Database.connect();
			String checkBookQuery = "select * from book where id=?";
			pre = connection.prepareStatement(checkBookQuery);
			pre.setInt(1, bookID);
			checkBook = pre.executeQuery();
			if (!checkBook.next()) 
			{
				JOptionPane.showMessageDialog(null, "Wrong ID");
			}
			else 
			{
				String bookStatus = checkBook.getString("status");
				if (bookStatus.equalsIgnoreCase("not available")) 
				{
					String userName = JOptionPane.showInputDialog("Enter Name").toLowerCase();
					String checkUserQuery = "select * from user where name=?";
					pre = connection.prepareStatement(checkUserQuery);
					pre.setString(1, userName);
					checkUser = pre.executeQuery();
					if (!checkUser.next()) 
					{
						String newUserQuery = "insert into user(name) values(?)";
						pre = connection.prepareStatement(newUserQuery);
						pre.setString(1, userName);
						int newUserRow = pre.executeUpdate();
						if (newUserRow>0) 
						{
							JOptionPane.showMessageDialog(null, "New User Recorded");
						}
						
						String updateBookStatus = "available";
						String updateBookStatusQuery = "update book set status=? where id=?";
						pre = connection.prepareStatement(updateBookStatusQuery);
						pre.setString(1, updateBookStatus);
						pre.setInt(2, bookID);
						int updateBookStatusRow = pre.executeUpdate();
						if (updateBookStatusRow>0) 
						{
							JOptionPane.showMessageDialog(null, "Return Book Complete + Book Status Updated");
						}
						
						
						String searchRecordQuery = "select * from record where bookId=?";
						pre = connection.prepareStatement(searchRecordQuery);
						pre.setInt(1, bookID);
						searchRecord = pre.executeQuery();
						while (searchRecord.next()) 
						{
							if ((searchRecord.getString("status")).equalsIgnoreCase("yes")) 
							{
								String updateStatus = "no";
								String updateRecordQuery = "update record set status=? where bookId=?";
								pre = connection.prepareStatement(updateRecordQuery);
								pre.setString(1, updateStatus);
								pre.setInt(2, bookID);
								int updateRecordRow = pre.executeUpdate();
								if (updateRecordRow>0) 
								{
									JOptionPane.showMessageDialog(null, "Update Record Complete");
								}
							}
						}
					}
					else 
					{
						String updateUserQuery = "update user set book=null where name=?";
						pre = connection.prepareStatement(updateUserQuery);
						pre.setString(1, userName);
						int updateUserRow = pre.executeUpdate();
						if (updateUserRow>0) 
						{
							JOptionPane.showMessageDialog(null, "Update User Complete");
						}
						
						String updateBookStatus = "available";
						String updateBookStatusQuery = "update book set status=? where id=?";
						pre = connection.prepareStatement(updateBookStatusQuery);
						pre.setString(1, updateBookStatus);
						pre.setInt(2, bookID);
						int updateBookStatusRow = pre.executeUpdate();
						if (updateBookStatusRow>0) 
						{
							JOptionPane.showMessageDialog(null, "Return Book Complete + Book Status Updated");
						}
						
						String searchRecordQuery = "select * from record where bookId=?";
						pre = connection.prepareStatement(searchRecordQuery);
						pre.setInt(1, bookID);
						searchRecord = pre.executeQuery();
						while (searchRecord.next()) 
						{
							if ((searchRecord.getString("status")).equalsIgnoreCase("yes")) 
							{
								String updateStatus = "no";
								String updateRecordQuery = "update record set status=? where bookId=?";
								pre = connection.prepareStatement(updateRecordQuery);
								pre.setString(1, updateStatus);
								pre.setInt(2, bookID);
								int updateRecordRow = pre.executeUpdate();
								pre.close();
								if (updateRecordRow>0) 
								{
									JOptionPane.showMessageDialog(null, "Update Record Complete");
								}
							}
						}
					}
				}
				else 
				{
					JOptionPane.showMessageDialog(null, "Cannot Return Unrented Book");
				}
			}
		} catch (ClassNotFoundException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} catch (SQLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		finally 
		{
	        try 
	        { 
	        	if (searchRecord != null) 
	        	{
	        		searchRecord.close(); 
	        	}
	        } 
	        catch (Exception e) 
	        {
	        	
	        }
	        try 
	        { 
	        	if (checkUser != null) 
	        	{
	        		checkUser.close(); 
	        	}
	        } 
	        catch (Exception e) 
	        {
	        	
	        }
	        try 
	        { 
	        	if (checkBook != null) 
	        	{
	        		checkBook.close(); 
	        	}
	        } 
	        catch (Exception e) 
	        {
	        	
	        }
	        try 
	        { 
	        	if (pre != null) 
	        	{
	        		pre.close(); 
	        	}
	        } 
	        catch (Exception e) 
	        {
	        	
	        }
	        try 
	        { 
	        	if (connection != null) 
	        	{
	        		connection.close(); 
	        	}
	        } 
	        catch (Exception e) 
	        {
	        	
	        }
	    }
	}

	private void rent() 
	{
		Connection connection = null;
	    PreparedStatement pre = null;
	    ResultSet checkBook = null;
	    ResultSet checkUser = null;
	    ResultSet takeUserID = null;
		int bookID = Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID"));
		try 
		{
			connection = Database.connect();
			String checkBookQuery = "select * from book where id=?";
			pre = connection.prepareStatement(checkBookQuery);
			pre.setInt(1, bookID);
			checkBook = pre.executeQuery();
			if (!checkBook.next()) 
			{
				JOptionPane.showMessageDialog(null, "Wrong ID");
			}
			else 
			{
				String bookStatus = checkBook.getString("status");
				if (bookStatus.equalsIgnoreCase("available")) 
				{
					String userName = JOptionPane.showInputDialog("Enter Name").toLowerCase();
					String checkUserQuery = "select * from user where name=?";
					pre = connection.prepareStatement(checkUserQuery);
					pre.setString(1, userName);
					checkUser = pre.executeQuery();
					if (!checkUser.next()) 
					{
						String newUserQuery = "insert into user(name,book) values(?,?)";
						pre = connection.prepareStatement(newUserQuery);
						pre.setString(1, userName);
						pre.setInt(2, bookID);
						int newUserRow = pre.executeUpdate();
						if (newUserRow>0) 
						{
							JOptionPane.showMessageDialog(null, "New User Recorded");
						}
						
						String updateBookQuery = "update book set status=? where id=?";
						String updateBookStatus = "not available";
						pre = connection.prepareStatement(updateBookQuery);
						pre.setString(1, updateBookStatus);
						pre.setInt(2, bookID);
						int updateBookRow = pre.executeUpdate();
						if (updateBookRow>0) 
						{
							JOptionPane.showMessageDialog(null, "Rent Book Complete + Book Status Updated");
						}
						
						int userID = 0;
						String takeUserIDQuery = "select id from user where name=?";
						pre = connection.prepareStatement(takeUserIDQuery);
						pre.setString(1, userName);
						takeUserID = pre.executeQuery();
						if (takeUserID.next()) 
						{
							userID += takeUserID.getInt("id");
						}
						
						String newRecordQuery = "insert into record(userId,bookId) values(?,?)";
						pre = connection.prepareStatement(newRecordQuery);
						pre.setInt(1, userID);
						pre.setInt(2, bookID);
						int newRecordRow = pre.executeUpdate();
						if (newRecordRow>0) 
						{
							JOptionPane.showMessageDialog(null, "New Record Complete");
						}
					}
					else 
					{
						String updateUserQuery = "update user set book=? where name=?";
						pre = connection.prepareStatement(updateUserQuery);
						pre.setInt(1, bookID);
						pre.setString(2, userName);
						int updateUserRow = pre.executeUpdate();
						if (updateUserRow>0) 
						{
							JOptionPane.showMessageDialog(null, "Update User Complete");
						}
						
						String updateBookQuery = "update book set status=? where id=?";
						String updateBookStatus = "not available";
						pre = connection.prepareStatement(updateBookQuery);
						pre.setString(1, updateBookStatus);
						pre.setInt(2, bookID);
						int updateBookRow = pre.executeUpdate();
						if (updateBookRow>0) 
						{
							JOptionPane.showMessageDialog(null, "Rent Book Complete + Book Status Updated");
						}
						
						int userID = 0;
						String takeUserIDQuery = "select id from user where name=?";
						pre = connection.prepareStatement(takeUserIDQuery);
						pre.setString(1, userName);
						takeUserID = pre.executeQuery();
						if (takeUserID.next()) 
						{
							userID += takeUserID.getInt("id");
						}
						
						String newRecordQuery = "insert into record(userId,bookId) values(?,?)";
						pre = connection.prepareStatement(newRecordQuery);
						pre.setInt(1, userID);
						pre.setInt(2, bookID);
						int newRecordRow = pre.executeUpdate();
						if (newRecordRow>0) 
						{
							JOptionPane.showMessageDialog(null, "New Record Complete");
						}
					}
				}
				else 
				{
					JOptionPane.showMessageDialog(null, "Book Occupied By Another User");
				}
			}
		} catch (ClassNotFoundException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} catch (SQLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		finally 
	    {
	        try 
	        { 
	        	if (checkBook != null) 
	        	{
	        		checkBook.close(); 
	        	}
	        	
	        } 
	        catch (Exception e) 
	        {
	        	
	        }
	        try 
	        { 
	        	if (checkUser != null) 
	        	{
	        		checkUser.close(); 
	        	}
	        	
	        } 
	        catch (Exception e) 
	        {
	        	
	        }
	        try 
	        { 
	        	if (takeUserID != null) 
	        	{
	        		takeUserID.close(); 
	        	}
	        	
	        } 
	        catch (Exception e) 
	        {
	        	
	        }
	        try 
	        { 
	        	if (pre != null) 
	        	{
	        		pre.close(); 
	        	}
	        	
	        } 
	        catch (Exception e) 
	        {
	        	
	        }
	        try 
	        { 
	        	if (connection != null) 
	        	{
	        		connection.close(); 
	        	}
	        	
	        } 
	        catch (Exception e) 
	        {
	        	
	        }
	    }
	}

	private void switchUser() 
	{
		mainP.removeAll();
		mainP.setLayout(new GridLayout(3,1,5,5));
		
		displayBookB = new JButton("Display All Books");
		mainP.add(displayBookB);
		displayBookB.addActionListener(this);
		
		JPanel rentReturnP = new JPanel(new FlowLayout());
		mainP.add(rentReturnP);
		
		rentB = new JButton("Rent Book");
		rentReturnP.add(rentB);
		rentB.addActionListener(this);
		
		returnB = new JButton("Return Book");
		rentReturnP.add(returnB);
		returnB.addActionListener(this);
		
		switchAdminB = new JButton("Switch To Admin");
		mainP.add(switchAdminB);
		switchAdminB.addActionListener(this);
		
		mainP.revalidate();
		mainP.repaint();
		pack();
	}

	private void displayRecord() 
	{
		try 
		{
			connection = Database.connect();
			String displayRecordQuery = "select * from record";
			state = connection.createStatement();
			ResultSet displayRecord = state.executeQuery(displayRecordQuery);
			StringBuilder display = new StringBuilder();
			while (displayRecord.next()) 
			{
				int recordID = displayRecord.getInt("id");
				int userID = displayRecord.getInt("userId");
				int bookID = displayRecord.getInt("bookId");
				java.sql.Date rentedTime = displayRecord.getDate("rentedTime");
				String status = displayRecord.getString("status");
				display.append("ID: "+recordID+"\nUser ID: "+
						userID+"\nBook ID: "+bookID+"\nRented Time: "+rentedTime+
						"\nStatus: "+status+"\n\n");
			}
			displayRecord.close();
			state.close();
			JOptionPane.showMessageDialog(null, new JScrollPane(new TextArea(display.toString())));
			connection.close();
		} catch (ClassNotFoundException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} catch (SQLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

	private void displayUser() 
	{
		try 
		{
			connection = Database.connect();
			String displayUserQuery = "select * from user";
			state = connection.createStatement();
			ResultSet displayUser = state.executeQuery(displayUserQuery);
			StringBuilder display = new StringBuilder();
			while (displayUser.next()) 
			{
				int userID = displayUser.getInt("id");
				String userName = displayUser.getString("name");
				int bookID = displayUser.getInt("book");
				display.append("ID: "+userID+"\nName: "+
								userName+"\nBook ID: "+bookID+"\n\n");
			}
			displayUser.close();
			state.close();
			JOptionPane.showMessageDialog(null, new JScrollPane(new TextArea(display.toString())));
			connection.close();
		} catch (ClassNotFoundException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} catch (SQLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

	private void displayBook() 
	{
		try 
		{
			connection = Database.connect();
			String displayBookQuery = "select * from book";
			state = connection.createStatement();
			ResultSet displayBook = state.executeQuery(displayBookQuery);
			StringBuilder display = new StringBuilder();
			while (displayBook.next()) 
			{
				int bookID = displayBook.getInt("id");
				String bookName = displayBook.getString("name");
				String bookStatus = displayBook.getString("status");
				display.append("ID: "+bookID+"\nName: "+
										bookName+"\nStatus: "+bookStatus+"\n\n");
			}
			displayBook.close();
			state.close();
			JOptionPane.showMessageDialog(null, new JScrollPane(new TextArea(display.toString())));
			connection.close();
		} catch (ClassNotFoundException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} catch (SQLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

	private void removeBook() 
	{
		int bookID =  Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID"));
		try 
		{
			connection = Database.connect();
			String searchBookQuery = "select * from book where id=?";
			pre = connection.prepareStatement(searchBookQuery);
			pre.setInt(1, bookID);
			ResultSet searchBook = pre.executeQuery();
			if (searchBook.next()) 
			{
				String deleteBookQuery = "delete from book where id=?";
				pre = connection.prepareStatement(deleteBookQuery);
				pre.setInt(1, bookID);
				int deleteBookRow =  pre.executeUpdate();
				pre.close();
				if (deleteBookRow>0) 
				{
					JOptionPane.showMessageDialog(null, "Delete Book Complete");
				}
			}
			else 
			{
				JOptionPane.showMessageDialog(null, "Wrong ID");
			}
			connection.close();
		} catch (ClassNotFoundException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} catch (SQLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

	private void addBook() 
	{
		String bookName = JOptionPane.showInputDialog("Enter Book Name");
		try 
		{
			connection = Database.connect();
			String insertBookQuery = "insert into book(name) values(?)";
			pre = connection.prepareStatement(insertBookQuery);
			pre.setString(1, bookName);
			int insertBookRow = pre.executeUpdate();
			pre.close();
			if (insertBookRow>0) 
			{
				JOptionPane.showMessageDialog(null, "Insert Book Complete");
			}
			connection.close();
		} catch (ClassNotFoundException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} catch (SQLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

}
