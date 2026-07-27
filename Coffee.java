import java.io.Serializable;

public class Coffee extends Drinks implements Serializable {

	private boolean isHot;

	public Coffee(String name, String ID, double Price, char size, boolean isHot) {

		super(name, ID, Price, size);
		this.setHot(isHot);
	}

	public double calculatePrice() {
		if (!isHot) { // if the drink is cold, its more expensive
			return Price + 3; // assume cold drinks cost an extra 3 ryals
		}
		return Price;
	}

	public String toString() {
		return super.toString() + (isHot ? " (Hot)" : " (Cold)") + "\n";

	}

	public boolean isHot() {
		return isHot;
	}

	public void setHot(boolean isHot) {
		this.isHot = isHot;
	}

}
