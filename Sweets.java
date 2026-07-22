import java.io.Serializable;

public class Sweets extends Menu implements Serializable {

	private boolean highSugar ;
	
	
	public Sweets (String name , int ID , double Price , boolean highSugar) {
		super(name , ID , Price);
		this.setHighSugar(highSugar) ;
	}
	

	public double calculatePrice() {
		 return Price + (highSugar ? 3 : 0);
		
	}

	public String toString() {
		return super.toString() + (highSugar ? "\n (High Sugar)" : " \n (Low Sugar)") + "\n";
		
	}

	public void setHighSugar(boolean highSugar) {
		this.highSugar = highSugar;
	}
		
	public boolean isHighSugar() {
		return highSugar;
	}

}
