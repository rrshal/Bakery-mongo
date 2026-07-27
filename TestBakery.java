
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class TestBakery {

	static Bakery bakery = new Bakery("******* Java Bakery ******** ");

	public static void main(String[] args) {
		boolean hasData = false;

		MongoDatabase db = DBConnection.getConnection();
		// db.drop();

		if (db != null) {
			System.out.println("successfully connected database");
		}

		MongoCollection<Document> MenuItem = db.getCollection("MenuItem");

		if (MenuItem.find().first() != null) {
			hasData = true;
		}

		if (!hasData)
			setupMenu();

		FirstFrame frame = new FirstFrame();
		frame.setVisible(true);
	}

	public static void setupMenu() {

		bakery.addMenuItem(new Sweets("Cookie", "", 14, true));
		bakery.addMenuItem(new Sweets("Croissant", "", 21, false));
		bakery.addMenuItem(new Sweets("Tart", "", 18, false));
		bakery.addMenuItem(new Sweets("Brownie", "", 16, true));
		bakery.addMenuItem(new Drinks("IceTea", "", 17, 'L'));
		bakery.addMenuItem(new Drinks("Matcha", "", 23, 'M'));
		bakery.addMenuItem(new Drinks("MilkCheak", "", 19, 'S'));
		bakery.addMenuItem(new Cake("Chocolate Cake", "", 33, true, 2));
		bakery.addMenuItem(new Cake("Vanilla Cake", "", 35, false, 4));
		bakery.addMenuItem(new Coffee("Espresso", "", 20, 'S', true));
		bakery.addMenuItem(new Coffee("Americano", "", 12, 'L', false));

		System.out.println("Default menu loaded.");
	}

}// end class
