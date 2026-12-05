
package LabManagementSystem;

import java.util.ArrayList;
import java.util.Collection;

public class HashTable<K, V> {

    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private Node<K, V>[] buckets;
    private int size;

    private static final int INITIAL_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    @SuppressWarnings("unchecked")
    public HashTable() {
        buckets = (Node<K, V>[]) new Node[INITIAL_CAPACITY];
        size = 0;
    }

    // MANUAL HASH FUNCTION
    private int hashIndex(K key) {

        int hash = 0;
        String text = key.toString();

        for (int i = 0; i < text.length(); i++) {
            hash = 31 * hash + text.charAt(i);
        }

        return Math.floorMod(hash, buckets.length);
    }

    // INSERT OR UPDATE
    public V put(K key, V value) {

        if (key == null || value == null) {
            throw new IllegalArgumentException("Key and value cannot be null.");
        }

        int index = hashIndex(key);
        Node<K, V> current = buckets[index];

        while (current != null) {

            if (current.key.equals(key)) {
                V oldValue = current.value;
                current.value = value;
                return oldValue;
            }

            current = current.next;
        }

        Node<K, V> newNode = new Node<>(key, value);
        newNode.next = buckets[index];
        buckets[index] = newNode;

        size++;

        if ((double) size / buckets.length > LOAD_FACTOR) {
            resize();
        }

        return null;
    }

    // SEARCH
    public V get(K key) {

        if (key == null) {
            return null;
        }

        int index = hashIndex(key);
        Node<K, V> current = buckets[index];

        while (current != null) {

            if (current.key.equals(key)) {
                return current.value;
            }

            current = current.next;
        }

        return null;
    }

    // CHECK IF KEY EXISTS
    public boolean containsKey(K key) {

        if (key == null) {
            return false;
        }

        int index = hashIndex(key);
        Node<K, V> current = buckets[index];

        while (current != null) {

            if (current.key.equals(key)) {
                return true;
            }

            current = current.next;
        }

        return false;
    }

    // DELETE
    public V remove(K key) {

        if (key == null) {
            return null;
        }

        int index = hashIndex(key);
        Node<K, V> current = buckets[index];
        Node<K, V> previous = null;

        while (current != null) {

            if (current.key.equals(key)) {

                if (previous == null) {
                    buckets[index] = current.next;
                } else {
                    previous.next = current.next;
                }

                size--;
                return current.value;
            }

            previous = current;
            current = current.next;
        }

        return null;
    }

    // TRAVERSE ALL VALUES
    public Collection<V> values() {

        ArrayList<V> result = new ArrayList<>();

        for (int i = 0; i < buckets.length; i++) {

            Node<K, V> current = buckets[i];

            while (current != null) {
                result.add(current.value);
                current = current.next;
            }
        }

        return result;
    }

    // CLEAR ALL ENTRIES
    @SuppressWarnings("unchecked")
    public void clear() {
        buckets = (Node<K, V>[]) new Node[INITIAL_CAPACITY];
        size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // INCREASE CAPACITY WHEN THE TABLE GETS FULL
    // INCREASE CAPACITY WHEN THE TABLE GETS FULL
@SuppressWarnings("unchecked")
private void resize() {

    Node<K, V>[] oldBuckets = buckets;

    buckets = (Node<K, V>[]) new Node[oldBuckets.length * 2];

    for (Node<K, V> bucket : oldBuckets) {

        Node<K, V> current = bucket;

        while (current != null) {

            Node<K, V> next = current.next;

            int index = hashIndex(current.key);

            current.next = buckets[index];
            buckets[index] = current;

            current = next;
        }
    }
}
}