import java.io.*;

public abstract class Menu implements Serializable {

	private String name;
	protected double Price;
	private String ID;

	public Menu(String name, String ID, double Price) {
		this.name = name;
		this.ID = ID;
		this.Price = Price;
	}

	public Menu(Menu m) {
		this.name = m.name;
		this.ID = m.ID;
		this.Price = m.Price;
	}

	public abstract double calculatePrice();

	public String toString() {
		return " Order: " + name + "\n ID: " + ID + "\n Price: " + calculatePrice() + " SAR ";
	}

	public String getID() {
		return ID;
	}

	public void setID(String ID) {
		this.ID = ID;
	}

	public String getName() {
		return name;
	}

	public double getPrice() {
		return Price;
	}
}
