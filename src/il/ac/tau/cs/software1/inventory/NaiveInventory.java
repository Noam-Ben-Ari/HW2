package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;
	private Collectible[] collectibles;
	private int count;

	// Constructs a new NaiveInventory with an initial capacity of 100.
	public NaiveInventory() {
		collectibles = new Collectible[INITIAL_CAPACITY];
		count = 0;
	}

	// Adds a new collectible to the inventory. If the inventory is full, it doubles the size of the array.
	@Override
	public void collect(Collectible collectible) {
		if (count == collectibles.length) {
			Collectible[] newCollectibles = new Collectible[collectibles.length * 2];
			for (int i = 0; i < collectibles.length; i++) {
				newCollectibles[i] = collectibles[i];
			}
			collectibles = newCollectibles;
		}
		collectibles[count] = collectible;
		count++;
	}

	// Returns combined weight of all items in the inventory
	@Override
	public float getTotalWeight() {
		float totalWeight = 0.f;
		for (int i = 0; i < count; i++) {
			totalWeight += collectibles[i].getWeight();
		}
		return totalWeight;
	}

	// Returns the amount of items in the inventory
	@Override
	public int getCurrentCount() {
		return count;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return collectibles.clone();
	}
}
