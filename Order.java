
import java.io.*;

public class Order implements Serializable {
	private String name;
	private String mobileNum;
	private double totalPrice;
	Node headItem;
	int maximumItems = 20;
	
	public Order (String name, String mobileNum) { 
		this.name = name;
		this.mobileNum = mobileNum;
		headItem = null;		
		totalPrice = 0;
	}
	
	public Order (Order o) { //copy constructor
		name = o.name;
		mobileNum = o.mobileNum;
		totalPrice = o.totalPrice;
		this.headItem = null;
		
		Node current = o.headItem;
		while (current != null) {
			addItem(current.getData()); 
			current = current.getNext();
		}
		
	}
	
	public int countItems() { // counts number of items
		if (headItem == null)
			return 0;
		
		int count = 0;
		Node current = headItem;
		
		while (current != null) {
			count++;
			current = current.getNext();
		}
		return count;
	}
	public boolean addItem (Menu m) { //adds menu item to linked list
		if (countItems() < maximumItems) {
			Node node = new Node (m);
			node.setNext(headItem);
			headItem = node;
			return true;
		}
		return false;
	}
	
	public int searchItem (int ID) { //searches for received ID 
		Node current = headItem;
		int index = 0;
		while (current != null) {
			if (current.getData().getID() == ID)
				return index;
			current = current.getNext();
			index++;
		}
		return -1;
	}
	
	public boolean cancelItem (int ID) { // will cancel item based on id
		if (headItem == null)
			return false;
		
		if(headItem.getData().getID() == ID) {
			Menu m = headItem.getData();
			headItem = headItem.getNext();
			return true;
		}
		
		Node previous = headItem;
		Node current = headItem.getNext();
		while (current != null) {
			if (current.getData().getID() == ID) {
				Menu m = current.getData();
				previous.setNext(current.getNext());
				return true; 
			}
			else {
				previous = previous.getNext();
				current = current.getNext();
			}
		}
		return false;
			
	}
	
	public double totalBill () { //calculates and adds price of each item in items linked list and returns it
		totalPrice = 0;
		Node temp = headItem;
		while (temp != null) {
			totalPrice += temp.getData().calculatePrice();
			temp = temp.getNext();
		}
		return totalPrice;
	}
	
	public String toString () { //returns string of order information
		String str= "";
		
		str = "Name: " + name + ", Mobile number: " + mobileNum + "\n";
		
		Node temp = headItem;
		while (temp != null) {
			str = str + temp.getData().toString() + "\n";
			temp = temp.getNext();
		}
		
		str += "Number of items: " + countItems();
		
		return str;
	}
	
	//getters
	public String getName() {
		return name;
	}

	public String getMobileNum() {
		return mobileNum;
	}

	public double getTotalPrice() {
		return totalPrice;
	}

	

	
}



