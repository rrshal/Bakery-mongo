import java.io.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.JOptionPane;
import java.util.*;
import com.mongodb.client.*;
import org.bson.Document;
import org.bson.types.ObjectId;

public class Bakery {

	private String bakeryName;
	private MongoDatabase db;

	public Bakery(String name) {
		bakeryName = name;
		db = DBConnection.getConnection();

	}

	public boolean addMenuItem(Menu m) {
		MongoCollection<Document> MenuItem = db.getCollection("MenuItem");

		Document document = new Document("Name", m.getName()).append("Price", m.getPrice());

		if (m instanceof Coffee) {
			Coffee co = (Coffee) m;
			document.append("ItemType", 4).append("Size", String.valueOf(co.getSize())).append("IsHot",
					co.isHot() ? 1 : 0);
		} else if (m instanceof Cake) {
			Cake ca = (Cake) m;
			document.append("ItemType", 3).append("HighSugar", ca.isHighSugar() ? 1 : 0).append("Layers",
					ca.getLayers());
		} else if (m instanceof Sweets) {
			Sweets sw = (Sweets) m;
			document.append("ItemType", 1).append("HighSugar", sw.isHighSugar() ? 1 : 0);
		} else if (m instanceof Drinks) {
			Drinks dr = (Drinks) m;
			document.append("ItemType", 2).append("Size", String.valueOf(dr.getSize()));
		}

		MenuItem.insertOne(document);

		String mongoId = document.get("_id").toString();
		m.setID(mongoId);

		return true;
	}

	public boolean addOrder(Order o) {

		if (searchOrder(o.getMobileNum()) != null) {
			JOptionPane.showMessageDialog(null,
					"error: the customer with mobile number " + o.getMobileNum() + " already has an active order");
			return false;
		}

		MongoCollection<Document> Customer = db.getCollection("Customer");

		Document custquery = new Document("MobileNo", o.getMobileNum());
		Document custDoc = Customer.find(custquery).first();

		Object custId;

		if (custDoc == null) {
			Document newCustDoc = new Document("Name", o.getName()).append("MobileNo",
					o.getMobileNum());

			Customer.insertOne(newCustDoc);
			custId = newCustDoc.get("_id");
		} else {
			custId = custDoc.get("_id");
		}

		MongoCollection<Document> CustomerOrder = db.getCollection("CustomerOrder");

		Document orderDoc = new Document("CustomerId", custId).append("TotalPrice",
				o.totalBill());

		CustomerOrder.insertOne(orderDoc);
		Object orderId = orderDoc.get("_id");

		MongoCollection<Document> CustomerOrderItem = db.getCollection("CustomerOrderItem");
		Node cur = o.headItem;

		while (cur != null) {
			Menu m = cur.getData();

			Document query = new Document("CustomerOrderId", orderId).append("MenuItemId", m.getID());
			Document existingItem = CustomerOrderItem.find(query).first();

			if (existingItem != null) {
				int oldQuantity = existingItem.getInteger("Quantity");

				Document item = new Document("_id", existingItem.get("_id"));
				Document update = new Document("$set", new Document("Quantity", oldQuantity + 1));

				CustomerOrderItem.updateOne(item, update);
			} else {

				Document itemDoc = new Document("CustomerOrderId", orderId)
						.append("MenuItemId", m.getID()).append("Quantity", 1)
						.append("Price", m.calculatePrice());

				CustomerOrderItem.insertOne(itemDoc);
			}
			cur = cur.getNext();
		}
		return true;

	}

	public Order searchOrder(String mobileNum) {
		MongoCollection<Document> Customer = db.getCollection("Customer");
		Document mobileQuery = new Document("MobileNo", mobileNum);
		Document custDoc = Customer.find(mobileQuery).first();

		if (custDoc == null) {
			return null;
		}

		Object custId = custDoc.get("_id");
		String name = custDoc.getString("Name");
		String mobile = custDoc.getString("MobileNo");

		MongoCollection<Document> CustomerOrder = db.getCollection("CustomerOrder");
		Document query = new Document("CustomerId", custId);
		Document orderDoc = CustomerOrder.find(query).first();

		if (orderDoc == null) {
			return null;
		}

		Object orderId = orderDoc.get("_id");
		Order o = new Order(name, mobile);

		MongoCollection<Document> CustomerOrderItem = db.getCollection("CustomerOrderItem");
		Document itemQuery = new Document("CustomerOrderId", orderId);

		for (Document itemDoc : CustomerOrderItem.find(itemQuery)) {
			String menuItemId = itemDoc.getString("MenuItemId");
			int quantity = itemDoc.getInteger("Quantity");
			Menu foundItem = SearchMenuItem(menuItemId);

			if (foundItem != null) {
				for (int i = 0; i < quantity; i++) {
					o.addItem(foundItem);
				}
			}
		}
		return o;
	}

	public boolean cancelOrder(String mobileNum) {

		MongoCollection<Document> Customer = db.getCollection("Customer");

		Document query = new Document("MobileNo", mobileNum);
		Document custDoc = Customer.find(query).first();

		if (custDoc == null) {
			return false;
		}

		Object custId = custDoc.get("_id");

		MongoCollection<Document> CustomerOrder = db.getCollection("CustomerOrder");
		Document orderQuery = new Document("CustomerId", custId);
		Document orderDoc = CustomerOrder.find(orderQuery).first();

		if (orderDoc == null) {
			return false;
		}

		Object orderId = orderDoc.get("_id");
		MongoCollection<Document> CustomerOrderItem = db.getCollection("CustomerOrderItem");

		Document deleteItemQuery = new Document("CustomerOrderId", orderId);
		CustomerOrderItem.deleteMany(deleteItemQuery);

		Document deleteOrderQuery = new Document("_id", orderId);
		CustomerOrder.deleteOne(deleteOrderQuery);

		return true;
	}

	public Menu SearchMenuItem(String ID) {
		MongoCollection<Document> MenuItem = db.getCollection("MenuItem");

		ObjectId objectId = new ObjectId(ID);
		Document id = new Document("_id", objectId);
		Document menuItem = MenuItem.find(id).first();

		if (menuItem == null) {
			return null;
		}

		String name = menuItem.getString("Name");
		double price = menuItem.getDouble("Price");
		int itemType = menuItem.getInteger("ItemType");

		if (itemType == 1) // sweets
			return new Sweets(name, ID, price, menuItem.getInteger("HighSugar") == 1 ? true : false);
		else if (itemType == 2) // drinks
			return new Drinks(name, ID, price, menuItem.getString("Size").charAt(0));
		else if (itemType == 3) // cake
			return new Cake(name, ID, price, menuItem.getInteger("HighSugar") == 1 ? true : false,
					menuItem.getInteger("Layers"));
		else if (itemType == 4) // coffee
			return new Coffee(name, ID, price, menuItem.getString("Size").charAt(0),
					menuItem.getInteger("IsHot") == 1 ? true : false);

		return null;
	}

	public Drinks[] getAllDrinks() { // returns array of all available drinks from database

		MongoCollection<Document> MenuItem = db.getCollection("MenuItem");

		Document itemType2 = new Document("ItemType", 2);
		Document itemType4 = new Document("ItemType", 4);

		List<Document> list = new ArrayList<>();
		list.add(itemType2);
		list.add(itemType4);

		Document query = new Document("$or", list);

		int count = (int) MenuItem.countDocuments(query);

		Drinks[] drinksList = new Drinks[count];
		int index = 0;

		for (Document drink : MenuItem.find(query)) {
			String id = drink.get("_id").toString();
			String name = drink.getString("Name");
			double price = drink.getDouble("Price");
			char size = drink.getString("Size").charAt(0);
			int itemType = drink.getInteger("ItemType");

			if (itemType == 4) {
				boolean isHot = drink.getInteger("IsHot") == 1;
				drinksList[index++] = new Coffee(name, id, price, size, isHot);
			} else {
				drinksList[index++] = new Drinks(name, id, price, size);
			}

		}

		return drinksList;
	}

	public Sweets[] getAllSweets() { // returns array of all available sweets from database
		MongoCollection<Document> MenuItem = db.getCollection("MenuItem");

		Document itemType1 = new Document("ItemType", 1);
		Document itemType3 = new Document("ItemType", 3);

		List<Document> list = new ArrayList<>();
		list.add(itemType1);
		list.add(itemType3);

		Document query = new Document("$or", list);

		int count = (int) MenuItem.countDocuments(query);

		Sweets[] sweetList = new Sweets[count];
		int index = 0;

		for (Document sweet : MenuItem.find(query)) {
			String id = sweet.get("_id").toString();
			String name = sweet.getString("Name");
			double price = sweet.getDouble("Price");
			int highSugar = sweet.getInteger("HighSugar");
			int itemType = sweet.getInteger("ItemType");

			if (itemType == 3) {
				int layers = sweet.getInteger("Layers");
				sweetList[index++] = new Cake(name, id, price, highSugar == 1 ? true : false, layers);
			} else {
				sweetList[index++] = new Sweets(name, id, price, highSugar == 1 ? true : false);
			}

		}

		return sweetList;
	}
}
