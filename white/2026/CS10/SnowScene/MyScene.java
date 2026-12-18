/*
 * MyScene -- your holiday scene!
 * Change anything you like. See the SnowScene handout for every command.
 */
public class MyScene extends SnowScene {

    public void build() {
        openScene();
        setBackground("navy");
        addGround();

        ChristmasTree tree = new ChristmasTree();
        tree.setSize(200);
        tree.draw(100, 300);

        Dog dog = new Dog();
        dog.flip();          // face right
        dog.draw(350, 420);

        SnowStorm snow = new SnowStorm();
        snow.start();

        Song song = new Song("E E E4 | E E E4 | E G C. D16 | E2");
        song.loop(2);

        // your code here!
    }

    public static void main(String[] args) {
        new MyScene().build();
    }
}
