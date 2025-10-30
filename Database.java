package libraryManagementSystem;

import java.sql.*;

public class Database 
{
	public static Connection con;
	public static String url = "jdbc:mysql://localhost/store";
	public static String username = "root";
	public static String password = "root1234";
	
	public static Connection connect() throws ClassNotFoundException, SQLException 
	{
		Class.forName("com.mysql.jdbc.Driver");
		con = DriverManager.getConnection(url,username,password);
		return con;
	}
}