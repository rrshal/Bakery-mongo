
import java.io.*;

public class Node implements Serializable {
	private Menu data;
	private Node next;

	public Node(Menu m) {
		data = m;
		next = null;
	}

	public void setNext(Node next) {
		this.next = next;
	}

	public Node getNext() {
		return next;
	}

	public void setData(Menu m) {
		data = m;
	}

	public Menu getData() {
		return data;
	}

}
