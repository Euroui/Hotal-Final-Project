package models;

/** Abstraction for an item that can provide its current nightly price. */
public interface Priceable {
    double calculatePrice();
}
