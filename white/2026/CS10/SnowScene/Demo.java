/*
 * Demo -- a showcase of (almost) everything SnowScene can do.
 * Run it, then steal ideas for your own scene.
 */
public class Demo extends SnowScene {

    public void build() {
        openScene();
        setBackground("night");
        addGround();

        // a row of trees, made with a loop
        for (int i = 0; i < 6; i++) {
            ChristmasTree t = new ChristmasTree();
            t.setSize(random(90, 150));
            t.draw(20 + i * 150, 330 + random(-20, 20));
        }

        Picture moon = new Picture("moon");
        moon.setSize(90);
        moon.draw(760, 40);

        Snowman snowman = new Snowman();
        snowman.setSize(130);
        snowman.draw(620, 400);
        snowman.wobble();

        SnowStorm snow = new SnowStorm();
        snow.start();

        // music: melody + bass + sleigh bells, all together
        Song melody = new Song("E E E4 | E E E4 | E G C. D16 | E2 | F F F. F16 | F E E E16 E16 | E D D E | D4 G4");
        melody.setInstrument("bells");
        Song bass = new Song("C,4 G,,4 | C,4 G,,4 | C,4 E,4 | C,2 | F,,4 C,4 | F,,4 C,4 | G,,4 D,4 | G,,4 B,,4");
        bass.setInstrument("tuba");
        Song bells = new Song("X4 X4 | X4 X4 | X4 X4 | X4 X4 | X4 X4 | X4 X4 | X4 X4 | X4 X4");
        bells.setInstrument("sleighbells");
        bells.setVolume(60);
        melody.setTempo(180);
        bass.setTempo(180);
        bells.setTempo(180);
        Song.playTogether(melody, bass, bells);

        Text counter = addText("", 30, 60, 40, "gold");

        // a dog walks across, barking
        Dog dog = new Dog();
        dog.flip();
        dog.draw(-100, 450);
        for (int x = -100; x < 400; x += 6) {
            dog.moveTo(x, 450);
            pause(20);
        }
        dog.bark();

        // reindeer fly past, one after another
        for (int i = 0; i < 4; i++) {
            Reindeer r = new Reindeer();
            r.flip();
            r.setSize(80);
            r.draw(-80, 60 + i * 40);
            r.fly();
            pause(500);
        }

        // the snow gets heavier as we count down
        for (int n = 10; n >= 0; n--) {
            counter.setText("Countdown: " + n);
            snow.setStrength(100 + (10 - n) * 80);
            pause(600);
        }
        counter.setText("Merry Christmas!");

        Santa santa = new Santa();
        santa.draw(420, 250);
        santa.hoHoHo();
        santa.glideTo(420, 380, 1000);
    }

    public static void main(String[] args) {
        new Demo().build();
    }
}
