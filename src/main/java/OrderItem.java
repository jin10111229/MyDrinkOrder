package com.mycompany.mydrinkorder;

public class OrderItem {
    private Drink drink;
    private String sugar;
    private String ice;
    private boolean addPearl;
    private boolean addCoconut;

    public OrderItem(Drink drink, String sugar, String ice, boolean addPearl, boolean addCoconut) {
        this.drink = drink;
        this.sugar = sugar;
        this.ice = ice;
        this.addPearl = addPearl;
        this.addCoconut = addCoconut;
    }

    public Drink getDrink() { return drink; }
    public String getSugar() { return sugar; }
    public String getIce() { return ice; }
    public boolean isAddPearl() { return addPearl; }
    public boolean isAddCoconut() { return addCoconut; }

    public int getItemPrice() {
        int price = drink.getPrice();
        if (addPearl) price += 10;
        if (addCoconut) price += 10;
        return price;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(drink.getName()).append(" (").append(sugar).append("/").append(ice);
        if (addPearl) sb.append("+珍珠");
        if (addCoconut) sb.append("+椰果");
        sb.append(") = $").append(getItemPrice());
        return sb.toString();
    }
}