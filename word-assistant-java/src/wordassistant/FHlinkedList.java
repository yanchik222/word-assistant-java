/*
 * Portions adapted from Foothill College CS materials and/or
 * M. Weiss, "Data Structures and Algorithm Analysis in Java", 3rd ed.
 * Original attribution retained conceptually; this variant includes
 * package renaming and minor fixes by Yana Loviagina (2025).
 *
 * This file is included for educational/portfolio purposes and is NOT
 * relicensed by me.
 */
package wordassistant;

import java.util.*;

public class FHlinkedList<E> implements Cloneable, Iterable<E>, Collection<E>, Queue<E>, Deque<E>, List<E>
{
	private class Node
	{
		Node prev, next;
		E data;

		Node( E x, Node prv, Node nxt )
		{
			prev = prv; next = nxt; data = x;
		}

		void insertBefore(E x)
		{
			Node pNew = new Node(x, prev, this);
			prev.next = pNew;
			prev = pNew;
		}

		E remove()
		{
			prev.next = next;
			next.prev = prev;
			return this.data;
		}
	}

	private class Pair
	{
		Node node;
		int index;

		Pair(Node node, int index) {this.node = node; this.index = index;}
	}

	private int mSize;
	private Node mHead, mTail;

	private static final int NOT_FOUND = -1;

	private int modCount = 0;

	public FHlinkedList() { clear(); }

	public FHlinkedList(Collection<? extends E> rhs )
	{
		clear();
		addAll(rhs);
	}

	public int size() { return mSize; }
	public boolean isEmpty() { return mSize == 0; }

	public void clear()
	{
		mSize = 0;
		mHead = new Node(null, null, null);
		mTail = new Node(null, null, null);
		mHead.next = mTail;
		mTail.prev = mHead;
		modCount++;
	}

	private Node getNode(int index)
	{
		Node p;
		int k;

		if (index < mSize/2)
			for (k = 0, p = mHead.next; k < index; p = p.next, k++) ;
		else
			for (k = mSize, p = mTail; k > index; p = p.prev, k--) ;
		return p;
	}

	private Pair getFirstOccurrence(Object o)
	{
		Node p;
		int k;

		if(o != null)
		{
			for (k = 0, p = mHead.next; k < mSize; p = p.next, k++)
				if (o.equals(p.data) )
					return new Pair(p, k);
		}
		else
		{
			for (k = 0, p = mHead.next; k < mSize; p = p.next, k++)
				if (p.data == null )
					return new Pair(p, k);
		}
		return new Pair(null,NOT_FOUND);
	}

	private Pair getLastOccurrence(Object o)
	{
		Node p;
		int k;

		if(o != null)
		{
			for (k = mSize-1, p = mTail.prev; k > 0; p = p.prev, k--)
				if (o.equals(p.data) )
					return new Pair(p, k);
		}
		else
		{
			for (k = mSize-1, p = mTail.prev; k > 0; p = p.prev, k--)
				if (p.data == null )
					return new Pair(p, k);
		}
		return new Pair(null,NOT_FOUND);
	}

	// accessors and mutators
	public E get(int index)
	{
		if (index < 0 || index >= mSize)
			throw new IndexOutOfBoundsException();
		return getNode(index).data;
	}

	public E getFirst()
	{
		if (mSize == 0)
			throw new NoSuchElementException();
		return mHead.next.data;
	}

	public E getLast()
	{
		if (mSize == 0)
			throw new NoSuchElementException();
		return mTail.prev.data;
	}

	public E peek()       { return (mSize == 0) ? null : mHead.next.data; }
	public E peekFirst()  { return (mSize == 0) ? null : mHead.next.data; }
	public E peekLast()   { return (mSize == 0) ? null : mTail.prev.data; }

	public E poll()       { return pollFirst(); }

	public E pollFirst()
	{
		if (mSize == 0) return null;
		E retVal = mHead.next.data;
		mHead.next.remove();
		modCount++; mSize--;
		return retVal;
	}

	public E pollLast()
	{
		if (mSize == 0) return null;
		E retVal = mTail.prev.data;
		mTail.prev.remove();
		modCount++; mSize--;
		return retVal;
	}

	public boolean contains(Object o) { return ( indexOf(o) != NOT_FOUND ); }

	public E set(int index, E x)
	{
		if (index < 0 || index >= mSize)
			throw new IndexOutOfBoundsException();
		Node p = getNode(index);
		E retVal = p.data;
		p.data = x;
		return retVal;
	}

	public boolean add(E x)
	{
		mTail.insertBefore(x);
		mSize++; modCount++;
		return true;
	}

	public void add(int index, E x)
	{
		if (index < 0 || index > mSize)
			throw new IndexOutOfBoundsException();
		getNode(index).insertBefore(x);
		modCount++; mSize++;
	}

	public void addFirst(E x)
	{
		mHead.next.insertBefore(x);
		mSize++; modCount++;
	}

	public void addLast(E x)
	{
		mTail.insertBefore(x);
		mSize++; modCount++;
	}

	public boolean offer(E x)       { return offerLast(x); }
	public boolean offerFirst(E x)  { mHead.next.insertBefore(x); mSize++; modCount++; return true; }
	public boolean offerLast(E x)   { mTail.insertBefore(x); mSize++; modCount++; return true; }

	public E pop()
	{
		if (mSize == 0) throw new NoSuchElementException();
		mSize--; modCount++;
		return mHead.next.remove();
	}

	public void push(E x) { addFirst(x); }

	public E remove()
	{
		if (mSize == 0) throw new NoSuchElementException();
		mSize--; modCount++;
		return mHead.next.remove();
	}

	public E removeFirst() { return remove(); }

	public E removeLast()
	{
		if (mSize == 0) throw new NoSuchElementException();
		mSize--; modCount++;
		return mTail.prev.remove();
	}

	public E remove(int index)
	{
		if (index < 0 || index >= mSize)
			throw new IndexOutOfBoundsException();
		Node removedNode = getNode(index);
		mSize--; modCount++;
		return removedNode.remove();
	}

	public boolean remove(Object o)
	{
		Pair result = getFirstOccurrence(o);
		if (result.index == NOT_FOUND) return false;
		result.node.remove();
		mSize--; modCount++;
		return true;
	}

	public boolean removeFirstOccurrence(Object o) { return remove(o); }

	public boolean removeLastOccurrence(Object o)
	{
		Pair result = getLastOccurrence(o);
		if (result.index == NOT_FOUND) return false;
		result.node.remove();
		mSize--; modCount++;
		return true;
	}

	protected void removeRange(int fromK, int toK)
	{
		if (fromK < 0 || fromK >= mSize || toK > size() || toK < fromK)
			throw new IndexOutOfBoundsException();

		Node p = getNode(fromK);
		for (int k = fromK; k < toK; k++, p = p.next) p.remove();
		mSize -= (toK - fromK);
		modCount++;
	}

	public boolean addAll( Collection<? extends E> rhs )
	{
		if (rhs.isEmpty()) return false;
		for(E x : rhs) add(x);
		return true;
	}

	public boolean addAll( int index, Collection<? extends E> rhs )
	{
		if (rhs.isEmpty()) return false;
		int k = 0;
		for(E x : rhs) add(index + k++, x);
		return true;
	}

	public boolean containsAll(Collection<?> c)
	{
		for(Object o : c) if ( !contains(o) ) return false;
		return true;
	}

	@SuppressWarnings("unchecked")
	public Object clone() throws CloneNotSupportedException
	{
		FHlinkedList<E> newObject = (FHlinkedList<E>)super.clone();
		newObject.clear();
		newObject.addAll(this);
		return newObject;
	}

	public int indexOf(Object o)     { return getFirstOccurrence(o).index; }
	public int lastIndexOf(Object o) { return getLastOccurrence(o).index; }

	@SuppressWarnings("unchecked")
	public boolean equals(Object o)
	{
		if ( !(o instanceof FHlinkedList<?>) ) return false;
		FHlinkedList<E> that = (FHlinkedList<E>)o;
		if (that.size() != mSize) return false;

		Node p1 = mHead.next, p2 = that.mHead.next;
		for(; p1 != mTail; p1 = p1.next, p2 = p2.next)
		{
			E a = p1.data, b = p2.data;
			if (a == null || b == null) { if (a != b) return false; }
			else if (!a.equals(b)) return false;
		}
		return true;
	}

	public Object[] toArray()
	{
		Object[] retArray = new Object[mSize];
		int k = 0;
		for (Node p = mHead.next; k < mSize; k++, p = p.next) retArray[k] = p.data;
		return retArray;
	}

	@SuppressWarnings("unchecked")
	public <T> T[] toArray(T[] userArray)
	{
		Object[] retArray = (mSize > userArray.length) ? new Object[mSize] : userArray;
		int k = 0;
		for (Node p = mHead.next; k < mSize; k++, p = p.next) retArray[k] = p.data;
		if (mSize < userArray.length) userArray[mSize] = null;
		return (T[])userArray;
	}

	public E element()
	{
		if (mSize == 0) throw new NoSuchElementException();
		return mHead.next.data;
	}

	public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }
	public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }
	public List<E> subList(int fromIndex, int toIndex) { throw new UnsupportedOperationException(); }

	public Iterator<E> iterator() { return new FHiterator(); }
	public ListIterator<E> listIterator() { return new FHlistIterator(); }

	public ListIterator<E> listIterator(int index)
	{
		if ( index < 0 || index >= mSize ) throw new ArrayIndexOutOfBoundsException();
		return new FHlistIterator(index);
	}

	public Iterator<E> descendingIterator() { return new FHdescendingIterator(); }

	// Optional helper (no @Override because not in java.util interfaces)
	public FHlinkedList<E> reversed() {
		FHlinkedList<E> r = new FHlinkedList<>();
		for (E e : this) r.addFirst(e);
		return r;
	}

	private class FHiterator implements Iterator<E>
	{
		protected static final int NOT_VALID = -1;
		protected static final int NEXT = 10;
		protected static final int PREVIOUS = 11;

		protected Node mCurrentNode;
		protected int mCurrentIndex;

		protected int mIterModCount = modCount;

		protected Node mLastNodeReturned = null;
		protected int mLastIteration = NOT_VALID;

		public boolean hasNext() { return mCurrentIndex < mSize; }

		public E next()
		{
			if (mIterModCount != modCount) throw new ConcurrentModificationException();
			if( !hasNext() ) throw new NoSuchElementException();
			mLastNodeReturned = mCurrentNode;
			mCurrentNode = mCurrentNode.next;
			mCurrentIndex++;
			mLastIteration = NEXT;
			return mLastNodeReturned.data;
		}

		public void remove()
		{
			if (mIterModCount != modCount) throw new ConcurrentModificationException();
			if (mLastNodeReturned == null) throw new IllegalStateException ();
			mLastNodeReturned.remove();
			if (mLastIteration == NEXT) mCurrentIndex--;
			mSize--;
			mLastNodeReturned = null;
		}

		FHiterator()
		{
			mCurrentNode = mHead.next;
			mCurrentIndex = 0;
		}
	}

	private class FHlistIterator extends FHiterator implements ListIterator<E>
	{
		FHlistIterator() { super(); }

		FHlistIterator(int index)
		{
			super();
			if ( index < 0 || index >= mSize ) return;
			mCurrentNode = getNode(index);
			mCurrentIndex = index;
		}

		public boolean hasPrevious() { return mCurrentIndex > 0; }

		public E previous()
		{
			if (mIterModCount != modCount) throw new ConcurrentModificationException();
			if( !hasPrevious() ) throw new NoSuchElementException();
			mCurrentNode = mCurrentNode.prev;
			mLastNodeReturned = mCurrentNode;
			mCurrentIndex--;
			mLastIteration = PREVIOUS;
			return mLastNodeReturned.data;
		}

		public int nextIndex()     { return mCurrentIndex; }
		public int previousIndex() { return mCurrentIndex - 1; }

		public void set(E x)
		{
			if (mIterModCount != modCount) throw new ConcurrentModificationException();
			if (mLastNodeReturned == null) throw new IllegalStateException ();
			mLastNodeReturned.data = x;
		}

		public void add(E x)
		{
			if (mIterModCount != modCount) throw new ConcurrentModificationException();
			mCurrentNode.insertBefore(x);
			mCurrentIndex++; mSize++;
			mLastNodeReturned = null;
		}
	}

	private class FHdescendingIterator extends FHlistIterator
	{
		public E next() { return previous(); }

		FHdescendingIterator()
		{
			mCurrentNode = mTail;
			mCurrentIndex = mSize;
		}
	}
}