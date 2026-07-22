import java.io.Serializable;


public class Drinks extends Menu implements Serializable {
	
	private char size ;

	public Drinks(String name, int ID, double Price, char size) {
		super(name, ID, Price);
		this.setSize(size) ;
	}

	
	public double calculatePrice() {
		double finalPrice = Price ;
		switch (size) {
         case 'S':
             finalPrice -= 1;  // Assuming small sizes are 1 riyal cheaper
             break;
         case 'M' :
             finalPrice = Price ;
         case 'L':
             finalPrice += 2;  // Assuming large sizes are 2 riyals more expensive
             break;
         // No case for 'M' as it is the default price 
     }
     return finalPrice;

		
	}
	
	public String toString() {
		return super.toString() + " \n Drink Size: " + size + "\n" ;
		
	}

	public char getSize() {
		return size;
	}

	public void setSize(char size) {
		this.size = size;
	}


}

