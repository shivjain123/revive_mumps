void main() {
    MTree t = new MTree();
    t.set("^N(10)", "ten");
    t.set("^N(2)", "two");
    t.set("^N(\"apple\")", "a");
    t.set("^N(1)", "one");
    t.set("^N(2,5)", "deep");

    String k = "";
    while (!(k = t.order("^N(" + MTree.q(k) + ")")).isEmpty()) {
        System.out.println(k + " = " + t.get("^N(" + MTree.q(k) + ")"));
    }
    System.out.println("child of 2: " + t.order("^N(2,\"\")"));
}