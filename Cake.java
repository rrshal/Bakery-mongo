
import java.io.Serializable;

public class Cake extends Sweets implements Serializable {

	private int layers;

	public Cake(String name, String ID, double Price, boolean highSugar, int layers) {
		super(name, ID, Price, highSugar);
		this.setLayers(layers);

	}

	public double calculatePrice() {
		return Price + layers * 10; // Each layer adds an extra 10 SAR to the price

	}

	public String toString() {
		return super.toString() + " with " + layers + " layers \n";

	}

	public int getLayers() {
		return layers;
	}

	public void setLayers(int layers) {
		this.layers = layers;
	}

}
