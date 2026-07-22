import java.io.*;
import javax.swing.JOptionPane;
import java.sql.*;
import java.util.*;

public class Bakery {

	private Connection connect() throws SQLException {
		return DBConnection.getConnection();
	}

	private String bakeryName;

	public Bakery(String name) {
		bakeryName = name;
	}

	public boolean addMenuItem(Menu m) {
		String insert = "INSERT INTO MenuItem (Name, Price, Size, IsHot, HighSugar, Layers, ItemType) VALUES (?, ?, ?, ?, ?, ?, ?)";

		try (Connection con = connect();
				PreparedStatement ps = con.prepareStatement(insert)) {

			ps.setString(1, m.getName());
			ps.setDouble(2, m.getPrice());

			String size = null;
			Integer isHot = null, highSugar = null, layers = null;
			int itemType = 0;

			if (m instanceof Coffee) {
				Coffee co = (Coffee) m;
				itemType = 4;
				size = String.valueOf(co.getSize());
				isHot = co.isHot() ? 1 : 0;
			} else if (m instanceof Cake) {
				Cake ca = (Cake) m;
				itemType = 3;
				highSugar = ca.isHighSugar() ? 1 : 0;
				layers = ca.getLayers();
			} else if (m instanceof Sweets) {
				Sweets sw = (Sweets) m;
				itemType = 1;
				highSugar = sw.isHighSugar() ? 1 : 0;
			} else if (m instanceof Drinks) {
				Drinks dr = (Drinks) m;
				itemType = 2;
				size = String.valueOf(dr.getSize());
			}

			ps.setObject(3, size);
			ps.setObject(4, isHot);
			ps.setObject(5, highSugar);
			ps.setObject(6, layers);

			ps.setInt(7, itemType);

			ps.executeUpdate();

			String rowId = "SELECT last_insert_rowid()";

			try (PreparedStatement s = con.prepareStatement(rowId);
					ResultSet rs = s.executeQuery()) {
				if (rs.next())
					m.setID(rs.getInt(1));
			}
		} catch (SQLException e) {
			System.err.println("error adding menu item: " + e.getMessage());
			return false;
		}
		return true;
	}

	public boolean addOrder(Order o) {

		if (searchOrder(o.getMobileNum()) != null) {
			JOptionPane.showMessageDialog(null,
					"error: the customer with mobile number " + o.getMobileNum() + " already has an active order");
			return false;
		}

		try (Connection con = connect()) {

			int custId = -1, orderId = -1;
			// insert customer
			String insertCust = "INSERT OR IGNORE INTO Customer (Name, MobileNo) VALUES (?, ?)";
			try (PreparedStatement psCust = con.prepareStatement(insertCust)) {
				psCust.setString(1, o.getName());
				psCust.setString(2, o.getMobileNum());
				psCust.executeUpdate();
			}

			// get customer id
			String selectCustId = "SELECT Id FROM Customer WHERE MobileNo = ?";
			try (PreparedStatement psSel = con.prepareStatement(selectCustId)) {
				psSel.setString(1, o.getMobileNum());
				try (ResultSet rs = psSel.executeQuery()) {
					if (rs.next())
						custId = rs.getInt(1);
				}
			}

			// insert order
			String insertOrder = "INSERT INTO CustomerOrder (CustomerId, TotalPrice) VALUES (?, ?)";
			String rowId = "SELECT last_insert_rowid()";

			try (PreparedStatement pstOrd = con.prepareStatement(insertOrder)) {
				pstOrd.setInt(1, custId);
				pstOrd.setDouble(2, o.totalBill());
				pstOrd.executeUpdate();

				try (PreparedStatement s = con.prepareStatement(rowId);
						ResultSet rs = s.executeQuery()) {
					if (rs.next())
						orderId = rs.getInt(1);
				}

				String updateQuantity = "UPDATE CustomerOrderItem SET Quantity = Quantity + 1 WHERE CustomerOrderId = ? AND MenuItemId = ?";
				String insertOrderItem = "INSERT INTO CustomerOrderItem (CustomerOrderId, MenuItemId, Quantity, Price) VALUES (?, ?, 1, ?)";

				try (PreparedStatement pstUpdate = con.prepareStatement(updateQuantity);
						PreparedStatement pstInsert = con.prepareStatement(insertOrderItem)) {
					Node cur = o.headItem;

					while (cur != null) {

						Menu m = cur.getData();
						pstUpdate.setInt(1, orderId);
						pstUpdate.setInt(2, m.getID());

						int updatedRows = pstUpdate.executeUpdate();

						if (updatedRows == 0) {
							pstInsert.setInt(1, orderId);
							pstInsert.setInt(2, m.getID());
							pstInsert.setDouble(3, m.calculatePrice());
							pstInsert.executeUpdate();
						}
						cur = cur.getNext();
					}
				}
				return true;
			}
		} catch (SQLException e) {
			System.err.println("error inserting order: " + e.getMessage());
			return false;
		}
	}

	public Order searchOrder(String mobileNum) {
		String query = "SELECT o.Id, c.Name, c.MobileNo FROM CustomerOrder o JOIN Customer c ON o.CustomerId = c.Id WHERE c.MobileNo = ?";

		try (Connection con = connect();
				PreparedStatement ps = con.prepareStatement(query)) {

			ps.setString(1, mobileNum);

			try (ResultSet rs = ps.executeQuery()) {

				if (rs.next()) {
					int orderId = rs.getInt("Id");
					String name = rs.getString("Name");
					String mobile = rs.getString("MobileNo");
					Order o = new Order(name, mobile);

					// load items for this ordre
					String queryItems = "SELECT MenuItemId, Quantity FROM CustomerOrderItem WHERE CustomerOrderId = ?";

					try (PreparedStatement psItems = con.prepareStatement(queryItems)) {
						psItems.setInt(1, orderId);

						try (ResultSet rsItems = psItems.executeQuery()) {

							while (rsItems.next()) {

								int itemId = rsItems.getInt("MenuItemId");
								int quantity = rsItems.getInt("Quantity");

								Menu foundItem = SearchMenuItem(itemId);

								if (foundItem != null) {
									for (int i = 0; i < quantity; i++) {
										o.addItem(foundItem);
									}
								}
							}
						}
					}
					return o;
				}
			}
		} catch (SQLException e) {
			System.err.println("error search order: " + e.getMessage());
		}
		return null;
	}

	public boolean cancelOrder(String mobileNum) { // deletes the order from databsae
		String deleteOrder = "DELETE FROM CustomerOrder WHERE CustomerId = (SELECT Id FROM Customer WHERE MobileNo = ?)";

		try (Connection con = connect();
				PreparedStatement ps = con.prepareStatement(deleteOrder)) {

			ps.setString(1, mobileNum);
			int rowsDeleted = ps.executeUpdate();
			return rowsDeleted > 0;

		} catch (SQLException e) {
			System.err.println("error removing order: " + e.getMessage());
			return false;
		}
	}

	public Menu SearchMenuItem(int ID) {
		String query = "SELECT Name, Price, Size, IsHot, HighSugar, Layers, ItemType FROM MenuItem WHERE Id = ?";

		try (Connection con = connect();
				PreparedStatement ps = con.prepareStatement(query)) {

			ps.setInt(1, ID);
			try (ResultSet rs = ps.executeQuery()) {

				if (rs.next()) {

					String name = rs.getString("Name");
					double price = rs.getDouble("Price");
					int itemType = rs.getInt("ItemType");

					if (itemType == 1) // sweets
						return new Sweets(name, ID, price, rs.getInt("HighSugar") == 1 ? true : false);
					else if (itemType == 2) // drinks
						return new Drinks(name, ID, price, rs.getString("Size").charAt(0));
					else if (itemType == 3) // cake
						return new Cake(name, ID, price, rs.getInt("HighSugar") == 1 ? true : false,
								rs.getInt("Layers"));
					else if (itemType == 4) // coffee
						return new Coffee(name, ID, price, rs.getString("Size").charAt(0),
								rs.getInt("IsHot") == 1 ? true : false);
				}
			}
		} catch (SQLException e) {
			System.err.println("error search menu item: " + e.getMessage());
		}
		return null;
	}

	public Drinks[] getAllDrinks() { // returns array of all available drinks from database
		int count = 0;
		String queryCount = "SELECT COUNT(*) FROM MenuItem WHERE ItemType = 2 OR ItemType = 4";

		try (Connection con = connect();
				PreparedStatement ps = con.prepareStatement(queryCount);
				ResultSet rs = ps.executeQuery()) {

			if (rs.next())
				count = rs.getInt(1);

		} catch (SQLException e) {
			System.err.println("error counting drinks: " + e.getMessage());
		}

		Drinks[] list = new Drinks[count];
		int index = 0;
		String query = "SELECT Id, Name, Price, Size, IsHot, ItemType FROM MenuItem WHERE ItemType = 2 OR ItemType = 4";

		try (Connection con = connect();
				PreparedStatement ps = con.prepareStatement(query);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {

				int id = rs.getInt("Id");
				String name = rs.getString("Name");
				double price = rs.getDouble("Price");
				char size = rs.getString("Size").charAt(0);
				int itemType = rs.getInt("ItemType");

				if (itemType == 4)
					list[index++] = new Coffee(name, id, price, size, rs.getInt("IsHot") == 1 ? true : false);
				else
					list[index++] = new Drinks(name, id, price, size);

			}
		} catch (SQLException e) {
			System.err.println("error loading drinks: " + e.getMessage());
		}
		return list;
	}

	public Sweets[] getAllSweets() { // returns array of all available sweets from database
		int count = 0;
		String queryCount = "SELECT COUNT(*) FROM MenuItem WHERE ItemType = 1 OR ItemType = 3";

		try (Connection con = connect();
				PreparedStatement ps = con.prepareStatement(queryCount);
				ResultSet rs = ps.executeQuery()) {

			if (rs.next())
				count = rs.getInt(1);

		} catch (SQLException e) {
			System.err.println("error counting sweets: " + e.getMessage());
		}

		Sweets[] list = new Sweets[count];
		int index = 0;
		String query = "SELECT Id, Name, Price, HighSugar, Layers, ItemType FROM MenuItem WHERE ItemType = 1 OR ItemType = 3";

		try (Connection con = connect();
				PreparedStatement ps = con.prepareStatement(query);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {

				int id = rs.getInt("Id");
				String name = rs.getString("Name");
				double price = rs.getDouble("Price");
				boolean highSugar = rs.getInt("HighSugar") == 1 ? true : false;
				int itemType = rs.getInt("ItemType");

				if (itemType == 3)
					list[index++] = new Cake(name, id, price, highSugar, rs.getInt("Layers"));
				else
					list[index++] = new Sweets(name, id, price, highSugar);
			}
		} catch (SQLException e) {
			System.err.println("error loading sweets: " + e.getMessage());
		}
		return list;
	}
}
