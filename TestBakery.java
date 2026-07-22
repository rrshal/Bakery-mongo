
import java.io.*;
import java.sql.*;

public class TestBakery {

	static Bakery bakery = new Bakery("******* Java Bakery ******** ");

	public static void main(String[] args) {
		boolean hasData = false;
		try (Connection con = DBConnection.getConnection()) {

			if (con != null) {
				System.out.println("Successfully connected database");

				try (Statement s = con.createStatement();
						ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM MenuItem")) {

					if (rs.next() && rs.getInt(1) > 0)
						hasData = true;
				}
			}
		} catch (SQLException e) {
			System.err.println("error occured: " + e.getMessage());
		}

		if (!hasData)
			setupMenu();

		FirstFrame frame = new FirstFrame();
		frame.setVisible(true);
	}

	public static void setupMenu() {

		bakery.addMenuItem(new Sweets("Cookie", 11, 14, true));
		bakery.addMenuItem(new Sweets("Croissant", 22, 21, false));
		bakery.addMenuItem(new Sweets("Tart", 33, 18, false));
		bakery.addMenuItem(new Sweets("Brownie", 44, 16, true));
		bakery.addMenuItem(new Drinks("IceTea", 1, 17, 'L'));
		bakery.addMenuItem(new Drinks("Matcha", 2, 23, 'M'));
		bakery.addMenuItem(new Drinks("MilkCheak", 3, 19, 'S'));
		bakery.addMenuItem(new Cake("Chocolate Cake", 55, 33, true, 2));
		bakery.addMenuItem(new Cake("Vanilla Cake", 66, 35, false, 4));
		bakery.addMenuItem(new Coffee("Espresso", 4, 20, 'S', true));
		bakery.addMenuItem(new Coffee("Americano", 5, 12, 'L', false));

		System.out.println("Default menu loaded.");
	}

}// end class
