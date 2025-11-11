
package wordassistant;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class FHmapSC<K,V>
{
    protected static final boolean ENABLE_DEBUG = false;

    private static final int INIT_CAPACITY = 7;
    private static final double MAX_LOAD_FACTOR = 0.5;

    private int tableSize;
    private int numElements;

    private HashEntries<K,V>[] table;

    public FHmapSC() { this(INIT_CAPACITY); }

    public FHmapSC(int requestedSize)
    {
        numElements = 0;
        tableSize = (requestedSize < INIT_CAPACITY) ? INIT_CAPACITY : nextPrime(requestedSize);
        allocateTable();
    }

    protected static int nextPrime( int n )
    {
        if( n % 2 == 0 ) n++;
        for( ; !isPrime( n ); n += 2 ) ;
        return n;
    }

    private static boolean isPrime( int n )
    {
        if( n == 2 || n == 3 ) return true;
        if( n == 1 || n % 2 == 0  || n %3 == 0) return false;

        double sqrtN = Math.floor(Math.sqrt(n));
        for (int i = 5; i <= sqrtN; i += 6)
            if (n % i == 0 || n % (i + 2) == 0) return false;
        return true;
    }

    public int myHash(K key)
    {
        int hash = Math.abs(key.hashCode());
        int index = hash % tableSize;
        if (ENABLE_DEBUG) System.out.printf("DEBUG: %s : %d \n", key, index);
        return index;
    }

    @SuppressWarnings("unchecked")
    private void allocateTable()
    {
        table = new HashEntries[tableSize];
    }

    private void reHash()
    {
        HashEntries<K,V>[] origTable = table;
        tableSize = nextPrime(2*origTable.length);
        numElements = 0;
        allocateTable();

        for (HashEntries<K,V> bucket : origTable)
        {
            if (bucket == null) continue;
            for(HashEntry<K,V> entry : bucket.getDataEntries())
                insert(entry.getKey(), entry.getData());
        }
    }

    public void insert(K key, V data)
    {
        if (numElements >= Math.ceil(tableSize*MAX_LOAD_FACTOR))
            reHash();

        int hash = myHash(key);

        if (table[hash] == null)
        {
            table[hash] = new HashEntries<>(key, data);
            numElements++;
            return;
        }

        // Deduplicate: prevent inserting identical (key,value) pair twice
        ArrayList<HashEntry<K,V>> entries = table[hash].getDataEntries();
        for (HashEntry<K,V> e : entries)
            if (e.getKey().equals(key) && (e.getData() == null ? data == null : e.getData().equals(data)))
                return; // already present

        table[hash].addEntry(key, data);
        numElements++;
    }

    /**
     * Returns all values for a key (unique list) or null if bucket empty.
     */
    public ArrayList<V> containsKey(K key) {
        int hash = myHash(key);
        if (table[hash] == null) return null;

        ArrayList<HashEntry<K, V>> entries = table[hash].getDataEntries();
        ArrayList<V> found = new ArrayList<>();
        for (HashEntry<K, V> entry : entries)
            if (entry.getKey().equals(key)) found.add(entry.getData());

        if (found.isEmpty()) return null;

        // Keep insertion order while deduping
        Set<V> unique = new HashSet<>(found);
        return new ArrayList<>(unique);
    }

    public ArrayList<V> remove(K key)
    {
        int hash = myHash(key);
        if (table[hash] == null) return null;

        ArrayList<HashEntry<K,V>> mapped = table[hash].getDataEntries();
        ArrayList<V> dataList = new ArrayList<>();
        for (HashEntry<K,V> entry : mapped) dataList.add(entry.getData());

        table[hash] = null;
        numElements -= mapped.size();
        return dataList;
    }

    public V removeValue(K key, V value)
    {
        int hash = myHash(key);
        if (table[hash] == null) return null;

        ArrayList<HashEntry<K,V>> mapped = table[hash].getDataEntries();

        Iterator<HashEntry<K,V>> itr = mapped.iterator();
        V removed = null;
        int removedCount = 0;
        while(itr.hasNext())
        {
            HashEntry<K,V> entry = itr.next();
            if (entry.getKey().equals(key) && (value == null ? entry.getData() == null : value.equals(entry.getData())))
            {
                removed = entry.getData();
                itr.remove();
                removedCount++;
            }
        }
        if (removedCount == 0) return null;

        numElements -= removedCount;
        if (mapped.isEmpty()) table[hash] = null;

        return removed;
    }

    public String toString() {
        StringBuilder b = new StringBuilder("[\n");
        for (int i = 0; i < tableSize; i++) {
            HashEntries<K, V> bucket = table[i];
            if (bucket == null) continue;
            b.append(bucket.getKey()).append(" : {");
            for (int j = 0; j < bucket.getDataEntries().size(); j++){
                HashEntry<K, V> e = bucket.getDataEntries().get(j);
                b.append(e.getData());
                if (j < bucket.getDataEntries().size() - 1) b.append("; ");
            }
            b.append("}\n");
        }
        b.append("]");
        return b.toString();
    }

    public int getTableSize()    { return tableSize;  }
    public int getElementCount() { return numElements;  }
}